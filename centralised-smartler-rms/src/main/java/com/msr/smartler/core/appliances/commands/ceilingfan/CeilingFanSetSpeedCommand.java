package com.msr.smartler.core.appliances.commands.ceilingfan;

import com.msr.smartler.core.appliances.CeilingFan;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class CeilingFanSetSpeedCommand implements Command
{
    private CeilingFan fan;

    public CeilingFanSetSpeedCommand(CeilingFan fan)
    {
        this.fan = fan;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        fan.setSpeed(room);
    }

}
