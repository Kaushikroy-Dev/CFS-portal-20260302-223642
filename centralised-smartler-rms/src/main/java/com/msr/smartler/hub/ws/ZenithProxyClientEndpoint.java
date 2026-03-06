package com.msr.smartler.hub.ws;

import static com.msr.smartler.core.ApplicationContextFinder.getApplicationContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.websocket.ClientEndpoint;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;

/**
 * class ZenithProxyClientEndpoint.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Dec 15, 2016
 */

@ClientEndpoint
public class ZenithProxyClientEndpoint
{

    private ZenithConnector     zenithConnector = getApplicationContext().getBean(ZenithConnector.class);

    private static final Logger logger          = LogManager.getLogger(ZenithProxyClientEndpoint.class);

    @OnOpen
    public void onOpen(Session session)
    {
        logger.debug("ZenithProxyClientEndpoint opened.");
        zenithConnector.setProxyWsSession(session);
    }

    @OnMessage
    public void onMessage(String message, Session session)
    {
    	String room = (String) session.getUserProperties().get("room");
    	logger.debug("Proxy Websocket message recieved from zenth for room: " + room);
        zenithConnector.notifyFeedback(message);
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason)
    {
        logger.debug(String.format("Zenith Proxy WS session %s close because of %s", session.getId(), closeReason));
        zenithConnector.setProxyWsSession(null);
    }

}