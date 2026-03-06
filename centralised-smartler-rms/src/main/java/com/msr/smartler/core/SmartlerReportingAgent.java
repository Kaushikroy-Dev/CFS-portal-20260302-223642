package com.msr.smartler.core;

import java.util.List;
import java.util.Map;

import com.msr.smartler.core.beans.ConnectionStatus;
import com.msr.smartler.core.beans.ReportableComponent;

public interface SmartlerReportingAgent
{
    public Map<String, List<ReportableComponent>> getBoardWiseComponent(String electricalType);

    public ConnectionStatus retrieveConnectionStatus();

    public String getControllerDisplayName();

    static final String DEFAULT_CONTROLLER_IP_NAME = "DEFAULT";

}
