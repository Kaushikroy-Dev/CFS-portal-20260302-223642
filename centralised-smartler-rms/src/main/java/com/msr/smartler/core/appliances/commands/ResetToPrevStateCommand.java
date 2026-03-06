package com.msr.smartler.core.appliances.commands;

import com.msr.smartler.core.appliances.StatefulElectrical;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class ResetToPrevStateCommand  implements Command
{
    StatefulElectrical statefulElectrical;

    public ResetToPrevStateCommand(StatefulElectrical statefulElectrical)
    {
        this.statefulElectrical = statefulElectrical;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        statefulElectrical.resetToPrevState(room);
    }

}

