package com.msr.smartler.alliances.smartswitch;

public class SmartSwitchLightConfigBean
{
    private String boardId;

    private String id;

    private String address;
    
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
}
