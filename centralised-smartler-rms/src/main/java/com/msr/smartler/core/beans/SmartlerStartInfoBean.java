package com.msr.smartler.core.beans;

import java.util.ArrayList;
import java.util.Map;

import com.msr.smartler.core.ReportableComponentTypeWrapper;
import com.msr.smartler.core.ReportableComponentTypeWrapper.ReportableComponentType;

/**
 * class SmartlerStartInfoBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 07, 2018
 */


public class SmartlerStartInfoBean
{
    private Long   startupTimeInMilis;

    private String buildVersion;

    private Long   buildTimestampInMilis;
    
    private ArrayList<ConnectionStatus> connectionStatus = new ArrayList<>();
    
    private boolean centralSmartler;
    
	public Long getStartupTimeInMilis()
    {
        return startupTimeInMilis;
    }

    public void setStartupTimeInMilis(Long startupTimeInMilis)
    {
        this.startupTimeInMilis = startupTimeInMilis;
    }

    public String getBuildVersion()
    {
        return buildVersion;
    }

    public void setBuildVersion(String buildVersion)
    {
        this.buildVersion = buildVersion;
    }

    public Long getBuildTimestampInMilis()
    {
        return buildTimestampInMilis;
    }

    public void setBuildTimestampInMilis(Long buildTimestampInMilis)
    {
        this.buildTimestampInMilis = buildTimestampInMilis;
    }

    public ArrayList<ConnectionStatus> getConnectionStatus()
    {
        return connectionStatus;
    }

    public void setConnectionStatus(ArrayList<ConnectionStatus> connectionStatus)
    {
        this.connectionStatus = connectionStatus;
    }

	public boolean isCentralSmartler() 
	{
		return centralSmartler;
	}

	public void setCentralSmartler(boolean centralSmartler) 
	{
		this.centralSmartler = centralSmartler;
	}
    
}
