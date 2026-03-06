package com.msr.smartler.core.exceptions;

/**
 * class ControllerInitializedException.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 06, 2016
 */

public class ControllerInitializedException extends Exception
{

    private static final long serialVersionUID = 6141841326156659189L;

    public ControllerInitializedException(String msg, Throwable t)
    {
        super(msg, t);
    }

}
