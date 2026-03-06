package com.msr.smartler.core.beans;

/**
 * class RequestMessageBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

public class AcResponseMessageBean extends ResponseMessageBean
{

    private String fanSpeed;

    private String roomTemp;

    public AcResponseMessageBean(String comp, String id, String status, String value, String fspeed)
    {
        super(comp, id, status, value);
        this.fanSpeed = fspeed;
    }

    public AcResponseMessageBean(String comp, String id, String status, String value, String fspeed, String roomTemp)
    {
        super(comp, id, status, value);
        this.fanSpeed = fspeed;
        this.roomTemp = roomTemp;
    }
    
    public String getFanSpeed()
    {
        return fanSpeed;
    }

    public String getRoomTemp()
    {
        return roomTemp;
    }

}
