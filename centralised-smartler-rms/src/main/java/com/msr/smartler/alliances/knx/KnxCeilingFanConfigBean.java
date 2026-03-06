package com.msr.smartler.alliances.knx;

public class KnxCeilingFanConfigBean 
{
    
    private String id;
    
    private String switchAddress;
    
    private String switchFeedbackAddress;
    
    private String speedSetAddress;
    
    private String speedFeedbackAddress;
    
    

    public KnxCeilingFanConfigBean(String id, String switchAddress, String switchFeedbackAddress, String speedSetAddress, String speedFeedbackAddress)
    {
        this.id = id;
        this.switchAddress = switchAddress;
        this.switchFeedbackAddress = switchFeedbackAddress;
        this.speedSetAddress = speedSetAddress;
        this.speedFeedbackAddress = speedFeedbackAddress;
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getSwitchAddress()
    {
        return switchAddress;
    }

    public void setSwitchAddress(String switchAddress)
    {
        this.switchAddress = switchAddress;
    }

    public String getSwitchFeedbackAddress()
    {
        return switchFeedbackAddress;
    }

    public void setSwitchFeedbackAddress(String switchFeedbackAddress)
    {
        this.switchFeedbackAddress = switchFeedbackAddress;
    }

    public String getSpeedSetAddress()
    {
        return speedSetAddress;
    }

    public void setSpeedSetAddress(String speedSetAddress)
    {
        this.speedSetAddress = speedSetAddress;
    }

    public String getSpeedFeedbackAddress()
    {
        return speedFeedbackAddress;
    }

    public void setSpeedFeedbackAddress(String speedFeedbackAddress)
    {
        this.speedFeedbackAddress = speedFeedbackAddress;
    }

}
