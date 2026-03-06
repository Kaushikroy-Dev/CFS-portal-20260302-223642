package com.msr.smartler.core.appliances.commands.door;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.core.appliances.Door;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class DoorLockCommand implements Command
{

    private static Log log = LogFactory.getLog(DoorLockCommand.class);

    private Door       door;

    public DoorLockCommand(Door door)
    {
        this.door = door;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        try
        {
            door.lock(room);
        }
        catch (OperationFailedException e)
        {
            log.error("Cant lock door after unlock " + " room=" + room, e);
        }

    }

}
