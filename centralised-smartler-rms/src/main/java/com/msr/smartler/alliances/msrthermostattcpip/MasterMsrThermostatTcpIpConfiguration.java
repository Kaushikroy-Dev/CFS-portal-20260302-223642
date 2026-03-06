package com.msr.smartler.alliances.msrthermostattcpip;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAttribute;

public class MasterMsrThermostatTcpIpConfiguration
{

    private List<SwitchBoards>      switchBoards       = new ArrayList<>();

    private List<ThermostatMapping> thermostatMappings = new ArrayList<>();

    public List<SwitchBoards> getSwitchBoards()
    {
        return switchBoards;
    }

    public void setSwitchBoards(List<SwitchBoards> switchBoards)
    {
        this.switchBoards = switchBoards;
    }

    public List<ThermostatMapping> getThermostatMappings()
    {
        return thermostatMappings;
    }

    public void setThermostatMappings(List<ThermostatMapping> thermostatMappings)
    {
        this.thermostatMappings = thermostatMappings;
    }

    @Override
    public String toString()
    {
        return "MasterMsrThermostatTcpIpConfiguration [ switchBoards=" + switchBoards + ", thermostatMappings="
                + thermostatMappings + "]";
    }

    public static class SwitchBoards
    {

        List<ThermostatBoard> thermostatBoards = new ArrayList<ThermostatBoard>();

        public List<ThermostatBoard> getThermostatBoards()
        {
            return thermostatBoards;
        }

        public void setThermostatBoards(List<ThermostatBoard> thermostatBoards)
        {
            this.thermostatBoards = thermostatBoards;
        }

        @Override
        public String toString()
        {
            return "SwitchBoards [thermostatBoards=" + thermostatBoards + "]";
        }

    }

    public static class ThermostatMapping
    {

        List<Thermostat> thermostats = new ArrayList<>();

        public List<Thermostat> getThermostats()
        {
            return thermostats;
        }

        public void setThermostats(List<Thermostat> thermostats)
        {
            this.thermostats = thermostats;
        }

        @Override
        public String toString()
        {
            return "ThermostatMapping [thermostats=" + thermostats + "]";
        }

    }

    public static class ThermostatBoard
    {

        private String Id;

        private String ipAddress;

        boolean        isKeepAliveEnable = false;

        String         room;

        private String port;

        public String getId()
        {
            return Id;
        }

        public void setId(String id)
        {
            Id = id;
        }

        public String getIpAddress()
        {
            return ipAddress;
        }

        public void setIpAddress(String ipAddress)
        {
            this.ipAddress = ipAddress;
        }

        public boolean getIsKeepAliveEnable()
        {
            return isKeepAliveEnable;
        }

        public void setIsKeepAliveEnable(boolean isKeepAliveEnable)
        {
            this.isKeepAliveEnable = isKeepAliveEnable;
        }

        public String getRoom()
        {
            return room;
        }

        public void setRoom(String room)
        {
            this.room = room;
        }

        public String getPort()
        {
            return port;
        }

        public void setPort(String port)
        {
            this.port = port;
        }

        @Override
        public String toString()
        {
            return "ThermostatBoard [Id=" + Id + ", ipAddress=" + ipAddress + ", isKeepAliveEnable=" + isKeepAliveEnable
                    + ", room=" + room + ", port=" + port + "]";
        }

    }

    public static class Thermostat
    {

        private String         Id;

        private String         address;

        private String         boardId;

        private String         minTemp;

        private String         maxTemp;

        private String         step;

        private List<TempMode> tempModes = new ArrayList<TempMode>();

        public String getId()
        {
            return Id;
        }

        public void setId(String id)
        {
            Id = id;
        }

        public String getAddress()
        {
            return address;
        }

        public void setAddress(String address)
        {
            this.address = address;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public void setBoardId(String boardId)
        {
            this.boardId = boardId;
        }

        public String getMinTemp()
        {
            return minTemp;
        }

        public void setMinTemp(String minTemp)
        {
            this.minTemp = minTemp;
        }

        public String getMaxTemp()
        {
            return maxTemp;
        }

        public void setMaxTemp(String maxTemp)
        {
            this.maxTemp = maxTemp;
        }

        public String getStep()
        {
            return step;
        }

        public void setStep(String step)
        {
            this.step = step;
        }

        public List<TempMode> getTempModes()
        {
            return tempModes;
        }

        public void setTempModes(List<TempMode> tempModes)
        {
            this.tempModes = tempModes;
        }

        @Override
        public String toString()
        {
            return "Thermostat [Id=" + Id + ", address=" + address + ", boardId=" + boardId + ", minTemp=" + minTemp
                    + ", maxTemp=" + maxTemp + ", step=" + step + ", tempModes=" + tempModes + "]";
        }

    }

    public static class TempMode
    {

        private String name;

        private String value;

        public void setName(String name)
        {
            this.name = name;
        }

        public void setValue(String value)
        {
            this.value = value;
        }

        public String getName()
        {
            return name;
        }

        public String getValue()
        {
            return value;
        }

        @Override
        public String toString()
        {
            return "TempMode [name=" + name + ", value=" + value + "]";
        }

    }
}
