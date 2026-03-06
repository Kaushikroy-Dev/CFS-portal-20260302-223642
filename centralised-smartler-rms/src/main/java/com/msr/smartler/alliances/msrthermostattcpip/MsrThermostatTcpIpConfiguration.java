package com.msr.smartler.alliances.msrthermostattcpip;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "msr-thermostat-tcpip-configuration")
@XmlAccessorType(XmlAccessType.FIELD)
public class MsrThermostatTcpIpConfiguration
{

    @XmlElement(name = "switch-boards")
    private List<SwitchBoards>      switchBoards       = new ArrayList<>();

    @XmlElement(name = "thermostat-mappings")
    private List<ThermostatMapping> thermostatMappings = new ArrayList<>();

    public List<SwitchBoards> getSwitchBoards()
    {
        return switchBoards;
    }

    public List<ThermostatMapping> getThermostatMappings()
    {
        return thermostatMappings;
    }

    public static class SwitchBoards
    {
        @XmlElement(name = "board")
        List<ThermostatBoard> thermostatBoards = new ArrayList<ThermostatBoard>();

        public List<ThermostatBoard> getThermostatBoards()
        {
            return thermostatBoards;
        }
    }

    public static class ThermostatMapping
    {
        @XmlElement(name = "thermostat")
        List<Thermostat> thermostats = new ArrayList<>();

        public List<Thermostat> getThermostats()
        {
            return thermostats;
        }
    }

    public static class ThermostatBoard
    {
        @XmlAttribute(name = "id")
        private String Id;

        @XmlAttribute(name = "port")
        private String port;

        @XmlAttribute(name = "ip-address")
        private String ipAddress;

        @XmlAttribute(name = "keep-alive-enable")
        String         isKeepAliveEnable = "false";

        @XmlAttribute(name = "room")
        String         room;

        public String getId()
        {
            return Id;
        }

        public String getIpAddress()
        {
            return ipAddress;
        }

        public boolean isKeepAliveEnable()
        {
            return Boolean.parseBoolean(isKeepAliveEnable);
        }

        public String getRoom()
        {
            return room;
        }

        public String getPort()
        {
            return port;
        }

    }

    public static class Thermostat
    {
        @XmlAttribute(name = "id")
        private String         Id;

        @XmlAttribute(name = "address")
        private String         address;

        @XmlAttribute(name = "board-id")
        private String         boardId;

        @XmlAttribute(name = "min-temp")
        String                 minTemp;

        @XmlAttribute(name = "max-temp")
        String                 maxTemp;

        @XmlAttribute(name = "step")
        String                 step;

        @XmlElement(name = "temp-mode")
        private List<TempMode> tempModes = new ArrayList<MsrThermostatTcpIpConfiguration.TempMode>();

        public String getId()
        {
            return Id;
        }

        public String getAddress()
        {
            return address;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public String getMinTemp()
        {
            return minTemp;
        }

        public String getMaxTemp()
        {
            return maxTemp;
        }

        public String getStep()
        {
            return step;
        }

        public List<TempMode> getTempModes()
        {
            return tempModes;
        }

    }

    public static class TempMode
    {
        @XmlAttribute(name = "name")
        private String name;

        @XmlAttribute(name = "value")
        private String value;

        public String getName()
        {
            return name;
        }

        public String getValue()
        {
            return value;
        }

    }
}
