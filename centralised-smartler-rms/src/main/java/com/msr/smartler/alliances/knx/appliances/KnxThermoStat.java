package com.msr.smartler.alliances.knx.appliances;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.alliances.knx.KnxThermostatConfigBean;
import com.msr.smartler.alliances.knx.KnxUtils;
import com.msr.smartler.alliances.knx.services.KnxTcpRmsController;
import com.msr.smartler.core.appliances.AcWithHeating;
import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.appliances.StatePreserverElectrical;
import com.msr.smartler.core.appliances.StatefulElectrical;
import com.msr.smartler.core.beans.AcStatusBean;
import com.msr.smartler.core.beans.PreservableAcStatusBean;
import com.msr.smartler.core.exceptions.OperationFailedException;
import com.msr.smartler.core.exceptions.StatusNotReadableException;

import tuwien.auto.calimero.exception.KNXException;
import tuwien.auto.calimero.link.KNXLinkClosedException;
import tuwien.auto.calimero.process.ProcessCommunicator;

public class KnxThermoStat implements AirCondition, AcWithHeating, StatefulElectrical, StatePreserverElectrical
{
    private static final Log        log  = LogFactory.getLog(KnxThermoStat.class);

    private KnxTcpRmsController     controller;

    private ProcessCommunicator     pc;

    private KnxThermostatConfigBean config;

    private FanSpeed                fspeed;

    private double                  temp = 18d;                                   // minimum temperature is set to 18 dec C

    private AcStatusBean            statusBean;

    public KnxThermoStat(KnxTcpRmsController controller, ProcessCommunicator pc, KnxThermostatConfigBean config,
            FanSpeed fspeed)
    {
        this.controller = controller;
        this.pc = pc;
        this.config = config;
        this.fspeed = fspeed;
    }

    public KnxThermoStat(KnxTcpRmsController controller, ProcessCommunicator pc, KnxThermostatConfigBean config,
            AcStatusBean statusBean)
    {
        this.controller = controller;
        this.pc = pc;
        this.config = config;
        this.statusBean = statusBean;
        //this.temp = statusBean.getTemperature().intValue();
        this.temp = statusBean.getTemperature();
    }

    public KnxThermoStat(KnxTcpRmsController controller, ProcessCommunicator pc, KnxThermostatConfigBean config)
    {
        this.controller = controller;
        this.pc = pc;
        this.config = config;
    }

    @Override
    public String getName()
    {
        return AirCondition.NAME;
    }

    @Override
    public void on(Integer room) throws OperationFailedException
    {
        try
        {
            //KnxUtils.sendCommand(pc, config.getFanHighAddress(), Boolean.TRUE);
            KnxUtils.sendCommand(pc, config.getOnOffAddress(), Boolean.TRUE, room);
            setTemperature(room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Ac on operation failed. " + " room=" + room, e);
        }

    }

    @Override
    public void off(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(pc, config.getOnOffAddress(), Boolean.FALSE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Ac off operation failed. " + " room=" + room, e);
        }

    }

    @Override
    public void setTemperature(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendAcSetTempCommand(pc, config.getTempAddress(), temp, room);

            controller.broadcastFeedbackForRoom(room, Light.NAME, AirCondition.NAME, KnxTcpServiceComponent.NAME,
                    KnxTcpKeyCardComponent.NAME);
        }
        catch (KNXException | StatusNotReadableException e)
        //        catch (KNXException e)
        {
            throw new OperationFailedException("Ac set temp operation failed. " + " room=" + room, e);
        }
    }

    @Override
    public void incTemperature(Integer room) throws OperationFailedException
    {
        try
        {
            temp = (temp + config.getTempChangeStep()) <= 28.0 ? (temp + config.getTempChangeStep()) : temp;
            KnxUtils.sendAcSetTempCommand(pc, config.getTempAddress(), temp, room);
            //Since KNX Thermostat is delaying providing feedback we are setting target value and broadcast
            statusBean.setTemperature(new Double(temp));

            controller.broadcastFeedbackForRoom(room, Light.NAME, AirCondition.NAME, KnxTcpServiceComponent.NAME,
                    KnxTcpKeyCardComponent.NAME);
        }
        catch (KNXException | StatusNotReadableException e)
        //        catch (KNXException e)
        {
            throw new OperationFailedException("Ac set temp operation failed. " + " room=" + room, e);
        }

    }

    @Override
    public void decTemperature(Integer room) throws OperationFailedException
    {
        try
        {
            temp = (temp - config.getTempChangeStep()) >= 18.0 ? (temp - config.getTempChangeStep()) : temp;
            KnxUtils.sendAcSetTempCommand(pc, config.getTempAddress(), temp, room);
            //Since KNX Thermostat is delaying providing feedback we are setting target value and broadcast
            statusBean.setTemperature(new Double(temp));
            controller.broadcastFeedbackForRoom(room, Light.NAME, AirCondition.NAME, KnxTcpServiceComponent.NAME,
                    KnxTcpKeyCardComponent.NAME);
        }
        catch (KNXException | StatusNotReadableException e)
        //        catch (KNXException e)
        {
            throw new OperationFailedException("Ac set temp operation failed. " + " room=" + room, e);
        }

    }

    @Override
    public void setDefaultTemperature(Integer room) throws OperationFailedException
    {
        //        try
        //        {
        //            KnxUtils.sendAcSetTempCommand(pc, config.getTempAddress(), 18);
        //        }
        //        catch (KNXException e)
        //        {
        //            throw new OperationFailedException("Ac set temp operation failed.", e);
        //        }

    }

    @Override
    public void setFanSpeed(Integer room) throws OperationFailedException
    {
        if (fspeed == null)
        {
            throw new OperationFailedException("Speed Type Not Specify " + " room=" + room);
        }
        else
        {
            try
            {
                switch (fspeed)
                {
                    case LOW:
                        //KnxUtils.sendCommand(pc, config.getFanMidAddress(), 0);
                        //KnxUtils.sendCommand(pc, config.getFanHighAddress(), 0);
                        KnxUtils.sendCommand(pc, config.getFanLowAddress(), Boolean.TRUE, room);
                        break;
                    case MID:
                        //KnxUtils.sendCommand(pc, config.getFanMidAddress(), 0);
                        KnxUtils.sendCommand(pc, config.getFanMidAddress(), Boolean.TRUE, room);
                        //KnxUtils.sendCommand(pc, config.getFanLowAddress(), 0);
                        break;
                    case HIGH:
                        KnxUtils.sendCommand(pc, config.getFanHighAddress(), Boolean.TRUE, room);
                        //KnxUtils.sendCommand(pc, config.getFanHighAddress(), 0);
                        //KnxUtils.sendCommand(pc, config.getFanLowAddress(), 0);
                        break;
                }
            }
            catch (KNXException e)
            {
                throw new OperationFailedException("Ac on operation failed. " + " room=" + room, e);
            }
        }

    }

    @Override
    public void setHeatingMode(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(pc, config.getHeatCoolAddress(), Boolean.TRUE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Ac Set heating operation failed. " + " room=" + room, e);
        }

    }

    @Override
    public void setCoolingMode(Integer room) throws OperationFailedException
    {
        try
        {
            KnxUtils.sendCommand(pc, config.getHeatCoolAddress(), Boolean.FALSE, room);
        }
        catch (KNXLinkClosedException e)
        {
            throw new OperationFailedException("Ac Set cooling operation failed. " + " room=" + room, e);
        }

    }

    @Override
    public void preserveCurrentState(Integer room) throws OperationFailedException
    {
        if (statusBean != null)
        {
            ((PreservableAcStatusBean) statusBean).setPrevStatus(statusBean.getStatus());
            ((PreservableAcStatusBean) statusBean).setPrevStatusFan(statusBean.getStatusFan());
            ((PreservableAcStatusBean) statusBean).setPrevTemperature(statusBean.getTemperature());

        }
        else
        {
            throw new OperationFailedException("No current status is available to preserve " + " room=" + room);
        }

    }

    @Override
    public void resetToPrevState(Integer room) throws OperationFailedException
    {
        if (statusBean != null)
        {
            String prevStatus = ((PreservableAcStatusBean) statusBean).getPrevStatus();
            if (prevStatus != null)
            {
                this.temp = ((PreservableAcStatusBean) statusBean).getPrevTemperature();

                String strFanSpeed = ((PreservableAcStatusBean) statusBean).getPrevStatusFan();
                this.fspeed = FanSpeed.valueOf(strFanSpeed);

                statusBean.setStatusFan(strFanSpeed);

                if (prevStatus.equals(AirCondition.OPT_ON))
                {
                    statusBean.setOn(temp);
                }
                else
                {
                    statusBean.setOff();
                }
            }

            if (AirCondition.OPT_ON.equals(statusBean.getStatus()))
            {
                on(room);
                setFanSpeed(room);
            }
            else
            {
                off(room);
            }

        }
        else
        {
            throw new OperationFailedException("No current status is available to set " + " room=" + room);
        }
    }

}
