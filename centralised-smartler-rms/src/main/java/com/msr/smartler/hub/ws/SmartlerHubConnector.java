package com.msr.smartler.hub.ws;

import static com.msr.smartler.core.utils.SmartlerPropertiesManager.getHubRegistrationId;
import static com.msr.smartler.core.utils.SmartlerPropertiesManager.isHubConnectivityEnabled;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.text.MessageFormat;
import java.util.Date;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.msr.smartler.core.ws.cache.SessionHolder;

import jakarta.websocket.ContainerProvider;
import jakarta.websocket.DeploymentException;
import jakarta.websocket.Session;
import jakarta.websocket.WebSocketContainer;

/**
 * class SmartlerHubConnector.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Dec 15, 2016
 */

@Component
public class SmartlerHubConnector
{
    public static final String  HUB_SESSION_ID      = "_SmartlerHubClientEndpoint_";

    private static final Logger logger              = LogManager.getLogger(SmartlerHubConnector.class);

    private Date                lastResponseFromHub = null;

    @Autowired
    private SessionHolder       sessionHolder;

    @Autowired
    private Environment         env;

    @Value("${smartler.config.smarthub.connection.failed.threshold}")
    private Integer             HUB_RECONNECT_THRESHOLD;

    @Value("${smartler.config.smarthub.hub.connectivity.url}")
    private String              HUB_CONNECT_URL;

    @Value("${smartler.config.smarthub.ip}")
    private String              HUB_IP_ADDRESS;

    @Value("${smartler.config.smarthub.port}")
    private String              HUB_PORT;

    @Scheduled(fixedDelayString = "${smartler.config.smarthub.connection.check.interval}")
    private void hubConnect()
    {
    	
    	logger.info("Ecoadapter hubConnect called");
        // if hub connectivity is not required then no need to execute the stuff
        if (!isHubConnectivityEnabled())
        {
            if (logger.isDebugEnabled())
            {
                logger.debug("SmartHub(Echoadapter) connectivity is disabled.");
            }
            return;
        }

        if (lastResponseFromHub == null)
        {
            try
            {
                WebSocketContainer container = ContainerProvider.getWebSocketContainer();
                String url = MessageFormat.format(HUB_CONNECT_URL, getHubRegistrationId());
                //logger.debug("******************  Websoket URL : " + url + "**********************************" );
                Integer port = Integer.parseInt(HUB_PORT);
                InetSocketAddress address = new InetSocketAddress(HUB_IP_ADDRESS, port);

                boolean isReachable = address.getAddress().isReachable(5000);

                container.connectToServer(SmartlerHubClientEndpoint.class, new URI(url));
                logger.info("Successfully connected to Ecoadapter");

            }
            catch (IOException | DeploymentException | URISyntaxException e)
            {
                if (logger.isDebugEnabled())
                {
                    logger.debug("Unable to connect Smartler Hub", e);
                }
                else
                {
                    logger.warn("Unable to connect Smartler Hub");
                }

            }
            return;
        }

        long diff = (System.currentTimeMillis() - lastResponseFromHub.getTime()) / 1000;
        if (diff > HUB_RECONNECT_THRESHOLD)
        {
            logger.warn("Smartler Hub(Echoadapter) not responding. Trying to reconnect");
            Session session = sessionHolder.remove(HUB_SESSION_ID);

            try
            {
                if (session != null)
                {
                    session.close();
                }
            }
            catch (Exception ignore)
            {
            }

            lastResponseFromHub = null;
            return;
        }

        try
        {
            logger.info("Smartler Hub(Echoadapter) connection is OK. Last response received on :" + lastResponseFromHub);
            sessionHolder.send("KEEP-ALIVE", HUB_SESSION_ID);
        }
        catch (Exception e)
        {
            logger.warn("Smartler Hub(Echoadapter) not responding. Trying to reconnect");
            lastResponseFromHub = null;
        }

    }

    public void notifyHubResponse()
    {
        lastResponseFromHub = new Date();
    }

}
