package com.msr.smartler.alliances.knx;

/**
 * class KnxLightConfigBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 7, 2016
 */

public class KnxLightConfigBean
{
    private String switchAddress;

    private String switchFeedbackAddress;

    private String dimmingAddress;

    private String dimmingFeedbackAddress;

    public KnxLightConfigBean(String switchAddress, String switchFeedbackAddress, String dimmingAddress,
            String dimmingFeedbackAddress)
    {
        this.switchAddress = switchAddress;
        this.switchFeedbackAddress = switchFeedbackAddress;
        this.dimmingAddress = dimmingAddress;
        this.dimmingFeedbackAddress = dimmingFeedbackAddress;
    }

    public KnxLightConfigBean(String switchAddress, String switchFeedbackAddress)
    {
        this.switchAddress = switchAddress;
        this.switchFeedbackAddress = switchFeedbackAddress;
    }

    public String getSwitchAddress()
    {
        return switchAddress;
    }

    public String getSwitchFeedbackAddress()
    {
        return switchFeedbackAddress;
    }

    public String getDimmingAddress()
    {
        return dimmingAddress;
    }

    public String getDimmingFeedbackAddress()
    {
        return dimmingFeedbackAddress;
    }

}
