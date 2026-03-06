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

@Deprecated
//@ServerEndpoint(value = "/ws", configurator = SpringConfigurator.class)
@ServerEndpoint(value = "/ws")
public class WebSocketServerEndpoint
{
    Double                      randomNumber;

    //    @Autowired
    //    private SessionHolder       sessionHolder;

    //    @Autowired
    private RmsControllerLookup rmsControllerLookup;

    private static final Logger logger = LogManager.getLogger(WebSocketServerEndpoint.class);

    public WebSocketServerEndpoint()
    {
        randomNumber = Math.random() * 10000;
    }

    @OnOpen
    public void connect(Session session) throws IOException
    {
        String sessionId = session.getId();
        logger.info("New connection: " + sessionId);

        SessionHolder sessionHolder = ApplicationContextFinder.getApplicationContext().getBean(SessionHolder.class);
        sessionHolder.put(session);

        session.getBasicRemote().sendText("Welcome " + sessionId + "! random number :" + randomNumber);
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
