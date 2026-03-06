package com.msr.smartler.alliances.msrthermostattcpip;

import java.util.HashMap;
import java.util.Map;

public class MsrThermostatTcpIpConfigBean
{
    private String              id;

    private String              address;

    private String              boardId;

    private String              minTemp;

    private String              maxTemp;

    private String              step;

    private Map<String, String> modeNameValueMap = new HashMap<String, String>();

    public MsrThermostatTcpIpConfigBean()
    {

    }

    public MsrThermostatTcpIpConfigBean(String id, String address, String boardId, String minTemp, String maxTemp,
            String step)
    {
        this.id = id;
        this.address = address;
        this.boardId = boardId;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
        this.step = step;
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getAddress()
    {
        return address;
    }

    public void setAddress(String address)
    {
        this.address = address;
    }

    public String getBoardId()
    {
        return boardId;
    }

    public void setBoardId(String boardId)
    {
        this.boardId = boardId;
    }

    public String getMinTemp()
    {
        return minTemp;
    }

    public void setMinTemp(String minTemp)
    {
        this.minTemp = minTemp;
    }

    public String getMaxTemp()
    {
        return maxTemp;
    }

    public void setMaxTemp(String maxTemp)
    {
        this.maxTemp = maxTemp;
    }

    public String getStep()
    {
        return step;
    }

    public void setStep(String step)
    {
        this.step = step;
    }

    public Map<String, String> getModeNameValueMap()
    {
        return modeNameValueMap;
    }

    public void setModeNameValueMap(Map<String, String> modeNameValueMap)
    {
        this.modeNameValueMap = modeNameValueMap;
    }

    public void addMode(String name, String value)
    {
        modeNameValueMap.put(name, value);
    }

    public String getModeValueByName(String name)
    {
        return this.modeNameValueMap.get(name);
    }

    public String getModeNameByValue(String value)
    {
        for (Map.Entry<String, String> entry : modeNameValueMap.entrySet())
        {
            if (entry.getValue().equals(value))
            {
                return entry.getKey();
            }
        }
        return null;
    }
}
