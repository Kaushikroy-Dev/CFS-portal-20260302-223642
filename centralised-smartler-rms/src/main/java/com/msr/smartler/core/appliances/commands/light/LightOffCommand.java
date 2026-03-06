package com.msr.smartler.core.appliances.commands.light;

import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class LightOffCommand.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

public class LightOffCommand implements Command
{
    Light light;

    public LightOffCommand(Light light)
    {
        this.light = light;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        light.off(room);

    }

}
