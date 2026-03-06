package com.msr.smartler.alliances.knx.appliances;

import tuwien.auto.calimero.exception.KNXException;
import tuwien.auto.calimero.link.KNXLinkClosedException;
import tuwien.auto.calimero.process.ProcessCommunicator;

import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.exceptions.OperationFailedException;
import com.msr.smartler.alliances.knx.KnxCoolMasterConfigBean;
import com.msr.smartler.alliances.knx.KnxUtils;

/**
 * class KnxCoolMaster.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 7, 2016
 */

public class KnxCoolMaster implements AirCondition
{
    private ProcessCommunicator     pc;

    private KnxCoolMasterConfigBean config;

    private int                     temp = 16;

    public KnxCoolMaster(ProcessCommunicator processCommunicator, KnxCoolMasterConfigBean config, int temp)
    {
        this.pc = processCommunicator;
        this.config = config;
        this.temp = temp;
    }

    public KnxCoolMaster(ProcessCommunicator processCommunicator, KnxCoolMasterConfigBean config)
    {
        this.pc = processCommunicator;
        this.config = config;
    }

    @Override
    public String getName()
    {
        return AirCondition.NAME;
    }

    @Override
    public void on(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(pc, config.getOnOffAddress(), Boolean.TRUE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Ac on operation failed. " + " romm=" + room, e);
        }

    }

    @Override
    public void off(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(pc, config.getOnOffAddress(), Boolean.FALSE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Ac off operation failed. " + " romm=" + room, e);
        }
    }

    @Override
    public void incTemperature(Integer room) throws OperationFailedException
    {
        // TODO Auto-generated method stub

    }

    @Override
    public void decTemperature(Integer room) throws OperationFailedException
    {
        // TODO Auto-generated method stub

    }

    @Override
    public void setTemperature(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendAcSetTempCommand(pc, config.getTempSettingAddress(), temp, room);
        }
        catch (KNXException e)
        {
            throw new OperationFailedException("Ac set temp operation failed. " + " romm=" + room, e);
        }

    }

    @Override
    public void setDefaultTemperature(Integer room) throws OperationFailedException
    {
        if (config.isDefaultTempRequired())
        {
            this.temp = config.getDefaultTemp();
            setDefaultTemperature(room);
        }

    }

    @Override
    public void setFanSpeed(Integer room) throws OperationFailedException
    {
        throw new OperationFailedException("Operation not supported " + " romm=" + room);

    }

}
