package com.msr.smartler.core.beans;

import com.msr.smartler.core.appliances.Door;

public class DoorStatusBean
{
    private String status = Door.OPT_LOCK;

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

}
