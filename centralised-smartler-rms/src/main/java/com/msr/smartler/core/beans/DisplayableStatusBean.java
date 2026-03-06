package com.msr.smartler.core.beans;

public class DisplayableStatusBean
{
    private String id;

    private String name;
    
    private String comp;

    private String status;

    private String val;
    
    private String fanSpeed;

    private String roomTemp;
    
    private String heatCoolStatus;
    
    private String swingStatus;

    private String modeStatus;


    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getComp()
    {
        return comp;
    }

    public void setComp(String comp)
    {
        this.comp = comp;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getVal()
    {
        return val;
    }

    public void setVal(String val)
    {
        this.val = val;
    }

    public String getFanSpeed()
    {
        return fanSpeed;
    }

    public void setFanSpeed(String fanSpeed)
    {
        this.fanSpeed = fanSpeed;
    }

    public String getRoomTemp()
    {
        return roomTemp;
    }

    public void setRoomTemp(String roomTemp)
    {
        this.roomTemp = roomTemp;
    }

    public String getHeatCoolStatus()
    {
        return heatCoolStatus;
    }

    public void setHeatCoolStatus(String heatCoolStatus)
    {
        this.heatCoolStatus = heatCoolStatus;
    }

    public String getSwingStatus()
    {
        return swingStatus;
    }

    public void setSwingStatus(String swingStatus)
    {
        this.swingStatus = swingStatus;
    }

    public String getModeStatus()
    {
        return modeStatus;
    }

    public void setModeStatus(String modeStatus)
    {
        this.modeStatus = modeStatus;
    }

    @Override
    public String toString()
    {
        return "DisplayableStatusBean [id=" + id + ", name=" + name + ", comp=" + comp + ", status=" + status + ", val="
                + val + ", fanSpeed=" + fanSpeed + ", roomTemp=" + roomTemp + ", heatCoolStatus=" + heatCoolStatus
                + ", swingStatus=" + swingStatus + ", modeStatus=" + modeStatus + "]";
    }
}
