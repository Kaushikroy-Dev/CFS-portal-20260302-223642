package com.msr.smartler.core.beans;

/**
 * class SmartlerStartInfoBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Mar 02, 2019
 */

public class SmartlerStartInfoResponseBean
{
    private String  result;

    private String  smartlerIp;

    private Integer roomNumber;

    public String getResult()
    {
        return result;
    }

    public void setResult(String result)
    {
        this.result = result;
    }

    public String getSmartlerIp()
    {
        return smartlerIp;
    }

    public void setSmartlerIp(String smartlerIp)
    {
        this.smartlerIp = smartlerIp;
    }

    public Integer getRoomNumber()
    {
        return roomNumber;
    }

    public void setRoomNumber(Integer roomNumber)
    {
        this.roomNumber = roomNumber;
    }

	@Override
	public String toString() {
		return "SmartlerStartInfoResponseBean [result=" + result + ", smartlerIp=" + smartlerIp + ", roomNumber="
				+ roomNumber + "]";
	}
}
