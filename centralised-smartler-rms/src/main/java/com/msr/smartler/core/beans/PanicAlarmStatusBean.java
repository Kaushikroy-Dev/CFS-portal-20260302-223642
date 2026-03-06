package com.msr.smartler.core.beans;

import com.msr.smartler.alliances.knx.beans.PanicAlarm;

public class PanicAlarmStatusBean
{
    private String status = PanicAlarm.CMD_ALARM_OFF;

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
        status = PanicAlarm.OPT_ON;
    }

    public void setOff()
    {
        status = PanicAlarm.OPT_OFF;
    }

    @Override
    public String toString()
    {
        return "PanicAlarmStatusBean [status=" + status + "]";
    }

}
