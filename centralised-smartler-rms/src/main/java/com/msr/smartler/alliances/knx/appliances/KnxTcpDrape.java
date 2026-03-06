package com.msr.smartler.alliances.knx.appliances;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import tuwien.auto.calimero.link.KNXLinkClosedException;
import tuwien.auto.calimero.process.ProcessCommunicator;

import com.msr.smartler.core.appliances.Drape;
import com.msr.smartler.core.exceptions.ControllerInitializedException;
import com.msr.smartler.core.exceptions.OperationFailedException;
import com.msr.smartler.alliances.knx.KnxDrapeConfigBean;
import com.msr.smartler.alliances.knx.KnxUtils;
import com.msr.smartler.alliances.knx.services.KnxTcpRmsController;

/**
 * class KnxTcpDrape.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 7, 2016
 */

public class KnxTcpDrape implements Drape
{
    @SuppressWarnings("unused")
    private static final Log    log = LogFactory.getLog(KnxTcpDrape.class);

    private KnxTcpRmsController controller;

    private ProcessCommunicator processCommunicator;

    private KnxDrapeConfigBean  config;

    public KnxTcpDrape(KnxTcpRmsController controller, ProcessCommunicator processCommunicator,
            KnxDrapeConfigBean config)
    {
        this.controller = controller;
        this.processCommunicator = processCommunicator;
        this.config = config;
    }

    @Override
    public String getName()
    {
        return Drape.NAME;
    }

    @Override
    public void open(Integer room) throws OperationFailedException
    {

        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getOpenCloseAddress(), Boolean.FALSE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Can't Send Knx drape open command " + " room=" + room, e);
        }
    }

    @Override
    public void close(Integer room) throws OperationFailedException
    {

        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getOpenCloseAddress(), Boolean.TRUE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Can't Send Knx drape close command " + " room=" + room, e);

        }

    }

    @Override
    public void stop(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(processCommunicator, config.getStopAddress(), Boolean.FALSE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Can't Send Knx drape stop command " + " room=" + room, e);

        }

    }

}
