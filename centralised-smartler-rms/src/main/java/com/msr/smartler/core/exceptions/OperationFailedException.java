package com.msr.smartler.core.exceptions;

/**
 * class OperationFailedException.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 06, 2016
 */

public class OperationFailedException extends Exception
{

    private static final long serialVersionUID = 6141841326156659189L;

    public OperationFailedException(String msg, Throwable t)
    {
        super(msg, t);
    }

    public OperationFailedException(String msg)
    {
        super(msg);
    }

}
