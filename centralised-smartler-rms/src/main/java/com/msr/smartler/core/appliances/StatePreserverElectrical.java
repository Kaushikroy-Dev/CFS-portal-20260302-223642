package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

public interface StatePreserverElectrical
{
    public static final String OPT_PRESERVE       = "PRESERVE";
    
    public void preserveCurrentState(Integer room) throws OperationFailedException;
}


