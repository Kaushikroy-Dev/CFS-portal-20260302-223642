package com.msr.smartler.core.ws;

import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.core.ApplicationContextFinder;
import com.msr.smartler.core.ws.cache.SessionHolder;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

/**
 * class SmartlerWebSocketEndpoint.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Dec 15, 2016
 */

@Deprecated
@ServerEndpoint(value = "/smartler/connect")
public class SmartlerWebSocketEndpoint
{

    private RmsControllerLookup rmsControllerLookup;

    private static final Logger logger = LogManager.getLogger(SmartlerWebSocketEndpoint.class);

    @OnOpen
    public void connect(Session session) throws IOException
    {
        String sessionId = session.getId();
        logger.info("New connection: " + sessionId);

        SessionHolder sessionHolder = ApplicationContextFinder.getApplicationContext().getBean(SessionHolder.class);
        sessionHolder.put(session);

        session.getBasicRemote().sendText("Welcome " + sessionId);
    }

    @OnMessage
    public void message(String message, Session session)
    {
        try
        {
            //getRmsControllerLookup().processRequest(message, CommandSource.LOCAL);
        }
        catch (Exception e)
        {
            logger.error(e);
        }
    }

    @OnClose
    public void close(CloseReason closeReason, Session session)
    {
        String sessionId = session.getId();
        logger.info("Closed connection: " + sessionId + "(" + closeReason.getReasonPhrase() + ")");

        SessionHolder sessionHolder = ApplicationContextFinder.getApplicationContext().getBean(SessionHolder.class);
        sessionHolder.remove(sessionId);
    }

    private RmsControllerLookup getRmsControllerLookup()
    {
        if (rmsControllerLookup == null)
        {
            rmsControllerLookup = ApplicationContextFinder.getApplicationContext().getBean(RmsControllerLookup.class);
        }
        return rmsControllerLookup;
    }
}
