package com.msr.smartler.alliances.knx.services;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.alliances.knx.KnxPanicAlarmConfigBean;
import com.msr.smartler.alliances.knx.KnxUtils;
import com.msr.smartler.alliances.knx.appliances.KnxPanicAlarm;
import com.msr.smartler.alliances.knx.appliances.KnxTcpKeyCardComponent;
import com.msr.smartler.alliances.knx.appliances.KnxTcpServiceComponent;
import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.appliances.CeilingFan;
import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.beans.CeilingFanStatusBean;
import com.msr.smartler.core.exceptions.OperationFailedException;
import com.msr.smartler.core.exceptions.StatusNotReadableException;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;

import tuwien.auto.calimero.DetachEvent;
import tuwien.auto.calimero.dptxlator.DPTXlator8BitUnsigned;
import tuwien.auto.calimero.process.ProcessCommunicator;
import tuwien.auto.calimero.process.ProcessEvent;
import tuwien.auto.calimero.process.ProcessListener;

/**
 * class KnxTcpDataReceiveListener.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Sep 7, 2016
 */

//@Service("knx-tcp-data-receive-listener")
public class KnxTcpDataReceiveListener implements ProcessListener
{
    private static final Log log  = LogFactory.getLog(KnxTcpDataReceiveListener.class);

    KnxTcpRmsController      controller;

    ProcessCommunicator      pc;

    Integer                  room = null;

    public KnxTcpDataReceiveListener(KnxTcpRmsController controller, ProcessCommunicator pc, Integer room)
    {
        this.controller = controller;
        this.pc = pc;
        this.room = room;
    }

    @Override
    public void groupWrite(ProcessEvent event)
    {
        try
        {
            if (log.isDebugEnabled())
            {
                log.debug("group Write: " + event.getDestination() + " : " + event.getSourceAddr() + " room=" + room);
            }

            String controllerIp = controller.getIpforProcessCommunicator(pc);

            log.info("Recieved msg from knx with IP:  " + controllerIp + " room=" + room);

            //if (controller.isInitialFeedbackRecieved())
            if (controller.isInitialFeedbackRecieved(controllerIp))
            {
                processResponse(event);
            }
            else
            {
                log.warn("isInitialFeedbackRecieved still not recieved from controllerIp: " + controllerIp + " room="
                        + room);
            }
        }
        catch (Exception e)
        {
            log.error("error in groupWrite... ", e);
        }

    }

    @Override
    public void detached(DetachEvent event)
    {
        log.warn("Knx connection is lost at " + new Date() + ", Event :" + event + " room=" + room);
    }

    private void processResponse(ProcessEvent event)
    {
        // sanity check
        String groupAddress = event.getDestination().toString();
        String controllerIp = controller.getIpforProcessCommunicator(pc);
        log.info("Recieved msg from knx with IP:  " + controllerIp + ", group address: " + groupAddress + " room="
                + room);
        log.info("processResponse called for knxIp: " + controllerIp + ", group address: " + groupAddress + " room="
                + room);

        if (!controller.isExistLightStatus(groupAddress, controllerIp)
                && !controller.isExistCoolMasterStatus(groupAddress, controllerIp)
                && !controller.isExistThermostatStatus(groupAddress, controllerIp)
                && !controller.isExistServiceComponeStatus(groupAddress, controllerIp)
                && !controller.isExistCeilingFanFeedbackAddress(groupAddress, controllerIp)
                && !controller.isExistKeYCardFeedbackAddress(groupAddress, controllerIp)
                && !controller.isExistsPanicAlarmAdress(groupAddress, controllerIp))
        {
            //            if (log.isDebugEnabled() && SmartlerPropertiesManager.isDebugInPriority())
            //            {
            //                log.debug("Feedback address :" + groupAddress + " not configured in our system. So discarding"
            //                        + " room=" + room);
            //            }
            log.info("Feedback address :" + groupAddress + " not configured in our system. So discarding" + " room="
                    + room);
            return;
        }
        //        log.info("------------ configuration found ---------------");
        boolean broadcastFeedback = true;

        // Not using this variable anymore. To delete later
        String electricalType = null;
        try
        {
            if (controller.isExistLightStatus(groupAddress, controllerIp))
            {

                if (controller.isExistLightDimmingAddressSet(groupAddress, controllerIp))
                {
                    int value = KnxUtils.asUnsigned(event, DPTXlator8BitUnsigned.DPT_SCALING.getID());
                    if (value > 0)
                    {
                        controller.getLightStatus(groupAddress, controllerIp).setOn(value);
                        controller.getLightStatus(groupAddress, controllerIp).setRampValue(value);
                    }
                    else
                    {
                        controller.getLightStatus(groupAddress, controllerIp).setOff();;
                    }

                }
                else
                {
                    if (KnxUtils.asBool(event))
                    {
                        controller.getLightStatus(groupAddress, controllerIp).setOn();
                    }
                    else
                    {
                        controller.getLightStatus(groupAddress, controllerIp).setOff();
                    }
                    broadcastFeedback = !controller.getLightStatus(groupAddress, controllerIp).isDimmable();
                }
                electricalType = Light.NAME;
            }
            else if (controller.isExistCeilingFanFeedbackAddress(groupAddress, controllerIp))
            {
                CeilingFanStatusBean fanStatus = controller.getCeilingFanStatus(groupAddress, controllerIp);
                if (controller.isExistingFanSwitchFeedbackAddress(groupAddress, controllerIp))
                {
                    boolean isOnStatus = KnxUtils.asBool(event);
                    if (isOnStatus)
                    {
                        int fanSpeed = fanStatus.getSpeedValue();
                        if (fanSpeed == 0)
                        {
                            fanSpeed = controller.getDefaultCeilingFanSpeed();
                        }
                        fanStatus.setOn(fanSpeed);
                    }
                    else
                    {
                        fanStatus.setOff();
                    }
                }
                if (controller.isExistingFanSpeedFeedbackAddress(groupAddress, controllerIp))
                {
                    int intFanSpeed = KnxUtils.asUnsigned(event, DPTXlator8BitUnsigned.DPT_VALUE_1_UCOUNT.getID());

                    if (intFanSpeed > 0)
                        fanStatus.setOn(intFanSpeed);
                    else
                        fanStatus.setOff();
                }
            }
            else if (controller.isExistServiceComponeStatus(groupAddress, controllerIp))
            {

                if (KnxUtils.asBool(event))
                {
                    controller.getServieComponentStatus(groupAddress, controllerIp)
                            .setStatus(KnxTcpServiceComponent.STATUS_ON);
                }
                else
                {
                    controller.getServieComponentStatus(groupAddress, controllerIp)
                            .setStatus(KnxTcpServiceComponent.STATUS_OFF);
                }
                electricalType = KnxTcpServiceComponent.NAME;
            }

            else if (controller.isExistKeYCardFeedbackAddress(groupAddress, controllerIp))
            {
//                log.info("keycard feedback recieved");
                if (KnxUtils.asBool(event))
                {
//                    log.info("keycard feedback recieved on");
                    controller.getKeyCardComponentStatus(groupAddress, controllerIp)
                            .setStatus(KnxTcpKeyCardComponent.STATUS_ON);
                }
                else
                {
//                    log.info("keycard feedback recieved off");
                    controller.getKeyCardComponentStatus(groupAddress, controllerIp)
                            .setStatus(KnxTcpKeyCardComponent.STATUS_OFF);
                }
//                log.info("keycard feedback process success");
                electricalType = KnxTcpKeyCardComponent.NAME;

            }
            else if (controller.isExistCoolMasterStatus(groupAddress, controllerIp))
            {
                if (controller.isExistCoolmasterTempAddressSet(groupAddress, controllerIp))
                {

                    int tempValue = (int) KnxUtils.asFloat(event, false);
                    if (log.isDebugEnabled())
                    {
                        log.debug(
                                "Cool master temp : " + tempValue + " for address :" + groupAddress + " room=" + room);
                    }

                    controller.getCoolMasterStatus(groupAddress, controllerIp).setOn((double) tempValue);

                }
                else
                {
                    boolean status = KnxUtils.asBool(event);
                    if (status)
                    {
                        if (log.isDebugEnabled())
                        {
                            log.debug("Cool Master Status : ON " + " for address :" + groupAddress + " room=" + room);
                        }
                        controller.getCoolMasterStatus(groupAddress, controllerIp).setOn((double) 20);
                    }
                    else
                    {
                        if (log.isDebugEnabled())
                        {
                            log.debug("Cool Master Status : OFF " + " for address :" + groupAddress + " room=" + room);
                        }
                        controller.getCoolMasterStatus(groupAddress, controllerIp).setOff();
                    }

                }

                electricalType = AirCondition.NAME;
            }
            else if (controller.isExistThermostatStatus(groupAddress, controllerIp))
            {

                if (controller.isExistThermostatFanAddressSet(groupAddress, controllerIp))
                {
                    int status = Math.abs(KnxUtils.asControl(event));
                    if (status > 0)
                    {
                        if (log.isDebugEnabled())
                        {
                            log.debug("KNX Thermostat FAN Status : " + status + " for address :" + groupAddress
                                    + " room=" + room);
                        }

                        Map<Integer, String> fanSpeedConstantMap = controller
                                .getThermostatSwitchFbAddressConfigBeanMap(groupAddress, controllerIp)
                                .getFanSpeedConstantMap();
                        controller.getThermostatStatus(groupAddress, controllerIp)
                                .setStatusFan(fanSpeedConstantMap.get(status));
                    }
                    else
                    {
                        if (log.isDebugEnabled())
                        {
                            log.debug(
                                    "KNX Thermostat Status : OFF " + " for address :" + groupAddress + " room=" + room);
                        }
                        controller.getThermostatStatus(groupAddress, controllerIp).setOff();
                    }
                }
                else if (controller.isExistsThermostatTempAddress(groupAddress, controllerIp))
                {
                    controller.getThermostatStatus(groupAddress, controllerIp)
                            .setTemperature(KnxUtils.asFloat(event, false));
                    /*
                    this is commented due to temp feedback address unknown
                    if (controller.isExistCoolmasterTempAddressSet(groupAddress))
                    {
                    
                      int tempValue = (int) KnxUtils.asFloat(event, false);
                      if (log.isDebugEnabled())
                      {
                          log.debug("Cool master temp : " + tempValue + " for address :" + groupAddress);
                      }
                    
                      controller.getCoolMasterStatus(groupAddress).setOn((double) tempValue);
                    
                    }                  
                    */
                }
                //TODO - else if Heating or Cooling Feedback address 

                electricalType = AirCondition.NAME;
            }

            else if (controller.isExistsPanicAlarmAdress(groupAddress, controllerIp))
            {
//                log.info("-------------=-=-=-=-= PANIC ALARM --------------------");
                log.debug(" process response for panic alarm with address " + event.getDestination().toString()
                        + " room=" + room);

                KnxPanicAlarmConfigBean panicAlarmConfigBean = controller.getPanicAlarmConfigBean(groupAddress,
                        controllerIp);

                if (Objects.isNull(panicAlarmConfigBean))
                {
                    log.info(" No Panic Alarm config object found " + " room=" + room);
                }
                else
                {
                    log.info(" panic alarm config " + panicAlarmConfigBean + " room=" + room);

                    controller.sendPanicAlarmtoZenith(room);
                }
                electricalType = KnxPanicAlarm.NAME;

            }

        }
        catch (Exception e)
        {
            log.error("Caught Error on feedback from KNX network." + " room=" + room, e);
        }

        try
        {
            if (KnxTcpKeyCardComponent.NAME.equals(electricalType))
            {
                //                Integer room = controller.getRoomForKnxIp(controllerIp);
                controller.processAfterKnxKeycardOperation(room);
            }

            if (KnxPanicAlarm.NAME.equals(electricalType))
            {
                log.info("-------------=-=-=-=-= PANIC ALARM --------------------");
                log.debug("post zenith api call  process  for panic alarm " + " room=" + room);
                controller.processAfterKnxPanicAlarmOperation(
                        controller.getPanicAlarmConfigBean(groupAddress, controllerIp), room);
            }

            if (broadcastFeedback)
            {
                log.info("going to broadcast");
                //                try
                //                {
                //                    Integer room = controller.getRoomForKnxIp(controllerIp);
                controller.broadcastFeedbackForRoom(room, Light.NAME, AirCondition.NAME, KnxTcpServiceComponent.NAME,
                        CeilingFan.NAME, KnxTcpKeyCardComponent.NAME);
                //                }
                //                catch (IOException e)
                //                {
                //                    log.error("Could not broadcast as " + e.getMessage());
                //                }
            }
        }
        catch (StatusNotReadableException | OperationFailedException e)
        {
            log.error(e.getMessage(), e);
        }
    }

}
