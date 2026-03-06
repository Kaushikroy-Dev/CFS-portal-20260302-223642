package com.msr.smartler.core.ws.cache;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.websocket.Session;

/**
 * class ConcurrentSessionHolder.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 03, 2016
 */

@Component("ConcurrentSessionHolder")
public class ConcurrentSessionHolder implements SessionHolder
{
	private Log log = LogFactory.getLog(ConcurrentSessionHolder.class);
	
	//private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<>();
	
	private final ConcurrentHashMap<Integer, ConcurrentHashMap<String, Session>>  roomToSessionMap = new ConcurrentHashMap<>();
	
	

	@Value("${smartler.ws.idle.timeout.mili:900000}")
	private Long IDLE_TIMEOUT_MILISECONDS;


    @Override
    public void put(Session session)
    {
        //sessions.put(session.getId(), session);
        
        Integer room = Integer.parseInt((String) session.getUserProperties().get("room")) ;
        String sessionId = session.getId();
        if(room != null)
        {
        	if(roomToSessionMap.containsKey(room))
            {
            	ConcurrentHashMap<String, Session> sessionsForRoom = roomToSessionMap.get(room);
            	if(sessionsForRoom.containsKey(sessionId))
            	{
            		try 
            		{
    					sessionsForRoom.remove(sessionId).close();
    				} 
            		catch (IOException e) 
            		{
    					log.warn(e.getMessage());
    				}
            		sessionsForRoom.put(sessionId,session);
            	}
            	else
            	{
            		sessionsForRoom.put(sessionId,session);
            	}
            	roomToSessionMap.put(room, sessionsForRoom);
            }
            else
            {
            	
            }
        }
        else
        {
        	log.warn("Not adding session as no room found for the session: " + sessionId);
        }
    }

    public void put(String id, Session session)
    {
    	session.setMaxIdleTimeout(IDLE_TIMEOUT_MILISECONDS);
//        if (sessions.contains(id))
//        {
//            try
//            {
//                sessions.remove(id).close();
//            }
//            catch (Exception e)
//            {
//                log.warn("Removing existing session against uuid " + id);
//            }
//        }
//        sessions.put(id, session);
        
        Integer room = Integer.parseInt((String) session.getUserProperties().get("room"));
        if(room != null)
        {
        	if(roomToSessionMap.containsKey(room))
            {
            	ConcurrentHashMap<String, Session> sessionsForRoom = roomToSessionMap.get(room);
            	if(sessionsForRoom.containsKey(id))
            	{
            		try 
            		{
    					sessionsForRoom.remove(id).close();
    				} 
            		catch (IOException e) 
            		{
            			log.warn(e.getMessage());
    				}
            		sessionsForRoom.put(id,session);
            	}
            	else
            	{
            		sessionsForRoom.put(id,session);
            	}
            	roomToSessionMap.put(room, sessionsForRoom);
            }
            else
            {
            	ConcurrentHashMap<String, Session> sessionsForRoom = new ConcurrentHashMap();
            	sessionsForRoom.put(id,session);
            	roomToSessionMap.put(room, sessionsForRoom);
            }
        }
        else
        {
        	log.warn("Not adding session as no room found for the session: " + id);
        }
        
    }

    @Override
    public Session remove(String sessionId)
    {
    	for(Integer room: roomToSessionMap.keySet())
    	{
    		if(roomToSessionMap.get(room).containsKey(sessionId))
    			return roomToSessionMap.get(room).remove(sessionId);
    	}
        return null;
    }

    @Override
    @Deprecated
    public void send(String data)
    {

//        boolean logFlag = true;
//        for (Session session : sessions.values())
//        {
//            if (session.isOpen())
//            {
//                try
//                {
//                    if (log.isDebugEnabled())
//                    {
//                        if (logFlag)
//                        {
//                            log.debug("User Response Send :" + data);
//                            log.debug("Session Ids:");
//                            logFlag = false;
//                        }
//                        log.debug(session.getId());
//                    }
//
//                    //session.getBasicRemote().sendText(data);
//                    session.getAsyncRemote().sendText(data);
//                }
//                catch (Exception e)
//                {
//                    log.error("Can't send data to session Id : " + session.getId(), e);
//                }
//            }
//        }
    }
    
    @Override
	public void sendToRoom(String data, Integer room) {
    	
    	boolean logFlag = true;
    	ConcurrentHashMap<String, Session> currentSessionsForRoom = roomToSessionMap.get(room);
    	if(currentSessionsForRoom != null)
    	{
    		log.debug("sendToRoom called for room=" +room+ ". Total Sessions for this room: " + currentSessionsForRoom.size());
    		for (String  sessionId : currentSessionsForRoom.keySet())
            {
                if (currentSessionsForRoom.get(sessionId).isOpen())
                {
                    try
                    {
                        if (log.isDebugEnabled())
                        {
                            if (logFlag)
                            {
                                log.debug("User Response Send :" + data+" room="+room);
                                log.debug("Session Ids: ");
                                logFlag = false;
                            }
                            log.debug(currentSessionsForRoom.get(sessionId).getId()+" room="+room);
                        }

                        //session.getBasicRemote().sendText(data);
                        currentSessionsForRoom.get(sessionId).getAsyncRemote().sendText(data);
                    }
                    catch (Exception e)
                    {
                        log.error("Can't send data to session Id : " + currentSessionsForRoom.get(sessionId).getId()+" room="+room, e);
                    }
                }
            }
    	}
    	else
    	{
    		log.debug("sendToRoom called for room=" +room+ ". Total Sessions for this room: currentSessionsForRoom is null");
    	}
    	
    	ConcurrentHashMap<String, Session> currentSessionsForProxyRoom = roomToSessionMap.get(Integer.valueOf(0));
    	if(currentSessionsForProxyRoom != null)
    	{
    		log.debug("sendToRoom called for proxy room");
    		for (String  sessionId : currentSessionsForProxyRoom.keySet())
            {
                if (currentSessionsForProxyRoom.get(sessionId).isOpen())
                {
                    try
                    {
                        if (log.isDebugEnabled())
                        {
                            if (logFlag)
                            {
                                log.debug("User Response Send :" + data);
                                log.debug("Session Ids:");
                                logFlag = false;
                            }
                            log.debug(currentSessionsForProxyRoom.get(sessionId).getId());
                        }

                        //session.getBasicRemote().sendText(data);
                        currentSessionsForProxyRoom.get(sessionId).getAsyncRemote().sendText(data);
                    }
                    catch (Exception e)
                    {
                        log.error("Can't send data to session Id : " + currentSessionsForProxyRoom.get(sessionId).getId(), e);
                    }
                }
            }
    	}
    	else
    	{
    		log.debug("sendToRoom called for proxy room. currentSessionsForProxyRoom is null");
    	}
	}

	@Override
    public void send(String data, Session session)
    {
        if (session.isOpen())
        {
            try
            {
                if (log.isDebugEnabled())
                {
                    log.debug("User Response Send :" + data);
                }
                //session.getBasicRemote().sendText(data);
                session.getAsyncRemote().sendText(data);
            }
            catch (Exception e)
            {
                log.error("Can't send data to session Id : " + session.getId(), e);
            }
        }

    }

    public void send(String data, String sessionId)
    {
    	for(Integer room: roomToSessionMap.keySet())
    	{
    		if(roomToSessionMap.get(room).containsKey(sessionId))
    		{
    			Session session = roomToSessionMap.get(room).get(sessionId);
    			if (session != null)
    	        {
    	            if (session.isOpen())
    	            {
    	                try
    	                {
    	                    if (log.isDebugEnabled())
    	                    {
    	                        log.debug("User Response Send :" + data);
    	                    }
    	                    //session.getBasicRemote().sendText(data);
    	                    session.getAsyncRemote().sendText(data);
    	                }
    	                catch (Exception e)
    	                {
    	                    log.error("Can't send data to session Id : " + session.getId(), e);
    	                }
    	            }
    	        }
    	        else
    	        {
    	            throw new IllegalArgumentException("Session id " + sessionId + " not available");
    	        }
    		}
    	}
    }

    @Override
    public void closeConnections()
    {
    	for(Integer room: roomToSessionMap.keySet())
    	{
    		for (Session session : roomToSessionMap.get(room).values())
            {
                if (session.isOpen())
                {
                    try
                    {
                        session.close();
                    }
                    catch (IOException ingore)
                    {
                    }
                }
            }
    	}
    	
        
    }
    
    @Scheduled(cron = "${smartler.ws.cleaner.schedular.cron:0 30 3 * * *}")
    public void cleanSchedular() {
    	
        log.info("Clean schedular executed");
        int count = 0;
        for(Integer room: roomToSessionMap.keySet())
    	{
        	for(String sessionId: roomToSessionMap.get(room).keySet())
        	{
        		Session session = roomToSessionMap.get(room).get(sessionId);
        		try 
				{
					log.info("closing session with id: " + session.getId());
					session.close();
					count++;
				} 
				catch (IOException e) 
				{
					log.error(e.getMessage());
				}
        	}
    	}
        roomToSessionMap.clear();
        log.info("Total Session closed: " + count);
    }
    
}