package com.msr.smartler.core.ws.cache;

import jakarta.websocket.Session;

/**
 * class SessionHolder.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 03, 2016
 * 
 * Stores WebSocket Sessions.
 */

public interface SessionHolder
{
    public void put(Session session);

    public void put(String id, Session session);

    public Session remove(String sessionId);

    @Deprecated
    public void send(String data);

    public void send(String data, Session session);

    public void send(String data, String sessionId);
    
    public void sendToRoom(String data, Integer room);

    public void closeConnections();
}
