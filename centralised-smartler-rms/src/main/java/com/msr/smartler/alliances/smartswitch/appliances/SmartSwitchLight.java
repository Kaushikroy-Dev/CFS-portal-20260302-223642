package com.msr.smartler.alliances.smartswitch.appliances;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.alliances.smartswitch.SmartSwitchLightConfigBean;
import com.msr.smartler.alliances.smartswitch.services.SmartSwitchController;
import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.appliances.StatefulElectrical;
import com.msr.smartler.core.beans.LightStatusBean;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class CbusLight.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

public class SmartSwitchLight implements Light, StatefulElectrical
{
    private static final Log     log             = LogFactory.getLog(SmartSwitchLight.class);

    public static final String   CMD_LIGHT_ON    = "64";

    public static final String   CMD_LIGHT_OFF   = "00";

    public String                board;

    public String                id;

    public String                address;

    private String               rampValue64Base = "64";

    public SmartSwitchController smartSwitchController;

    public SmartSwitchLight(SmartSwitchController smartSwitchController, SmartSwitchLightConfigBean config)
    {
        this.board = config.getBoardId();
        this.id = config.getId();
        this.address = config.getAddress();
        this.smartSwitchController = smartSwitchController;
    }

    public SmartSwitchLight(SmartSwitchController smartSwitchController, SmartSwitchLightConfigBean config,
            String rampValue64Base)
    {
        this(smartSwitchController, config);
        this.rampValue64Base = rampValue64Base;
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

        String command = "[" + formattedBoard + "-RC-" + formattedAddress + "-" + CMD_LIGHT_ON + "]";
        //0X23-0X51-0X42-0x0A-0x40
        smartSwitchController.writeToCommPort(command, board);

    }

    @Override
    public void off(Integer room) throws OperationFailedException
    {
        String formattedBoard = String.format("%02d", Integer.parseInt(board));
        String formattedAddress = String.format("%02d", Integer.parseInt(address));

        String command = "[" + formattedBoard + "-RC-" + formattedAddress + "-" + CMD_LIGHT_OFF + "]";

        smartSwitchController.writeToCommPort(command, board);

    }

    @Override
    public void dimming(Integer room) throws OperationFailedException
    {
        String formattedBoard = String.format("%02d", Integer.parseInt(board));
        String formattedAddress = String.format("%02d", Integer.parseInt(address));

        String command = "[" + formattedBoard + "-RC-" + formattedAddress + "-" + rampValue64Base + "]";
        smartSwitchController.writeToCommPort(command, board);

    }

    @Override
    public void resetToPrevState(Integer room) throws OperationFailedException
    {
        log.debug("************* resetToPrevState(); called for " + getName() + "***************");

        LightStatusBean lightStatusBean = smartSwitchController.getLightStatusBeanById(id);

        if (lightStatusBean != null)
        {
            String lightCurrentStatus = lightStatusBean.getStatus();

            if (Light.OPT_OFF.equals(lightCurrentStatus))
            {
                off(room);
            }
            else
            {
                if (lightStatusBean.getRampValue() < 100)
                {
                    rampValue64Base = String.format("%02X", lightStatusBean.getRampValue());
                    dimming(room);

                }
                else
                {
                    on(room);
                }
            }
        }
        else
        {
            log.warn("No Status bean found for ID  : " + id + " ignoring the request........" + " room=" + room);
        }
    }
}
