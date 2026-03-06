package com.msr.smartler.hub.ws;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.msr.smartler.core.beans.DashboardComponentConfiguration;
import com.msr.smartler.core.beans.ResponseMessageBean;
import com.msr.smartler.core.beans.ZenithMessageBean;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.utils.JaxbObjectFactory;
import com.msr.smartler.core.utils.JsonObjectFactory;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;
import com.msr.smartler.core.ws.cache.SessionHolder;
import com.msr.smartler.hub.beans.ZenithResponseMessageBean;
import com.msr.smartler.menu.MenuService;

import jakarta.annotation.PostConstruct;
import jakarta.websocket.ContainerProvider;
import jakarta.websocket.DeploymentException;
import jakarta.websocket.Session;
import jakarta.websocket.WebSocketContainer;

/**
 * class ZenithConnector.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Dec 15, 2016
 */

@Component
public class ZenithConnector
{
    private static final Logger             logger                = LogManager.getLogger(ZenithConnector.class);

    private static final String             CONFIG_FILE_NAME      = "config-dashboard-component.xml";

    private Date                            lastResponseFromHub   = null;
    //private Map<Integer, Date>          roomWiseLastResponseFromHub = new HashMap<>();

    private Session                         zenithWsSession       = null;
    //private Map<Integer, Session>       roomWiseZenithWsSession    = new HashMap<>();

    private Session                         proxyWsSession        = null;
    //private Map<Integer, Session>       roomWiseProxyWsSession    = new HashMap<>();

    @Value("${smartler.config.smarthub.connection.failed.threshold}")
    private Integer                         HUB_RECONNECT_THRESHOLD;

    @Value("${smartler.config.zenith.connectivity.ws}")
    private String                          ZENITH_CONNECT_URL;

    @Autowired
    private List<ZenithMessageListener>     zenithListeners       = new ArrayList<>();

    private List<String>                    allowedComponentTypes = new ArrayList<String>();

    private List<ZenithResponseMessageBean> prevMessageList       = new ArrayList<>();

    @Autowired
    private SessionHolder                   hhdSessionHolder;

    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String                          CONFIG_FILE_LOCATION;

    private static String                   SMARTLER_PROXY_CONNECT_URL;

    @Autowired
    MenuService                             menuService;

    @PostConstruct
    public void init()
    {
        try
        {
            DashboardComponentConfiguration config = JaxbObjectFactory.unmarshal(DashboardComponentConfiguration.class,
                    new File(CONFIG_FILE_LOCATION + CONFIG_FILE_NAME));

            SMARTLER_PROXY_CONNECT_URL = "ws://" + SmartlerPropertiesManager.getSmartlerIp()
                    + ":8002/smartler/_zenithProxyWs_/0/connect"; // 0 is the proxy room. Single proxy connection for all rooms

            for (DashboardComponentConfiguration.Component allowedComponentType : config.getComponentMappings()
                    .getComponentList())
            {
                allowedComponentTypes.add(allowedComponentType.getName());
            }
        }
        catch (MarshalUnmarshalException e)
        {
            logger.error(
                    "Unable to unmarshall DashboardComponentConfiguration " + CONFIG_FILE_LOCATION + CONFIG_FILE_NAME,
                    e);
        }

    }

    @Scheduled(fixedDelayString = "${smartler.config.smarthub.connection.check.interval}")
    private void hubConnect()
    {
        logger.info("Zenith hubConnect called");
        // if hub connectivity is not required then no need to execute the stuff
        if (!SmartlerPropertiesManager.isZenithConnectivityEnabled())
        {
            if (logger.isDebugEnabled())
            {
                logger.debug("Zenith ws connectivity is disabled.");
            }
            return;
        }

        if (lastResponseFromHub == null)
        {
            try
            {

                WebSocketContainer container = ContainerProvider.getWebSocketContainer();
                container.connectToServer(ZenithClientEndpoint.class, new URI(ZENITH_CONNECT_URL));
                logger.info("WS successfully connected with Zenith");

                // reinitiate proxy ws session in every zenith ws opening
                logger.info("Proceed to connect for proxy smarlter handhold ws");
                if (proxyWsSession != null)
                {
                    try
                    {
                        proxyWsSession.close();
                    }
                    catch (Exception ignore)
                    {
                    }
                    proxyWsSession = null;
                }

                container.connectToServer(ZenithProxyClientEndpoint.class, new URI(SMARTLER_PROXY_CONNECT_URL));
                logger.info("Proxy WS successfully connected.");
                notifyHubResponse();

            }
            catch (IOException | DeploymentException | URISyntaxException e)
            {
                if (logger.isDebugEnabled())
                {
                    logger.debug("WS unable to connect Zenith", e);
                }
                else
                {
                    logger.warn("WS unable to connect Zenith");
                }

            }

            return;
        }
        else if (proxyWsSession == null)
        {
            logger.debug("proxyWsSession is null. Reopening proxy connection");
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            try
            {
                container.connectToServer(ZenithProxyClientEndpoint.class, new URI(SMARTLER_PROXY_CONNECT_URL));
            }
            catch (DeploymentException | IOException | URISyntaxException e)
            {
                logger.error(e.getMessage(), e);
            }
            logger.info("Proxy WS successfully connected again.");
            //notifyHubResponse();
            //return;
        }

        long diff = (System.currentTimeMillis() - lastResponseFromHub.getTime()) / 1000;
        if (diff > HUB_RECONNECT_THRESHOLD)
        {
            logger.warn("Zenith not responding. Trying to reconnect WS");
            closeWebSocket();
            return;
        }

        try
        {
            logger.info("Zenith WS connection is OK. Last response received on :" + lastResponseFromHub);
            zenithWsSession.getAsyncRemote().sendText("KEEP-ALIVE");
        }
        catch (Exception e)
        {
            logger.warn("Zenith not responding. Trying to reconnect ws");
            lastResponseFromHub = null;
        }

    }

    public void notifyHubResponse()
    {
        lastResponseFromHub = new Date();
    }

    public void cachedWebSocket(Session sessionHolder)
    {
        this.zenithWsSession = sessionHolder;
    }

    //    public void cachedWebSocketForRoom(Session sessionHolder, Integer room)
    //    {
    //        //this.zenithWsSession = sessionHolder;
    //        roomWiseZenithWsSession.put(room, sessionHolder);
    //    }

    public void closeWebSocket()
    {
        try
        {
            if (zenithWsSession != null)
            {
                zenithWsSession.close();
            }
        }
        catch (Exception ignore)
        {
        }
        zenithWsSession = null;
        lastResponseFromHub = null;

    }

    public void setProxyWsSession(Session proxyWsSession)
    {
        this.proxyWsSession = proxyWsSession;
    }

    public void notifyFeedback(String message)
    {
        logger.debug("notify Feedback Called ");

//        logger.info(" previous list " + prevMessageList);
        if (zenithWsSession != null)
        {
            if (message.toLowerCase().startsWith("welcome"))
            {
                logger.debug("ignoring initial welcome message : " + message);
                return;
            }
            List<ZenithResponseMessageBean> retList = new ArrayList<ZenithResponseMessageBean>();
            try
            {
                ZenithResponseMessageBean[] list = JsonObjectFactory.unmarshal(ZenithResponseMessageBean[].class,
                        message);
                for (ZenithResponseMessageBean sourceResp : list)
                {
                    String componentType = sourceResp.getComp();
                    if (allowedComponentTypes.contains(componentType))
                    {
                        retList.add(sourceResp);
                    }
                }
                if (isMessageChanged(retList))
                {
                    String jsonString = JsonObjectFactory.marshal(retList);
                    logger.debug("======= Response send to zenith via WS  " + jsonString);
                    zenithWsSession.getAsyncRemote().sendText(jsonString);
                    updatePreviousMessageList(retList);
                    //                    prevMessageList = retList;
                }
                else
                {
                    logger.debug("Same Respone so ignoring posting to zenith");
                }
            }
            catch (MarshalUnmarshalException e)
            {
                logger.error("Error in marchalling / unmarshalling feedback message " + message, e);
            }
        }
        else
        {
            logger.warn("unable to send zenith data due to unavalability of zenithWsSession");
        }

    }

    private void updatePreviousMessageList(List<ZenithResponseMessageBean> retList)
    {
        for (ZenithResponseMessageBean currMessage : retList)
        {
            boolean isMatchFound = false;
            for (ZenithResponseMessageBean prevMessage : prevMessageList)
            {
                if (prevMessage.getComp().equals(currMessage.getComp())
                        && prevMessage.getId().equals(currMessage.getId()))
                {
                    prevMessage.setStatus(currMessage.getStatus());
                    prevMessage.setVal(currMessage.getVal());
                    prevMessage.setRoomTemp(currMessage.getRoomTemp());
                    prevMessage.setActuatorValue(currMessage.getActuatorValue());
                    prevMessage.setRoom(currMessage.getRoom());
                    isMatchFound = true;
                    break;
                }
            }
            if (!isMatchFound)
            {
                prevMessageList.add(currMessage);
            }
        }
    }

    private boolean isMessageChanged(List<ZenithResponseMessageBean> curMessageList)
    {
                if ((CollectionUtils.isEmpty(prevMessageList) && !CollectionUtils.isEmpty(curMessageList)))
                //                || (prevMessageList.size() != curMessageList.size()))
                {
                    logger.debug("Size of prev mesage " + prevMessageList.size() + " and size of current message : "
                            + curMessageList.size());
                    return true;
                }

        for (ZenithResponseMessageBean curResp : curMessageList)
        {
            String curComp = curResp.getComp();
            String curId = curResp.getId();
            String curStatus = curResp.getStatus();
            String curVal = curResp.getVal();
            String curRoomTemp = curResp.getRoomTemp();
            String curActuator = curResp.getActuatorValue();
            boolean matchFound = false;
            for (ZenithResponseMessageBean prevResp : prevMessageList)
            {
                String prevComp = prevResp.getComp();
                String prevId = prevResp.getId();
                String prevStatus = prevResp.getStatus();
                String prevVal = prevResp.getVal();
                String prevRoomTemp = prevResp.getRoomTemp();
                String prevActuatorValue = prevResp.getActuatorValue();

                if (curComp.equals(prevComp) && curId.equals(prevId))
                {
                    matchFound = true;
//                    logger.info("===  current res " + curResp);
//                    logger.info("===  prev res " + prevResp);
                    if ((curStatus != null && !curStatus.equals(prevStatus))
                            || (curVal != null && !curVal.equals(prevVal))
                            || (prevVal != null && !prevVal.equals(curVal))
                            || (curActuator != null && !prevActuatorValue.equals(curActuator))
                            || (curRoomTemp != null && !prevRoomTemp.equals(curRoomTemp)))
                    {
                        logger.debug("Mismatch found for ID : " + curId + " prev Sataus : " + prevStatus + " prev Val "
                                + prevVal + " curr status : " + curStatus + " current val : " + curVal);
                        return true;
                    }
                    break;
                }
            }
            if (!matchFound)
            {
                return true;
            }
        }
        return false;
    }

    public void notifyZenithMessageForRoom(ZenithMessageBean msgBean, Integer room)
    {

        // we are broadcasting all Zenith messages to the registered listeners
        // respective listeners will decide what message they will process and how
        for (ZenithMessageListener zenithListener : zenithListeners)
        {
            zenithListener.processZenithMessageForRoom(msgBean, room);
        }

        //we are broadcasting Checkin - Checkout in for to all HHDs
        broadcastCheckinStatusToAllHhdsForRoom(msgBean, room);
    }

    public void sendFirstStatusToZenith()
    {
        logger.debug("From sendFirstStatusToZenith() prevMessageList :: " + prevMessageList);
        if (!CollectionUtils.isEmpty(prevMessageList))
        {
            String jsonString;
            try
            {
                jsonString = JsonObjectFactory.marshal(prevMessageList);
                zenithWsSession.getAsyncRemote().sendText(jsonString);
            }
            catch (MarshalUnmarshalException e)
            {
                logger.error("Error in marshalling previous message list", e);
            }
        }
    }

    //    private void broadcastCheckinStatusToAllHhds(ZenithMessageBean msgBean)
    //    {
    //        String zenithOperation = msgBean.getOperation();
    //        if("checkOut".equalsIgnoreCase(zenithOperation) || "checkIn".equalsIgnoreCase(zenithOperation))
    //        {
    //            List<ResponseMessageBean> list = new ArrayList<ResponseMessageBean>();
    //            ResponseMessageBean respMsgBean = new ResponseMessageBean("CHECK_IN_OUT", "CHECK_IN_OUT", zenithOperation);
    //            list.add(respMsgBean);
    //            
    //            try
    //            {
    //                String jsonString = JsonObjectFactory.marshal(list);
    //                hhdSessionHolder.send(jsonString);
    //            }
    //            catch (MarshalUnmarshalException e)
    //            {
    //                logger.error("Can't Unmarshal Zenith Message Bean Objects.", e);
    //            }            
    //        }
    //    }

    private void broadcastCheckinStatusToAllHhdsForRoom(ZenithMessageBean msgBean, Integer room)
    {
        String zenithOperation = msgBean.getOperation();
        if ("checkOut".equalsIgnoreCase(zenithOperation) || "checkIn".equalsIgnoreCase(zenithOperation))
        {
            List<ResponseMessageBean> list = new ArrayList<ResponseMessageBean>();
            ResponseMessageBean respMsgBean = new ResponseMessageBean("CHECK_IN_OUT", "CHECK_IN_OUT", zenithOperation);

            respMsgBean.setRoom(room);
            list.add(respMsgBean);

            try
            {
                String jsonString = JsonObjectFactory.marshal(list);
                hhdSessionHolder.sendToRoom(jsonString, room);
            }
            catch (MarshalUnmarshalException e)
            {
                logger.error("Can't Unmarshal Zenith Message Bean Objects.", e);
            }
        }
    }

}
