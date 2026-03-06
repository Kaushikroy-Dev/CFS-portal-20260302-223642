package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

public interface AcWithSwing
{
    public static final String OPT_SWING_ON = "SWING_ON";
    
    public static final String OPT_SWING_OFF = "SWING_OFF";
    
    public void swingOn(Integer room) throws OperationFailedException;
    
    public void swingOff(Integer room) throws OperationFailedException;
}
