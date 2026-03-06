package com.msr.smartler.core.appliances.commands;

import com.msr.smartler.core.appliances.SingleCommandAppliance;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class SingleCommandExecutor implements Command
{
    SingleCommandAppliance singleCommandAppliance;

    public SingleCommandExecutor(SingleCommandAppliance singleCommand)
    {
        this.singleCommandAppliance = singleCommand;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        this.singleCommandAppliance.sendCommand(room);
    }

}
