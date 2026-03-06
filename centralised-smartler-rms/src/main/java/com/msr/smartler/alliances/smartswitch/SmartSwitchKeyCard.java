package com.msr.smartler.alliances.smartswitch;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.context.ApplicationContext;

import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.alliances.smartswitch.services.SmartSwitchController;
import com.msr.smartler.core.ApplicationContextFinder;
import com.msr.smartler.core.CommandSource;
import com.msr.smartler.core.appliances.SingleCommandAppliance;
import com.msr.smartler.core.beans.GuestStatus;
import com.msr.smartler.core.beans.KeyCardStatusBean;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.exceptions.OperationFailedException;
import com.msr.smartler.core.utils.JsonObjectFactory;

public class SmartSwitchKeyCard implements SingleCommandAppliance
{
    private static final Log             log       = LogFactory.getLog(SmartSwitchKeyCard.class);

    public static final String           NAME      = "KEYCARD";

    private SmartSwitchController        controller;

    private ApplicationContext           context   = ApplicationContextFinder.getApplicationContext();

    private SmartSwitchKeyCardConfigBean configBean;

    private String                       operation = SmartSwitchKeyCard.STATUS_OFF;

    public SmartSwitchKeyCard(SmartSwitchController controller, SmartSwitchKeyCardConfigBean configBean,
            String operation)
    {
        this.controller = controller;
        this.configBean = configBean;
        this.operation = operation;
    }

    @Override
    public String getName()
    {
        return NAME;
    }

    @Override
    public void sendCommand(Integer room) throws OperationFailedException
    {

        KeyCardStatusBean keyCardStatusBean = controller.getKeyCardComponentStatus(configBean.getRoom());

        if (keyCardStatusBean == null)
        {
            log.warn("SmartswitchKeyCard Status bean is not available in Smartswitch configuration for id "
                    + configBean.getId() + " room=" + configBean.getRoom());
            return;
        }

        switch (keyCardStatusBean.getStatus())
        {
            case SmartSwitchKeyCard.STATUS_ON:
                try
                {
                    log.info("++++++++++++++++++++++++   OPERATION IDS "
                            + configBean.getMultiOptListForOperation(operation) + "  checkin status "
                            + controller.getGuestCheckinStatusForRoom(configBean.getRoom()) + " room="
                            + configBean.getRoom());
                    for (String multioptId : configBean.getMultiOptListForOperation(operation))
                    {
                        if ("CHECKIN".equalsIgnoreCase(multioptId))
                        {
                            if (controller.getGuestCheckinStatusForRoom(
                                    configBean.getRoom()) != GuestStatus.FIRST_ENTRY_DUE.getStatus())
                            {
                                continue;
                            }
                        }
                        else
                        {
                            if (controller.getGuestCheckinStatusForRoom(
                                    configBean.getRoom()) == GuestStatus.FIRST_ENTRY_DUE.getStatus())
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

                            log.debug("For ON Smartswitch Keycard will fire message : " + message);
                            if (context == null)
                            {
                                log.warn("Spring Container is not yet initailzed. Ignoring processing request..."
                                        + " room=" + configBean.getRoom());
                                throw new OperationFailedException(
                                        "Spring Container is not yet initailzed. Ignoring processing request..."
                                                + " room=" + configBean.getRoom());
                            }

                            RmsControllerLookup rmsControllerLookup = context.getBean(RmsControllerLookup.class);

                            rmsControllerLookup.processRequest(message, CommandSource.LOCAL_REDIRECT,
                                    configBean.getRoom());

                            log.debug("Smartswitch Keycard executed Multiopt ID : " + multioptId + " room="
                                    + configBean.getRoom());

                            if ("CHECKIN".equalsIgnoreCase(multioptId) && controller.getGuestCheckinStatusForRoom(
                                    configBean.getRoom()) == GuestStatus.FIRST_ENTRY_DUE.getStatus())
                            {
                                controller.setGuestCheckinStatusForRoom(GuestStatus.CHECKED_IN.getStatus(),
                                        configBean.getRoom());
                                log.info("+++++++++ after keycard first checkin operation room status updated to "
                                        + GuestStatus.CHECKED_IN.getStatus() + " for room=" + configBean.getRoom());
                                break; // during check-in we'll only process "CHECKIN" mood
                            }
                        }
                        catch (MarshalUnmarshalException ex)
                        {
                            log.error("Smartswitch Keycard  Operation failed for multiop ID : " + multioptId + " room="
                                    + configBean.getRoom() + " and reason is : ", ex);
                        }
                    }
                }
                catch (Exception error)
                {
                    throw new OperationFailedException(error.getMessage(), error);
                }
                break;

            case SmartSwitchKeyCard.STATUS_OFF:
                try
                {
                    for (String multioptId : configBean.getMultiOptListForOperation(operation))
                    {
                        try
                        {
                            RequestMessageBean multiOptBean = new RequestMessageBean();
                            multiOptBean.setComp("MULTI_OPT");
                            multiOptBean.setId(multioptId);
                            multiOptBean.setOpt("MULTI_OPT");

                            String message = JsonObjectFactory.marshal(multiOptBean, true);
                            log.debug("For OFF Smartswitch Keycard will fire message : " + message + " room="
                                    + configBean.getRoom());

                            ApplicationContext context = ApplicationContextFinder.getApplicationContext();
                            if (context == null)
                            {
                                log.warn("Spring Container is not yet initailzed. Ignoring processing request...");
                                throw new OperationFailedException(
                                        "Spring Container is not yet initailzed. Ignoring processing request...");
                            }
                            RmsControllerLookup rmsControllerLookup = context.getBean(RmsControllerLookup.class);

                            rmsControllerLookup.processRequest(message, CommandSource.LOCAL_REDIRECT,
                                    configBean.getRoom());

                            log.debug("Smartswitch Keycard executed Multiopt ID : " + multioptId + " room="
                                    + configBean.getRoom());
                        }
                        catch (MarshalUnmarshalException ex)
                        {
                            log.error("Smartswitch Keycard Operation failed for multiop ID : " + multioptId + " room="
                                    + configBean.getRoom() + " and reason is : ", ex);
                        }
                    }
                }
                catch (Exception error)
                {
                    throw new OperationFailedException(error.getMessage(), error);
                }
                break;
        }

    }

    public void setOperation(String operation)
    {
        this.operation = operation;
    }
}
