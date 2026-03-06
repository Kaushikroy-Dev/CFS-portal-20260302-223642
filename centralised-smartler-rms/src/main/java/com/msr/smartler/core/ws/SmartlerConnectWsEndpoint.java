package com.msr.smartler.core.ws;

import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.core.ApplicationContextFinder;
import com.msr.smartler.core.CommandSource;
import com.msr.smartler.core.ws.cache.SessionHolder;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

/**
 * class SmartlerConnectWsEndpoint.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Apr 17, 2017
 */

@ServerEndpoint(value = "/smartler/{deviceId}/{room}/connect")
public class SmartlerConnectWsEndpoint
{

    private RmsControllerLookup rmsControllerLookup;

    private static final Logger logger = LogManager.getLogger(SmartlerConnectWsEndpoint.class);

    @OnOpen
    public void connect(Session session, @PathParam("deviceId")
    String deviceUuid, @PathParam("room")
    String room) throws IOException
    {
        String sessionId = session.getId();
        logger.info("New connection for Device Id" + deviceUuid + " Session Id : " + sessionId + " room=" + room);
        if (room != null)
        {
            logger.info(" room number set to session  room=" + room);
            session.getUserProperties().put("room", room);
        }

        SessionHolder sessionHolder = ApplicationContextFinder.getApplicationContext().getBean(SessionHolder.class);
        sessionHolder.put(deviceUuid, session);

        session.getAsyncRemote().sendText("Welcome " + deviceUuid);
    }

    @OnMessage
    public void message(String message, Session session, @PathParam("deviceId")
    String deviceUuid, @PathParam("room")
    String room)
    {
        try
        {
            logger.info("Message recieved  " + message + " Session Id : " + deviceUuid + " room=" + room);

            if (session.getUserProperties().containsKey("room"))
            {
                room = (String) session.getUserProperties().get("room");
                logger.info("Extracted Room from session: " + room);
            }
            else
            {
                logger.warn("No Room Found in Session");
            }

            getRmsControllerLookup().processRequest(message, CommandSource.LOCAL, Integer.parseInt(room));
        }
        catch (Exception e)
        {
            logger.error(e);
        }
    }

    @OnClose
    public void close(CloseReason closeReason, Session session, @PathParam("deviceId")
    String deviceUuid, @PathParam("room")
    String room)
    {
        logger.info("Closed connection: " + deviceUuid + " room=" + room + "(" + closeReason.getReasonPhrase() + ")");

        SessionHolder sessionHolder = ApplicationContextFinder.getApplicationContext().getBean(SessionHolder.class);
        sessionHolder.remove(deviceUuid);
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
