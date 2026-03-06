package com.msr.smartler.alliances.knx.appliances;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.alliances.knx.KnxPanicAlarmConfigBean;
import com.msr.smartler.alliances.knx.KnxUtils;
import com.msr.smartler.alliances.knx.services.KnxTcpRmsController;
//import com.msr.smartler.alliances.msrpanicalarmtcpipservice.MsrPanicAlarmConfigBean;
//import com.msr.smartler.alliances.msrpanicalarmtcpipservice.services.MsrPanicAlarmTcpIpController;
import com.msr.smartler.core.appliances.SingleCommandAppliance;
import com.msr.smartler.core.exceptions.OperationFailedException;

import tuwien.auto.calimero.link.KNXLinkClosedException;
import tuwien.auto.calimero.process.ProcessCommunicator;

public class KnxPanicAlarm implements SingleCommandAppliance
{
    private static final Log        log           = LogFactory.getLog(KnxPanicAlarm.class);

    public static final String      NAME          = "PANIC-ALARM";

    public static final String      CMD_ALARM_ON  = "64";

    public static final String      CMD_ALARM_OFF = "00";

    public static final String      OPT_ON        = "ON";

    public static final String      OPT_OFF       = "OFF";

    public String                   id;

    private String                  alarmPanelIp;

    private String                  alarmLightAddress;

    private KnxTcpRmsController     controller;

    private KnxPanicAlarmConfigBean configBean;

    private String                  operation     = KnxPanicAlarm.OPT_OFF;

    private ProcessCommunicator     processCommunicator;

    //    public KnxPanicAlarm(KnxTcpRmsController controller, KnxTcpKeyCardConfigBean config)
    //    {
    //        this.controller = controller;
    //        this.id = config.getId();
    //        this.alarmPanelIp = config.getAlarmPanelIp();
    //        this.alarmLightAddress = config.getAlarmLightAddress();
    //    }

    public KnxPanicAlarm(KnxTcpRmsController controller, KnxPanicAlarmConfigBean configBean,
            ProcessCommunicator processCommunicator, String operation)
    {
        this.controller = controller;
        this.configBean = configBean;
        this.processCommunicator = processCommunicator;
        this.operation = operation;
    }

    @Override
    public void sendCommand(Integer room) throws OperationFailedException
    {
        try
        {
            log.debug(" sending panic alarm off request");
            KnxUtils.sendCommand(processCommunicator, configBean.getSwitchAddress(), Boolean.FALSE, room);
            log.debug(" send panic alarm off request successfully");
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Can't Send Knx panic alarm command", e);

        }
    }

    @Override
    public String getName()
    {
        return NAME;
    }
}
