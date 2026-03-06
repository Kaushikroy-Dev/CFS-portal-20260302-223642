package com.msr.smartler.alliances.knx.appliances;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import tuwien.auto.calimero.exception.KNXException;
import tuwien.auto.calimero.link.KNXLinkClosedException;
import tuwien.auto.calimero.process.ProcessCommunicator;

import com.msr.smartler.alliances.knx.KnxLightConfigBean;
import com.msr.smartler.alliances.knx.KnxUtils;
import com.msr.smartler.alliances.knx.services.KnxTcpRmsController;
import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.appliances.StatefulElectrical;
import com.msr.smartler.core.beans.LightStatusBean;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class KnxTcpLight.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 7, 2016
 */

public class KnxTcpLight implements Light, StatefulElectrical
{
    private static final Log    log        = LogFactory.getLog(KnxTcpLight.class);

    private ProcessCommunicator processCommunicator;

    private KnxTcpRmsController controller;

    private KnxLightConfigBean  config;

    private int                 dimmingVal = 100;

    public KnxTcpLight(KnxTcpRmsController controller, ProcessCommunicator processCommunicator,
            KnxLightConfigBean config, int dimmingVal)
    {
        this.processCommunicator = processCommunicator;
        this.controller = controller;
        this.config = config;
        this.dimmingVal = dimmingVal;
    }

    public KnxTcpLight(KnxTcpRmsController controller, ProcessCommunicator processCommunicator,
            KnxLightConfigBean config)
    {
        this.processCommunicator = processCommunicator;
        this.controller = controller;
        this.config = config;
    }

    @Override
    public String getName()
    {
        return Light.NAME;
    }

    @Override
    public void on(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getSwitchAddress(), Boolean.TRUE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Can't Send Knx light on command " + " room=" + room, e);

        }
    }

    @Override
    public void off(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getSwitchAddress(), Boolean.FALSE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Can't Send Knx light off command " + " room=" + room, e);

        }

    }

    @Override
    public void dimming(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getDimmingAddress(), dimmingVal,
                    ProcessCommunicator.SCALING, room);
        }
        catch (KNXException e)
        {
            throw new OperationFailedException("Can't Send Knx light dim command " + " room=" + room, e);
        }
    }

    @Override
    public void resetToPrevState(Integer room) throws OperationFailedException
    {
        log.debug("************* resetToPrevState(); called for " + getName() + "*************** " + " room=" + room);

        String knxIp = controller.getRoomIp(room);

        LightStatusBean lightStatusBean = controller.getLightStatus(config.getSwitchFeedbackAddress(), knxIp);

        if (lightStatusBean != null)
        {
            String lightCurrentStatus = lightStatusBean.getStatus();

            if (Light.OPT_OFF.equals(lightCurrentStatus))
            {
                off(room);
            }
            else
            {
                if (lightStatusBean.isDimmable())
                {
                    dimmingVal = lightStatusBean.getRampValue();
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
            log.warn("No Status bean found for Switch Address  : " + config.getSwitchAddress()
                    + " ignoring the request........ " + " room=" + room);
        }
    }

}
