package com.msr.smartler.core.exceptions;

/**
 * class ProcessMonitorException.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 27, 2017
 */

public class ProcessMonitorException extends Exception
{
    private static final long serialVersionUID = 7682274112806873726L;

    public ProcessMonitorException(String msg, Throwable t)
    {
        super(msg, t);
    }
}
