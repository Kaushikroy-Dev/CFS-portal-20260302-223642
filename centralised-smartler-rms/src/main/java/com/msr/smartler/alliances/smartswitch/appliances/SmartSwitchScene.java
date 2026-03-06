package com.msr.smartler.alliances.smartswitch.appliances;

import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.alliances.smartswitch.services.SmartSwitchController;
import com.msr.smartler.core.appliances.Scene;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class SmartSwitchScene implements Scene
{

    private static final Log      log = LogFactory.getLog(SmartSwitchScene.class);

    private SmartSwitchController controller;

    private Map<String, String>   boardWiseCommand;

    public SmartSwitchScene(SmartSwitchController controller, Map<String, String> boardWiseCommand)
    {
        this.controller = controller;
        this.boardWiseCommand = boardWiseCommand;
    }

    @Override
    public String getName()
    {
        return Scene.NAME;
    }

    @Override
    public void sendCommand(Integer room) throws OperationFailedException
    {
        try
        {
            for (String board : boardWiseCommand.keySet())
            {
                controller.writeToCommPort(boardWiseCommand.get(board), board);
                if (log.isDebugEnabled())
                {
                    log.debug("Sending command to Board = " + board + ", command = " + boardWiseCommand.get(board)
                            + " romm=" + room);
                }
            }

        }
        catch (Exception e)
        {
            throw new OperationFailedException(
                    "Could not obtain smart Switch Board Ip Address from string provided. Aborting send", e);
        }

    }

}
