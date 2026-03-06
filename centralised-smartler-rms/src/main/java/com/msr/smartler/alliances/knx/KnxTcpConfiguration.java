package com.msr.smartler.alliances.knx;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * class KnxTcpConfiguration.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 7, 2016
 */

@XmlRootElement(name = "knx-tcp-configuration")
@XmlAccessorType(XmlAccessType.FIELD)
public class KnxTcpConfiguration
{
    @XmlAttribute(name = "controller-id")
    private String             controllerId;

    @XmlElement(name = "server-ip")
    private String             serverIp;

    @XmlElement(name = "local-bind-ip")
    private String             localBindIp;

    @XmlElement(name = "port")
    private Integer            port;

    @XmlElementWrapper(name = "light-mappings")
    @XmlElement(name = "light")
    private List<Light>        lights        = new ArrayList<Light>();

    @XmlElementWrapper(name = "drape-mappings")
    @XmlElement(name = "drape")
    private List<Drape>        drapes        = new ArrayList<Drape>();

    @XmlElement(name = "door-mappings")
    private DoorMappings       doorMappings;

    @XmlElementWrapper(name = "ac-coolmaster-mappings")
    @XmlElement(name = "coolmaster")
    private List<AcCoolMaster> coolmasterAcs = new ArrayList<AcCoolMaster>();

    @XmlElementWrapper(name = "thermostat-mappings")
    @XmlElement(name = "thermostat")
    private List<Thermostat>   thermostats   = new ArrayList<Thermostat>();

    @XmlElementWrapper(name = "scene-mappings")
    @XmlElement(name = "scene")
    private List<Scene>        scenes        = new ArrayList<Scene>();

    @XmlElementWrapper(name = "service-mappings")
    @XmlElement(name = "service")
    private List<Service>      services      = new ArrayList<Service>();

    @XmlElement(name = "key-card-mapping")
    private KeyCardMapping     keyCardMapping;

    @XmlElementWrapper(name = "ceiling-fan-mappings")
    @XmlElement(name = "ceiling-fan")
    private List<CeilingFan>   ceilingFanMappings;

    @XmlElementWrapper(name = "panic-alarm-mappings")
    @XmlElement(name = "panic-alarm")
    private List<PanicAlarm>   panicAlarms;

    public String getServerIp()
    {
        return serverIp;
    }

    public String getLocalBindIp()
    {
        return localBindIp;
    }

    public Integer getPort()
    {
        return port;
    }

    public List<Light> getLightMappings()
    {
        return lights;
    }

    public List<Drape> getDrapeMappings()
    {
        return drapes;
    }

    public DoorMappings getDoorMappings()
    {
        return doorMappings;
    }

    public List<AcCoolMaster> getAcCoolMasterMappings()
    {
        return coolmasterAcs;
    }

    public List<Thermostat> getThermostatMappings()
    {
        return thermostats;
    }

    public List<Scene> getSceneMappings()
    {
        return scenes;
    }

    public String getControllerId()
    {
        return controllerId;
    }

    public List<Service> getServiceMappings()
    {
        return services;
    }

    public KeyCardMapping getKeyCardMapping()
    {
        return keyCardMapping;
    }

    public List<CeilingFan> getCeilingFanMappings()
    {
        return ceilingFanMappings;
    }

    public List<PanicAlarm> getPanicAlarms()
    {
        return panicAlarms;
    }

    public static class Light
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "switch-address")
        String switchAddress;

        @XmlAttribute(name = "switch-feedback-address")
        String switchFeedbackAddress;

        @XmlAttribute(name = "dimming-address")
        String dimmingAddress;

        @XmlAttribute(name = "dimming-feedback-address")
        String dimmingFeedbackAddress;

        public String getId()
        {
            return id;
        }

        public String getSwitchAddress()
        {
            return switchAddress;
        }

        public String getSwitchFeedbackAddress()
        {
            return switchFeedbackAddress;
        }

        public String getDimmingAddress()
        {
            return dimmingAddress;
        }

        public String getDimmingFeedbackAddress()
        {
            return dimmingFeedbackAddress;
        }

    }

    public static class DoorMappings
    {
        @XmlAttribute(name = "lock-interval-sec")
        String     lockIntervalSec;

        @XmlElement(name = "door")
        List<Door> doors = new ArrayList<Door>();

        public String getLockIntervalSec()
        {
            return lockIntervalSec;
        }

        public List<Door> getDoors()
        {
            return doors;
        }

    }

    public static class Drape
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "open-close-address")
        String openCloseAddress;

        @XmlAttribute(name = "stop-address")
        String stopAddress;

        public String getId()
        {
            return id;
        }

        public String getOpenCloseAddress()
        {
            return openCloseAddress;
        }

        public String getStopAddress()
        {
            return stopAddress;
        }

    }

    public static class Door
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "switch-address")
        String switchAddress;

        public String getId()
        {
            return id;
        }

        public String getSwitchAddress()
        {
            return switchAddress;
        }
    }

    public static class AcCoolMaster
    {
        @XmlAttribute(name = "id")
        private String  id;

        private String  onOffAddress;

        @XmlAttribute(name = "id")
        private String  onOffFeedbackAddress;

        @XmlAttribute(name = "id")
        private String  tempSettingAddress;

        @XmlAttribute(name = "id")
        private String  tempSettingFeedbackAddress;

        @XmlAttribute(name = "default-temp")
        private Integer defaultTemp;

        public String getOnOffAddress()
        {
            return onOffAddress;
        }

        public String getOnOffFeedbackAddress()
        {
            return onOffFeedbackAddress;
        }

        public String getTempSettingAddress()
        {
            return tempSettingAddress;
        }

        public String getTempSettingFeedbackAddress()
        {
            return tempSettingFeedbackAddress;
        }

        public String getId()
        {
            return id;
        }

        public Integer getDefaultTemp()
        {
            return defaultTemp;
        }
    }

    public static class Thermostat
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "on-off-address")
        String onOffAddress;

        @XmlAttribute(name = "fan-low-address")
        String fanLowAddress;

        @XmlAttribute(name = "fan-mid-address")
        String fanMidAddress;

        @XmlAttribute(name = "fan-high-address")
        String fanHighAddress;

        @XmlAttribute(name = "fan-initial-feedback-address")
        String fanInitialFeedBackAddress;

        @XmlAttribute(name = "fan-feedback-address")
        String fanFeedBackAddress;

        @XmlAttribute(name = "default-fan-speed")
        String defaultFanSpeed;

        @XmlAttribute(name = "temp-address")
        String tempAddress;

        @XmlAttribute(name = "temp-feedback-address")
        String tempFeedBackAddress;

        @XmlAttribute(name = "heat-cool-address")
        String heatCoolAddress;

        @XmlAttribute(name = "heat-feedback-address")
        String heatFeedBackAddress;

        @XmlAttribute(name = "cool-feedback-address")
        String coolFeedBackAddress;

        @XmlAttribute(name = "temp-change-step")
        String tempChangeStep;

        @XmlAttribute(name = "fan-speed-low-value")
        String fanSpeedLowValue;

        @XmlAttribute(name = "fan-speed-mid-value")
        String fanSpeedMidValue;

        @XmlAttribute(name = "fan-speed-high-value")
        String fanSpeedHighValue;

        public String getId()
        {
            return id;
        }

        public String getOnOffAddress()
        {
            return onOffAddress;
        }

        public String getFanLowAddress()
        {
            return fanLowAddress;
        }

        public String getFanMidAddress()
        {
            return fanMidAddress;
        }

        public String getFanHighAddress()
        {
            return fanHighAddress;
        }

        public String getFanInitialFeedBackAddress()
        {
            return fanInitialFeedBackAddress;
        }

        public String getFanFeedBackAddress()
        {
            return fanFeedBackAddress;
        }

        public String getDefaultFanSpeed()
        {
            return defaultFanSpeed;
        }

        public String getTempAddress()
        {
            return tempAddress;
        }

        public String getTempFeedBackAddress()
        {
            return tempFeedBackAddress;
        }

        public String getHeatCoolAddress()
        {
            return heatCoolAddress;
        }

        public String getHeatFeedBackAddress()
        {
            return heatFeedBackAddress;
        }

        public String getCoolFeedBackAddress()
        {
            return coolFeedBackAddress;
        }

        public String getTempChangeStep()
        {
            return tempChangeStep != null ? tempChangeStep : "1";
        }

        public String getFanSpeedLowValue()
        {
            return fanSpeedLowValue != null ? fanSpeedLowValue : null;
        }

        public String getFanSpeedMidValue()
        {
            return fanSpeedMidValue != null ? fanSpeedMidValue : null;
        }

        public String getFanSpeedHighValue()
        {
            return fanSpeedHighValue != null ? fanSpeedHighValue : null;
        }

    }

    public static class Scene
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "switch-address")
        String switchAddress;

        public String getId()
        {
            return id;
        }

        public String getSwitchAddress()
        {
            return switchAddress;
        }

    }

    public static class Service
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "switch-address")
        String switchAddress;

        @XmlAttribute(name = "switch-feedback-address")
        String switchFeedbackAddress;

        @XmlAttribute(name = "ignorebell-blinking-counter")
        String ignoreBellBlinkingCounter;

        @XmlAttribute(name = "ignorebell-blinking-in-millisec")
        String ignorebellBlinkingInillisec;

        public String getId()
        {
            return id;
        }

        public String getSwitchAddress()
        {
            return switchAddress;
        }

        public String getSwitchFeedbackAddress()
        {
            return switchFeedbackAddress;
        }

        public String getIgnoreBellBlinkingCounter()
        {
            return ignoreBellBlinkingCounter;
        }

        public String getIgnorebellBlinkingInillisec()
        {
            return ignorebellBlinkingInillisec;
        }
    }

    public static class CeilingFan
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "switch-address")
        String switchAddress;

        @XmlAttribute(name = "switch-feedback-address")
        String switchFeedbackAddress;

        @XmlAttribute(name = "speed-set-address")
        String speedSetAddress;

        @XmlAttribute(name = "speed-feedback-address")
        String speedFeedbackAddress;

        public String getId()
        {
            return id;
        }

        public String getSwitchAddress()
        {
            return switchAddress;
        }

        public String getSwitchFeedbackAddress()
        {
            return switchFeedbackAddress;
        }

        public String getSpeedSetAddress()
        {
            return speedSetAddress;
        }

        public String getSpeedFeedbackAddress()
        {
            return speedFeedbackAddress;
        }
    }

    public static class KeyCardMapping
    {
        @XmlAttribute(name = "id")
        String        id;

        @XmlAttribute(name = "switch-feedback-address")
        String        switchFeedbackAddress;

        @XmlElement(name = "key-card")
        List<KeyCard> keyCards = new ArrayList<KeyCard>();

        public String getId()
        {
            return id;
        }

        public String getSwitchFeedbackAddress()
        {
            return switchFeedbackAddress;
        }

        public List<KeyCard> getKeyCards()
        {
            return keyCards;
        }

    }

    public static class KeyCard
    {
        @XmlAttribute(name = "operation")
        String               operation;

        @XmlElement(name = "multi-operation")
        List<MultiOperation> multiOperations = new ArrayList<MultiOperation>();

        public String getOperation()
        {
            return operation;
        }

        public List<MultiOperation> getMultiOperations()
        {
            return multiOperations;
        }

    }

    public static class MultiOperation
    {
        @XmlAttribute(name = "id")
        String multiOptId;

        public String getMultiOptId()
        {
            return multiOptId;
        }
    }

    public static class PanicAlarm
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "switch-address")
        String switchAddress;

        @XmlAttribute(name = "switch-feedback-address")
        String switchFeedbackAddress;

        public String getId()
        {
            return id;
        }

        public String getSwitchAddress()
        {
            return switchAddress;
        }

        public String getSwitchFeedbackAddress()
        {
            return switchFeedbackAddress;
        }

        //        @Override
        //        public String toString()
        //        {
        //            return "PanicAlarm [id=" + id + ", switchAddress=" + switchAddress + ", switchFeedbackAddress="
        //                    + switchFeedbackAddress + "]";
        //        }

    }

}
