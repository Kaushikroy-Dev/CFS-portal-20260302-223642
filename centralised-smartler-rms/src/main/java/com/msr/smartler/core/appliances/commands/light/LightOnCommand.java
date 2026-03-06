package com.msr.smartler.core.appliances.commands.light;

import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class LightOnCommand.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

public class LightOnCommand implements Command
{
    Light light;

    public LightOnCommand(Light light)
    {
        this.light = light;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        light.on(room);
    }

}
