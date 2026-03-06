package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class AirCondition.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date July 25, 2016
 */

public interface AirCondition extends Electrical
{
    public static final String NAME          = "AIR_CONDITION";

    public static final String OPT_ON        = "ON";

    public static final String OPT_OFF       = "OFF";

    public static final String OPT_INC_TEMP  = "INC_TEMP";

    public static final String OPT_DEC_TEMP  = "DEC_TEMP";

    public static final String OPT_SET_TEMP  = "SET_TEMP";

    public static final String OPT_FAN_SPEED = "FAN_SPEED";

    public void on(Integer room) throws OperationFailedException;

    public void off(Integer room) throws OperationFailedException;

    public void setTemperature(Integer room) throws OperationFailedException;

    public void incTemperature(Integer room) throws OperationFailedException;

    public void decTemperature(Integer room) throws OperationFailedException;

    public void setDefaultTemperature(Integer room) throws OperationFailedException;

    public void setFanSpeed(Integer room) throws OperationFailedException;

    public enum FanSpeed
    {
        OFF, LOW, MID, HIGH
    }
}
