package com.msr.smartler.core.beans;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.*;


@XmlRootElement(name = "dashboard-component-configuration")
@XmlAccessorType(XmlAccessType.FIELD)
public class DashboardComponentConfiguration
{
    @XmlElement(name="component-mappings")
    private ComponentMapping componentMappings;

    public ComponentMapping getComponentMappings()
    {
        return componentMappings;
    }
    
    public static class ComponentMapping
    {
        @XmlElement(name ="component")
        private List<Component> componentList = new ArrayList<>();

        public List<Component> getComponentList()
        {
            return componentList;
        }
    }
    public static class Component
    {
        @XmlAttribute(name ="name")
        private String name;

        public String getName()
        {
            return name;
        }
        
    }
}
