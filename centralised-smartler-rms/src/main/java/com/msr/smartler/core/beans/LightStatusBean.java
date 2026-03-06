package com.msr.smartler.core.beans;

import com.msr.smartler.core.appliances.Light;

/**
 * class LightStatusBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 19, 2016
 */

public class LightStatusBean
{
    private String  status    = Light.OPT_OFF;

    private Integer rampValue = 0;

    private boolean dimmable  = false;

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }
    
    public void setOn()
    {
        status = Light.OPT_ON;
        if (rampValue == 0) // if the value is not zero, means ramp value has been set
        {
            rampValue = 100;
        }
    }

    public void setOn(int value)
    {
        if (value > 0)
        {
            setOn();
            rampValue = value;
        }
        else
        {
            setOff();
        }
    }

    public void setOff()
    {
        status = Light.OPT_OFF;
        rampValue = 0;
    }

    public void setError()
    {
        status = "ERROR";
        rampValue = 0;
    }

    public Integer getRampValue()
    {
        return rampValue;
    }

    public void setRampValue(Integer rampValue)
    {
        this.rampValue = rampValue;
    }

    public boolean isDimmable()
    {
        return dimmable;
    }

    public void setDimmable()
    {
        this.dimmable = true;
    }

}
