package com.msr.smartler.core.appliances.commands.ceilingfan;

import com.msr.smartler.core.appliances.CeilingFan;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class CeilingFanOnCommand implements Command
{
    private  CeilingFan fan;

    public CeilingFanOnCommand(CeilingFan fan)
    {
        this.fan = fan;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        fan.on(room);
    }

}
