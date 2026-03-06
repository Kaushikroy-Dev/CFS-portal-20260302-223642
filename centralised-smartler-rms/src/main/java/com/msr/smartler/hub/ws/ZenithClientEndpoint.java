package com.msr.smartler.hub.ws;



import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.ApplicationContext;

import com.msr.smartler.core.ApplicationContextFinder;
import com.msr.smartler.core.beans.ZenithMessageBean;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.utils.JsonObjectFactory;
import com.msr.smartler.hub.rest.ZenithCommunicator;

import jakarta.websocket.ClientEndpoint;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;

/**
 * class ZenithClientEndpoint.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Dec 15, 2016
 */

@ClientEndpoint
public class ZenithClientEndpoint
{

    private ApplicationContext  context                    = ApplicationContextFinder.getApplicationContext();

    private static final Logger logger                     = LogManager.getLogger(ZenithClientEndpoint.class);

    private static final String ZENITH_ACKNOWLEDGE_MESSAGE = "ACE";

    @OnOpen
    public void onOpen(Session session)
    {
    	//String room = (String) session.getUserProperties().get("room");
        ZenithConnector sessionHolder = context.getBean(ZenithConnector.class);
        sessionHolder.cachedWebSocket(session);        
        sessionHolder.sendFirstStatusToZenith();
        
        ZenithCommunicator zenithCommunicator = context.getBean(ZenithCommunicator.class);
        zenithCommunicator.sendReportableConfigurationToZenith();
    }

    @OnMessage
    public void onMessage(String message, Session session)
    {
        ZenithConnector sessionHolder = context.getBean(ZenithConnector.class);
        //String room = (String) session.getUserProperties().get("room");
        
        try
        {
        	sessionHolder.notifyHubResponse();
        	
        	if(ZENITH_ACKNOWLEDGE_MESSAGE.equals(message))
            {
        		logger.debug("Zenith WS on Message : " + message );
                logger.debug("Ignoring Zenith Acknowledge message");
                return;
            }
        	
            ZenithMessageBean msgBean = JsonObjectFactory.unmarshal(ZenithMessageBean.class,message);

            if (logger.isDebugEnabled())
            {
                logger.debug("Zenith WS on Message : " + message + ", Room: " + msgBean.getRoom());
            }
            
            sessionHolder.notifyZenithMessageForRoom(msgBean,msgBean.getRoom());
        }
        catch (MarshalUnmarshalException e)
        {
            logger.error("Error in parsing Json message from Zenith : " + message , e);
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason)
    {
        logger.info(String.format("Zenith WS session %s close because of %s", session.getId(), closeReason));
        ZenithConnector sessionHolder = context.getBean(ZenithConnector.class);
        //String room = (String) session.getUserProperties().get("room");
        sessionHolder.closeWebSocket();

    }

}