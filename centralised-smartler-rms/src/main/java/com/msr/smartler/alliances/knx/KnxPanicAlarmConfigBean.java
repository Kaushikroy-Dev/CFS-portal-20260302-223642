package com.msr.smartler.alliances.knx;

/**
 * class KnxLightConfigBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 7, 2016
 */

public class KnxPanicAlarmConfigBean
{
    private String id;

    private String switchAddress;

    private String switchFeedbackAddress;

    public KnxPanicAlarmConfigBean(String id, String switchAddress, String switchFeedbackAddress)
    {
        this.id = id;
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

    public String getId()
    {
        return id;
    }

    @Override
    public String toString()
    {
        return "KnxPanicAlarmConfigBean [id=" + id + ", switchAddress=" + switchAddress + ", switchFeedbackAddress="
                + switchFeedbackAddress + "]";
    }

}
