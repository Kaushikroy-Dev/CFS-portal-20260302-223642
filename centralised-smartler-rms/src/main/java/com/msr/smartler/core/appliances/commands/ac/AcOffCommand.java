package com.msr.smartler.core.appliances.commands.ac;

import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class AcOffCommand.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date July 25, 2016
 */

public class AcOffCommand implements Command
{
    private AirCondition ac;

    public AcOffCommand(AirCondition ac)
    {
        this.ac = ac;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        ac.off(room);

    }

}
