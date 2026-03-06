package com.msr.smartler.alliances.knx.beans;

public class PanicAlarmZenithRestBean
{
    private String  smartlerServerIp;

    private Integer room;

    public String getSmartlerServerIp()
    {
        return smartlerServerIp;
    }

    public void setSmartlerServerIp(String smartlerServerIp)
    {
        this.smartlerServerIp = smartlerServerIp;
    }

    public Integer getRoom()
    {
        return room;
    }

    public void setRoom(Integer room)
    {
        this.room = room;
    }

    @Override
    public String toString()
    {
        return "PanicAlarmZenithRestBean [smartlerServerIp=" + smartlerServerIp + ", room=" + room + "]";
    }

}
