package com.msr.smartler.core;

import org.apache.commons.lang3.StringUtils;

/**
 * class CommandSource.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Jan 19, 2016
 */

public enum CommandSource
{

    REMOTE("[REMOTE]$ "), LOCAL("[LOCAL]$ "), SCHEDULED("[SCHEDULED]$ "), LOCAL_REDIRECT("[LOCAL-REDIRECT]$ ");

    private CommandSource(String name)
    {
        this.name = name;
    }

    private String name;

    public String toString()
    {
        return name;
    }
    
    public String getName() 
    {
        return StringUtils.substringBetween(name, "[", "]");
    }
}
