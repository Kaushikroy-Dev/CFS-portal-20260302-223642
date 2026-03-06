package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

public interface StatefulElectrical
{    
    public static final String OPT_STATE       = "STATE";
    
    public void resetToPrevState(Integer room) throws OperationFailedException;
}
