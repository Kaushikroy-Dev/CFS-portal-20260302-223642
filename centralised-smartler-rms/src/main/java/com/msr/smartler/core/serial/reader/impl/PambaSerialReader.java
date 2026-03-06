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
 * class PambaThermostatSerialReader.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 28, 2019
 */

public class PambaSerialReader extends SerialReader
{
    public static final String NAME                 = "PAMBA";

    private static final int   FEED_BACK_START_BYTE = 170;

    public PambaSerialReader(String portName, List<MultiSerialCommFeedbackListener> listeners, InputStream in,
            SerialDisconnect serialDisconnect)
    {
        super(portName, listeners, in, serialDisconnect);
    }

    public PambaSerialReader(String portName, InputStream in, SerialDisconnect serialDisconnect,
            List<SerialCommFeedbackListener> listeners)
    {
        super(portName, in, serialDisconnect, listeners);
    }

    @Override
    protected boolean processedData() throws IOException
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
        sb = new StringBuilder(StringUtils.join(intFeedbackList, ","));
        return true;
    }

    @Override
    public String getName()
    {
        return NAME;
    }
}