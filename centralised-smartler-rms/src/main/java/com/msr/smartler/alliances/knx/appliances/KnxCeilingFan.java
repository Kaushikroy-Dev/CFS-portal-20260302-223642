package com.msr.smartler.alliances.knx.appliances;

import tuwien.auto.calimero.exception.KNXException;
import tuwien.auto.calimero.link.KNXLinkClosedException;
import tuwien.auto.calimero.process.ProcessCommunicator;

import com.msr.smartler.alliances.knx.KnxCeilingFanConfigBean;
import com.msr.smartler.alliances.knx.KnxUtils;
import com.msr.smartler.alliances.knx.services.KnxTcpRmsController;
import com.msr.smartler.core.appliances.CeilingFan;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class KnxCeilingFan.java
 * 
 * @author Manoranjan
 * @author $Author: $
 * @version $Revision: $
 * @date Mar 26, 2018
 */
public class KnxCeilingFan implements CeilingFan
{
    private ProcessCommunicator     processCommunicator;

    private KnxTcpRmsController     controller;

    private KnxCeilingFanConfigBean config;

    private int                     speedValue = 5;     // full speed

    public KnxCeilingFan(KnxTcpRmsController controller, ProcessCommunicator processCommunicator,
            KnxCeilingFanConfigBean config, int speedValue)
    {
        this.processCommunicator = processCommunicator;
        this.controller = controller;
        this.config = config;
        this.speedValue = speedValue;
    }

    public KnxCeilingFan(KnxTcpRmsController controller, ProcessCommunicator processCommunicator,
            KnxCeilingFanConfigBean config)
    {
        this.processCommunicator = processCommunicator;
        this.controller = controller;
        this.config = config;
    }

    @Override
    public String getName()
    {
        return CeilingFan.NAME;
    }

    @Override
    public void on(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getSwitchAddress(), Boolean.TRUE, room);
            try
            {
                Thread.sleep(500);
            }
            catch (InterruptedException ignore)
            {

            }
            KnxUtils.sendCommand(processCommunicator, config.getSpeedSetAddress(),
                    controller.getDefaultCeilingFanSpeed(), ProcessCommunicator.UNSCALED, room);
        }
        catch (KNXException e)
        {
            throw new OperationFailedException("Can't Send Knx CeilingFan on command " + " romm=" + room, e);

        }
    }

    @Override
    public void off(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getSwitchAddress(), Boolean.FALSE, room);
            try
            {
                Thread.sleep(500);
            }
            catch (InterruptedException ignore)
            {

            }
            KnxUtils.sendCommand(processCommunicator, config.getSpeedSetAddress(), 0, ProcessCommunicator.UNSCALED,
                    room);
        }
        catch (KNXException e)
        {
            throw new OperationFailedException("Can't Send Knx CeilingFan off command " + " romm=" + room, e);
        }

    }

    @Override
    public void setSpeed(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getSwitchAddress(), Boolean.TRUE, room);
            try
            {
                Thread.sleep(500);
            }
            catch (InterruptedException ignore)
            {

            }
            KnxUtils.sendCommand(processCommunicator, config.getSpeedSetAddress(), speedValue,
                    ProcessCommunicator.UNSCALED, room);
        }
        catch (KNXException e)
        {
            throw new OperationFailedException("Can't Send Knx CeilingFan Speed command " + " romm=" + room, e);
        }
    }
}
