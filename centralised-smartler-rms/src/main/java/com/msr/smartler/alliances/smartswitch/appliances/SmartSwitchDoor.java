package com.msr.smartler.alliances.smartswitch.appliances;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.alliances.smartswitch.SmartSwitchDoorConfigBean;
import com.msr.smartler.alliances.smartswitch.services.SmartSwitchController;
import com.msr.smartler.core.appliances.Door;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class SmartSwitchDoor implements Door
{
    public static final String    CMD_DOOR_OPEN   = "64";

    public static final String    CMD_DOOR_CLOSE  = "00";

    private String                board;

    private String                id;

    private String                address;

    private static int            lockIntervalSec = 0;

    private SmartSwitchController smartSwitchController;

    private static Log            log             = LogFactory.getLog(SmartSwitchDoor.class);

    public SmartSwitchDoor(SmartSwitchController smartSwitchController, SmartSwitchDoorConfigBean config)
    {
        this.board = config.getBoardId();
        this.id = config.getId();
        this.address = config.getAddress();
        this.smartSwitchController = smartSwitchController;
        this.lockIntervalSec = config.getLockIntervalSec();

    }

    @Override
    public String getName()
    {
        // TODO Auto-generated method stub
        return Door.NAME;
    }

    @Override
    public void lock(Integer room) throws OperationFailedException
    {
        String formattedBoard = String.format("%02d", Integer.parseInt(board));
        String formattedAddress = String.format("%02d", Integer.parseInt(address));
        String command = "[" + formattedBoard + "-RC-" + formattedAddress + "-" + CMD_DOOR_CLOSE + "]";
        smartSwitchController.writeToCommPort(command, board);
    }

    @Override
    public void unlock(Integer room) throws OperationFailedException
    {
        String formattedBoard = String.format("%02d", Integer.parseInt(board));
        String formattedAddress = String.format("%02d", Integer.parseInt(address));
        String command = "[" + formattedBoard + "-RC-" + formattedAddress + "-" + CMD_DOOR_OPEN + "]";
        smartSwitchController.writeToCommPort(command, board);

    }

    @Override
    public int getLockIntervalSec()
    {
        return SmartSwitchDoor.lockIntervalSec;
    }

}
