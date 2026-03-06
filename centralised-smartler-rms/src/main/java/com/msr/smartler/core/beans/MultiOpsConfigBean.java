package com.msr.smartler.core.beans;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;



@XmlRootElement(name = "multi-operation-mappings")
@XmlAccessorType(XmlAccessType.FIELD)
public class MultiOpsConfigBean {

    @XmlElement(name = "multi-operation")
    private List<MultiOperation> multiOperation = new ArrayList<MultiOperation>();
	
	public List<MultiOperation> getMultiOperation()
    {
        return multiOperation;
    }
	

	public static class MultiOperation
    {
        @XmlAttribute(name = "id")
        String          id;

        @XmlAttribute(name = "start-time")
        String          startTime;

        @XmlAttribute(name = "end-time")
        String          endTime;

        @XmlAttribute(name = "async")
        boolean          async;
        
        @XmlElement(name = "operation")
        List<Operation> oprations = new ArrayList<Operation>();

        public String getId()
        {
            return id;
        }

        public List<Operation> getOprations()
        {
            return oprations;
        }

        public String getStartTime()
        {
            return startTime;
        }

        public String getEndTime()
        {
            return endTime;
        }

        public boolean isAsync()
        {
            return async;
        }

    }

    public static class Operation
    {
        @XmlAttribute(name = "component")
        String  component;

        @XmlAttribute(name = "id")
        String  id;

        @XmlAttribute(name = "name")
        String  name;

        @XmlAttribute(name = "value")
        String  value;

        @XmlAttribute(name = "initial-delay-ms")
        Integer initialDelayMs;

        @XmlAttribute(name = "async")
        boolean async;

        public String getComponent()
        {
            return component;
        }

        public String getId()
        {
            return id;
        }

        public String getName()
        {
            return name;
        }

        public Integer getInitialDelayMs()
        {
            return initialDelayMs;
        }

        public String getValue()
        {
            return value;
        }

        public boolean isAsync()
        {
            return async;
        }

    }
}
