package com.msr.smartler.alliances.irblaster;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "ir-blaster-command-configuration")
@XmlAccessorType(XmlAccessType.FIELD)
public class IrBlasterCommandConfiguration
{

    @XmlElementWrapper(name = "command-mappings")
    @XmlElement(name = "command")
    List<IrCommand> commands = new ArrayList<>();

    public List<IrCommand> getIrCommands()
    {
        return commands;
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

}
