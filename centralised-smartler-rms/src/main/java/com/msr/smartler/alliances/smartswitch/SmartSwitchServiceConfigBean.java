package com.msr.smartler.alliances.smartswitch;

public class SmartSwitchServiceConfigBean
{
    private String boardId;

    private String id;

    private String address;

    private String ignoreBellBlinkingCounter;
    
    private String ignorebellBlinkingInillisec;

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

    public String getIgnoreBellBlinkingCounter()
    {
        return ignoreBellBlinkingCounter;
    }

    public void setIgnoreBellBlinkingCounter(String ignoreBellBlinkingCounter)
    {
        this.ignoreBellBlinkingCounter = ignoreBellBlinkingCounter;
    }

    public String getIgnorebellBlinkingInillisec()
    {
        return ignorebellBlinkingInillisec;
    }

    public void setIgnorebellBlinkingInillisec(String ignorebellBlinkingInillisec)
    {
        this.ignorebellBlinkingInillisec = ignorebellBlinkingInillisec;
    }

    @Override
    public String toString()
    {
        return "SmartSwitchServiceConfigBean [boardId=" + boardId + ", id=" + id + ", address=" + address
                + ", ignoreBellBlinkingCounter=" + ignoreBellBlinkingCounter + ", ignorebellBlinkingInillisec="
                + ignorebellBlinkingInillisec + "]";
    }
    
    
}
