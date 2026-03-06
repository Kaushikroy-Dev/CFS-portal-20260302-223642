package com.msr.smartler.core.exceptions;

/**
 * class TcpIpException.java
 *
 * @author Debajyoti
 * @author  $Author: $
 * @version $Revision: $
 * @date Sep 05, 2016
 */

public class TcpIpException extends Exception
{

    private static final long serialVersionUID = -867665962974161465L;

    public TcpIpException(String msg, Throwable cause)
    {
        super(msg, cause);
    }

    public TcpIpException(String msg)
    {
        super(msg);
    }
}