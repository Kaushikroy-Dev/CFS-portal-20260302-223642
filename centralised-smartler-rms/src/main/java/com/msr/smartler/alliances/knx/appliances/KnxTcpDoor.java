package com.msr.smartler.alliances.knx.appliances;

import tuwien.auto.calimero.link.KNXLinkClosedException;
import tuwien.auto.calimero.process.ProcessCommunicator;

import com.msr.smartler.alliances.knx.KnxDoorConfigBean;
import com.msr.smartler.alliances.knx.KnxUtils;
import com.msr.smartler.alliances.knx.services.KnxTcpRmsController;
import com.msr.smartler.core.appliances.Door;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class KnxTcpDoor implements Door
{
    private ProcessCommunicator processCommunicator;

    private KnxTcpRmsController controller;

    private KnxDoorConfigBean   config;

    private int                 lockIntervalSec = 0;

    public KnxTcpDoor(KnxTcpRmsController controller, ProcessCommunicator processCommunicator, KnxDoorConfigBean config)
    {
        this.processCommunicator = processCommunicator;
        this.controller = controller;
        this.config = config;
        this.lockIntervalSec = config.getLockIntervalSec();

    }

    @Override
    public String getName()
    {
        return Door.NAME;
    }

    @Override
    public void unlock(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getSwitchAddress(), Boolean.TRUE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Can't Send Knx door unlock command " + " room=" + room, e);

        }
    }

    @Override
    public void lock(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getSwitchAddress(), Boolean.FALSE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Can't Send Knx door lock command " + " room=" + room, e);

        }
    }

    @Override
    public int getLockIntervalSec()
    {
        return lockIntervalSec;
    }
}
