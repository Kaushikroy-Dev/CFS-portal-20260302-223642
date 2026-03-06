package com.msr.smartler.core.serial.reader.impl;

import java.io.InputStream;
import java.util.List;

import com.msr.smartler.core.MultiSerialCommFeedbackListener;
import com.msr.smartler.core.SerialCommFeedbackListener;
import com.msr.smartler.core.serial.SerialDisconnect;

/**
 * class MsrFeedbackEnableSerialReader.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 28, 2019
 */

public class MsrFeedbackEnableSerialReader extends StringSerialReader
{
    public static final String NAME = "MSR_FEEDBACK_ENABLE";

    public MsrFeedbackEnableSerialReader(String portName, List<MultiSerialCommFeedbackListener> listeners,
            InputStream in, SerialDisconnect serialDisconnect)
    {
        super(portName, listeners, in, serialDisconnect);
    }

    public MsrFeedbackEnableSerialReader(String portName, InputStream in, SerialDisconnect serialDisconnect,
            List<SerialCommFeedbackListener> listeners)
    {
        super(portName, in, serialDisconnect, listeners);
    }

    @Override
    public String getName()
    {
        return NAME;
    }

}