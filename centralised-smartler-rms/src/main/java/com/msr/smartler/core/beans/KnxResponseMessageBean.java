package com.msr.smartler.core.beans;

public class KnxResponseMessageBean extends ResponseMessageBean
{
    private String heatCoolStatus;
    
    public KnxResponseMessageBean(String comp, String id, String status)
    {
        super(comp, id, status);
    }
    public KnxResponseMessageBean(String comp, String id, String status, String value)
    {
        super(comp, id, status, value);
    }
    
    public KnxResponseMessageBean(String comp, String id, String status, String value, String heatCoolStatus)
    {
        super(comp, id, status, value);
        this.heatCoolStatus = heatCoolStatus;
    }

    public String getHeatCoolStatus()
    {
        return heatCoolStatus;
    }
}
