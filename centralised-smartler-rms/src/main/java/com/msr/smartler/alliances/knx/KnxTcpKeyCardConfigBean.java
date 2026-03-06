package com.msr.smartler.alliances.knx;

import java.util.List;
import java.util.Map;

public class KnxTcpKeyCardConfigBean
{

    private String                    id;

    private String                    switchFeedbackAddress;

    private Map<String, List<String>> operationToMultiOptIdMap;

    public KnxTcpKeyCardConfigBean(String id, String switchFeedbackAddress, Map<String, List<String>> multiOptIdMap)
    {

        this.id = id;
        this.switchFeedbackAddress = switchFeedbackAddress;
        this.operationToMultiOptIdMap = multiOptIdMap;
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getSwitchFeedbackAddress()
    {
        return switchFeedbackAddress;
    }

    public void setSwitchFeedbackAddress(String switchFeedbackAddress)
    {
        this.switchFeedbackAddress = switchFeedbackAddress;
    }

    public List<String> getMultiOptListForOperation(String operation)
    {
        return operationToMultiOptIdMap.get(operation);
    }

    @Override
    public String toString()
    {
        return "KnxTcpKeyCardConfigBean [id=" + id + ", switchFeedbackAddress=" + switchFeedbackAddress
                + ", operationToMultiOptIdMap=" + operationToMultiOptIdMap + "]";
    }

}
