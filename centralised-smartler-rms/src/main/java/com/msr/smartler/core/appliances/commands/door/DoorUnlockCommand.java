package com.msr.smartler.core.appliances.commands.door;

import java.util.Timer;
import java.util.TimerTask;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.core.appliances.Door;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class DoorUnlockCommand.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

public class DoorUnlockCommand implements Command
{

    private static Log log = LogFactory.getLog(DoorUnlockCommand.class);

    private Door       door;

    public DoorUnlockCommand(Door door)
    {
        this.door = door;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        log.debug("Relocking delay : " + door.getLockIntervalSec());
        door.unlock(room);
        if (door.getLockIntervalSec() > 0)
        {
            new Timer().schedule(new TimerTask()
            {
                @Override
                public void run()
                {
                    try
                    {
                        door.lock(room);
                   }
                    catch (OperationFailedException e)
                    {
                        log.error("Cant lock door after unlock "+" room="+room, e);
                    }
                }
            }, (door.getLockIntervalSec() * 1000));
        }
    }

}
