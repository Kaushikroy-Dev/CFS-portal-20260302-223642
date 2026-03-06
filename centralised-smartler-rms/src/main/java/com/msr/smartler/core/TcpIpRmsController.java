package com.msr.smartler.core;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.util.CollectionUtils;

import com.msr.smartler.core.beans.ConnectionStatus;
import com.msr.smartler.core.exceptions.TcpIpException;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;

/**
 * class TcpIpRmsController.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 16, 2016
 */

public abstract class TcpIpRmsController extends RmsControllerSupport
{
    private static Log                       log                        = LogFactory.getLog(TcpIpRmsController.class);

    private TcpIpReadMethod                  tcpIpReadMethod;

    private List<TcpIpFeedbackListener>      listeners                  = new ArrayList<>(5);

    private final List<InetSocketAddress>    inetAddresses              = new ArrayList<>();

    private final Map<String, TcpConnection> processes                  = new HashMap<>();

    private Map<String, Integer>             ipToRoomMap                = new HashMap<String, Integer>();

    private ExecutorService                  executor                   = null;

    private ScheduledExecutorService         scheduleExecutor           = null;

    private static final int                 PAMBA_FEED_BACK_START_BYTE = 170;

    @Autowired
    private Environment                      env;

    public TcpIpRmsController()
    {
        this.tcpIpReadMethod = TcpIpReadMethod.LINE;
    }

    public TcpIpRmsController(TcpIpReadMethod tcpIpReadMethod)
    {
        this.tcpIpReadMethod = tcpIpReadMethod;

    }

    protected TcpIpReadMethod getTcpIpReadMethod()
    {

        return tcpIpReadMethod;
    }

    protected List<TcpIpFeedbackListener> getListeners()
    {
        return listeners;
    }

    protected List<InetSocketAddress> getInetAddresses()
    {
        return inetAddresses;

    }

    protected Map<String, TcpConnection> getProcesses()
    {
        return processes;

    }

    protected ExecutorService getExecutor()
    {
        return executor;

    }

    protected void connect(String ipAddress, Integer port) throws TcpIpException
    {
        inetAddresses.add(new InetSocketAddress(ipAddress, port));
        executor = Executors.newSingleThreadScheduledExecutor();
        initiateConnectionProcess();
    }

    protected void connect(Set<String> ipAddresses, Integer port) throws TcpIpException
    {
        for (String ipAddress : ipAddresses)
        {
            inetAddresses.add(new InetSocketAddress(ipAddress, port));
        }
        executor = Executors.newFixedThreadPool(ipAddresses.size());
        initiateConnectionProcess();
    }

    protected void connect(Map<String, String> ipAddresses, Map<String, Integer> ipRoomMap)
    {
        if (!Objects.isNull(ipAddresses) && !CollectionUtils.isEmpty(ipAddresses))
        {
            for (String ipAddress : ipAddresses.keySet())
            {
                String port = ipAddresses.get(ipAddress);
                log.debug("Connection request for ipaddress is  : " + ipAddress + " and port is : " + port);
                inetAddresses.add(new InetSocketAddress(ipAddress, Integer.parseInt(port)));
            }
            executor = Executors.newFixedThreadPool(ipAddresses.size());
            ipToRoomMap = ipRoomMap;
            initiateConnectionProcess();
        }

    }

    public final void addListener(TcpIpFeedbackListener listener)
    {
        listeners.add(listener);
    }

    protected final void initiateConnectionProcess()
    {
        log.info("initiateConnectionProcess() is being called for " + getName());

        // sanity check if schedule executor is already initiated
        if (scheduleExecutor != null)
        {
            scheduleExecutor.shutdown();
            while (!scheduleExecutor.isTerminated())
            {
                // wait for all tasks to finish
            }
        }

        scheduleExecutor = Executors.newSingleThreadScheduledExecutor();
        scheduleExecutor.scheduleAtFixedRate(new Runnable()
        {

            @Override
            public void run()
            {
                makeAndRepairConnection();
            }

        }, 5, getConnectionAvailabilityCheckIntervalInSec(), TimeUnit.SECONDS);

    }

    /**
     * connection availability checker time interval. default values is 1 min
     * supplied from application.properties if any adjustment is required we can
     * override this method in the specific controller class
     */
    protected int getConnectionAvailabilityCheckIntervalInSec()
    {
        return Integer.parseInt(env.getProperty("smartler.config.connection.check.interval"));
    }

    protected void makeAndRepairConnection()
    {

        for (InetSocketAddress address : inetAddresses)
        {
            try
            {
                String ipAddress = address.getAddress().getHostAddress();
                Integer room = ipToRoomMap.get(ipAddress);
                boolean isReachable = address.getAddress().isReachable(5000);
                boolean isProcessCreated = processes.containsKey(ipAddress);

                if (isReachable)
                {
                    if (isProcessCreated)
                    {
                        TcpConnection process = processes.get(ipAddress);
                        if (process.isAlive())
                        {
                            if (log.isDebugEnabled())
                            {
                                log.debug("Socket connection is alive for ip address " + ipAddress + " room=" + room);
                            }
                        }
                        else
                        {
                            log.warn("TCP Socket connection closed for internal socket error ip address :" + ipAddress
                                    + " room=" + room);
                            process.quit();
                            processes.remove(ipAddress);
                        }
                    }
                    else
                    {
                        TcpConnection process = new TcpConnection(address, tcpIpReadMethod, listeners,
                                isKeepAliveEnable(ipAddress));
                        executor.execute(process);
                        processes.put(ipAddress, process);
                        log.info("TCP Socket connection created with ip address :" + ipAddress + " room=" + room);

                        log.info("request for initial feedback " + " room=" + room);
                        retrieveInitialFeedBack(ipAddress);
                    }
                }
                else if (!isReachable && isProcessCreated)
                {
                    log.warn("TCP Socket connection closed for unreachable ip address :" + ipAddress + " room=" + room);
                    TcpConnection process = processes.remove(ipAddress);
                    process.quit();
                }
                else
                {
                    if (log.isDebugEnabled())
                    {
                        log.debug("Waiting for network availability. ip address " + ipAddress + " room=" + room);
                    }
                }
            }
            catch (Exception e)
            {
                String ipAddress = address.getAddress().getHostAddress();
                Integer room = ipToRoomMap.get(ipAddress);
                log.error("Caught error in tcp ip connection " + ipAddress + " room=" + room, e);
            }
        }

    }

    /**ma
     * default value is false we have to override this method with true value for
     * KeepAlive feedback enabled controller
     * 
     * @param ipAddress
     */
    protected boolean isKeepAliveEnable(String ipAddress)
    {
        log.debug(" default isKeepAliveEnable method called with return value false for ip address : " + ipAddress);

        return false;
    }

    protected long keepAliveTimeoutInSec()
    {
        return Integer.parseInt(env.getProperty("smartler.config.keep-alive.check.interval"));
    }

    public final boolean writeProcessData(String ipAddress, String data, Integer room)
    {
        if (processes.containsKey(ipAddress))
        {
            TcpConnection process = processes.get(ipAddress);
            try
            {
                log.info("command " + data + " send to " + ipAddress + " room=" + room);
                process.writeData(data);
                return true;
            }
            catch (IOException e)
            {
                log.warn("Could not write data to ip socket :" + ipAddress + " room=" + room + " ", e);
            }
        }
        return false;
    }

    public final boolean writeProcessData(String ipAddress, int[] commandIntArr)
    {
        if (processes.containsKey(ipAddress))
        {
            TcpConnection process = processes.get(ipAddress);
            try
            {
                StringBuilder command = new StringBuilder();
                command.append("[");

                for (int i = 0; i < commandIntArr.length; i++)
                {
                    if (i > 0)
                        command.append(" ");
                    process.writeData(commandIntArr[i]);
                    command.append(commandIntArr[i]);
                }
                command.append("]");
                log.debug("System command sent : " + command.toString());
                return true;
            }
            catch (IOException e)
            {
                log.warn("Could not write data to ip socket :" + ipAddress, e);

            }
        }
        else
        {
            log.warn("Unknown ip address : " + ipAddress + " ignoring...");
        }
        return false;
    }

    public void disconnect()
    {

        for (TcpConnection process : processes.values())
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

    @Override
    public ConnectionStatus retrieveConnectionStatus()
    {
        ConnectionStatus status = new ConnectionStatus(getName());

        for (String ip : processes.keySet())
        {
            status.addConnection(new ConnectionStatus.Connection(ip, new Boolean(processes.get(ip).isAlive())));
        }
        return status;
    }

    public enum TcpIpReadMethod
    {
        LINE, TOTAL_BYTE, NOREAD, BYTE_PAMBA;
    }

    protected abstract void retrieveInitialFeedBack(String ipAddress);

    public final void dispose()
    {
        if (scheduleExecutor != null)
        {
            scheduleExecutor.shutdown();
        }

        disconnect();
    }

    protected class TcpConnection implements Runnable
    {

        private Socket                      socket;

        private String                      ipAddress;

        private DataInputStream             streamIn;

        private DataOutputStream            streamOut;

        private TcpIpReadMethod             readMethod;

        private boolean                     alive                        = false;

        private long                        lastFeedbackReceived         = -1;

        private boolean                     isKeepAliveFeedbackAvailable = false;

        private List<TcpIpFeedbackListener> listeners;

        public TcpConnection(InetSocketAddress address, TcpIpReadMethod readMethod,
                List<TcpIpFeedbackListener> listeners, boolean isKeepAliveAvailable) throws IOException
        {
            this.socket = new Socket(address.getAddress(), address.getPort());
            this.ipAddress = address.getAddress().getHostAddress();
            this.readMethod = readMethod;
            this.streamOut = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            this.streamIn = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
            this.listeners = (listeners == null ? Collections.<TcpIpFeedbackListener> emptyList() : listeners);
            this.alive = true;

            this.isKeepAliveFeedbackAvailable = isKeepAliveAvailable;
            if (this.isKeepAliveFeedbackAvailable)
            {
                this.lastFeedbackReceived = System.currentTimeMillis();
            }

        }

        public void writeData(String data) throws IOException
        {
            try
            {
                streamOut.write(data.getBytes());
                streamOut.flush();
            }
            catch (IOException e)
            {
                quit();
                throw e;
            }
        }

        public void writeData(int data) throws IOException
        {
            try
            {
                streamOut.write(data);
                streamOut.flush();
            }
            catch (IOException e)
            {
                quit();
                throw e;
            }
        }

        public boolean isAlive()
        {
            if (log.isDebugEnabled())
            {
                log.debug(" isAlive is called");
            }
            if (isKeepAliveFeedbackAvailable
                    && (System.currentTimeMillis() - this.lastFeedbackReceived) > (keepAliveTimeoutInSec() * 1000))
            {
                if (log.isDebugEnabled())
                {
                    Double temp = ((System.currentTimeMillis() - this.lastFeedbackReceived) / 1000.0);
                    log.debug("Last message received " + temp + " sec earlier. so breaking the exited connection ip = "
                            + this.ipAddress);
                }
                alive = false;
            }
            else
            {
                log.debug("Current Time " + System.currentTimeMillis() + " ip " + this.ipAddress);
                log.debug("lastFeedbackReceived " + this.lastFeedbackReceived + " ip " + this.ipAddress);
                Double temp = ((System.currentTimeMillis() - this.lastFeedbackReceived) / 1000.0);

                log.debug("Last message received " + temp + " sec earlier ip = " + this.ipAddress);

            }
            return alive;
        }

        private void setAlive(boolean isAlive)
        {
            alive = isAlive;
        }

        @Override
        public void run()
        {
            while (isAlive())
            {
                try
                {
                    String result = StringUtils.EMPTY;

                    switch (readMethod)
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

                        case BYTE_PAMBA:
                            processBytesPambaData();
                            break;

                        default:
                            // ignore
                    }

                    if (StringUtils.isNotEmpty(result))
                    {
                        log.debug(" isKeepAliveFeedbackAvailable " + isKeepAliveFeedbackAvailable + " ip "
                                + this.ipAddress);
                        if (this.isKeepAliveFeedbackAvailable)
                        {
                            log.debug("Message recieved by ip " + this.ipAddress + "  " + result);
                            this.lastFeedbackReceived = System.currentTimeMillis();
                        }

                        for (TcpIpFeedbackListener listener : listeners)
                        {
                            listener.feedbackReceived(ipAddress, result);
                        }

                    }

                }
                catch (Exception e)
                {
                    if (isAlive())
                    {
                        log.warn("Could not read data from ipAddress :" + ipAddress, e);
                        quit();
                    }
                }

            }

        }

        public void quit()
        {
            setAlive(false);

            if (socket != null)
            {
                try
                {
                    socket.close();
                    socket = null;
                }
                catch (IOException ignore)
                {
                }
            }

            if (streamIn != null)
            {
                try
                {
                    streamIn.close();
                    streamIn = null;
                }
                catch (IOException ignore)
                {
                }
            }

            if (streamOut != null)
            {
                try
                {
                    streamOut.close();
                    streamOut = null;
                }
                catch (IOException ignore)
                {
                }
            }
        }

        // As we have to Set Pamba serial to Pamba TCP forcefully
        // we have to write this method,if in future this experiment does not work we
        // have to delete this method and this reference
        private void processBytesPambaData()
        {
            try
            {
                List<String> intFeedbackList = new ArrayList<>();
                boolean bGotFirstByte = false;
                int feedbackByteLength = 0;

                // for reading the first 2 bytes starting with valid start byte
                while (true)
                {
                    int c = streamIn.read();
                    if (bGotFirstByte || c == PAMBA_FEED_BACK_START_BYTE)
                    {
                        intFeedbackList.add(String.valueOf(c));
                        if (bGotFirstByte)
                        {
                            feedbackByteLength = c;
                            break;
                        }
                        bGotFirstByte = true;
                    }
                }

                log.debug("Total feedback byte length : " + feedbackByteLength);

                if (bGotFirstByte)
                {
                    // we have already read the first 2 bytes in the above loop, so let's start from
                    // the 3rd ones
                    for (int i = 2; i < feedbackByteLength;)
                    {
                        int c = streamIn.read();
                        bGotFirstByte = true;
                        intFeedbackList.add(String.valueOf(c));
                        i++;
                    }
                }
                String data = StringUtils.join(intFeedbackList, ",");

                if (StringUtils.isNotEmpty(data))
                {
                    for (TcpIpFeedbackListener listener : listeners)
                    {
                        listener.feedbackReceived(ipAddress, data);
                    }

                }
            }
            catch (Exception e)
            {
                if (isAlive())
                {
                    log.warn("Could not read data from ipAddress aaaaaaaaa:" + ipAddress, e);
                    quit();
                }
            }

        }
    }

}