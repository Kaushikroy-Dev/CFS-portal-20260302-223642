package com.msr.smartler.core.beans;


public class PreservableAcStatusBean extends AcStatusBean
{
    private String             prevStatus;

    private String             prevStatusFan;

    private Double             prevTemperature;

    public String getPrevStatus()
    {
        return prevStatus;
    }

    public void setPrevStatus(String prevStatus)
    {
        this.prevStatus = prevStatus;
    }

    public String getPrevStatusFan()
    {
        return prevStatusFan;
    }

    public void setPrevStatusFan(String prevStatusFan)
    {
        this.prevStatusFan = prevStatusFan;
    }

    public Double getPrevTemperature()
    {
        return prevTemperature;
    }

    public void setPrevTemperature(Double prevTemperature)
    {
        this.prevTemperature = prevTemperature;
    }
}
