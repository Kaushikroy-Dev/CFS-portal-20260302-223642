package com.msr.smartler.alliances.knx.appliances;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.context.ApplicationContext;

import tuwien.auto.calimero.process.ProcessCommunicator;

import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.alliances.knx.KnxTcpKeyCardConfigBean;
import com.msr.smartler.alliances.knx.services.KnxTcpRmsController;
import com.msr.smartler.core.ApplicationContextFinder;
import com.msr.smartler.core.CommandSource;
import com.msr.smartler.core.appliances.SingleCommandAppliance;
import com.msr.smartler.core.beans.GuestStatus;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.utils.JsonObjectFactory;

public class KnxTcpKeyCardComponent implements SingleCommandAppliance
{
    private static final Log        log       = LogFactory.getLog(KnxTcpKeyCardComponent.class);

    public static final String      NAME      = "KEYCARD";

    private KnxTcpRmsController     controller;

    private ApplicationContext      context   = ApplicationContextFinder.getApplicationContext();

    private ProcessCommunicator     processCommunicator;

    private KnxTcpKeyCardConfigBean configBean;

    private String                  operation = KnxTcpKeyCardComponent.STATUS_OFF;

    public KnxTcpKeyCardComponent(KnxTcpRmsController controller, KnxTcpKeyCardConfigBean configBean,
            ProcessCommunicator processCommunicator, String operation)
    {
        this.controller = controller;
        this.configBean = configBean;
        this.processCommunicator = processCommunicator;
        this.operation = operation;
    }

    @Override
    public String getName()
    {
        return NAME;
    }

    @Override
    public void sendCommand(Integer room)
    {

        for (String multioptId : configBean.getMultiOptListForOperation(operation))
        {
            if ("CHECKIN".equalsIgnoreCase(multioptId))
            {
                if (controller.getGuestCheckinStatus() != GuestStatus.FIRST_ENTRY_DUE.getStatus())
                {
                    continue;
                }
            }
            else
            {
                if (controller.getGuestCheckinStatus() == GuestStatus.FIRST_ENTRY_DUE.getStatus())
                {
                    continue;
                }
            }
            try
            {
                RequestMessageBean multiOptBean = new RequestMessageBean();
                multiOptBean.setComp("MULTI_OPT");
                multiOptBean.setId(multioptId);
                multiOptBean.setOpt("MULTI_OPT");
                String message = JsonObjectFactory.marshal(multiOptBean, true);
                log.debug("Knx Keycard will fire message : " + message + " room=" + room);

                //controllerLookup.processRequest(message, CommandSource.LOCAL_REDIRECT);
                RmsControllerLookup rmsControllerLookup = context.getBean(RmsControllerLookup.class);

               
                rmsControllerLookup.processRequest(message, CommandSource.LOCAL_REDIRECT,room);

                log.debug("Knx Keycard executed Multiopt ID : " + multioptId);

                if ("CHECKIN".equalsIgnoreCase(multioptId)
                        && controller.getGuestCheckinStatus() == GuestStatus.FIRST_ENTRY_DUE.getStatus())
                {
                    controller.setGuestCheckinStatus(GuestStatus.CHECKED_IN.getStatus());
                    break; // during check-in we'll only process "CHECKIN" mood
                }
            }
            catch (MarshalUnmarshalException ex)
            {
                log.error("Keycard Operation failed for multiop ID : " + multioptId + " room=" + room
                        + " and reason is : ", ex);
            }
        }
    }

    public void setOperation(String operation)
    {
        this.operation = operation;
    }
}
