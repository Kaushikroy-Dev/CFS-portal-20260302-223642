package com.msr.smartler.admin.process;

import com.msr.smartler.core.exceptions.ProcessMonitorException;

/**
 * class ProcessMonitor.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 27, 2017
 */

public interface ProcessMonitor
{
    public <T> T monitor(Class<T> t) throws ProcessMonitorException;
}
