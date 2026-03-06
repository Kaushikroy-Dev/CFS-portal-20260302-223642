package com.msr.smartler.core;

import gnu.io.CommPort;
import gnu.io.CommPortIdentifier;
import gnu.io.SerialPort;
import gnu.io.SerialPortEvent;
import gnu.io.SerialPortEventListener;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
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
import com.msr.smartler.core.exceptions.SerialCommException;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;

/**
 * class SerialCommRmsController.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 16, 2016
 */

public abstract class SerialCommRmsController extends RmsControllerSupport
{
    private static Log                       log                     = LogFactory.getLog(SerialCommRmsController.class);

    private ScheduledExecutorService         scheduleExecutor;

    private String                           portName;

    private OutputStream                     serialWriter;

    private InputStream                      serialReader;

    private SerialPort                       serialPort;

    private SerialReadMethod                 serialReadMethod;

    private List<SerialCommFeedbackListener> listeners               = new ArrayList<>(5);

    private boolean                          isConnectionLive        = false;

    private boolean                          initialFeedbackReceived = false;

    private Integer                          connectionAvailabilityCheckIntervalInSec;

    private static final int                 FEED_BACK_START_BYTE    = 170;

    //private static final int DUMMY_LIGHT_CIRCUIT_COMMAND = 99;

    @Autowired
    private Environment                      env;

    @PostConstruct
    private void init()
    {
        connectionAvailabilityCheckIntervalInSec = Integer.parseInt(env
                .getProperty("smartler.config.connection.check.interval"));
    }

    public SerialCommRmsController(SerialReadMethod serialReadMethod)
    {
        this.serialReadMethod = serialReadMethod;
    }

    public SerialCommRmsController()
    {
        this.serialReadMethod = SerialReadMethod.STRING;
    }

    protected void connect(String portName)
    {
        this.portName = portName;
        initiateConnectionProcess();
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

                        switch (serialReadMethod)
                        {
                            case BYTE_MSR_SERIAL_WITH_FEEDBACK:
                                proceedIfRegularFeedback();
                                break;

                            default:
                                writeToCommPort(getPingCommand(serialReadMethod));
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

    protected String getPingCommand(SerialReadMethod serialReadMethod)
    {
        switch (serialReadMethod)
        {

            case BYTE_INNCOM:
                return "[0000]";

            case STRING:
            default:
                return "PING\r\n";
        }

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
                int baudRate = 0;
                switch (serialReadMethod)
                {
                    case BYTE_PAMBA:
                        baudRate = 2400;
                        break;

                    default:
                        baudRate = 9600;
                }
                serialPort.setSerialPortParams(baudRate, SerialPort.DATABITS_8, SerialPort.STOPBITS_1,
                        SerialPort.PARITY_NONE);

                serialWriter = serialPort.getOutputStream();
                serialReader = serialPort.getInputStream();

                SerialReader readerProcess = new SerialReader(serialReader);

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

    protected final void disconnect()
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

    public class SerialReader implements Runnable, SerialPortEventListener
    {
        private InputStream    in;

        private BufferedReader br;

        private StringBuilder  sb = null;

        public SerialReader(InputStream in)
        {
            this.in = in;
            this.br = new BufferedReader(new InputStreamReader(in));
        }

        public void run()
        {
            try
            {
                Thread.sleep(20000);
            }
            catch (InterruptedException ignore)
            {
            }

            //            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            //            String line = "";
            //            try
            //            {
            //                while ((line = br.readLine()) != null)
            //                {
            //                    if (StringUtils.isNotBlank(line))
            //                    {
            //                        if (log.isDebugEnabled())
            //                        {
            //                            // log.debug("System Command Received :" + line);
            //                        }
            //                        readFromCommPort(line);
            //                    }
            //                }
            //            }
            //            catch (Exception e)
            //            {
            //                log.error("Exception caught when Serial reader", e);
            //            }

        }

        @Override
        public void serialEvent(SerialPortEvent evt)
        {

            if (evt.getEventType() == SerialPortEvent.DATA_AVAILABLE)
            {
                switch (serialReadMethod)
                {
                    case STRING:
                    case BYTE_MSR_SERIAL_WITH_FEEDBACK:
                        processStringData();
                        break;

                    case BYTE_INNCOM:
                        processByteIncommData();
                        break;

                    case BYTE_LEO:
                        processBytesLeoData();
                        break;
                    case BYTE_PAMBA:
                        processBytesPambaData();
                        break;

                    case BYTE_MSR_SERIAL:
                        processMsrThermostatData();
                        break;

                }

            }

        }

        private void processMsrThermostatData()
        {
            try
            {
                StringBuilder feedBackData = new StringBuilder();
                String data = null;
                boolean commandStarted = false;
                while (true)
                {
                    char c = (char) in.read();
                    if (!StringUtils.isBlank(String.valueOf(c)))
                    {
                        if (StringUtils.equals(String.valueOf(c), "["))
                        {
                            feedBackData.append(String.valueOf(c));
                            commandStarted = true;
                        }
                        else if (commandStarted)
                        {
                            feedBackData.append(String.valueOf(c));
                            if (StringUtils.equals(String.valueOf(c), "]"))
                                break;
                        }
                    }
                }
                data = feedBackData.toString();
                for (SerialCommFeedbackListener listener : listeners)
                {
                    listener.feedbackReceived(data);
                }
            }
            catch (Exception e)
            {
                log.error(e.getMessage(), e);
                stopCommunication();
            }
        }

        private synchronized void processByteIncommData()
        {
            try
            {
                byte singleData = (byte) in.read();
                char _char = ((char) singleData);

                if (_char == serialReadMethod.getStartChar())
                {
                    sb = new StringBuilder();
                    sb.append(_char);
                }
                else if (_char == serialReadMethod.getEndChar())
                {
                    sb.append(_char);
                    if (sb.length() == serialReadMethod.getCmdLength())
                    {
                        if (log.isDebugEnabled() && SmartlerPropertiesManager.isDebugInPriority())
                        {
                            log.debug("System Feedback Received :" + sb.toString());
                        }

                        String data = sb.toString();
                        for (SerialCommFeedbackListener listener : listeners)
                        {
                            listener.feedbackReceived(data);
                        }
                        sb = null;
                    }
                }
                else
                {
                    if (sb != null)
                    {
                        sb.append(_char);
                    }
                }

            }
            catch (Exception e)
            {
                log.error("Error while processing feedback ", e);
                stopCommunication();
            }

        }

        private void processBytesLeoData()
        {
            try
            {
                List<String> intFeedbackList = new ArrayList<>();
                for (int i = 0; i < 14; i++)
                {
                    int c = in.read();
                    intFeedbackList.add(String.valueOf(c));
                }
                String data = StringUtils.join(intFeedbackList, ",");

                for (SerialCommFeedbackListener listener : listeners)
                {
                    listener.feedbackReceived(data);
                }
            }
            catch (Exception e)
            {
                log.error(e.getMessage(), e);
                stopCommunication();
            }

        }

        private void processBytesPambaData()
        {
            //            try
            //            {
            //                List<String> intFeedbackList = new ArrayList<>();
            //                boolean bGotFirstByte = false;
            //                for (int i = 0; i < 18;)
            //                {
            //                    int c = in.read();
            //                    if(bGotFirstByte || c == FEED_BACK_START_BYTE)
            //                    {
            //                        bGotFirstByte = true;
            //                        intFeedbackList.add(String.valueOf(c));
            //                        i++;
            //                    }
            //                }
            //                String data = StringUtils.join(intFeedbackList, ",");
            //
            //                for (SerialCommFeedbackListener listener : listeners)
            //                {
            //                    listener.feedbackReceived(data);
            //                }
            //            }
            try
            {
                List<String> intFeedbackList = new ArrayList<>();
                boolean bGotFirstByte = false;
                int feedbackByteLength = 0;

                // for reading the first 2 bytes starting with valid start byte
                while (true)
                {
                    int c = in.read();
                    if (bGotFirstByte || c == FEED_BACK_START_BYTE)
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
                    // we have already read the first 2 bytes in the above loop, so let's start from the 3rd ones
                    for (int i = 2; i < feedbackByteLength;)
                    {
                        int c = in.read();
                        bGotFirstByte = true;
                        intFeedbackList.add(String.valueOf(c));
                        i++;
                    }
                }
                String data = StringUtils.join(intFeedbackList, ",");

                for (SerialCommFeedbackListener listener : listeners)
                {
                    listener.feedbackReceived(data);
                }
            }
            catch (Exception e)
            {
                log.error(e.getMessage(), e);
                stopCommunication();
            }

        }

        private void processStringData()
        {
            try
            {
                String data = br.readLine();
                if (log.isDebugEnabled() && SmartlerPropertiesManager.isDebugInPriority())
                {
                    log.debug("System Command Received :" + data);
                }

                for (SerialCommFeedbackListener listener : listeners)
                {
                    listener.feedbackReceived(data);
                }
            }
            catch (Exception e)
            {
                log.error(e.getMessage(), e);
                stopCommunication();
            }

        }

        private void stopCommunication()
        {
            log.info("disconnecting " + portName);
            try
            {
                in.close();
                br.close();
            }
            catch (Throwable e)
            {
                log.error(e.getMessage(), e);
            }
            disconnect();
        }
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
        STRING(1), BYTE_INNCOM(2, 32, '[', ']'), BYTE_LEO(), BYTE_MSR_SERIAL(), BYTE_MSR_SERIAL_WITH_FEEDBACK(), BYTE_PAMBA();

        private int  typeId;

        private char startChar;

        private char endChar;

        private int  cmdLength;

        SerialReadMethod(int typeId, int cmdLength, char startChar, char endChar)
        {
            this.typeId = typeId;
            this.cmdLength = cmdLength;
            this.startChar = startChar;
            this.endChar = endChar;
        }

        SerialReadMethod(int typeId)
        {
            this.typeId = typeId;
        }

        SerialReadMethod()
        {

        }

        public int getTypeId()
        {
            return typeId;
        }

        public char getStartChar()
        {
            return startChar;
        }

        public char getEndChar()
        {
            return endChar;
        }

        public int getCmdLength()
        {
            return cmdLength;
        }

    }

}