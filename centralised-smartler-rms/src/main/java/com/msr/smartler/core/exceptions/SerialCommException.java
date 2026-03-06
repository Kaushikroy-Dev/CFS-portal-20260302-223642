package com.msr.smartler.core.exceptions;

/**
 * class SerialCommException.java
 *
 * @author Debajyoti
 * @author  $Author: $
 * @version $Revision: $
 * @date May 06, 2016
 */

public class SerialCommException extends Exception
{

    private static final long serialVersionUID = -867665962974161465L;

    public SerialCommException(String msg, Throwable cause)
    {
        super(msg, cause);
    }

    public SerialCommException(String msg)
    {
        super(msg);
    }
}