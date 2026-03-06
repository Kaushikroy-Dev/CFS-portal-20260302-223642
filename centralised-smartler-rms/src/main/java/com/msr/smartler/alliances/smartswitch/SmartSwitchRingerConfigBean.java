package com.msr.smartler.alliances.smartswitch;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SmartSwitchRingerConfigBean
{
    private String  boardId;

    private String  id;

    private String  stbId;
    
    private String stbGuId;

    private String  irBlasterComponentId;

    private String  tvMuteCmd;

    private String  tvUnMuteCmd;

    private boolean pingEnabled;

    private Integer roomNo;
    
    public List<String> getIrBlasterComponentIds()
    {
        if (irBlasterComponentId != null)
        {
            return Arrays.asList(irBlasterComponentId.split(","));
        }
        return new ArrayList<String>(0);
    }

    public List<String> getStbIds()
    {
        if (stbId != null)
        {
            return Arrays.asList(stbId.split(","));
        }
        return new ArrayList<String>(0);
    }

    public List<String> getStbGuIds()
    {
        if (stbGuId != null)
        {
            return Arrays.asList(stbGuId.split(","));
        }
        return new ArrayList<String>(0);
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

    

    public String getTvMuteCmd()
    {
        return tvMuteCmd;
    }

    public void setTvMuteCmd(String tvMuteCmd)
    {
        this.tvMuteCmd = tvMuteCmd;
    }

    public String getTvUnMuteCmd()
    {
        return tvUnMuteCmd;
    }

    public void setTvUnMuteCmd(String tvUnMuteCmd)
    {
        this.tvUnMuteCmd = tvUnMuteCmd;
    }

    public boolean isPingEnabled()
    {
        return pingEnabled;
    }

    public void setPingEnabled(boolean pingEnabled)
    {
        this.pingEnabled = pingEnabled;
    }

    public Integer getRoomNo()
    {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo)
    {
        this.roomNo = roomNo;
    }

    public String getStbId()
    {
        return stbId;
    }

    public void setStbId(String stbId)
    {
        this.stbId = stbId;
    }

    public String getStbGuId()
    {
        return stbGuId;
    }

    public void setStbGuId(String stbGuId)
    {
        this.stbGuId = stbGuId;
    }

    
    
    public String getIrBlasterComponentId()
    {
        return irBlasterComponentId;
    }

    public void setIrBlasterComponentId(String irBlasterComponentId)
    {
        this.irBlasterComponentId = irBlasterComponentId;
    }

    @Override
    public String toString()
    {
        return "SmartSwitchRingerConfigBean [boardId=" + boardId + ", id=" + id + ", stbId=" + stbId + ", stbGuId="
                + stbGuId + ", irBlasterComponentId=" + irBlasterComponentId + ", tvMuteCmd=" + tvMuteCmd
                + ", tvUnMuteCmd=" + tvUnMuteCmd + ", pingEnabled=" + pingEnabled + ", roomNo=" + roomNo + "]";
    }

    
    
    
}
