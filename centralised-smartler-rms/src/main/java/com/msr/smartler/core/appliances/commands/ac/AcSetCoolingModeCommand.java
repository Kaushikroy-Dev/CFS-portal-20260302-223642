package com.msr.smartler.core.appliances.commands.ac;

import com.msr.smartler.core.appliances.AcWithHeating;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class AcSetCoolingModeCommand implements Command
{
    AcWithHeating acWithHeating;

    public AcSetCoolingModeCommand(AcWithHeating acWithHeating)
    {
        this.acWithHeating = acWithHeating;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        acWithHeating.setCoolingMode(room);;
    }
}
