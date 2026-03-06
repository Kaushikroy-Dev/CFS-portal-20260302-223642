package com.msr.smartler.core.beans;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.msr.smartler.core.SmartlerReportingAgent;

public class ConnectionStatus implements Serializable
{
    private String           controllerName;

    private List<Connection> connections = new ArrayList<>();

    public ConnectionStatus()
    {

    }

    public ConnectionStatus(String controllerName)
    {
        this.controllerName = controllerName;
    }

    public void addConnection(Connection connection)
    {
        connections.add(connection);
    }

    public void addConnections(List<Connection> connections)
    {
        this.connections.addAll(connections);
    }

    public String getControllerName()
    {
        return controllerName;
    }

    public List<Connection> getConnections()
    {
        return connections;
    }

    @Override
    public String toString()
    {
        return "ConnectionStatus [controllerName=" + controllerName + ", connections=" + connections + "]";
    }

//    public static class ConnectionWrapper extends Connection
//    {
//        private String name;
//
//        public ConnectionWrapper(String name)
//        {
//            super();
//            this.name = name;
//        }
//
//        public ConnectionWrapper(String id, Boolean status, Integer room, String name)
//        {
//            super(id, status, room);
//            this.name = name;
//        }
//
//        public ConnectionWrapper()
//        {
//
//        }
//
//        public String getName()
//        {
//            return name;
//        }
//
//        public void setName(String name)
//        {
//            this.name = name;
//        }
//
//        @Override
//        public String toString()
//        {
//            return "ConnectionWrapper [name=" + name + "]";
//        }
//
//    }

    public static class Connection
    {
        public Connection()
        {

        }

        public Connection(String id, Boolean status)
        {
            this.id = id;
            this.status = status;
        }

        public Connection(String id, Boolean status, Integer room,String name)
        {
            this.id = id;
            this.status = status;
            this.room = room;
        }

        private String  id;

        private Boolean status;

        private Integer room;
        
        @JsonIgnore
        private String name = SmartlerReportingAgent.DEFAULT_CONTROLLER_IP_NAME;

        public String getId()
        {
            return id;
        }

        public Boolean getStatus()
        {
            return status;
        }

        public Integer getRoom()
        {
            return room;
        }

        public void setRoom(Integer room)
        {
            this.room = room;
        }
        
        

        public String getName()
        {
            return name;
        }

        public void setName(String name)
        {
            this.name = name;
        }

        @Override
        public String toString()
        {
            return "Connection [id=" + id + ", status=" + status + ", room=" + room + ", name=" + name + "]";
        }

        
    }
}
