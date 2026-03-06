package com.msr.smartler.core.beans;

import java.util.ArrayList;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;



@XmlRootElement(name = "voice-command-configuration")
@XmlAccessorType(XmlAccessType.FIELD)
public class VoiceCommandConfig
{
    @XmlElement(name = "command")
    ArrayList<Command> commands = new ArrayList<>();

    public ArrayList<Command> getCommands()
    {
        return commands;
    }

    @XmlRootElement(name = "command")
    @XmlAccessorType(XmlAccessType.FIELD)
    private static class Command
    {
        @XmlAttribute(name = "name")
        String            name;

        @XmlElementWrapper(name = "synonyms")
        @XmlElement(name = "synonym")
        ArrayList<String> synonyms = new ArrayList<>();

        public String getName()
        {
            return name;
        }

        public ArrayList<String> getSynonyms()
        {
            return synonyms;
        }

    }
}
