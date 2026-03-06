package com.msr.smartler.hub.ws;

import static com.msr.smartler.hub.ws.SmartlerHubConnector.HUB_SESSION_ID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.ApplicationContext;

import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.core.ApplicationContextFinder;
import com.msr.smartler.core.CommandSource;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.utils.JsonObjectFactory;
import com.msr.smartler.core.ws.cache.ConcurrentSessionHolder;
import com.msr.smartler.core.ws.cache.SessionHolder;
import com.msr.smartler.hub.rest.SmartlerHubCommunicator;

import jakarta.websocket.ClientEndpoint;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;

/**
 * class SmartlerHubClientEndpoint.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Dec 15, 2016
 */

@ClientEndpoint
public class SmartlerHubClientEndpoint
{

    private ApplicationContext  context                 = ApplicationContextFinder.getApplicationContext();

    private static final Logger logger                  = LogManager.getLogger(SmartlerHubClientEndpoint.class);

    SmartlerHubCommunicator     smartlerHubCommunicator = context.getBean(SmartlerHubCommunicator.class);

    @OnOpen
    public void onOpen(Session session)
    {
        ConcurrentSessionHolder sessionHolder = context.getBean(ConcurrentSessionHolder.class);
        sessionHolder.put(HUB_SESSION_ID, session);
        smartlerHubCommunicator.uploadXmlToHub();
    }

    @OnMessage
    public void onMessage(String message, Session session)
    {
        if (logger.isDebugEnabled())
        {
            logger.debug("On Message : " + message);
        }
        SmartlerHubConnector smartlerHubConnector = context.getBean(SmartlerHubConnector.class);
        smartlerHubConnector.notifyHubResponse();

        try
        {
            RequestMessageBean requestMessageBean = JsonObjectFactory.unmarshal(RequestMessageBean.class, message);

            switch (requestMessageBean.getOpt())
            {
                case "ACE":
                    return; // acknowledge received, nothing to do
                case "REJECTED":
                    logger.error("Invalid Registration key. Hub Rejected conection");
                    return;
                case "LOG_REQUEST":
                    String regKey = requestMessageBean.getVal();
                    logger.info("Log download request received for reg key : " + regKey);
                    smartlerHubCommunicator.uploadLogsToHub();
                    return;
                case "CONFIG_REQUEST":
                    String registrationKey = requestMessageBean.getVal();
                    logger.info("Config download request received for reg key : " + registrationKey);
                    smartlerHubCommunicator.uploadConfigToHub();
                    return;
                case "CONFIG_EXPORT":
                    String key = requestMessageBean.getVal();
                    logger.info("Config export request received for reg key : " + key);
                    smartlerHubCommunicator.importConfigFromHub();
                    return;

                case "REBOOT_SMARTLER":
                    String regId = requestMessageBean.getVal();
                    logger.info("Smartler reboot request received for registration key : " + regId);
                    smartlerHubCommunicator.rebootSmartler();
                    return;
                case "REVERSE_TUNNELING":
                    String regdKey = requestMessageBean.getVal();
                    String port = requestMessageBean.getComp();
                    logger.info("Revese Tunneling request received for registration key : " + regdKey
                            + " and port number :" + port);
                    smartlerHubCommunicator.openReverseTunnelling(port);

                    return;
                default:
                {
                    RmsControllerLookup rmsControllerLookup = context.getBean(RmsControllerLookup.class);
                    //TODO make it room specific
                    rmsControllerLookup.processRequest(message, CommandSource.REMOTE,null);
                }
            }
        }
        catch (MarshalUnmarshalException e)
        {
            logger.error(e);
        }

    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason)
    {
        logger.info(String.format("Session %s close because of %s", session.getId(), closeReason));
        SessionHolder sessionHolder = context.getBean(ConcurrentSessionHolder.class);
        sessionHolder.remove(HUB_SESSION_ID);

    }

}