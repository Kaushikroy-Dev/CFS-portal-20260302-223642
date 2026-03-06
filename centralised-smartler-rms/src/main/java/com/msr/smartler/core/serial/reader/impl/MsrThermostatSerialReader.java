package com.msr.smartler.core.serial.reader.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.msr.smartler.core.MultiSerialCommFeedbackListener;
import com.msr.smartler.core.SerialCommFeedbackListener;
import com.msr.smartler.core.serial.SerialDisconnect;
import com.msr.smartler.core.serial.reader.SerialReader;

/**
 * class MsrThermostatSerialReader.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 28, 2019
 */

public class MsrThermostatSerialReader extends SerialReader
{
    public static final String NAME = "MSR_THERMOSTAT";

    public MsrThermostatSerialReader(String portName, List<MultiSerialCommFeedbackListener> listeners, InputStream in,
            SerialDisconnect serialDisconnect)
    {
        super(portName, listeners, in, serialDisconnect);
    }

    public MsrThermostatSerialReader(String portName, InputStream in, SerialDisconnect serialDisconnect,
            List<SerialCommFeedbackListener> listeners)
    {
        super(portName, in, serialDisconnect, listeners);
    }

    @Override
    protected boolean processedData() throws IOException
    {
        sb = new StringBuilder();
        boolean commandStarted = false;
        while (true)
        {
            char c = (char) in.read();
            if (!StringUtils.isBlank(String.valueOf(c)))
            {
                if (StringUtils.equals(String.valueOf(c), "["))
                {
                    sb.append(String.valueOf(c));
                    commandStarted = true;
                }
                else if (commandStarted)
                {
                    sb.append(String.valueOf(c));
                    if (StringUtils.equals(String.valueOf(c), "]"))
                        break;
                }
            }
        }
        return true;

    }

    @Override
    public String getName()
    {
        return NAME;
    }
}
