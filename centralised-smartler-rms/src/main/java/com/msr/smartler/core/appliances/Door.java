package com.msr.smartler.core.appliances;

import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class Door.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

public interface Door extends Electrical
{
    public static final String NAME       = "DOOR";

    public static final String OPT_LOCK   = "LOCK";

    public static final String OPT_UNLOCK = "OPEN";

    public void lock(Integer room) throws OperationFailedException;

    public void unlock(Integer room) throws OperationFailedException;

    public int getLockIntervalSec();
}
