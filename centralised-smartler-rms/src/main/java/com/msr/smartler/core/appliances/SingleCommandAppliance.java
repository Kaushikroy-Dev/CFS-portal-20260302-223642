package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class SingleCommandAppliance.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Aug 22, 2016
 */

public interface SingleCommandAppliance extends Electrical
{
    
    public static final String STATUS_ON  = "ON";

    public static final String STATUS_OFF = "OFF";

    public static final String OPT_TOGGLE = "TOGGLE";

    public void sendCommand(Integer room) throws OperationFailedException;
}
