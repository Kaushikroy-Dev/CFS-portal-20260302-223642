package com.msr.smartler.alliances.irblaster;

import java.util.Map;
import java.util.Properties;

public class IrComponentConfigBean
{
    private String              id;

    private Map<String, String> commands;

    private Properties          resource;

    private IrBlasterConfigBean irBlaster;

    private Integer             roomNumber;

    public IrComponentConfigBean(String id, final Map<String, String> commands, Properties resource,
            IrBlasterConfigBean irBlaster,Integer roomNumber)
    {
        this.id = id;
        this.commands = commands;
        this.resource = resource;
        this.irBlaster = irBlaster;
        this.roomNumber = roomNumber;
    }

    public String getId()
    {
        return id;
    }

    public Map<String, String> getCommands()
    {
        return commands;
    }

    public Properties getResource()
    {
        return resource;
    }

    public IrBlasterConfigBean getIrBlaster()
    {
        return irBlaster;
    }

    public Integer getRoomNumber()
    {
        return roomNumber;
    }

    @Override
    public String toString()
    {
        return "IrComponentConfigBean [id=" + id + ", commands=" + commands + ", resource=" + resource + ", irBlaster="
                + irBlaster + ", roomNumber=" + roomNumber + "]";
    }

    
    
}
