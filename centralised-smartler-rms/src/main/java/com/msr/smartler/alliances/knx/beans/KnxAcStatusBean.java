package com.msr.smartler.alliances.knx.beans;

import com.msr.smartler.core.beans.PreservableAcStatusBean;

public class KnxAcStatusBean extends PreservableAcStatusBean
{
    private String  heatStatus  = "HEAT";

    public String getHeatStatus()
    {
        return heatStatus;
    }

    public void setHeatStatus(String heatStatus)
    {
        this.heatStatus = heatStatus;
    }
}
