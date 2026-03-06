package com.msr.smartler.core.beans;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * class SmartlerConfigBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 31, 2016
 *
 */

@XmlRootElement(name = "smartler-configuration")
@XmlAccessorType(XmlAccessType.FIELD)
public class SmartlerConfigBean
{
    @XmlAttribute(name = "smartler-ip")
    private String      smartlerIp;

    @XmlElement(name = "controllers")
    private Controllers controllers;

    public String getSmartlerIp()
    {
        return smartlerIp;
    }

    public Controllers getControllers()
    {
        return controllers;
    }

    public static class Controllers
    {

        @XmlElement(name = "cbus-controller")
        ControllerCbus                    controllerCbus;

        @XmlElement(name = "knx-tcp-controller")
        ControllerKnxTcp                  controllerKnxTcp;

        @XmlElement(name = "coolmaster-controller")
        ControllerCoolMaster              controllerCoolMaster;

        @XmlElement(name = "honeywell-inncom-controller")
        ControllerHoneywellInncom         controllerHoneywellInncom;

        @XmlElement(name = "smart-switch-controller")
        ControllerSmartSwitch             controllerSmartSwitch;

        @XmlElement(name = "ir-blaster-controller")
        ControllerIrBlaster               controllerIrBlaster;

        @XmlElement(name = "keytronics-controller")
        ControllerKeytronics              controllerKeytronics;

        @XmlElement(name = "kolors-controller")
        ControllerKolors                  controllerKolors;

        @XmlElement(name = "leo-controller")
        ControllerLeo                     controllerLeo;

        @XmlElement(name = "ringer-controller")
        ControllerRinger                  controllerRinger;

        @XmlElement(name = "elvswitch-controller")
        ControllerElvSwitch               controllerElvSwitch;

        @XmlElement(name = "msr-thermostat-controller")
        ControllerMsrThermostat           controllerMsrThermostat;

        @XmlElement(name = "msr-vallay-service-controller")
        ControllerMsrVallayService        controllerMsrVallayService;

        @XmlElement(name = "msr-security-service-controller")
        ControllerMsrSecurityService      controllerMsrSecurityService;

        @XmlElement(name = "smart-switch-serial-controller")
        ControllerSmartSwitchSerial       controllerSmartSwitchSerial;

        @XmlElement(name = "lutron-serial-controller")
        ControllerLutronSerial            controllerLutronSerail;

        @XmlElement(name = "secondary-tcp-device-controller")
        ControllerTcpSecondaryDevice      controllerTcpSecondaryDevice;

        @XmlElement(name = "pamba-controller")
        ControllerSerialPamba             controllerSerialPamba;

        @XmlElement(name = "hrc-controller")
        ControllerHrc                     controllerHrc;

        @XmlElement(name = "lutron-tcpip-controller")
        ControllerLutronTcpIp             controllerLutronTcpIp;

        @XmlElement(name = "daikin-ac-controller")
        ControllerDaikinAirCondition      controllerDaikinAirCondition;

        @XmlElement(name = "msr-panic-tcpip-controller")
        ControllerMsrPanicAlarmTcpIp      controllerMsrPanicAlarmTcpIp;

        @XmlElement(name = "pamba-tcp-rms-controller")
        ControllerPambaTcpIp              controllerPambaTcpIp;

        @XmlElement(name = "msr-thermostat-tcpip-controller")
        ControllerMsrThermostatTcpIp      controllerMsrThermostatTcpIp;

        @XmlElement(name = "interel-controller")
        ControllerInterel                 controllerInterel;

        @XmlElement(name = "msr-security-service-tcpip-controller")
        TcpipControllerMsrSecurityService tcpipControllerMsrSecurityService;

        public ControllerElvSwitch getControllerElvSwitch()
        {
            return controllerElvSwitch;
        }

        public ControllerCbus getControllerCbus()
        {
            return controllerCbus;
        }

        public ControllerKnxTcp getControllerKnxTcp()
        {
            return controllerKnxTcp;
        }

        public ControllerCoolMaster getControllerCoolmaster()
        {
            return controllerCoolMaster;
        }

        public ControllerHoneywellInncom getControllerHoneywellInncom()
        {
            return controllerHoneywellInncom;
        }

        public ControllerSmartSwitch getControllerSmartSwitch()
        {
            return controllerSmartSwitch;
        }

        public ControllerIrBlaster getControllerIrBlaster()
        {
            return controllerIrBlaster;
        }

        public ControllerKeytronics getControllerKeytronics()
        {
            return controllerKeytronics;
        }

        public ControllerKolors getControllerKolors()
        {
            return controllerKolors;
        }

        public ControllerLeo getControllerLeo()
        {
            return controllerLeo;
        }

        public ControllerRinger getControllerRinger()
        {
            return controllerRinger;
        }

        public ControllerMsrThermostat getControllerMsrThermostat()
        {
            return controllerMsrThermostat;
        }

        public ControllerMsrVallayService getControllerMsrVallayService()
        {
            return controllerMsrVallayService;
        }

        public ControllerMsrSecurityService getControllerMsrsecurityService()
        {
            return controllerMsrSecurityService;
        }

        public ControllerSmartSwitchSerial getControllerSmartSwitchSerial()
        {
            return controllerSmartSwitchSerial;
        }

        public ControllerLutronSerial getControllerLutronSerail()
        {
            return controllerLutronSerail;
        }

        public ControllerTcpSecondaryDevice getControllerTcpSecondaryDevice()
        {
            return controllerTcpSecondaryDevice;
        }

        public ControllerSerialPamba getControllerPamba()
        {
            return controllerSerialPamba;
        }

        public ControllerHrc getControllerHrc()
        {
            return controllerHrc;
        }

        public ControllerLutronTcpIp getControllerLutronTcpIp()
        {
            return controllerLutronTcpIp;
        }

        public ControllerDaikinAirCondition getControllerDaikinAirCondition()
        {
            return controllerDaikinAirCondition;
        }

        public ControllerMsrPanicAlarmTcpIp getControllerMsrPanicAlarmTcpIp()
        {
            return controllerMsrPanicAlarmTcpIp;
        }

        public ControllerPambaTcpIp getControllerPambaTcpIp()
        {
            return controllerPambaTcpIp;
        }

        public ControllerMsrThermostatTcpIp getControllerMsrThermostatTcpIp()
        {
            return controllerMsrThermostatTcpIp;
        }

        public ControllerInterel getControllerInterel()
        {
            return controllerInterel;
        }

        public TcpipControllerMsrSecurityService getTcpipControllerMsrSecurityService()
        {
            return tcpipControllerMsrSecurityService;
        }
    }

    public static class ControllerCbus
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "drape")
        Component drape;

        @XmlElement(name = "door")
        Component door;

        @XmlElement(name = "ceiling-fan")
        Component ceilingFan;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDrape()
        {
            return drape;
        }

        public Component getDoor()
        {
            return door;
        }

        public Component getCeilingFan()
        {
            return ceilingFan;
        }

    }

    public static class ControllerKnxTcp
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = Boolean.FALSE;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "drape")
        Component drape;

        @XmlElement(name = "ac-coolmaster")
        Component acCoolmaster;

        @XmlElement(name = "thermostat")
        Component thermostat;

        @XmlElement(name = "scene")
        Component scene;

        @XmlElement(name = "service")
        Component service;

        @XmlElement(name = "door")
        Component door;

        @XmlElement(name = "key-card")
        Component keycard;

        @XmlElement(name = "panic-alarm")
        Component panicAlarm;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDrape()
        {
            return drape;
        }

        public Component getAcCoolmaster()
        {
            return acCoolmaster;
        }

        public Component getThermostat()
        {
            return thermostat;
        }

        public Component getScene()
        {
            return scene;
        }

        public Component getService()
        {
            return service;
        }

        public Component getDoor()
        {
            return door;
        }

        public Component getKeycard()
        {
            return keycard;
        }

        public Component getPanicAlarm()
        {
            return panicAlarm;
        }

    }

    public static class ControllerCoolMaster
    {
        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "air-condition")
        Component aircondition;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getAircondition()
        {
            return aircondition;
        }

    }

    public static class ControllerHoneywellInncom
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "drape")
        Component drape;

        @XmlElement(name = "thermostat")
        Component thermostat;

        @XmlElement(name = "service")
        Component service;

        @XmlElement(name = "key-card")
        Component keyCard;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDrape()
        {
            return drape;
        }

        public Component getThermostat()
        {
            return thermostat;
        }

        public Component getService()
        {
            return service;
        }

        public Component getKeyCard()
        {
            return keyCard;
        }
    }

    public static class ControllerSmartSwitch
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = Boolean.FALSE;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "scene")
        Component scene;

        @XmlElement(name = "door")
        Component door;

        @XmlElement(name = "drape")
        Component drape;

        @XmlElement(name = "service")
        Component service;

        @XmlElement(name = "key-card")
        Component keyCard;

        @XmlElement(name = "ringer")
        Component ringer;

        public Component getScene()
        {
            return scene;
        }

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDoor()
        {
            return door;
        }

        public Component getDrape()
        {
            return drape;
        }

        public Component getService()
        {
            return service;
        }

        public Component getKeyCard()
        {
            return keyCard;
        }

        public Component getRinger()
        {
            return ringer;
        }

    }

    public static class ControllerIrBlaster
    {

        @XmlAttribute(name = "enable")
        Boolean enable = Boolean.FALSE;

        public Boolean isEnable()
        {
            return enable;
        }

    }

    public static class ControllerKeytronics
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = Boolean.FALSE;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "ceiling-fan")
        Component ceilingFan;

        @XmlElement(name = "drape")
        Component drape;

        public Component getCeilingFan()
        {
            return ceilingFan;
        }

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDrape()
        {
            return drape;
        }
    }

    public static class ControllerKolors
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = Boolean.FALSE;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "ceiling-fan")
        Component ceilingFan;

        @XmlElement(name = "drape")
        Component drape;

        public Component getCeilingFan()
        {
            return ceilingFan;
        }

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDrape()
        {
            return drape;
        }

    }

    public static class ControllerLeo
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "dnd")
        Component dnd;

        @XmlElement(name = "mur")
        Component mur;

        @XmlElement(name = "laundry")
        Component laundry;

        @XmlElement(name = "drape")
        Component drape;

        @XmlElement(name = "air-condition")
        Component ac;

        @XmlElement(name = "scene")
        Component scene;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDnd()
        {
            return dnd;
        }

        public Component getMur()
        {
            return mur;
        }

        public Component getLaundry()
        {
            return laundry;
        }

        public Component getDrape()
        {
            return drape;
        }

        public Component getAc()
        {
            return ac;
        }

        public Component getScene()
        {
            return scene;
        }

    }

    public static class ControllerRinger
    {

        @XmlAttribute(name = "enable")
        Boolean enable = Boolean.FALSE;

        public Boolean isEnable()
        {
            return enable;
        }

    }

    public static class ControllerElvSwitch
    {
        @XmlAttribute(name = "enable")
        Boolean enable = false;

        public Boolean isEnable()
        {
            return enable;
        }
    }

    public static class ControllerMsrThermostat
    {
        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "air-condition")
        Component airCondition;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getAirCondition()
        {
            return airCondition;
        }
    }

    public static class ControllerMsrThermostatTcpIp
    {
        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "air-condition")
        Component airCondition;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getAirCondition()
        {
            return airCondition;
        }
    }

    public static class ControllerMsrVallayService
    {
        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "service")
        Component service;

        public Component getService()
        {
            return service;
        }

        public Boolean isEnable()
        {
            return enable;
        }
    }

    public static class ControllerMsrSecurityService
    {
        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "service")
        Component service;

        public Component getService()
        {
            return service;
        }

        public Boolean isEnable()
        {
            return enable;
        }
    }

    public static class ControllerDaikinAirCondition
    {
        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "air-condition")
        Component airCondition;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getAirCondition()
        {
            return airCondition;
        }
    }

    public static class Component
    {
        @XmlAttribute(name = "enable")
        Boolean      enable           = Boolean.FALSE;

        @XmlAttribute(name = "reporting-enabled")
        Boolean      reportingEnabled = Boolean.FALSE;

        @XmlElement(name = "component-id")
        List<String> mappingIds       = new ArrayList<String>();

        public Boolean isEnable()
        {
            return enable;
        }

        public List<String> getMappingIds()
        {
            return mappingIds;
        }

        public Boolean getReportingEnabled()
        {
            return reportingEnabled;
        }

    }

    public static class ControllerSmartSwitchSerial
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = Boolean.FALSE;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "door")
        Component door;

        @XmlElement(name = "key-card")
        Component keyCard;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDoor()
        {
            return door;
        }

        public Component getKeyCard()
        {
            return keyCard;
        }
    }

    public static class ControllerLutronSerial
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = Boolean.FALSE;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "drape")
        Component drape;

        @XmlElement(name = "scene")
        Component scene;

        @XmlElement(name = "service")
        Component service;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDrape()
        {
            return drape;
        }

        public Component getScene()
        {
            return scene;
        }

        public Component getService()
        {
            return service;
        }

    }

    public static class ControllerTcpSecondaryDevice
    {
        @XmlAttribute(name = "enable")
        Boolean enable = Boolean.FALSE;

        public Boolean isEnable()
        {
            return enable;
        }
    }

    public static class ControllerSerialPamba
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "service")
        Component service;

        @XmlElement(name = "air-condition")
        Component ac;

        @XmlElement(name = "scene")
        Component scene;

        @XmlElement(name = "door")
        Component door;

        @XmlElement(name = "key-card")
        Component keyCard;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getService()
        {
            return service;
        }

        public Component getAc()
        {
            return ac;
        }

        public Component getScene()
        {
            return scene;
        }

        public Component getDoor()
        {
            return door;
        }

        public Component getKeyCard()
        {
            return keyCard;
        }
    }

    public static class ControllerHrc
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = Boolean.FALSE;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "air-condition")
        Component airCondition;

        @XmlElement(name = "service")
        Component service;

        @XmlElement(name = "scene")
        Component scene;

        @XmlElement(name = "key-card")
        Component keyCard;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getAirCondition()
        {
            return airCondition;
        }

        public Component getService()
        {
            return service;
        }

        public Component getScene()
        {
            return scene;
        }

        public Component getKeyCard()
        {
            return keyCard;
        }

    }

    public static class ControllerLutronTcpIp
    {
        @XmlAttribute(name = "enable")
        Boolean   enable = Boolean.FALSE;

        @XmlElement(name = "scene")
        Component scene;

        @XmlElement(name = "service")
        Component service;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "drape")
        Component drape;

        @XmlElement(name = "thermostat")
        Component thermostat;

        @XmlElement(name = "ceiling-fan")
        Component ceilingFan;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getScene()
        {
            return scene;
        }

        public Component getService()
        {
            return service;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDrape()
        {
            return drape;
        }

        public Component getThermostat()
        {
            return thermostat;
        }

        public Component getCeilingFan()
        {
            return ceilingFan;
        }
    }

    public static class ControllerMsrPanicAlarmTcpIp
    {

        @XmlAttribute(name = "enable")
        Boolean   enable = Boolean.FALSE;

        @XmlElement(name = "panic-alarm")
        Component panicAlarm;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getPanicAlarm()
        {
            return panicAlarm;
        }
    }

    public static class ControllerPambaTcpIp
    {
        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "service")
        Component service;

        @XmlElement(name = "air-condition")
        Component ac;

        @XmlElement(name = "scene")
        Component scene;

        @XmlElement(name = "door")
        Component door;

        @XmlElement(name = "key-card")
        Component keyCard;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getService()
        {
            return service;
        }

        public Component getAc()
        {
            return ac;
        }

        public Component getScene()
        {
            return scene;
        }

        public Component getDoor()
        {
            return door;
        }

        public Component getKeyCard()
        {
            return keyCard;
        }
    }

    public static class ControllerInterel
    {
        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "light")
        Component light;

        @XmlElement(name = "drape")
        Component drape;

        @XmlElement(name = "door")
        Component door;

        @XmlElement(name = "air-condition")
        Component ac;

        @XmlElement(name = "key-card")
        Component keycard;

        @XmlElement(name = "service")
        Component service;

        @XmlElement(name = "scene")
        Component scene;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getLight()
        {
            return light;
        }

        public Component getDrape()
        {
            return drape;
        }

        public Component getDoor()
        {
            return door;
        }

        public Component getAc()
        {
            return ac;
        }

        public Component getKeycard()
        {
            return keycard;
        }

        public Component getService()
        {
            return service;
        }

        public Component getScene()
        {
            return scene;
        }

    }

    public static class TcpipControllerMsrSecurityService
    {
        @XmlAttribute(name = "enable")
        Boolean   enable = false;

        @XmlElement(name = "service")
        Component service;

        public Boolean isEnable()
        {
            return enable;
        }

        public Component getService()
        {
            return service;
        }

    }
}