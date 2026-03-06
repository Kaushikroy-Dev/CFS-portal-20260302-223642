package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

public interface CeilingFan extends Electrical
{
    public static final String NAME              = "CEILING_FAN";

    public static final String OPT_ON            = "ON";

    public static final String OPT_OFF           = "OFF";

    public static final String OPT_SPEED_CONTROL = "SPEED";

    public static final String SPEED_LOW         = "LOW";

    public static final String SPEED_MID         = "MID";
    
    public static final String SPEED_MID_HIGH    = "MID_HIGH";

    public static final String SPEED_HIGH        = "HIGH";

    public static final String SPEED_HIGH_HIGH        = "HIGH_HIGH";

    public void on(Integer room) throws OperationFailedException;

    public void off(Integer room) throws OperationFailedException;

    public void setSpeed(Integer room) throws OperationFailedException;

}
