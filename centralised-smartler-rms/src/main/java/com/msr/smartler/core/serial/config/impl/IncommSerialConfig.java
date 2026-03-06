package com.msr.smartler.core.serial.config.impl;

import com.msr.smartler.core.serial.config.SerialConfig;
import com.msr.smartler.core.serial.reader.impl.IncommSerialReader;

/**
 * class PambaThermostatSerialConfig.java
 * 
 * @author suman
 * @author $Author: $
 * @version $Revision: $
 * @date Mar 06, 2019
 */

public class IncommSerialConfig extends SerialConfig
{
    public static final String NAME = IncommSerialReader.NAME;

    @Override
    public String getPingCommand()
    {
        return "[0000]";
    }

}