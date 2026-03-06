package com.msr.smartler.alliances.knx;

public class KnxTcpServiceComponentConfigBean
{
    private String switchAddress;

    private String switchFeedbackAddress;

    private String id;
    
    private String ignoreBellBlinkingCounter;
    
    private String ignoreBellBlinkingInMilliSec;

    public KnxTcpServiceComponentConfigBean(String switchAddress, String switchFeedbackAddress, String id,String ignoreBellBlinkingCounter,String ignoreBellBlinkingInMilliSec)
    {
        this.switchAddress = switchAddress;
        this.switchFeedbackAddress = switchFeedbackAddress;
        this.id = id;
        this.ignoreBellBlinkingCounter = ignoreBellBlinkingCounter;
        this.ignoreBellBlinkingInMilliSec = ignoreBellBlinkingInMilliSec;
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

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getIgnoreBellBlinkingCounter()
    {
        return ignoreBellBlinkingCounter;
    }

    public void setIgnoreBellBlinkingCounter(String ignoreBellBlinkingCounter)
    {
        this.ignoreBellBlinkingCounter = ignoreBellBlinkingCounter;
    }

    public String getIgnoreBellBlinkingInMilliSec()
    {
        return ignoreBellBlinkingInMilliSec;
    }

    public void setIgnoreBellBlinkingInMilliSec(String ignoreBellBlinkingInMilliSec)
    {
        this.ignoreBellBlinkingInMilliSec = ignoreBellBlinkingInMilliSec;
    }

}
