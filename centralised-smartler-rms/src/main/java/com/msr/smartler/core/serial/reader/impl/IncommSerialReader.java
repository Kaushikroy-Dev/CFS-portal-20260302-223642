package com.msr.smartler.core.serial.reader.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import com.msr.smartler.core.MultiSerialCommFeedbackListener;
import com.msr.smartler.core.SerialCommFeedbackListener;
import com.msr.smartler.core.serial.SerialDisconnect;
import com.msr.smartler.core.serial.reader.SerialReader;

/**
 * class IncommSerialReader.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 28, 2019
 */

public class IncommSerialReader extends SerialReader
{
    public static final String NAME      = "INNCOM";

    private char               startChar = '[';

    private char               endChar   = ']';

    private int                cmdLength = 32;

    public IncommSerialReader(String portName, List<MultiSerialCommFeedbackListener> listeners, InputStream in,
            SerialDisconnect serialDisconnect)
    {
        super(portName, listeners, in, serialDisconnect);
    }

    public IncommSerialReader(String portName, InputStream in, SerialDisconnect serialDisconnect,
            List<SerialCommFeedbackListener> listeners)
    {
        super(portName, in, serialDisconnect, listeners);
    }

    @Override
    protected synchronized boolean processedData() throws IOException
    {
        byte singleData = (byte) in.read();
        char _char = ((char) singleData);

        if (_char == startChar)
        {
            sb = new StringBuilder();
            sb.append(_char);
        }
        else if (_char == endChar)
        {
            sb.append(_char);
            if (sb.length() == cmdLength)
            {
                return true;
            }
        }
        else
        {
            if (sb != null)
            {
                sb.append(_char);
            }
        }

        return false;
    }

    @Override
    public String getName()
    {
        return NAME;
    }

}
