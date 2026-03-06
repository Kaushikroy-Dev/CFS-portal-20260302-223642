package com.msr.smartler.core.exceptions;

/**
 * class ConfigurationException.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 06, 2016
 */

public class ConfigurationException extends Exception
{

    private static final long serialVersionUID = 6141841326156659189L;

    public ConfigurationException(String msg, Throwable t)
    {
        super(msg, t);
    }

    public ConfigurationException(String msg)
    {
        super(msg);
    }

}
