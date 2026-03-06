package com.msr.smartler.alliances.irblaster;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
* class IrBlasterConfiguration.java
* 
* @author debajyoti
* @author $Author: $
* @version $Revision: $
* @date Sep 22, 2016
*/

@XmlRootElement(name = "ir-blaster-configuration")
@XmlAccessorType(XmlAccessType.FIELD)
public class IrBlasterConfiguration
{

    @XmlElementWrapper(name = "command-mappings")
    @XmlElement(name = "command")
    List<IrCommand>       commands         = new ArrayList<>();

    @XmlElementWrapper(name = "component-types")
    @XmlElement(name = "component-type")
    List<IrComponentType> irComponentTypes = new ArrayList<>();

    @XmlElementWrapper(name = "components")
    @XmlElement(name = "component")
    List<IrComponent>     irComponents     = new ArrayList<>();

    @XmlElement(name = "ir-blasters")
    IrBlasters            irBlasters;

    public List<IrCommand> getIrCommands()
    {
        return commands;
    }

    public List<IrComponentType> getComponentTypes()
    {
        return irComponentTypes;
    }

    public List<IrComponent> getComponents()
    {
        return irComponents;
    }

    public IrBlasters getIrBlasters()
    {
        return irBlasters;
    }

    public static class IrCommand
    {
        @XmlAttribute(name = "key")
        String key;

        @XmlAttribute(name = "value")
        String value;

        public String getKey()
        {
            return key;
        }

        public String getValue()
        {
            return value;
        }

    }

    public static class IrComponentType
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "name")
        String name;

        @XmlAttribute(name = "appliance-type")
        String applianceType;

        @XmlElement(name = "resource-path")
        String resourcePath;

        public String getName()
        {
            return name;
        }

        public String getResourcePath()
        {
            return resourcePath;
        }

        public String getId()
        {
            return id;
        }

        public String getApplianceType()
        {
            return applianceType;
        }
    }

    public static class IrComponent
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "name")
        String name;

        @XmlAttribute(name = "ir-blaster-id")
        String irBlasterId;

        @XmlAttribute(name = "component-type-id")
        String componentTypeId;

        public String getId()
        {
            return id;
        }

        public String getName()
        {
            return name;
        }

        public String getIrBlasterId()
        {
            return irBlasterId;
        }

        public String getComponentTypeId()
        {
            return componentTypeId;
        }
    }

    public static class IrBlasters
    {
        @XmlElement(name = "keene")
        List<IrBlaster>     keene         = new ArrayList<>();

        @XmlElement(name = "global-cache")
        List<GlobalCache>   globalCache   = new ArrayList<>();

        @XmlElement(name = "msr-ipir")
        List<MsrIPIR>       msrIpIr       = new ArrayList<>();

        @XmlElement(name = "proxy-ipir")
        List<ProxyIpIR> proxyIpIR = new ArrayList<>();

        public List<IrBlaster> getKeene()
        {
            return keene;
        }

        public List<GlobalCache> getGlobalCache()
        {
            return globalCache;
        }

        public List<MsrIPIR> getMsrIpIr()
        {
            return msrIpIr;
        }

        public List<ProxyIpIR> getProxyIpIR()
        {
            return proxyIpIR;
        }
    }

    public static class IrBlaster
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "ip")
        String ip;

        @XmlAttribute(name = "port")
        String port;

        public String getId()
        {
            return id;
        }

        public String getIp()
        {
            return ip;
        }

        public String getPort()
        {
            return port;
        }

    }

    public static class GlobalCache extends IrBlaster
    {
        @XmlAttribute(name = "connector")
        String connector;

        public String getConnector()
        {
            return connector;
        }

    }

    public static class MsrIPIR extends IrBlaster
    {
        @XmlAttribute(name = "connector")
        String connector;

        public String getConnector()
        {
            return connector;
        }
    }

    public static class ProxyIpIR extends IrBlaster
    {
        @XmlAttribute(name = "stb-ip")
        String stbIp;
        
        @XmlAttribute(name = "stb-guid")
        String stbGuid;

        public String getStbIp()
        {
            return stbIp;
        }

        public String getStbGuid()
        {
            return stbGuid;
        }
    }

}
