package com.msr.smartler.alliances.knx.appliances;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import tuwien.auto.calimero.GroupAddress;
import tuwien.auto.calimero.exception.KNXException;
import tuwien.auto.calimero.process.ProcessCommunicator;

import com.msr.smartler.alliances.knx.KnxUtils;
import com.msr.smartler.core.appliances.Scene;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class KnxTcpScene.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 7, 2016
 */

public class KnxTcpScene implements Scene
{

    private static final Log    log = LogFactory.getLog(KnxTcpScene.class);

    private ProcessCommunicator processCommunicator;

    private String              address;

    public KnxTcpScene(ProcessCommunicator processCommunicator, String address)
    {

        this.processCommunicator = processCommunicator;
        this.address = address;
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
            GroupAddress gp = new GroupAddress(address);
            KnxUtils.sendCommand(processCommunicator, address, Boolean.TRUE, room);
//            processCommunicator.write(gp, 1, ProcessCommunicator.UNSCALED);
            log.info("Sent message to device with address " + address + " successfully " + " room=" + room);

        }
        catch (KNXException e)
        {
            throw new OperationFailedException(
                    "Could not obtain KNX GroupAddress from string provided. Aborting send " + " room=" + room, e);
        }

    }

}
