package com.msr.smartler.core.appliances.commands.ac;

import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class AcTempIncCommand.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date July 25, 2016
 */

public class AcTempIncCommand implements Command
{
    private AirCondition ac;

    public AcTempIncCommand(AirCondition ac)
    {
        this.ac = ac;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        ac.incTemperature(room);

    }

}
