package com.msr.smartler.core;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

import com.msr.smartler.core.beans.ConnectionStatus;
import com.msr.smartler.core.exceptions.SerialCommException;
import com.msr.smartler.core.serial.SerialDisconnect;
import com.msr.smartler.core.serial.config.SerialConfig;
import com.msr.smartler.core.serial.config.impl.MsrFeedbackEnableSerialConfig;
import com.msr.smartler.core.serial.reader.SerialReader;
import com.msr.smartler.core.serial.reader.impl.IncommSerialReader;
import com.msr.smartler.core.serial.reader.impl.InterelSerialReader;
import com.msr.smartler.core.serial.reader.impl.LeoSerialReader;
import com.msr.smartler.core.serial.reader.impl.MsrFeedbackEnableSerialReader;
import com.msr.smartler.core.serial.reader.impl.MsrThermostatSerialReader;
import com.msr.smartler.core.serial.reader.impl.PambaSerialReader;
import com.msr.smartler.core.serial.reader.impl.StringSerialReader;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;

import gnu.io.CommPort;
import gnu.io.CommPortIdentifier;
import gnu.io.SerialPort;

/**
 * class SerialCommRmsController.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 27, 2019
 */

public abstract class MultiSerialCommRmsController extends RmsControllerSupport
{
    private static Log                          log         = LogFactory.getLog(MultiSerialCommRmsController.class);

    private final Map<String, SerialConnection> connections       = new HashMap<>(5);

    private String                              serialReadMethod;

    protected final int                         DEFAULT_BAUD_RATE = 9600;

    @Autowired
    private Environment                         env;

    public MultiSerialCommRmsController(String serialReadMethod)
    {
        this.serialReadMethod = serialReadMethod;
    }

    protected void connect(String serialPortName, MultiSerialCommFeedbackListener listener)
    {
        Set<String> serialPortsName = new HashSet<>(1);
        serialPortsName.add(serialPortName);

        List<MultiSerialCommFeedbackListener> listeners = new ArrayList<>(1);
        listeners.add(listener);
        initiateConnectionProcess(serialPortsName, listeners);
    }

    protected void connect(Set<String> serialPortsName, MultiSerialCommFeedbackListener listener)
    {
        List<MultiSerialCommFeedbackListener> listeners = new ArrayList<>(1);
        listeners.add(listener);
        initiateConnectionProcess(serialPortsName, listeners);
    }

    protected void connect(Set<String> serialPortsName, List<MultiSerialCommFeedbackListener> listeners)
    {
        initiateConnectionProcess(serialPortsName, listeners);
    }

    private void initiateConnectionProcess(Set<String> serialPortsName, List<MultiSerialCommFeedbackListener> listeners)
    {
        log.info("initiateConnectionProcess() is being called for " + getName());

        int connCheckIntervalInSec = Integer.parseInt(env.getProperty("smartler.config.connection.check.interval"));

        for (String serialPortName : serialPortsName)
        {
            SerialConnection connection = new SerialConnection(serialPortName, getBaudRate(), serialReadMethod, listeners, connCheckIntervalInSec);
            connections.put(connection.getPortName(), connection);
        }
    }
    
    protected int getBaudRate()
    {
        return DEFAULT_BAUD_RATE;
    }

    protected abstract void retrieveInitialFeedBack(String portName) throws SerialCommException;

    protected void checkFeedbackStatus(String portName) throws SerialCommException
    {
        throw new IllegalArgumentException("checkFeedbackStatus not implemented for this type");
    }

    public SerialConnection getSerialConnection(String portName) throws SerialCommException
    {
        if (connections.containsKey(portName))
        {
            return connections.get(portName);
        }
        else
        {
            log.warn("No connection object is available against serial port " + portName);
            throw new SerialCommException("No connection object is available against serial port " + portName);
        }
    }

    @Override
    public ConnectionStatus retrieveConnectionStatus()
    {
        ConnectionStatus status = new ConnectionStatus(getName());
        for (SerialConnection connection : connections.values())
        {
            status.addConnection(
                    new ConnectionStatus.Connection(connection.portName, new Boolean(connection.isConnectionLive)));
        }
        return status;
    }

    protected final void disconnect()
    {
        for (SerialConnection connection : connections.values())
        {
            connection.disconnect();
        }
    }

    public void dispose()
    {
        for (SerialConnection connection : connections.values())
        {
            connection.dispose();
        }

    }

    public class SerialConnection implements SerialDisconnect
    {
        private String                                portName;
        
        private int                                   baudRate;

        private OutputStream                          serialWriter;

        private InputStream                           serialReader;

        private SerialPort                            serialPort;

        private SerialConfig                          serialConfig;

        private SerialReader                          readerProcess;

        private boolean                               isConnectionLive        = false;

        private boolean                               initialFeedbackReceived = false;

        private List<MultiSerialCommFeedbackListener> listeners;

        private ScheduledExecutorService              scheduleExecutor        = Executors
                .newSingleThreadScheduledExecutor();

        public SerialConnection(String portName, int baudRate, String serialReadMethod, List<MultiSerialCommFeedbackListener> listeners, int connCheckInterval)
        {
            this.portName = portName;
            this.baudRate = baudRate;
            this.listeners = listeners;

            this.serialConfig = getSerialConfig(serialReadMethod);
            beginConnection(connCheckInterval);
        }

        private void beginConnection(int connCheckInterval)
        {
            scheduleExecutor = Executors.newSingleThreadScheduledExecutor();

            scheduleExecutor.scheduleAtFixedRate(new Runnable()
            {

                @Override
                public void run()
                {
                    if (isConnectionLive)
                    {
                        try
                        {
                            if (log.isDebugEnabled())
                            {
                                log.debug("Serial " + getPortName() + " connection check process called : " + getName());
                            }

                            if (serialConfig.isFeedbackEnable())
                            {
                                checkFeedbackStatus(portName);
                            }
                            else
                            {
                                writeToCommPort(serialConfig.getPingCommand());
                            }

                            if (!isInitialFeedbackReceived())
                            {
                                log.info("Trying to retrieve initial feedback for (" + getPortName() + ") : " + getName());
                                retrieveInitialFeedBack(portName); // port is live but
                                // initial feedback yet
                                // not received
                            }
                        }
                        catch (SerialCommException e)
                        {
                            log.error("comm port " + getPortName() + " is not available for :" + getName(), e);
                            disconnect();
                        }
                    }
                    else if (!isConnectionLive)
                    {
                        try
                        {
                            log.info("Trying to connect serial port " + getPortName() + " for : " + getName());
                            connectSerialPort();
                            isConnectionLive = true;
                        }
                        catch (SerialCommException e)
                        {
                            log.error("Unable to connect comm port named " + getPortName() + " due to " + e.getMessage(), e);
                            isConnectionLive = false;
                        }
                    }
                }

            }, 5, connCheckInterval, TimeUnit.SECONDS);

        }

        public final String getPortName()
        {
            return portName;
        }

        private void connectSerialPort() throws SerialCommException
        {
            try
            {
                CommPortIdentifier portIdentifier = findCommPort(portName);
                if (portIdentifier.isCurrentlyOwned())
                {
                    log.warn("Error: Port is currently in use");
                }

                CommPort commPort = portIdentifier.open(this.getClass().getName(), 6000);

                if (commPort instanceof SerialPort)
                {
                    serialPort = (SerialPort) commPort;
                    serialPort.setSerialPortParams(baudRate, SerialPort.DATABITS_8, SerialPort.STOPBITS_1, SerialPort.PARITY_NONE);

                    serialWriter = serialPort.getOutputStream();
                    serialReader = serialPort.getInputStream();

                    readerProcess = getSerialReaderInstance(serialReadMethod, portName, serialReader, listeners);

                    //SerialReader readerProcess = new SerialReader(serialReader, this);

                    serialPort.addEventListener(readerProcess);
                    serialPort.notifyOnDataAvailable(true);

                    (new Thread(readerProcess)).start();

                    log.info("Serial Port" + portName + " is successfully connected.");
                    log.info("Trying to retrieve initial feedback for " + getName() + " controller");
                    retrieveInitialFeedBack(portName);
                }
                else
                {
                    log.warn("Error: Only serial ports are handled by this example.");
                }
            }
            catch (Throwable e)
            {
                throw new SerialCommException(e.getMessage(), e);

            }
        }

        public void writeToCommPort(String command) throws SerialCommException
        {
            byte[] commandArrByte = command.getBytes();
            writeToCommPort(commandArrByte);
        }

        public synchronized void writeToCommPort(byte[] commandArrByte) throws SerialCommException
        {
            byte[] result = new byte[commandArrByte.length];
            for (int i = 0; i < commandArrByte.length; i++)
            {
                result[i] = commandArrByte[i];
            }
            try
            {
                serialWriter.write(result);
                serialWriter.flush();

                if (log.isDebugEnabled() && SmartlerPropertiesManager.isDebugInPriority())
                {
                    log.debug("System Command Send [" + portName + "] : " + new String(commandArrByte));
                }
            }
            catch (Throwable e)
            {
                throw new SerialCommException(e.getMessage(), e);
            }

        }

        public synchronized void writeToCommPort(int[] commandArrInt) throws SerialCommException
        {
            try
            {
                for (int i = 0; i < commandArrInt.length; i++)
                {
                    serialWriter.write(commandArrInt[i]);
                }
                serialWriter.flush();

                if (log.isDebugEnabled() && SmartlerPropertiesManager.isDebugInPriority())
                {
                    log.debug("System Command Send [" + portName + "] : " + commandArrInt);
                }
            }
            catch (Throwable e)
            {
                throw new SerialCommException(e.getMessage(), e);
            }

        }

        @SuppressWarnings("unchecked")
        private CommPortIdentifier findCommPort(String portName) throws SerialCommException
        {
            try
            {
                Enumeration<CommPortIdentifier> it = CommPortIdentifier.getPortIdentifiers();
                while (it.hasMoreElements())
                {
                    CommPortIdentifier portIdentifier = it.nextElement();
                    if (portIdentifier.getName().equals(portName))
                    {
                        return portIdentifier;
                    }
                }
            }
            catch (Throwable t)
            {
                log.error(t.getMessage(), t);
            }
            throw new SerialCommException("Comm port " + portName + " not found.");
        }

        @Override
        public final void disconnect()
        {
            try
            {
                new Thread(new Runnable()
                {
                    @Override
                    public void run()
                    {
                        if (serialPort != null)
                        {

                            readerProcess.closeBufferReader();

                            try
                            {
                                serialReader.close();
                            }
                            catch (Exception ignore)
                            {
                            }

                            try
                            {
                                serialWriter.close();
                            }
                            catch (Exception ignore)
                            {
                            }
                            try
                            {
                                // Close the port. 
                                serialPort.close();
                                serialPort.removeEventListener();
                            }
                            catch (Throwable e)
                            {
                                log.error(e.getMessage(), e);
                            }
                        }

                    }
                }).start();
            }
            finally
            {
                initialFeedbackReceived = false;
                isConnectionLive = false;

            }
        }

        public final void setInitialFeedbackReceived()
        {
            initialFeedbackReceived = true;
        }

        public final boolean isInitialFeedbackReceived()
        {
            return initialFeedbackReceived;
        }

        public void dispose()
        {
            if (scheduleExecutor != null)
            {
                scheduleExecutor.shutdown();
            }
            disconnect();

        }

        public List<MultiSerialCommFeedbackListener> getMultiSerialListeners()
        {
            return listeners;
        }

        public SerialConfig getSerialConfig(String readMethod)
        {
            switch (readMethod)
            {
                case MsrFeedbackEnableSerialConfig.NAME:
                    return new MsrFeedbackEnableSerialConfig();

                default:
                    return new SerialConfig();
            }
        }

        private SerialReader getSerialReaderInstance(String name, String portName, InputStream in,
                List<MultiSerialCommFeedbackListener> listeners)
        {
            switch (name)
            {
                case StringSerialReader.NAME:
                    return new StringSerialReader(portName, listeners, in, this);

                case IncommSerialReader.NAME:
                    return new IncommSerialReader(portName, listeners, in, this);

                case LeoSerialReader.NAME:
                    return new LeoSerialReader(portName, listeners, in, this);

                case MsrThermostatSerialReader.NAME:
                    return new MsrThermostatSerialReader(portName, listeners, in, this);

                case PambaSerialReader.NAME:
                    return new PambaSerialReader(portName, listeners, in, this);

                case MsrFeedbackEnableSerialReader.NAME:
                    return new MsrFeedbackEnableSerialReader(portName, listeners, in, this);
                    
                case InterelSerialReader.NAME:
                    return new InterelSerialReader(portName, listeners, in, this);

            }
            throw new IllegalArgumentException(name + " not implemented");
        }

    }
}