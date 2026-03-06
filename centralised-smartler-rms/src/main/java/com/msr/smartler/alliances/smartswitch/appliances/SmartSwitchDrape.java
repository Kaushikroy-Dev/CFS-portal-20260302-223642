package com.msr.smartler.alliances.smartswitch.appliances;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.alliances.smartswitch.SmartSwitchDrapeConfigBean;
import com.msr.smartler.alliances.smartswitch.services.SmartSwitchController;
import com.msr.smartler.core.appliances.Drape;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class SmartSwitchDrape implements Drape
{
    private static final Log      log             = LogFactory.getLog(SmartSwitchDrape.class);

    public static final String    CMD_DRAPE_START = "64";                                     // in hex

    public static final String    CMD_DRAPE_STOP  = "00";                                     // in hex

    private SmartSwitchController smartSwitchController;

    private String                boardId;

    private String                id;

    private String                openAddress;

    private String                closeAddress;

    public SmartSwitchDrape(SmartSwitchController smartSwitchController,
            SmartSwitchDrapeConfigBean smartSwitchDrapeConfigBean)
    {
        this.smartSwitchController = smartSwitchController;
        this.boardId = smartSwitchDrapeConfigBean.getBoardId();
        this.id = smartSwitchDrapeConfigBean.getId();
        this.openAddress = smartSwitchDrapeConfigBean.getOpenAddress();
        this.closeAddress = smartSwitchDrapeConfigBean.getCloseAddress();
    }

    @Override
    public String getName()
    {
        return Drape.NAME;
    }

    @Override
    public void open(Integer room) throws OperationFailedException
    {
        String formattedBoard = String.format("%02d", Integer.parseInt(boardId));
        String formattedOpenAddress = String.format("%02d", Integer.parseInt(openAddress));
        String formattedCloseAddress = String.format("%02d", Integer.parseInt(closeAddress));

        String operateCloseStopCommand = "[" + formattedBoard + "-RC-" + formattedCloseAddress + "-" + CMD_DRAPE_STOP
                + "]";
        String operateOpenStartCommand = "[" + formattedBoard + "-RC-" + formattedOpenAddress + "-" + CMD_DRAPE_START
                + "]";

        smartSwitchController.writeToCommPort(operateCloseStopCommand, boardId);
        try
        {
            Thread.sleep(200);
        }
        catch (Exception ignore)
        {
        }
        smartSwitchController.writeToCommPort(operateOpenStartCommand, boardId);
    }

    @Override
    public void close(Integer room) throws OperationFailedException
    {

        String formattedBoard = String.format("%02d", Integer.parseInt(boardId));
        String formattedOpenAddress = String.format("%02d", Integer.parseInt(openAddress));
        String formattedCloseAddress = String.format("%02d", Integer.parseInt(closeAddress));

        String operateOpenStopCommand = "[" + formattedBoard + "-RC-" + formattedOpenAddress + "-" + CMD_DRAPE_STOP
                + "]";
        String operateCloseStartCommand = "[" + formattedBoard + "-RC-" + formattedCloseAddress + "-" + CMD_DRAPE_START
                + "]";

        smartSwitchController.writeToCommPort(operateOpenStopCommand, boardId);
        try
        {
            Thread.sleep(200);
        }
        catch (Exception ignore)
        {
        }
        smartSwitchController.writeToCommPort(operateCloseStartCommand, boardId);
    }

    @Override
    public void stop(Integer room) throws OperationFailedException
    {
        String formattedBoard = String.format("%02d", Integer.parseInt(boardId));
        String formattedOpenAddress = String.format("%02d", Integer.parseInt(openAddress));
        String formattedCloseAddress = String.format("%02d", Integer.parseInt(closeAddress));

        String operateOpenStopCommand = "[" + formattedBoard + "-RC-" + formattedOpenAddress + "-" + CMD_DRAPE_STOP
                + "]";
        String operateCloseStopCommand = "[" + formattedBoard + "-RC-" + formattedCloseAddress + "-" + CMD_DRAPE_STOP
                + "]";

        smartSwitchController.writeToCommPort(operateOpenStopCommand, boardId);
        try
        {
            Thread.sleep(200);
        }
        catch (Exception ignore)
        {
        }
        smartSwitchController.writeToCommPort(operateCloseStopCommand, boardId);
    }
}
