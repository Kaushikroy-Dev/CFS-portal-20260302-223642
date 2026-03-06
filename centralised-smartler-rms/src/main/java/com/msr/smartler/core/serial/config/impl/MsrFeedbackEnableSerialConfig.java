package com.msr.smartler.core.serial.config.impl;

import com.msr.smartler.core.serial.config.SerialConfig;
import com.msr.smartler.core.serial.reader.impl.MsrFeedbackEnableSerialReader;

/**
 * class MsrFeedbackEnableSerialConfig.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 28, 2019
 */

public class MsrFeedbackEnableSerialConfig extends SerialConfig
{
    public static final String NAME = MsrFeedbackEnableSerialReader.NAME;

    @Override
    public boolean isFeedbackEnable()
    {
        return true;
    }

}