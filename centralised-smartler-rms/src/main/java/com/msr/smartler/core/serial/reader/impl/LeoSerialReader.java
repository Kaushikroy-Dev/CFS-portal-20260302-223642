package com.msr.smartler.core.serial.reader.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.msr.smartler.core.MultiSerialCommFeedbackListener;
import com.msr.smartler.core.SerialCommFeedbackListener;
import com.msr.smartler.core.serial.SerialDisconnect;
import com.msr.smartler.core.serial.reader.SerialReader;

/**
 * class LeoSerialReader.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 28, 2019
 */

public class LeoSerialReader extends SerialReader
{
    public static final String NAME = "LEO";

    public LeoSerialReader(String portName, List<MultiSerialCommFeedbackListener> listeners, InputStream in,
            SerialDisconnect serialDisconnect)
    {
        super(portName, listeners, in, serialDisconnect);
    }

    public LeoSerialReader(String portName, InputStream in, SerialDisconnect serialDisconnect,
            List<SerialCommFeedbackListener> listeners)
    {
        super(portName, in, serialDisconnect, listeners);
    }

    @Override
    protected boolean processedData() throws IOException
    {
        List<String> intFeedbackList = new ArrayList<>();
        for (int i = 0; i < 14; i++)
        {
            int c = in.read();
            intFeedbackList.add(String.valueOf(c));
        }
        sb = new StringBuilder(StringUtils.join(intFeedbackList, ","));
        return true;
    }

    @Override
    public String getName()
    {
        return NAME;
    }
}
