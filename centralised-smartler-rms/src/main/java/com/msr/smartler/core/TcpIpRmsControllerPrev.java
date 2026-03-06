package com.msr.smartler.core;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

import com.msr.smartler.core.beans.ConnectionStatus;
import com.msr.smartler.core.exceptions.TcpIpException;

/**
 * class TcpIpRmsController.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 16, 2016
 */

public abstract class TcpIpRmsControllerPrev extends RmsControllerSupport
{
    private static Log                          log                 = LogFactory.getLog(TcpIpRmsControllerPrev.class);

    private ScheduledExecutorService            scheduleExecutor    = null;

    private final Map<String, DataOutputStream> socketOutputStreams = new HashMap<>();

    private final Map<String, Socket>           sockets             = new HashMap<>();

    private final List<ReceiverProcess>         processes           = new ArrayList<>();

    private ExecutorService                     executor            = null;

    private List<TcpIpFeedbackListener>         listeners           = new ArrayList<>(5);

    private TcpIpReadMethod                     tcpIpReadMethod;

    private Integer                             connectionAvailabilityCheckIntervalInSec;

    //private final Semaphore sendWaitQueue = new Semaphore();

    @Autowired
    private Environment                         env;

    @PostConstruct
    private void init()
    {
        connectionAvailabilityCheckIntervalInSec = Integer.parseInt(env
                .getProperty("smartler.config.connection.check.interval"));
    }

    public TcpIpRmsControllerPrev()
    {
        tcpIpReadMethod = TcpIpReadMethod.LINE;
    }

    public TcpIpRmsControllerPrev(TcpIpReadMethod tcpIpReadMethod)
    {
        this.tcpIpReadMethod = tcpIpReadMethod;

    }

    protected void connect(String ipAddress, Integer port) throws TcpIpException
    {
        this.executor = Executors.newSingleThreadScheduledExecutor();
        Set<String> ips = new HashSet<>(1);
        ips.add(ipAddress);
        initiateSockets(ips, port);
    }

    protected void connect(Set<String> ipAddresses, Integer port) throws TcpIpException
    {
        this.executor = Executors.newFixedThreadPool(ipAddresses.size());
        initiateSockets(ipAddresses, port);

    }

    public final void addListener(TcpIpFeedbackListener listener)
    {
        listeners.add(listener);
    }

    private void initiateSockets(Set<String> ipAddresses, Integer port) throws TcpIpException
    {

        for (String ipAddress : ipAddresses)
        {
            try
            {
                Socket socket = new Socket(ipAddress, port);
                ReceiverProcess process = new ReceiverProcess(socket, this);
                this.processes.add(process);
                this.executor.execute(process);

                this.socketOutputStreams.put(ipAddress,
                        new DataOutputStream(new BufferedOutputStream(socket.getOutputStream())));
                this.sockets.put(ipAddress, socket);
            }
            catch (Exception e)
            {
                throw new TcpIpException("Could not initiate ip connection", e);
            }
        }

        initiateCheckAndRepairConnectionProcess();
    }

    public final void writeProcessData(String ipAddress, String data)
    {
        if (socketOutputStreams.containsKey(ipAddress))
        {
            DataOutputStream os = socketOutputStreams.get(ipAddress);
            try
            {
                os.write(data.getBytes());
                //streamOut.writeUTF(data);
                os.flush();
            }
            catch (IOException e)
            {
                log.warn("Could not write data to ip socket :" + ipAddress, e);
            }

        }
    }

    protected List<TcpIpFeedbackListener> getDataListeners()
    {
        return listeners;
    }

    public void quit()
    {
        listeners.clear();

        for (DataOutputStream dos : socketOutputStreams.values())
        {
            try
            {
                dos.close();
            }
            catch (IOException ignore)
            {
            }
        }

        for (Iterator<Socket> socketIt = sockets.values().iterator(); socketIt.hasNext();)
        {
            try
            {
                socketIt.next().close();
            }
            catch (IOException ignore)
            {
            }
        }

        for (ReceiverProcess process : processes)
        {
            process.quit();
        }
        processes.clear();

        if (scheduleExecutor != null)
        {
            scheduleExecutor.shutdown();
        }
        if (executor != null)
        {
            executor.shutdown();
        }
    }

    public static final class ReceiverProcess implements Runnable
    {

        private String                 ipAddress;

        private DataInputStream        streamIn;

        private TcpIpRmsControllerPrev controller;

        private boolean                isAlive;

        private int                    port;

        private InetAddress            inetAddress;

        public ReceiverProcess(Socket socket, TcpIpRmsControllerPrev controller) throws TcpIpException
        {
            resetProcess(socket, controller);
        }

        public void resetProcess(Socket socket, TcpIpRmsControllerPrev controller) throws TcpIpException
        {
            this.inetAddress = socket.getInetAddress();
            this.port = socket.getPort();
            this.ipAddress = socket.getInetAddress().getHostAddress();
            this.controller = controller;
            try
            {
                this.streamIn = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
                this.isAlive = true;
            }
            catch (IOException e)
            {
                throw new TcpIpException("Could not initiate socket data reciever process", e);
            }
        }

        public InetAddress getInetAddress()
        {
            return inetAddress;
        }

        public int getPort()
        {
            return port;
        }

        public boolean isAlive()
        {
            return isAlive;
        }

        public void setAlive(boolean isAlive)
        {
            this.isAlive = isAlive;
        }

        public String getIpAddress()
        {
            return ipAddress;
        }

        public TcpIpRmsControllerPrev getController()
        {
            return controller;
        }

        @Override
        public void run()
        {
            while (isAlive())
            {
                try
                {
                    String result = StringUtils.EMPTY;

                    switch (this.controller.tcpIpReadMethod)
                    {
                        case LINE:
                            result = streamIn.readLine();
                            break;

                        case TOTAL_BYTE:
                            if (streamIn.available() > 0)
                            {
                                int count = streamIn.available();
                                byte[] bs = new byte[count];
                                streamIn.read(bs);
                                result = new String(bs);
                            }
                            break;
                    }

                    if (StringUtils.isNotEmpty(result))
                    {
                        for (TcpIpFeedbackListener listener : controller.getDataListeners())
                        {
                            listener.feedbackReceived(ipAddress, result);
                        }

                    }

                }
                catch (Exception e)
                {
                    log.warn("Could not read data from ipAddress :" + ipAddress, e);
                    quit();
                }
            }
        }

        public void quit()
        {
            setAlive(false);

            if (streamIn != null)
            {
                try
                {
                    streamIn.close();
                }
                catch (IOException ignore)
                {
                }
            }
        }

    }

    public enum TcpIpReadMethod
    {
        LINE, TOTAL_BYTE;
    }

    protected final void initiateCheckAndRepairConnectionProcess()
    {

        log.info("initiateCheckAndRepairConnectionProcess() is being called for " + this.getClass().getName());

        // sanity check if schedule executor is already initiated
        if (scheduleExecutor != null)
        {
            scheduleExecutor.shutdown();
            while (!scheduleExecutor.isTerminated())
            {
                //wait for all tasks to finish
            }
        }

        scheduleExecutor = Executors.newSingleThreadScheduledExecutor();
        scheduleExecutor.scheduleAtFixedRate(new Runnable()
        {

            @Override
            public void run()
            {
                if (log.isDebugEnabled())
                {
                    log.debug("Calling check and repair connection process");
                }

                checkAndRepairConnection();
            }
        }, 5, connectionAvailabilityCheckIntervalInSec, TimeUnit.SECONDS);

    }

    protected void checkAndRepairConnection()
    {
        try
        {
            for (ReceiverProcess process : processes)
            {
                if (!process.getInetAddress().isReachable(2000))
                {
                    log.warn("The socket " + process.getIpAddress() + " is NOT reachable");
                    process.quit();
                }
                else if (!process.isAlive())
                {
                    log.info("Attempting to reconnect socket IP : " + process.getIpAddress() + " port : "
                            + process.port);
                    Socket socket = new Socket(process.getIpAddress(), process.getPort());
                    process.resetProcess(socket, process.getController());
                    executor.execute(process);

                    socketOutputStreams.put(process.getIpAddress(), new DataOutputStream(new BufferedOutputStream(
                            socket.getOutputStream())));
                    sockets.put(process.getIpAddress(), socket);

                    retrieveInitialFeedBack();
                }

            }

        }
        catch (Exception e)
        {
            log.error("The Host cannot be reached......" + e);
        }

    }

    protected abstract void retrieveInitialFeedBack();

    public void dispose()
    {
        quit();
    }
    
    @Override
    public ConnectionStatus retrieveConnectionStatus()
    {
        return new ConnectionStatus();
    }

}
