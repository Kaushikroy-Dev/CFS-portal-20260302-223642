package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class Light.java
 *
 * @author Debajyoti
 * @author  $Author: $
 * @version $Revision: $
 * @date May 06, 2016
 */

public interface Ringer extends Electrical
{
    public static final String NAME    = "RINGER";

    public static final String OPT_ON  = "ON";

    public static final String OPT_OFF = "OFF";

    public void on() throws OperationFailedException;

    public void off() throws OperationFailedException;

    public void dimming() throws OperationFailedException;

}
