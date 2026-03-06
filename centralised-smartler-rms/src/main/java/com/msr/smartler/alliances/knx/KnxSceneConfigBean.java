package com.msr.smartler.alliances.knx;

public class KnxSceneConfigBean
{
    private String switchAddress;

    public KnxSceneConfigBean(String switchAddress)
    {
        this.switchAddress = switchAddress;
    }

    public String getSwitchAddress()
    {
        return switchAddress;
    }

    public void setSwitchAddress(String switchAddress)
    {
        this.switchAddress = switchAddress;
    }

}
