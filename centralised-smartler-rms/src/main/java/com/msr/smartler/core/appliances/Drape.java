package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class Drape.java
 *
 * @author Debajyoti
 * @author  $Author: $
 * @version $Revision: $
 * @date May 06, 2016
 */

public interface Drape extends Electrical
{
    public static final String NAME      = "DRAPE";

    public static final String OPT_OPEN  = "OPEN";

    public static final String OPT_CLOSE = "CLOSE";

    public static final String OPT_STOP  = "STOP";

    public void open(Integer room) throws OperationFailedException;

    public void close(Integer room) throws OperationFailedException;

    public void stop(Integer room) throws OperationFailedException;
}
