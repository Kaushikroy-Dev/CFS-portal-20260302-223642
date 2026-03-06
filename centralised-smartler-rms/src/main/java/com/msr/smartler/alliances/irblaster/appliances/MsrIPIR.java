package com.msr.smartler.alliances.irblaster.appliances;

import java.text.MessageFormat;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.alliances.irblaster.IrComponentConfigBean;
import com.msr.smartler.alliances.irblaster.MsrIPIRConfigBean;
import com.msr.smartler.alliances.irblaster.service.IrBlasterController;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
* class MsrIPIR.java
* 
* @author Manoranjan
* @author $Author: $
* @version $Revision: $
* @date June 28, 2017
* 
*  
*  Msr ip2ir defines as a ir command sender direct to irblaster (not recommended for zenith setup
                    
    attributes:
    i.   id        - mandatory  
    ii.  name      - mandatory
    iii. ip        - mandatory - ir blaster ip
    iv.  port      - mandatory - ir blaster port (default 8899)
    v.   connector - ???
    
    configurations example:
    
    <msr-ipir connector="ALL" id="112" name="MSRIPIR 1"  ip="192.168.3.181" port= "8899"/> 
*/
public class MsrIPIR implements IrBlaster
{
    public static final String    NAME                  = "MSR_IPIR";

    private static final Log      log                   = LogFactory.getLog(MsrIPIR.class);

    private IrBlasterController   controller;

    private IrComponentConfigBean configBean;

    private String                commandKey;

    private String                preparedCommand;

    private Integer               roomNumber;

    private final Integer         COMMAND_FIRE_INTERVAL = 750;                             // MILISECOND 

    // commandKey is the KEY for command. if final command is to be picked up from a property file use this key (in this case preparedCommand to be ignored
    // if final command is already cooked, send commandKey as null and directly use preparedCommand as final command to be sent to IR Blaster
    public MsrIPIR(IrBlasterController controller, IrComponentConfigBean configBean, String commandKey,
            String preparedCommand, Integer roomNumber)
    {
        this.controller = controller;
        this.configBean = configBean;
        this.commandKey = configBean.getCommands().get(commandKey);
        this.preparedCommand = preparedCommand;
        this.roomNumber = roomNumber;
    }

    @Override
    public String getName()
    {
        return NAME;
    }

    @Override
    public void sendCommand(Integer room) throws OperationFailedException
    {
        try
        {
            if (log.isDebugEnabled())
            {
                log.debug("MSR_IPIR command key :" + commandKey + ", IP is :" + configBean.getIrBlaster().getIp()
                        + ", and port is :" + configBean.getIrBlaster().getPort() + " room=" + room);
            }

            String finalCommand = null;
            if (commandKey != null)
            {
                finalCommand = configBean.getResource().getProperty(commandKey);
            }
            else
            {
                finalCommand = preparedCommand;
            }

            log.debug("sendCommand() command is : " + finalCommand);
            String[] irCommands = StringUtils.split(finalCommand, "|");

            for (String irCommand : irCommands)
            {
                irCommand += "\r\n";
                irCommand = MessageFormat.format(irCommand,
                        ((MsrIPIRConfigBean) configBean.getIrBlaster()).getConnector());

                controller.writeProcessData(configBean.getIrBlaster().getIp(), irCommand, configBean);

                log.debug("MSR_IPIR command send :" + irCommand);

                Thread.sleep(COMMAND_FIRE_INTERVAL);
            }
        }
        catch (Exception e)
        {
            throw new OperationFailedException("MSR_IPIR operation failed " + " room=" + room, e);
        }
    }
}
