package com.msr.smartler.core.beans;

public class DaikinAcResponseMessageBean extends AcResponseMessageBean
{
    private String swingStatus;

    private String modeStatus;

    public DaikinAcResponseMessageBean(String comp, String id, String status, String temp, String fspeed,
            String swingStatus, String modeStatus)
    {
        super(comp, id, status, temp, fspeed);
        this.swingStatus = swingStatus;
        this.modeStatus = modeStatus;
    }

    public String getSwingStatus()
    {
        return swingStatus;
    }

    public String getModeStatus()
    {
        return modeStatus;
    }

}
