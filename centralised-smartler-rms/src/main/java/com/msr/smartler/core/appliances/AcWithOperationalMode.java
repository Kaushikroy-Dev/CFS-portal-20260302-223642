package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

public interface AcWithOperationalMode
{
    public static final String OPT_SET_MODE = "OPERATE_MODE";

    public void setMode(Integer room) throws OperationFailedException;
    
}
