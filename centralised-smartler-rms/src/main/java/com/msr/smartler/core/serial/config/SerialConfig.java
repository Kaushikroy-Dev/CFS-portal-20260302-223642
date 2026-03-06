package com.msr.smartler.core.serial.config;

/**
 * class SerialConfig.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Mar 01, 2019
 */

public class SerialConfig
{

    public String getPingCommand()
    {
        return "PING\r\n";
    }

    public boolean isFeedbackEnable()
    {
        return false;
    }
}
