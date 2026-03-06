package com.msr.smartler.core.appliances.commands;

import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class Command.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

public interface Command
{
    void execute(Integer room) throws OperationFailedException;
}
