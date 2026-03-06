package com.msr.smartler.core.beans;

import com.msr.smartler.core.appliances.SingleCommandAppliance;

public class ServiceStatusBean
{
    private String  status = SingleCommandAppliance.STATUS_OFF;

    private Integer room;

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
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
        return "ServiceStatusBean [status=" + status + ", room=" + room + "]";
    }

}
