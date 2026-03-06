package com.msr.smartler.core.exceptions;

/**
 * class RequestFailedException.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 06, 2016
 */

public class RequestFailedException extends Exception
{

    private static final long serialVersionUID = -1323506981098086947L;

    public RequestFailedException(String msg, Throwable t)
    {
        super(msg, t);
    }

    public RequestFailedException(String string)
    {
        super(string);
    }

}
