package com.msr.smartler.alliances.knx;

/**
 * class KnxDrapeConfigBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 7, 2016
 */

public class KnxDrapeConfigBean
{
    private String openCloseAddress;

    private String stopAddress;

    public KnxDrapeConfigBean(String openCloseAddress, String stopAddress)
    {
        this.openCloseAddress = openCloseAddress;
        this.stopAddress = stopAddress;
    }

    public String getOpenCloseAddress()
    {
        return openCloseAddress;
    }

    public String getStopAddress()
    {
        return stopAddress;
    }

}
