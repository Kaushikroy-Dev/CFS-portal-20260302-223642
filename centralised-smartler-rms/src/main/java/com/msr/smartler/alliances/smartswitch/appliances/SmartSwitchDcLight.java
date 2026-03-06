package com.msr.smartler.alliances.smartswitch.appliances;

import com.msr.smartler.alliances.smartswitch.SmartSwitchLightConfigBean;
import com.msr.smartler.alliances.smartswitch.services.SmartSwitchController;
import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class SmartSwitchDcLight extends SmartSwitchLight
{
    private static final String CMD_DC_LIGHT_ON  = "255";

    private static final String CMD_DC_LIGHT_OFF = "00";

    private int                 rampValue100Base = 255;

    public SmartSwitchDcLight(SmartSwitchController smartSwitchController, SmartSwitchLightConfigBean config,
            int rampValue100Base)
    {
        super(smartSwitchController, config);
        this.rampValue100Base = rampValue100Base;
    }

    @Override
    public String getName()
    {
        return Light.NAME;
    }

    @Override
    public void on(Integer room) throws OperationFailedException
    {
        String formattedBoard = String.format("%02d", Integer.parseInt(board));
        String formattedAddress = String.format("%02d", Integer.parseInt(address));

        String command = "[" + formattedBoard + "-RC-" + formattedAddress + "-" + CMD_DC_LIGHT_ON + "]";
        smartSwitchController.writeToCommPort(command, board);

    }

    @Override
    public void off(Integer room) throws OperationFailedException
    {
        String formattedBoard = String.format("%02d", Integer.parseInt(board));
        String formattedAddress = String.format("%02d", Integer.parseInt(address));

        String command = "[" + formattedBoard + "-RC-" + formattedAddress + "-" + CMD_DC_LIGHT_OFF + "]";

        smartSwitchController.writeToCommPort(command, board);

    }

    @Override
    public void dimming(Integer room) throws OperationFailedException
    {
        String formattedBoard = String.format("%02d", Integer.parseInt(board));
        String formattedAddress = String.format("%02d", Integer.parseInt(address));

        int rampValueIn255Base = (int) (2.55 * rampValue100Base);

        String command = "[" + formattedBoard + "-RC-" + formattedAddress + "-" + rampValueIn255Base + "]";
        smartSwitchController.writeToCommPort(command, board);

    }

}
