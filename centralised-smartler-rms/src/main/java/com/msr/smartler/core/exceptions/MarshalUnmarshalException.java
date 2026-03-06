package com.msr.smartler.core.exceptions;

/**
 * class MarshalUnmarshalException.java
 *
 * @author Debajyoti
 * @author  $Author: $
 * @version $Revision: $
 * @date May 06, 2016
 */

public class MarshalUnmarshalException extends Exception
{

    private static final long serialVersionUID = -867665962974161465L;

    public MarshalUnmarshalException(String msg, Throwable cause)
    {
        super(msg, cause);
    }

    public MarshalUnmarshalException(String msg)
    {
        super(msg);
    }
}