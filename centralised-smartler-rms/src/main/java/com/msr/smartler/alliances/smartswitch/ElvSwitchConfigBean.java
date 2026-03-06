package com.msr.smartler.alliances.smartswitch;

public class ElvSwitchConfigBean
{
    private String boardId;

    private String id;

    private String address;
    
    private String smartSwitchId;
    
    private String componentType;

    public String getAddress()
    {
        return address;
    }

    public void setAddress(String address)
    {
        this.address = address;
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id; 
    }

    public String getBoardId()
    {
        return boardId;
    }

    public void setBoardId(String boardId)
    {

        this.boardId = boardId;
    }

    public String getSmartSwitchId()
    {
        return smartSwitchId;
    }

    public void setSmartSwitchId(String smartSwitchId)
    {
        this.smartSwitchId = smartSwitchId;
    }
    
    public String getComponentType()
    {
        return componentType;
    }

    public void setComponentType(String componentType)
    {
        this.componentType = componentType;
    }
}
