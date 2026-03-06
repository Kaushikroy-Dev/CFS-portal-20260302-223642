package com.msr.smartler.alliances.knx;

/**
 * class KnxCoolMasterConfigBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 7, 2016
 */

public class KnxCoolMasterConfigBean
{
    private String  onOffAddress;

    private String  onOffFeedbackAddress;

    private String  tempSettingAddress;

    private String  tempSettingFeedbackAddress;

    private Integer defaultTemp;

    public KnxCoolMasterConfigBean(String switchAddress, String switchFeedbackAddress, String dimmingAddress,
            String dimmingFeedbackAddress)
    {
        this.onOffAddress = switchAddress;
        this.onOffFeedbackAddress = switchFeedbackAddress;
        this.tempSettingAddress = dimmingAddress;
        this.tempSettingFeedbackAddress = dimmingFeedbackAddress;
    }

    public String getOnOffAddress()
    {
        return onOffAddress;
    }

    public void setOnOffAddress(String onOffAddress)
    {
        this.onOffAddress = onOffAddress;
    }

    public String getOnOffFeedbackAddress()
    {
        return onOffFeedbackAddress;
    }

    public void setOnOffFeedbackAddress(String onOffFeedbackAddress)
    {
        this.onOffFeedbackAddress = onOffFeedbackAddress;
    }

    public String getTempSettingAddress()
    {
        return tempSettingAddress;
    }

    public void setTempSettingAddress(String tempSettingAddress)
    {
        this.tempSettingAddress = tempSettingAddress;
    }

    public String getTempSettingFeedbackAddress()
    {
        return tempSettingFeedbackAddress;
    }

    public void setTempSettingFeedbackAddress(String tempSettingFeedbackAddress)
    {
        this.tempSettingFeedbackAddress = tempSettingFeedbackAddress;
    }

    public Integer getDefaultTemp()
    {
        return defaultTemp;
    }

    public void setDefaultTemp(Integer defaultTemp)
    {
        this.defaultTemp = defaultTemp;
    }

    public boolean isDefaultTempRequired()
    {
        return this.defaultTemp != null;
    }
}
