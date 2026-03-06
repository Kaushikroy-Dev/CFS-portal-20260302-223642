package com.msr.smartler.core.appliances.commands.ac;

import com.msr.smartler.core.appliances.AcWithHeating;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class AcSetHeatingModeCommand implements Command
{
    AcWithHeating acWithHeating;

    public AcSetHeatingModeCommand(AcWithHeating acWithHeating)
    {
        this.acWithHeating = acWithHeating;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        acWithHeating.setHeatingMode(room);
    }

}
