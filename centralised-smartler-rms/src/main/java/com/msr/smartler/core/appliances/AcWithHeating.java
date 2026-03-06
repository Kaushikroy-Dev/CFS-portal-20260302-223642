package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

public interface AcWithHeating
{
    public static final String OPT_HEATING = "HEAT";

    public static final String OPT_COOLING = "COOL";

    public void setHeatingMode(Integer room) throws OperationFailedException;

    public void setCoolingMode(Integer room) throws OperationFailedException;
}
