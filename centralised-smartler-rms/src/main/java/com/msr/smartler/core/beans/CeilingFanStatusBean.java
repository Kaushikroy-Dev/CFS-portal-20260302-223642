package com.msr.smartler.core.beans;

import com.msr.smartler.core.appliances.CeilingFan;

/**
 * class CeilingFanStatusBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 19, 2016
 */

public class CeilingFanStatusBean
{
    private String  status    = CeilingFan.OPT_OFF;

    private Integer fanSpeed = 0;
    
    private String speedStatus;

 
    public String getStatus()
    {
        return status;
    }

    public void setOn()
    {
        status = CeilingFan.OPT_ON;
        if (fanSpeed == 0) // if the value is not zero, means ramp value has been set
        {
            fanSpeed = 100;
        }
    }

    public void setOn(int value)
    {
        if (value > 0)
        {
            setOn();
            fanSpeed = value;
        }
        else
        {
            setOff();
        }
    }

    public void setOff()
    {
        status = CeilingFan.OPT_OFF;
        fanSpeed = 0;
        speedStatus = null;
    }

    public void setError()
    {
        status = "ERROR";
        fanSpeed = 0;
    }

    public Integer getSpeedValue()
    {
        return fanSpeed;
    }

    public void setSpeedValue(Integer fanSpeed)
    {
        this.fanSpeed = fanSpeed;
    }
    
    public String getSpeedStatus()
    {
        return speedStatus;
    }

    public void setSpeedStatus(String speedStatus)
    {
        status = CeilingFan.OPT_ON;
        this.speedStatus = speedStatus;
    }



}
