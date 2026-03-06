package com.msr.smartler.core.beans;

public class MsrAcResponseMessageBean extends AcResponseMessageBean
{

    private String tempMode;

    public MsrAcResponseMessageBean(String comp, String id, String status, String value, String fspeed, String tempMode)
    {
        super(comp, id, status, value, fspeed);
        this.tempMode = tempMode;
    }

    public MsrAcResponseMessageBean(String comp, String id, String status, String value, String fspeed, String roomTemp,
            String tempMode)
    {
        super(comp, id, status, value, fspeed, roomTemp);
        this.tempMode = tempMode;
    }

    public String getMode()
    {
        return tempMode;
    }

    public void setMode(String tempMode)
    {
        this.tempMode = tempMode;
    }

}
