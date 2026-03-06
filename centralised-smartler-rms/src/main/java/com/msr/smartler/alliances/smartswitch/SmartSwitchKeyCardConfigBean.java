package com.msr.smartler.alliances.smartswitch;

import java.util.List;
import java.util.Map;

public class SmartSwitchKeyCardConfigBean 
{

    private String id;
    
    private String address;

    private String ipAddress;
    
    private Integer room;

    private Map<String,List<String>> operationToMultiOptIdMap;


    public SmartSwitchKeyCardConfigBean(String id, String address, String ipAddress, Map<String,List<String>> multiOptIdMap, Integer room)
    {
        this.id = id;
        this.address = address;
        this.ipAddress = ipAddress;
        this.operationToMultiOptIdMap = multiOptIdMap;
        this.room = room;
    }

    public String getId()
    {
        return id;
    }
    
    public String getAddress()
    {
        return address;
    }

    public String getIpAddress()
    {
        return ipAddress;
    }

    public Integer getRoom() {
		return room;
	}

	public Map<String, List<String>> getOperationToMultiOptIdMap()
    {
        return operationToMultiOptIdMap;
    }

    public void setOperationToMultiOptIdMap(Map<String, List<String>> operationToMultiOptIdMap)
    {
        this.operationToMultiOptIdMap = operationToMultiOptIdMap;
    }

    public List<String> getMultiOptListForOperation(String operation)
    {
        return operationToMultiOptIdMap.get(operation);
    }
}
