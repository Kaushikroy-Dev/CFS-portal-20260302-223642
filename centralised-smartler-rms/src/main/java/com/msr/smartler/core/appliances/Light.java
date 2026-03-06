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

public interface Light extends Electrical
{
    public static final String NAME         = "LIGHT";

    public static final String OPT_ON       = "ON";

    public static final String OPT_OFF      = "OFF";

    public static final String OPT_DIM      = "DIM";

    public static final String OPT_DIM_UP   = "DIM_UP";

    public static final String OPT_DIM_DOWN = "DIM_DOWN";

    public static final String OPT_DIM_STOP = "DIM_STOP";

    public void on(Integer room) throws OperationFailedException;

    public void off(Integer room) throws OperationFailedException;

    public void dimming(Integer room) throws OperationFailedException;

}
