package com.msr.smartler.core;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;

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
 * class SerialCommRmsControllerRefactored.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Mar 02, 2019
 */

public abstract class SerialCommRmsControllerRefactored extends RmsControllerSupport implements SerialDisconnect
{
    private static Log                       log                     = LogFactory.getLog(SerialCommRmsControllerRefactored.class);

    private ScheduledExecutorService         scheduleExecutor;

    private String                           portName;

    private OutputStream                     serialWriter;

    private InputStream                      serialReader;

    private SerialPort                       serialPort;

    private SerialConfig                     serialConfig;

    private SerialReadMethod                 serialReadMethod;
    
    private SerialReader                     readerProcess;

    private List<SerialCommFeedbackListener> listeners               = new ArrayList<>(5);

    private boolean                          isConnectionLive        = false;

    private boolean                          initialFeedbackReceived = false;

    private Integer                          connectionAvailabilityCheckIntervalInSec;

    protected final int                      DEFAULT_BAUD_RATE       = 9600;

    @Autowired
    private Environment                      env;

    @PostConstruct
    private void init()
    {
        connectionAvailabilityCheckIntervalInSec = Integer.parseInt(env.getProperty("smartler.config.connection.check.interval"));
    }

    public SerialCommRmsControllerRefactored(SerialReadMethod serialReadMethod)
    {
        this.serialReadMethod = serialReadMethod;
        this.serialConfig = getSerialConfig(serialReadMethod);
    }

    public SerialCommRmsControllerRefactored()
    {
        this.serialReadMethod = SerialReadMethod.STRING;
        this.serialConfig = getSerialConfig(serialReadMethod);
    }

    protected void connect(String portName)
    {
        this.portName = portName;
        initiateConnectionProcess();
    }
    
    protected int getBaudRate()
    {
        return DEFAULT_BAUD_RATE;
    }

    public final void addListener(SerialCommFeedbackListener listener)
    {
        listeners.add(listener);
    }

    private void initiateConnectionProcess()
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

                if (isConnectionLive)
                {
                    try
                    {
                        if (log.isDebugEnabled())
                        {
                            log.debug("Serial connection check process called : " + getName());
                        }

                        if (serialConfig.isFeedbackEnable())
                        {
                            proceedIfRegularFeedback();
                        }
                        else
                        {
                            writeToCommPort(serialConfig.getPingCommand());
                        }

                        if (!isInitialFeedbackReceived())
                        {
                            log.info("Trying to retrieve initial feedback for " + getName());
                            retrieveInitialFeedBack(); // port is live but
                                                       // initial feedback yet
                                                       // not received
                        }
                    }
                    catch (SerialCommException e)
                    {
                        log.error("comm port " + portName + " is not available for :" + getName(), e);
                        disconnect();
                    }
                }
                else if (!isConnectionLive)
                {
                    try
                    {
                        log.info("Trying to connect serial port " + portName + " for : " + getName());
                        connectSerialPort();
                        isConnectionLive = true;
                    }
                    catch (SerialCommException e)
                    {
                        log.error("Unable to connect comm port named " + portName + " due to " + e.getMessage(), e);
                        isConnectionLive = false;
                    }
                }

            }

        }, 5, connectionAvailabilityCheckIntervalInSec, TimeUnit.SECONDS);

    }

    protected void proceedIfRegularFeedback() throws SerialCommException
    {
        throw new IllegalArgumentException("findValidFeedback method is applicable for BYTE_MSR_SERIAL_WITH_FEEDBACK");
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
                serialPort.setSerialPortParams(getBaudRate(), SerialPort.DATABITS_8, SerialPort.STOPBITS_1, SerialPort.PARITY_NONE);

                serialWriter = serialPort.getOutputStream();
                serialReader = serialPort.getInputStream();

                readerProcess = getSerialReaderInstance(serialReadMethod, portName, serialReader,
                        listeners);
                serialPort.addEventListener(readerProcess);
                serialPort.notifyOnDataAvailable(true);

                (new Thread(readerProcess)).start();

                log.info("Serial Port" + portName + " is successfully connected.");
                log.info("Trying to retrieve initial feedback for " + getName() + " controller");
                retrieveInitialFeedBack();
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
                    readerProcess.closeBufferReader();
                    
                    if (serialPort != null)
                    {
                        try
                        {
                            // close the i/o streams.
                            serialWriter.close();
                            serialReader.close();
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
                        catch (Exception e)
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

    protected abstract void retrieveInitialFeedBack() throws SerialCommException;

    protected final void setInitialFeedbackReceived()
    {
        initialFeedbackReceived = true;
    }

    protected final boolean isInitialFeedbackReceived()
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

    @Override
    public ConnectionStatus retrieveConnectionStatus()
    {
        ConnectionStatus status = new ConnectionStatus(getName());
        status.addConnection(new ConnectionStatus.Connection(portName, new Boolean(isConnectionLive)));
        return status;
    }

    protected void writeToCommPort(String command) throws SerialCommException
    {
        byte[] commandArrByte = command.getBytes();
        writeToCommPort(commandArrByte);
    }

    protected synchronized void writeToCommPort(byte[] commandArrByte) throws SerialCommException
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
                log.debug("System Command Send : " + new String(commandArrByte));
            }
        }
        catch (Throwable e)
        {
            throw new SerialCommException(e.getMessage(), e);
        }

    }

    protected synchronized void writeToCommPort(int[] commandArrInt) throws SerialCommException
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
                log.debug("System Command Send : " + commandArrInt);
            }
        }
        catch (Throwable e)
        {
            throw new SerialCommException(e.getMessage(), e);
        }

    }

    public enum SerialReadMethod
    {
        STRING, BYTE_INNCOM, BYTE_LEO, BYTE_MSR_SERIAL, BYTE_MSR_SERIAL_WITH_FEEDBACK, BYTE_PAMBA;
    }

    public static SerialConfig getSerialConfig(SerialReadMethod serialReadMethod)
    {
        switch (serialReadMethod)
        {
            case BYTE_MSR_SERIAL_WITH_FEEDBACK:
                return new MsrFeedbackEnableSerialConfig();
                
            default:
                return new SerialConfig();
        }
    }

    private SerialReader getSerialReaderInstance(SerialReadMethod serialReadMethod, String portName, InputStream in,
            List<SerialCommFeedbackListener> listeners)
    {
        switch (serialReadMethod)
        {
            case STRING:
                return new StringSerialReader(portName, in, this, listeners);

            case BYTE_INNCOM:
                return new IncommSerialReader(portName, in, this, listeners);

            case BYTE_LEO:
                return new LeoSerialReader(portName, in, this, listeners);

            case BYTE_MSR_SERIAL:
                return new MsrThermostatSerialReader(portName, in, this, listeners);

            case BYTE_PAMBA:
                return new PambaSerialReader(portName, in, this, listeners);

            case BYTE_MSR_SERIAL_WITH_FEEDBACK:
                return new MsrFeedbackEnableSerialReader(portName, in, this, listeners);

        }
        throw new IllegalArgumentException(serialReadMethod + " not implemented");
    }

}