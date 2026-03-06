package com.msr.smartler.alliances.smartswitch.appliances;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.alliances.smartswitch.SmartSwitchServiceConfigBean;
import com.msr.smartler.alliances.smartswitch.services.SmartSwitchController;
import com.msr.smartler.core.appliances.Electrical;
import com.msr.smartler.core.appliances.SingleCommandAppliance;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.beans.ServiceStatusBean;
import com.msr.smartler.core.exceptions.OperationFailedException;
import com.msr.smartler.core.exceptions.RequestFailedException;

public class SmartSwitchServiceComponent implements SingleCommandAppliance
{
    private static final Log     log                             = LogFactory.getLog(SmartSwitchServiceComponent.class);

    private ExecutorService      executor                        = Executors.newSingleThreadExecutor();

    public static final String   NAME                            = "SERVICE";

    public static final String   IGNOREBELL_SERVICE_NAME         = "IGNORE-BELL";

    public static final int      IGNOREBELL_BLINKING_COUNTER     = 15;

    public static final int      IGNOREBELL_BLINKING_IN_MILLISEC = 750;

    public static final String   CMD_SERVICE_ON                  = "64";

    public static final String   CMD_SERVICE_OFF                 = "00";

    public String                board;

    public String                id;

    public String                address;

    public SmartSwitchController smartSwitchController;

    public SmartSwitchServiceComponent(SmartSwitchController smartSwitchController, SmartSwitchServiceConfigBean config)
    {
        this.board = config.getBoardId();
        this.id = config.getId();
        this.address = config.getAddress();
        this.smartSwitchController = smartSwitchController;
    }

    @Override
    public String getName()
    {
        return NAME;
    }

    @Override
    public void sendCommand(Integer room) throws OperationFailedException
    {
        //        Integer room = smartSwitchController.getRoomByBoardId(board);
        ServiceStatusBean serviceStatusBean = smartSwitchController.getServiceStatusBean(id, room);

        if (IGNOREBELL_SERVICE_NAME.equals(this.id))
        {
            processIgnoreBellOperation(room);
            return;
        }

        if (serviceStatusBean == null)
        {
            log.warn("Status bean is not available for id " + id + " room=" + room);
            return;
        }

        switch (serviceStatusBean.getStatus())
        {
            case SmartSwitchServiceComponent.STATUS_ON:
                try
                {
                    String formattedBoard = String.format("%02d", Integer.parseInt(board));
                    String formattedAddress = String.format("%02d", Integer.parseInt(address));
                    String command = "[" + formattedBoard + "-RC-" + formattedAddress + "-" + CMD_SERVICE_OFF + "]";
                    smartSwitchController.writeToCommPort(command, board);
                }
                catch (Exception error)
                {
                    throw new OperationFailedException(
                            "unable to send " + id + " Off command - reason " + " room=" + room + error);
                }
                break;

            case SmartSwitchServiceComponent.STATUS_OFF:
                try
                {
                    String formattedBoard = String.format("%02d", Integer.parseInt(board));
                    String formattedAddress = String.format("%02d", Integer.parseInt(address));
                    String command = "[" + formattedBoard + "-RC-" + formattedAddress + "-" + CMD_SERVICE_ON + "]";
                    smartSwitchController.writeToCommPort(command, board);
                }
                catch (Exception error)
                {
                    throw new OperationFailedException(
                            "unable to send " + id + " On command - reason " + " room=" + room + error);
                }
                break;
        }

    }

    public void processIgnoreBellOperation(Integer room)
    {
        executor.execute(new IgnoreBellOperationProcessor(room));
    }

    private class IgnoreBellOperationProcessor implements Runnable
    {
        Integer room;

        IgnoreBellOperationProcessor(Integer room)
        {
            this.room = room;
        }

        @Override
        public void run()
        {

            RequestMessageBean dndBean = new RequestMessageBean();
            dndBean.setComp(SmartSwitchServiceComponent.NAME);
            dndBean.setId("DND");
            dndBean.setOpt(SingleCommandAppliance.OPT_TOGGLE);

            try
            {
                Electrical electrical = smartSwitchController.findElectricalInstanceForRoom(dndBean, room);
                Command command = smartSwitchController.findOperation(electrical, dndBean);

                SmartSwitchServiceConfigBean alternateServiceBean = smartSwitchController
                        .getServiceComponentConfigBeanByIdForRoom("DND", room);
                ServiceStatusBean componentStatusBean = smartSwitchController.getServiceStatusBean("DND", room);
                String initialStatus = componentStatusBean.getStatus();
                log.debug("Initial DND status before blinking starts : " + initialStatus + " room=" + room);
                int counter = 0;
                int delayInMillisec = 0;
                if (alternateServiceBean.getIgnoreBellBlinkingCounter() == null
                        || alternateServiceBean.getIgnorebellBlinkingInillisec() == null)
                {
                    counter = IGNOREBELL_BLINKING_COUNTER;
                    delayInMillisec = IGNOREBELL_BLINKING_IN_MILLISEC;
                }
                else
                {
                    counter = Integer.parseInt(alternateServiceBean.getIgnoreBellBlinkingCounter());
                    delayInMillisec = Integer.parseInt(alternateServiceBean.getIgnorebellBlinkingInillisec());
                }
                while (counter-- > 0)
                {
                    command.execute(room);
                    try
                    {
                        Thread.sleep(delayInMillisec);
                    }
                    catch (InterruptedException ignore)
                    {

                    }
                }
                componentStatusBean = smartSwitchController.getServiceStatusBean("DND", room);
                String finalStatus = componentStatusBean.getStatus();
                log.debug("Final DND status after blinking stops : " + finalStatus + " room=" + room);

                // returning DND to its original state
                if (!StringUtils.equals(initialStatus, finalStatus))
                {
                    log.debug("Executing DND for the last time...." + " room=" + room);
                    command.execute(room);
                }
            }
            catch (RequestFailedException | OperationFailedException e)
            {
                log.error("Error in executing DND command for Ignore Bell operation room=" + room);
            }
        }

    }
}
