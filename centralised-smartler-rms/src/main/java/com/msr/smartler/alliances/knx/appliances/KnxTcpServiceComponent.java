package com.msr.smartler.alliances.knx.appliances;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import tuwien.auto.calimero.link.KNXLinkClosedException;
import tuwien.auto.calimero.process.ProcessCommunicator;

import com.msr.smartler.alliances.knx.KnxTcpServiceComponentConfigBean;
import com.msr.smartler.alliances.knx.KnxUtils;
import com.msr.smartler.alliances.knx.services.KnxTcpRmsController;
import com.msr.smartler.core.appliances.Electrical;
import com.msr.smartler.core.appliances.SingleCommandAppliance;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.beans.ServiceStatusBean;
import com.msr.smartler.core.exceptions.OperationFailedException;
import com.msr.smartler.core.exceptions.RequestFailedException;

public class KnxTcpServiceComponent implements SingleCommandAppliance
{
    private static final Log                 log                             = LogFactory
            .getLog(KnxTcpServiceComponent.class);

    private ExecutorService                  executor                        = Executors.newSingleThreadExecutor();

    public static final String               NAME                            = "SERVICE";

    public static final String               IGNOREBELL_SERVICE_NAME         = "IGNORE-BELL";

    public static final int                  IGNOREBELL_BLINKING_COUNTER     = 15;

    public static final int                  IGNOREBELL_BLINKING_IN_MILLISEC = 750;

    private KnxTcpRmsController              controller;

    private ProcessCommunicator              processCommunicator;

    private KnxTcpServiceComponentConfigBean configBean;

    public KnxTcpServiceComponent(KnxTcpRmsController controller, KnxTcpServiceComponentConfigBean configBean,
            ProcessCommunicator processCommunicator)
    {
        this.controller = controller;
        this.configBean = configBean;
        this.processCommunicator = processCommunicator;
    }

    @Override
    public String getName()
    {
        return NAME;
    }

    @Override
    public void sendCommand(Integer room) throws OperationFailedException
    {

        //This switch is only to handle service toggle operation between DND & MUR MANUALLY
        //Once this toggle operation is handled at device level in KNX then this switch will be removed 

        String knxIp = controller.getRoomIp(room);

        ServiceStatusBean serviceComponentStatusBean = controller
                .getServieComponentStatus(configBean.getSwitchFeedbackAddress(), knxIp);

        if (IGNOREBELL_SERVICE_NAME.equals(configBean.getId()))
        {
            processIgnoreBellOperation(room);
            return;
        }

        if (serviceComponentStatusBean == null)
        {
            log.warn("Status bean is not available for id " + configBean.getId() + " room=" + room);
            return;
        }
        switch (serviceComponentStatusBean.getStatus())
        {
            case KnxTcpServiceComponent.STATUS_OFF:
                try
                {
                    log.info("current status off");
                    KnxUtils.sendCommand(processCommunicator, configBean.getSwitchAddress(), Boolean.TRUE, room);

                    String alternateServiceId = getAlternateServiceId(configBean.getId());

                    if (!StringUtils.isBlank(alternateServiceId))
                    {
                        log.info("alternateServiceId " + alternateServiceId);
                        KnxTcpServiceComponentConfigBean alternateServiceBean = controller
                                .getKnxTcpServiceComponentConfigBeanById(alternateServiceId, room);
                        ServiceStatusBean componentStatusBean = controller
                                .getServieComponentStatus(alternateServiceBean.getSwitchFeedbackAddress(), knxIp);
                        log.info("alternateService componentStatusBean " + componentStatusBean);
                        if (StringUtils.equals(KnxTcpServiceComponent.STATUS_ON, componentStatusBean.getStatus()))
                        {
                            KnxUtils.sendCommand(processCommunicator, alternateServiceBean.getSwitchAddress(),
                                    Boolean.FALSE, room);
                            log.info("alternateService command off triggered ");
                        }
                    }
                }
                catch (KNXLinkClosedException e)
                {
                    throw new OperationFailedException("Can't send Knx service on command " + " room=" + room, e);

                }
                break;
            case KnxTcpServiceComponent.STATUS_ON:

                try
                {
                    KnxUtils.sendCommand(processCommunicator, configBean.getSwitchAddress(), Boolean.FALSE, room);
                }
                catch (KNXLinkClosedException e)
                {
                    throw new OperationFailedException("Can't send Knx service on command " + " room=" + room, e);

                }

                break;
        }

    }

    private String getAlternateServiceId(String id)
    {
        switch (id)
        {
            case "DND":
                return "MUR";
            case "MUR":
                return "DND";
            case "IGNORE-BELL":
                return "IGNORE-BELL";
            default:
                return null;

        }
    }

    public void processIgnoreBellOperation(Integer room)
    {
        executor.execute(new Runnable()
        {

            @Override
            public void run()
            {

                RequestMessageBean dndBean = new RequestMessageBean();
                dndBean.setComp(KnxTcpServiceComponent.NAME);
                dndBean.setId("DND");
                dndBean.setOpt(SingleCommandAppliance.OPT_TOGGLE);

                try
                {
                    String knxIp = controller.getRoomIp(room);

                    Electrical electrical = controller.findElectricalInstanceForRoom(dndBean, room);
                    Command command = controller.findOperation(electrical, dndBean);

                    KnxTcpServiceComponentConfigBean alternateServiceBean = controller
                            .getKnxTcpServiceComponentConfigBeanById("DND", room);
                    ServiceStatusBean componentStatusBean = controller
                            .getServieComponentStatus(alternateServiceBean.getSwitchFeedbackAddress(), knxIp);
                    String initialStatus = componentStatusBean.getStatus();
                    int counter = 0;
                    int delayInMillisec = 0;
                    if (alternateServiceBean.getIgnoreBellBlinkingCounter() == null
                            || alternateServiceBean.getIgnoreBellBlinkingInMilliSec() == null)
                    {
                        counter = IGNOREBELL_BLINKING_COUNTER;
                        delayInMillisec = IGNOREBELL_BLINKING_IN_MILLISEC;
                    }
                    else
                    {
                        counter = Integer.parseInt(alternateServiceBean.getIgnoreBellBlinkingCounter());
                        delayInMillisec = Integer.parseInt(alternateServiceBean.getIgnoreBellBlinkingInMilliSec());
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

                    String finalStatus = componentStatusBean.getStatus();

                    // returning DND to its original state
                    if (!StringUtils.equals(initialStatus, finalStatus))
                    {
                        command.execute(room);
                    }
                }
                catch (RequestFailedException | OperationFailedException e)
                {
                    log.error("Error in executing DND command for Ignore Bell operation " + " room=" + room);
                }

            }
        });
    }
}
