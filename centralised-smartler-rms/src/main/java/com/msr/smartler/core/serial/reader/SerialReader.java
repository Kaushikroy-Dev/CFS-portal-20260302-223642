package com.msr.smartler.core.serial.reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.core.MultiSerialCommFeedbackListener;
import com.msr.smartler.core.SerialCommFeedbackListener;
import com.msr.smartler.core.serial.SerialDisconnect;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;

import gnu.io.SerialPortEvent;
import gnu.io.SerialPortEventListener;

/**
 * class SerialReader.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 28, 2019
 */

public abstract class SerialReader implements Runnable, SerialPortEventListener
{
    protected static Log                          log                   = LogFactory.getLog(SerialReader.class);

    protected InputStream                         in;

    protected BufferedReader                      br;

    private String                                portName;

    private List<MultiSerialCommFeedbackListener> multiSerialListeners  = Collections.emptyList();

    private List<SerialCommFeedbackListener>      singleSerialListeners = Collections.emptyList();

    protected StringBuilder                       sb                    = null;

    protected SerialDisconnect                    serialDisconnect;

    public SerialReader(String portName, List<MultiSerialCommFeedbackListener> multiSerialListeners, InputStream in,
            SerialDisconnect serialDisconnect)
    {
        this.portName = portName;
        this.multiSerialListeners = multiSerialListeners;
        this.serialDisconnect = serialDisconnect;

        this.in = in;
        this.br = new BufferedReader(new InputStreamReader(in));
    }

    public SerialReader(String portName, InputStream in, SerialDisconnect serialDisconnect,
            List<SerialCommFeedbackListener> singleSerialListeners)
    {
        this.portName = portName;
        this.singleSerialListeners = singleSerialListeners;
        this.serialDisconnect = serialDisconnect;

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

    }

    @Override
    public void serialEvent(SerialPortEvent evt)
    {

        if (evt.getEventType() == SerialPortEvent.DATA_AVAILABLE)
        {
            try
            {
                if(!processedData())
                {
                    return;
                }

                String data = sb.toString();
                sb = null;
                if (log.isDebugEnabled() && SmartlerPropertiesManager.isDebugInPriority())
                {
                    log.debug("System Command Received :" + data);
                }

                for (MultiSerialCommFeedbackListener listener : multiSerialListeners)
                {
                    listener.feedbackReceived(portName, data);
                }

                for (SerialCommFeedbackListener listener : singleSerialListeners)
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

    }

    protected abstract boolean processedData() throws IOException;

    public abstract String getName();

    private void stopCommunication()
    {
        log.info("disconnecting " + portName);
        serialDisconnect.disconnect();
    }
    
    public void closeBufferReader()
    {
        try
        {
            log.info("closeBufferReader() called");
            br.close();
        }
        catch (Throwable e)
        {
            log.error(e.getMessage(), e);
        }
    }

}
