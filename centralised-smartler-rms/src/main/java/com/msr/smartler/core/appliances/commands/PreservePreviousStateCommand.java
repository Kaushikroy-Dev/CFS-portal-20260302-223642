package com.msr.smartler.core.appliances.commands;

import com.msr.smartler.core.appliances.StatePreserverElectrical;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class PreservePreviousStateCommand implements Command
{
    StatePreserverElectrical statePreserverElectrical;

    public PreservePreviousStateCommand(StatePreserverElectrical statePreserverElectrical)
    {
        this.statePreserverElectrical = statePreserverElectrical;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        statePreserverElectrical.preserveCurrentState(room);
    }
}
