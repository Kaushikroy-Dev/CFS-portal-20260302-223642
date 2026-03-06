package com.msr.smartler;

import static com.msr.smartler.core.ApplicationComponentFinder.getApplicationContext;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.util.CollectionUtils;

import com.msr.smartler.alliances.irblaster.appliances.IrBlaster;
import com.msr.smartler.alliances.irblaster.service.IrBlasterController;
import com.msr.smartler.alliances.knx.appliances.KnxPanicAlarm;
import com.msr.smartler.alliances.knx.appliances.KnxTcpKeyCardComponent;
import com.msr.smartler.alliances.knx.appliances.KnxTcpServiceComponent;
import com.msr.smartler.alliances.knx.services.KnxTcpRmsController;
import com.msr.smartler.alliances.msrthermostattcpip.services.MsrThermostatTcpIpController;
import com.msr.smartler.alliances.smartswitch.appliances.KeyCardEnum;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchRinger;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchServiceComponent;
import com.msr.smartler.alliances.smartswitch.services.SmartSwitchController;
import com.msr.smartler.core.CommandSource;
import com.msr.smartler.core.MoodSchedularInitaitor;
import com.msr.smartler.core.RmsController;
import com.msr.smartler.core.SmartlerReportingAgent;
import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.appliances.Door;
import com.msr.smartler.core.appliances.Drape;
import com.msr.smartler.core.appliances.Electrical;
import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.appliances.Scene;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.beans.ConnectionStatus;
import com.msr.smartler.core.beans.MultiOperationBean;
import com.msr.smartler.core.beans.MultiOperationWrapper;
import com.msr.smartler.core.beans.MultiOpsConfigBean;
import com.msr.smartler.core.beans.MultiOpsConfigBean.MultiOperation;
import com.msr.smartler.core.beans.MultiOpsConfigBean.Operation;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.beans.SmartlerConfigBean;
import com.msr.smartler.core.beans.SmartlerConfigBean.Component;
import com.msr.smartler.core.beans.SmartlerConfigBean.ControllerIrBlaster;
import com.msr.smartler.core.beans.SmartlerConfigBean.ControllerKnxTcp;
import com.msr.smartler.core.beans.SmartlerConfigBean.ControllerMsrThermostatTcpIp;
import com.msr.smartler.core.beans.SmartlerConfigBean.ControllerSmartSwitch;
import com.msr.smartler.core.exceptions.ConfigurationException;
import com.msr.smartler.core.exceptions.ControllerInitializedException;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.exceptions.OperationFailedException;
import com.msr.smartler.core.exceptions.RequestFailedException;
import com.msr.smartler.core.exceptions.StatusNotReadableException;
import com.msr.smartler.core.utils.CommonUtils;
import com.msr.smartler.core.utils.JaxbObjectFactory;
import com.msr.smartler.core.utils.JsonObjectFactory;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;
import com.msr.smartler.log.ActivityLogger;

import jakarta.annotation.PostConstruct;

/**
 * class RmsControllerLookup.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 16, 2016
 */

@org.springframework.stereotype.Component("rms-controller-lookup")
@DependsOn({ "application-component-finder" })
public final class RmsControllerLookup {
    private static Log log = LogFactory
            .getLog(RmsControllerLookup.class);

    private static final String CONFIG_FILE_NAME = "config-smartler.xml";

    private static final String ALL_MAPPINGS_STRING = "ALL";

    private static Map<Integer, String> controllerIdMappings = new LinkedHashMap<>();

    private Map<String, Map<String, String>> operationControllerMappings = new HashMap<>();

    // private Map<String, List<MultiOperationWrapper>> multiOperationMappings = new
    // HashMap<>();
    private Map<Integer, Map<String, List<MultiOperationWrapper>>> roomWiseMultiOperationMappings = new HashMap<>();

    // private Map<String, MultiOperationBean> multiOperationBeanMappings = new
    // HashMap<>();
    private Map<Integer, Map<String, MultiOperationBean>> roomWiseMultiOperationBeanMappings = new HashMap<>();

    private Set<String> activeControllers = null;

    private Set<RmsController> activeControllerList = new HashSet<>();

    private HashMap<String, Set<String>> reportingControllerCompMap = new HashMap<>();

    private final ExecutorService executer = Executors
            .newCachedThreadPool();

    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String CONFIG_FILE_LOCATION;

    @Value("${smartler.location.config.room.dir:/usr/local/smartler/config/rooms/}")
    private String CONFIG_ROOM_LOCATION;

    private String CONFIG_MULTIOPT_FILE_NAME = "config-multiopt.xml";

    static {
        // controllerIdMappings.put(1, CbusRmsController.NAME);
        controllerIdMappings.put(2, KnxTcpRmsController.NAME);
        // controllerIdMappings.put(3, CoolMasterController.NAME);
        // controllerIdMappings.put(4, HoneywellInncomRmsController.NAME);
        controllerIdMappings.put(5, SmartSwitchController.NAME);
        controllerIdMappings.put(6, IrBlasterController.NAME);
        // controllerIdMappings.put(7, KeytronicsController.NAME);
        // controllerIdMappings.put(8, LeoRmsController.NAME);
        // controllerIdMappings.put(9, KolorsController.NAME);
        // controllerIdMappings.put(10, RingerController.NAME);
        // controllerIdMappings.put(11, MsrThermostatController.NAME);
        // controllerIdMappings.put(12, MsrVallayServiceController.NAME);
        // controllerIdMappings.put(13, MsrSecurityServiceController.NAME);
        // controllerIdMappings.put(14, SmartSwitchSerialController.NAME);
        // controllerIdMappings.put(15, LutronSerailController.NAME);
        // controllerIdMappings.put(16, SecondaryTcpDeviceController.NAME);
        // controllerIdMappings.put(17, PambaSerialRmsController.NAME);
        // controllerIdMappings.put(18, HrcController.NAME);
        // controllerIdMappings.put(19, LutronTcpIpController.NAME);
        // controllerIdMappings.put(20, DaikinAcController.NAME);
        // controllerIdMappings.put(21, MsrPanicAlarmTcpIpController.NAME);
        // controllerIdMappings.put(22, PambaTcpRmsController.NAME);
        controllerIdMappings.put(23, MsrThermostatTcpIpController.NAME);
        // controllerIdMappings.put(24, InterelController.NAME);
        // controllerIdMappings.put(25, MsrSecurityServiceTcpipController.NAME);
    }

    // @Autowired
    // private MoodSchedularInitaitor moodSchedular;

    @Autowired
    private ActivityLogger activityLogger;

    @PostConstruct
    private void initializeController() {
        boolean isExit = false;

        try {
            log.info(" ======================= Application Running =====================");
            SmartlerConfigBean config = JaxbObjectFactory.unmarshal(SmartlerConfigBean.class,
                    new File(CONFIG_FILE_LOCATION + CONFIG_FILE_NAME));

            activeControllers = getActiveControllers(config);
            loadConfiguration(config, activeControllers);

            // if activeControolers is empty there is no need to initialize group commands
            if (!activeControllers.isEmpty()) {
                loadMultiOperationConfiguration(config);
            }

            for (String controllerId : activeControllers) {
                try {
                    RmsController controller = (RmsController) getApplicationContext().getBean(controllerId);
                    controller.initialize();
                    activeControllerList.add(controller);
                } catch (ControllerInitializedException e) {
                    log.error("Unable to initialize rms controller id " + controllerId, e);
                    isExit = true;
                }
            }

            MoodSchedularInitaitor.initiateSchedular();
        } catch (MarshalUnmarshalException | ConfigurationException | OperationFailedException e) {
            log.error("Unable to load smartler configuration.", e);
            isExit = true;
        }

        if (isExit) {
            log.error("System is stopping due to some uninitialize error...");
            System.exit(1);
        }
    }

    /**
     * Entry point of all request from app (android, ios etc)
     * 
     * @param message the Json String
     */
    public void processRequest(String message, CommandSource src, Integer room) {
        try {
            log.info("In processRequest=> src: " + src + ", message: " + message + " , room=" + room);

            RequestMessageBean bean = JsonObjectFactory.unmarshal(RequestMessageBean.class, message);

            if (SmartlerPropertiesManager.isUserActivityTracerEnabled()) {
                activityLogger.printLog(bean, src, room);
            }

            switch (bean.getOpt()) {

                case "STATUS":
                    Map<String, String> _map = operationControllerMappings.get(bean.getComp());
                    if (_map == null) {
                        throw new RequestFailedException(
                                "Status requesting is not supported for component type " + bean.getComp());
                    }
                    Set<String> controllers = new HashSet<String>(_map.values());
                    for (String controllerId : controllers) {
                        RmsController controller = (RmsController) getApplicationContext().getBean(controllerId);
                        // controller.broadcastFeedback(bean.getComp());
                        controller.broadcastFeedbackForRoom(room, bean.getComp());
                    }

                    break;

                case "MULTI_OPT":

                    Map<String, List<MultiOperationWrapper>> multiOperationMappings = roomWiseMultiOperationMappings
                            .get(room);
                    if (multiOperationMappings != null) {
                        if (multiOperationMappings.containsKey(bean.getId())) {

                            Map<String, MultiOperationBean> multiOperationBeanMappings = roomWiseMultiOperationBeanMappings
                                    .get(room);
                            if (multiOperationBeanMappings != null) {
                                boolean isMutioperationActive = false;
                                MultiOperationBean multiOperationBean = multiOperationBeanMappings.get(bean.getId());
                                String strStartTiming = multiOperationBean.getStartTime();
                                String strEndTiming = multiOperationBean.getEndTime();
                                if (strStartTiming != null && strEndTiming != null) {
                                    Calendar startCalendar = Calendar.getInstance();
                                    String[] startTimeSlice = strStartTiming.split(":");
                                    startCalendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(startTimeSlice[0]));
                                    startCalendar.set(Calendar.MINUTE, Integer.parseInt(startTimeSlice[1]));
                                    startCalendar.set(Calendar.MILLISECOND, 0);
                                    startCalendar.set(Calendar.SECOND, 0);

                                    Calendar endCalendar = Calendar.getInstance();
                                    String[] endTimeSlice = strEndTiming.split(":");
                                    endCalendar.set(Calendar.MILLISECOND, 0);
                                    endCalendar.set(Calendar.SECOND, 0);
                                    endCalendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(endTimeSlice[0]));
                                    endCalendar.set(Calendar.MINUTE, Integer.parseInt(endTimeSlice[1]));

                                    // if (endCalendar.before(startCalendar))
                                    // {
                                    // endCalendar.add(Calendar.DAY_OF_MONTH, 1);
                                    // }

                                    if (log.isDebugEnabled()) {
                                        log.debug("End Calender timing : " + endCalendar);
                                    }

                                    Calendar currentTimeCal = Calendar.getInstance();
                                    currentTimeCal.set(Calendar.MILLISECOND, 0);
                                    Date currentTime = currentTimeCal.getTime();

                                    if (currentTimeCal.after(startCalendar) && startCalendar.after(endCalendar)) {
                                        endCalendar.add(Calendar.DAY_OF_MONTH, 1);
                                    } else if (currentTimeCal.before(startCalendar)
                                            && startCalendar.after(endCalendar)) {
                                        startCalendar.add(Calendar.DAY_OF_MONTH, -1);
                                    }

                                    log.info("start date time " + startCalendar.getTime());
                                    log.info("end date time " + endCalendar.getTime());
                                    log.info("current date time " + currentTimeCal.getTime());

                                    if (currentTime.after(startCalendar.getTime())
                                            && currentTime.before(endCalendar.getTime())) {
                                        isMutioperationActive = true;
                                    } else {
                                        isMutioperationActive = false;
                                    }
                                } else {
                                    isMutioperationActive = true;
                                }

                                if (isMutioperationActive) {
                                    List<MultiOperationWrapper> multiOperations = multiOperationMappings
                                            .get(bean.getId());
                                    if (multiOperationBean.isAsync()) {
                                        executer.execute(new AsyncMultioptRunner(bean.getId(), multiOperations, room));
                                    } else {
                                        processMultiOperation(bean.getId(), multiOperations, room);
                                    }
                                } else {
                                    log.info("MultiOpt ID : " + bean.getId() + " StartTime : " + strStartTiming
                                            + " and End Time : " + strEndTiming + " is not active now");
                                }
                            } else {
                                log.warn("No multiOperationBeanMappings found for room: " + room);
                            }
                        } else {
                            log.warn("No Multiopt is configured for ID : " + bean.getId());
                        }
                    } else {
                        log.warn("No Multiopt is configured for room=" + room);
                    }

                    break;

                default:
                    String _controllerId = retrieveControllerNameFromMappingId(bean.getComp(), bean.getId());

                    RmsController controller = (RmsController) getApplicationContext().getBean(_controllerId);
                    log.debug("Before calling findElectricalInstanceForRoom,  Controller is: " + controller.getName()
                            + ", room is:" + room);
                    Electrical electrical = controller.findElectricalInstanceForRoom(bean, room);

                    Command command = controller.findOperation(electrical, bean);

                    command.execute(room);
            }

        }

        catch (RequestFailedException | MarshalUnmarshalException | OperationFailedException
                | StatusNotReadableException e) {
            log.error("Can't process (1) message : " + message, e);
        } catch (Exception e) {
            log.error("Can't process (2) message : " + message, e);
        }
    }

    private class AsyncMultioptRunner implements Runnable {
        private String multiOptId;

        private Integer room;

        private List<MultiOperationWrapper> multiOperations;

        AsyncMultioptRunner(String multiOptId, List<MultiOperationWrapper> multiOperations, Integer room) {
            this.multiOptId = multiOptId;
            this.multiOperations = multiOperations;
            this.room = room;
        }

        @Override
        public void run() {
            log.debug("Executing Multiopt Id : " + multiOptId + " asynchronously");
            processMultiOperation(multiOptId, multiOperations, room);
        }
    }

    private class AsyncCommandRunner implements Runnable {
        private Command command;

        private Integer room;

        AsyncCommandRunner(Command command, Integer room) {
            this.command = command;
            this.room = room;
        }

        @Override
        public void run() {
            log.debug("Executing command asynchronously room=" + room);
            try {
                command.execute(room);
            } catch (OperationFailedException e) {
                log.error("Operation Failed Exception occurred for Command room=" + room);
            }
        }
    }

    private void processMultiOperation(String multiOptId, List<MultiOperationWrapper> multiOperations, Integer room) {
        log.debug("processMultiOperation called for multiopt id : " + multiOptId);
        try {
            for (MultiOperationWrapper opt : multiOperations) {
                String _controllerId = opt.getControllerId();
                RmsController controller = (RmsController) getApplicationContext().getBean(_controllerId);
                Electrical electrical = controller.findElectricalInstanceForRoom(opt.getMsgBean(), room);
                Command command = controller.findOperation(electrical, opt.getMsgBean());
                try {
                    Thread.sleep(opt.getInitialDelay());
                } catch (InterruptedException ignore) {
                }
                if (opt.isAsync()) {
                    executer.execute(new AsyncCommandRunner(command, room));
                } else {
                    command.execute(room);
                }

            }
        } catch (RequestFailedException rfe) {
            log.error("Request Failed Exception occurred for Multiopt Id " + multiOptId, rfe);
        } catch (OperationFailedException ofe) {
            log.error("Operation Failed Exception occurred for Multiopt Id " + multiOptId, ofe);
        }
    }

    // public ArrayList<ConnectionStatus> retrieveConnectionStatus()
    // {
    // ArrayList<ConnectionStatus> connections = new ArrayList<>();
    // for (String controllerId : activeControllers)
    // {
    // SmartlerReportingAgent controller = (SmartlerReportingAgent)
    // getApplicationContext().getBean(controllerId);
    // ConnectionStatus status = controller.retrieveConnectionStatus();
    // if (!status.getConnections().isEmpty())
    // {
    // connections.add(controller.retrieveConnectionStatus());
    // }
    // }
    // return connections;
    // }
    public ArrayList<ConnectionStatus> retrieveConnectionStatus() {
        ArrayList<ConnectionStatus> connections = new ArrayList<>();
        for (String controllerId : activeControllers) {
            SmartlerReportingAgent controller = (SmartlerReportingAgent) getApplicationContext().getBean(controllerId);
            ConnectionStatus status = controller.retrieveConnectionStatus();
            if (!status.getConnections().isEmpty()) {
                log.debug("==================  Connection " + status.getConnections());

                Map<String, List<ConnectionStatus.Connection>> nameWiseConnection = status.getConnections().stream()
                        .collect(Collectors.groupingBy(ConnectionStatus.Connection::getName));

                log.debug("================== Map Connection " + nameWiseConnection);

                for (Map.Entry<String, List<ConnectionStatus.Connection>> entry : nameWiseConnection.entrySet()) {
                    String conName = entry.getKey().equals(SmartlerReportingAgent.DEFAULT_CONTROLLER_IP_NAME) ? ""
                            : " - " + entry.getKey();

                    ConnectionStatus connectionStatus = new ConnectionStatus(
                            status.getControllerName().concat(conName));

                    List<ConnectionStatus.Connection> cns = entry.getValue().stream().map(cn -> {
                        cn.setName(null);
                        return cn;
                    }).collect(Collectors.toList());

                    connectionStatus.addConnections(cns);
                    connections.add(connectionStatus);
                }

            }
        }
        log.debug("=================  CONNECTIONS LIST " + connections);
        return connections;
    }

    /**
     * Collect all active controllers based on configuration (config-smartler.xml)
     * 
     * @param config the SmartlerConfigBean
     * @return Set<String> list of controller spring configured ids
     * @throws ConfigurationException
     */
    private Set<String> getActiveControllers(SmartlerConfigBean config) throws ConfigurationException {
        Set<String> activeControllers = new LinkedHashSet<String>();

        for (Integer controllerId : controllerIdMappings.keySet()) {
            String controllerName = controllerIdMappings.get(controllerId);

            switch (controllerName) {
                // case CbusRmsController.NAME:
                // ControllerCbus cbus = config.getControllers().getControllerCbus();
                // if (cbus != null && cbus.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                //
                case KnxTcpRmsController.NAME:
                    ControllerKnxTcp knx = config.getControllers().getControllerKnxTcp();

                    if (knx != null && knx.isEnable()) {
                        activeControllers.add(controllerName);
                    }
                    break;

                // case CoolMasterController.NAME:
                // ControllerCoolMaster coolmaster =
                // config.getControllers().getControllerCoolmaster();
                //
                // if (coolmaster != null && coolmaster.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                //
                // case HoneywellInncomRmsController.NAME:
                // ControllerHoneywellInncom inncom =
                // config.getControllers().getControllerHoneywellInncom();
                // if (inncom != null && inncom.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;

                case SmartSwitchController.NAME:
                    ControllerSmartSwitch smartSwitch = config.getControllers().getControllerSmartSwitch();

                    if (smartSwitch != null && smartSwitch.isEnable()) {
                        activeControllers.add(controllerName);
                    }
                    break;

                case IrBlasterController.NAME:
                    ControllerIrBlaster irBlaster = config.getControllers().getControllerIrBlaster();

                    if (irBlaster != null && irBlaster.isEnable()) {
                        activeControllers.add(controllerName);
                    }
                    break;
                //
                // case KeytronicsController.NAME:
                // ControllerKeytronics keytronics =
                // config.getControllers().getControllerKeytronics();
                //
                // if (keytronics != null && keytronics.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                //
                // case KolorsController.NAME:
                // ControllerKolors kolors = config.getControllers().getControllerKolors();
                // if (kolors != null && kolors.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                //
                // case LeoRmsController.NAME:
                // ControllerLeo leo = config.getControllers().getControllerLeo();
                // if (leo != null && leo.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                // case RingerController.NAME:
                // ControllerRinger ringer = config.getControllers().getControllerRinger();
                // if (ringer != null && ringer.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                //
                // case MsrThermostatController.NAME:
                // ControllerMsrThermostat msrThermostat =
                // config.getControllers().getControllerMsrThermostat();
                //
                // if (msrThermostat != null && msrThermostat.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                // case MsrVallayServiceController.NAME:
                // ControllerMsrVallayService msrVallayService = config.getControllers()
                // .getControllerMsrVallayService();
                //
                // if (msrVallayService != null && msrVallayService.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                // case MsrSecurityServiceController.NAME:
                // ControllerMsrSecurityService msrSecurityService = config.getControllers()
                // .getControllerMsrsecurityService();
                //
                // if (msrSecurityService != null && msrSecurityService.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;

                // case SmartSwitchSerialController.NAME:
                // ControllerSmartSwitchSerial smartSwitchSerial = config.getControllers()
                // .getControllerSmartSwitchSerial();
                //
                // if (smartSwitchSerial != null && smartSwitchSerial.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;

                // case LutronSerailController.NAME:
                // ControllerLutronSerial lutronSerailController =
                // config.getControllers().getControllerLutronSerail();
                //
                // if (lutronSerailController != null && lutronSerailController.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                //
                // case SecondaryTcpDeviceController.NAME:
                // ControllerTcpSecondaryDevice tcpSecondaryDeviceController =
                // config.getControllers()
                // .getControllerTcpSecondaryDevice();
                //
                // if (tcpSecondaryDeviceController != null &&
                // tcpSecondaryDeviceController.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                // case PambaSerialRmsController.NAME:
                // ControllerSerialPamba pamba = config.getControllers().getControllerPamba();
                //
                // if (pamba != null && pamba.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                //
                // case HrcController.NAME:
                // ControllerHrc hrc = config.getControllers().getControllerHrc();
                //
                // if (hrc != null && hrc.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                //
                // case LutronTcpIpController.NAME:
                // ControllerLutronTcpIp controllerLutronTcpIp =
                // config.getControllers().getControllerLutronTcpIp();
                //
                // if (controllerLutronTcpIp != null && controllerLutronTcpIp.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                //
                // case DaikinAcController.NAME:
                // ControllerDaikinAirCondition daikinAc =
                // config.getControllers().getControllerDaikinAirCondition();
                //
                // if (daikinAc != null && daikinAc.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                // case MsrPanicAlarmTcpIpController.NAME:
                // ControllerMsrPanicAlarmTcpIp msrPanicAlarm = config.getControllers()
                // .getControllerMsrPanicAlarmTcpIp();
                //
                // if (msrPanicAlarm != null && msrPanicAlarm.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                //
                // case PambaTcpRmsController.NAME:
                // ControllerPambaTcpIp controllerPambaTcpIp =
                // config.getControllers().getControllerPambaTcpIp();
                //
                // if (controllerPambaTcpIp != null && controllerPambaTcpIp.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                case MsrThermostatTcpIpController.NAME:
                    ControllerMsrThermostatTcpIp msrThermostatTcpIp = config.getControllers()
                            .getControllerMsrThermostatTcpIp();

                    if (msrThermostatTcpIp != null && msrThermostatTcpIp.isEnable()) {
                        activeControllers.add(controllerName);
                    }
                    break;
                // case InterelController.NAME:
                // ControllerInterel interelController = config.getControllers()
                // .getControllerInterel();
                //
                // if (interelController != null && interelController.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                // case MsrSecurityServiceTcpipController.NAME:
                // TcpipControllerMsrSecurityService tcpipControllerMsrSecurityService =
                // config.getControllers()
                // .getTcpipControllerMsrSecurityService();
                // if(tcpipControllerMsrSecurityService != null &&
                // tcpipControllerMsrSecurityService.isEnable())
                // {
                // activeControllers.add(controllerName);
                // }
                // break;
                default:
                    throw new ConfigurationException(
                            controllerName + " controller is not supported by Smartler System");
            }
        }
        return activeControllers;
    }

    /**
     * Load configured components mappings
     * 
     * @param config            the SmartlerConfigBean
     * @param activeControllers the Set<String>
     * @throws ConfigurationException
     */
    private void loadConfiguration(SmartlerConfigBean config, Set<String> activeControllers)
            throws ConfigurationException {
        for (String controllerName : activeControllers) {
            switch (controllerName) {
                // case CbusRmsController.NAME:
                //
                // ControllerCbus cbus = config.getControllers().getControllerCbus();
                //
                // if (cbus.getLight() != null && cbus.getLight().isEnable())
                // {
                // cacheConfiguration(cbus.getLight(), controllerName, Light.NAME);
                // }
                // if (cbus.getDrape() != null && cbus.getDrape().isEnable())
                // {
                // cacheConfiguration(cbus.getDrape(), controllerName, Drape.NAME);
                // }
                // if (cbus.getDoor() != null && cbus.getDoor().isEnable())
                // {
                // cacheConfiguration(cbus.getDoor(), controllerName, Door.NAME);
                // }
                // if (cbus.getCeilingFan() != null && cbus.getCeilingFan().isEnable())
                // {
                // cacheConfiguration(cbus.getCeilingFan(), controllerName, CeilingFan.NAME);
                // }
                //
                // break;
                //
                case KnxTcpRmsController.NAME:

                    ControllerKnxTcp knx = config.getControllers().getControllerKnxTcp();

                    if (knx.getLight() != null && knx.getLight().isEnable()) {
                        cacheConfiguration(knx.getLight(), controllerName, Light.NAME);
                    }
                    if (knx.getDrape() != null && knx.getDrape().isEnable()) {
                        cacheConfiguration(knx.getDrape(), controllerName, Drape.NAME);
                    }

                    if (knx.getDoor() != null && knx.getDoor().isEnable()) {
                        cacheConfiguration(knx.getDoor(), controllerName, Door.NAME);
                    }

                    if (knx.getAcCoolmaster() != null && knx.getAcCoolmaster().isEnable()) {
                        cacheConfiguration(knx.getAcCoolmaster(), controllerName, AirCondition.NAME);
                    }

                    if (knx.getThermostat() != null && knx.getThermostat().isEnable()) {
                        // Setting electrical type as Aircondition due to from app it will be called as
                        // aircondition
                        cacheConfiguration(knx.getThermostat(), controllerName, AirCondition.NAME);
                    }

                    if (knx.getScene() != null && knx.getScene().isEnable()) {
                        cacheConfiguration(knx.getScene(), controllerName, Scene.NAME);
                    }
                    if (knx.getService() != null && knx.getService().isEnable()) {
                        cacheConfiguration(knx.getService(), controllerName, KnxTcpServiceComponent.NAME);
                    }
                    if (knx.getKeycard() != null && knx.getKeycard().isEnable()) {
                        cacheConfiguration(knx.getKeycard(), controllerName, KnxTcpKeyCardComponent.NAME);
                    }
                    if (knx.getPanicAlarm() != null && knx.getPanicAlarm().isEnable()) {
                        log.debug(" caching panic alarm configuration ");
                        cacheConfiguration(knx.getPanicAlarm(), controllerName, KnxPanicAlarm.NAME);
                    }
                    break;
                //
                // case CoolMasterController.NAME:
                //
                // ControllerCoolMaster coolmaster =
                // config.getControllers().getControllerCoolmaster();
                // if (coolmaster.getAircondition() != null &&
                // coolmaster.getAircondition().isEnable())
                // {
                // cacheConfiguration(coolmaster.getAircondition(), controllerName,
                // AirCondition.NAME);
                // }
                // break;
                //
                // case HoneywellInncomRmsController.NAME:
                // ControllerHoneywellInncom inncom =
                // config.getControllers().getControllerHoneywellInncom();
                //
                // if (inncom.getLight() != null && inncom.getLight().isEnable())
                // {
                // cacheConfiguration(inncom.getLight(), controllerName, Light.NAME);
                // }
                // if (inncom.getDrape() != null && inncom.getDrape().isEnable())
                // {
                // cacheConfiguration(inncom.getDrape(), controllerName, Drape.NAME);
                // }
                // if (inncom.getThermostat() != null && inncom.getThermostat().isEnable())
                // {
                // cacheConfiguration(inncom.getDrape(), controllerName, AirCondition.NAME);
                // }
                // if (inncom.getService() != null && inncom.getService().isEnable())
                // {
                // cacheConfiguration(inncom.getService(), controllerName,
                // InncomServiceComponent.NAME);
                // }
                // if (inncom.getKeyCard() != null && inncom.getKeyCard().isEnable())
                // {
                // cacheConfiguration(inncom.getKeyCard(), controllerName,
                // InncomKeyCardComponent.NAME);
                // }
                // break;

                case SmartSwitchController.NAME:
                    ControllerSmartSwitch smartSwitch = config.getControllers().getControllerSmartSwitch();

                    if (smartSwitch.getLight() != null && smartSwitch.getLight().isEnable()) {
                        cacheConfiguration(smartSwitch.getLight(), controllerName, Light.NAME);
                    }
                    if (smartSwitch.getDoor() != null && smartSwitch.getDoor().isEnable()) {
                        cacheConfiguration(smartSwitch.getDoor(), controllerName, Door.NAME);
                    }
                    if (smartSwitch.getScene() != null && smartSwitch.getScene().isEnable()) {
                        cacheConfiguration(smartSwitch.getScene(), controllerName, Scene.NAME);
                    }
                    if (smartSwitch.getDrape() != null && smartSwitch.getDrape().isEnable()) {
                        cacheConfiguration(smartSwitch.getDrape(), controllerName, Drape.NAME);
                    }
                    if (smartSwitch.getService() != null && smartSwitch.getService().isEnable()) {
                        cacheConfiguration(smartSwitch.getService(), controllerName, SmartSwitchServiceComponent.NAME);
                    }
                    if (smartSwitch.getKeyCard() != null && smartSwitch.getKeyCard().isEnable()) {
                        cacheConfiguration(smartSwitch.getKeyCard(), controllerName, KeyCardEnum.NAME);
                    }
                    if (smartSwitch.getRinger() != null && smartSwitch.getRinger().isEnable()) {
                        cacheConfiguration(smartSwitch.getRinger(), controllerName, SmartSwitchRinger.NAME);
                    }
                    break;

                case IrBlasterController.NAME:
                    cacheConfiguration(null, controllerName, IrBlaster.NAME);
                    break;
                //
                // case KeytronicsController.NAME:
                // ControllerKeytronics keytronics =
                // config.getControllers().getControllerKeytronics();
                //
                // if (keytronics.getLight() != null && keytronics.getLight().isEnable())
                // {
                // cacheConfiguration(keytronics.getLight(), controllerName, Light.NAME);
                // }
                // if (keytronics.getCeilingFan() != null &&
                // keytronics.getCeilingFan().isEnable())
                // {
                // cacheConfiguration(keytronics.getCeilingFan(), controllerName,
                // CeilingFan.NAME);
                // }
                // if (keytronics.getDrape() != null && keytronics.getDrape().isEnable())
                // {
                // cacheConfiguration(keytronics.getDrape(), controllerName, Drape.NAME);
                // }
                // break;
                //
                // case KolorsController.NAME:
                // ControllerKolors controllerKolors =
                // config.getControllers().getControllerKolors();
                // if (controllerKolors.getLight() != null &&
                // controllerKolors.getLight().isEnable())
                // {
                // cacheConfiguration(controllerKolors.getLight(), controllerName, Light.NAME);
                // }
                // if (controllerKolors.getCeilingFan() != null &&
                // controllerKolors.getCeilingFan().isEnable())
                // {
                // cacheConfiguration(controllerKolors.getCeilingFan(), controllerName,
                // CeilingFan.NAME);
                // }
                // if (controllerKolors.getDrape() != null &&
                // controllerKolors.getDrape().isEnable())
                // {
                // cacheConfiguration(controllerKolors.getDrape(), controllerName, Drape.NAME);
                // }
                // break;
                //
                // case LeoRmsController.NAME:
                // ControllerLeo leo = config.getControllers().getControllerLeo();
                // if (leo.getLight() != null && leo.getLight().isEnable())
                // {
                // cacheConfiguration(leo.getLight(), controllerName, Light.NAME);
                // }
                // if (leo.getMur() != null && leo.getMur().isEnable())
                // {
                // cacheConfiguration(leo.getMur(), controllerName, LeoMur.NAME);
                // }
                //
                // if (leo.getDnd() != null && leo.getDnd().isEnable())
                // {
                // cacheConfiguration(leo.getDnd(), controllerName, LeoDnd.NAME);
                // }
                // if (leo.getLaundry() != null && leo.getLaundry().isEnable())
                // {
                // cacheConfiguration(leo.getLaundry(), controllerName, LeoLaundry.NAME);
                // }
                // if (leo.getDrape() != null && leo.getDrape().isEnable())
                // {
                // cacheConfiguration(leo.getDrape(), controllerName, Drape.NAME);
                // }
                // if (leo.getAc() != null && leo.getAc().isEnable())
                // {
                // cacheConfiguration(leo.getAc(), controllerName, AirCondition.NAME);
                // }
                // if (leo.getScene() != null && leo.getScene().isEnable())
                // {
                // cacheConfiguration(leo.getScene(), controllerName, Scene.NAME);
                // }
                // break;
                //
                // case RingerController.NAME:
                // cacheConfiguration(null, controllerName, RingerController.NAME);
                // break;
                //
                // case MsrThermostatController.NAME:
                // ControllerMsrThermostat msrThermostat =
                // config.getControllers().getControllerMsrThermostat();
                // if (msrThermostat.getAirCondition() != null &&
                // msrThermostat.getAirCondition().isEnable())
                // {
                // cacheConfiguration(msrThermostat.getAirCondition(), controllerName,
                // AirCondition.NAME);
                // }
                // break;
                //
                // case MsrVallayServiceController.NAME:
                // ControllerMsrVallayService msrVallayService = config.getControllers()
                // .getControllerMsrVallayService();
                // if (msrVallayService != null && msrVallayService.getService().isEnable())
                // {
                // cacheConfiguration(msrVallayService.getService(), controllerName,
                // MsrVallayServiceComponent.NAME);
                // }
                // break;
                //
                // case MsrSecurityServiceController.NAME:
                // ControllerMsrSecurityService msrSecurityService = config.getControllers()
                // .getControllerMsrsecurityService();
                // if (msrSecurityService != null && msrSecurityService.getService().isEnable())
                // {
                // cacheConfiguration(msrSecurityService.getService(), controllerName,
                // MsrSecurityServiceComponent.NAME);
                // }
                // break;

                // case SmartSwitchSerialController.NAME:
                // ControllerSmartSwitchSerial smartSwitchSerial = config.getControllers()
                // .getControllerSmartSwitchSerial();
                //
                // if (smartSwitchSerial.getLight() != null &&
                // smartSwitchSerial.getLight().isEnable())
                // {
                // cacheConfiguration(smartSwitchSerial.getLight(), controllerName, Light.NAME);
                // }
                //
                // if (smartSwitchSerial.getDoor() != null &&
                // smartSwitchSerial.getDoor().isEnable())
                // {
                // cacheConfiguration(smartSwitchSerial.getDoor(), controllerName, Door.NAME);
                // }
                // if (smartSwitchSerial.getKeyCard() != null &&
                // smartSwitchSerial.getKeyCard().isEnable())
                // {
                // cacheConfiguration(smartSwitchSerial.getKeyCard(), controllerName,
                // SmartSwitchSerialKeyCard.NAME);
                // }
                // break;

                // case LutronSerailController.NAME:
                //
                // ControllerLutronSerial lutron =
                // config.getControllers().getControllerLutronSerail();
                //
                // if (lutron.getLight() != null && lutron.getLight().isEnable())
                // {
                // cacheConfiguration(lutron.getLight(), controllerName, Light.NAME);
                // }
                // if (lutron.getDrape() != null && lutron.getDrape().isEnable())
                // {
                // cacheConfiguration(lutron.getDrape(), controllerName, Drape.NAME);
                // }
                //
                // if (lutron.getScene() != null && lutron.getScene().isEnable())
                // {
                // cacheConfiguration(lutron.getScene(), controllerName, Scene.NAME);
                // }
                // if (lutron.getService() != null && lutron.getService().isEnable())
                // {
                // cacheConfiguration(lutron.getService(), controllerName,
                // LutronServiceComponent.NAME);
                // }
                // break;
                //
                // case SecondaryTcpDeviceController.NAME:
                //
                // cacheConfiguration(null, controllerName, SecondaryTcpDeviceService.NAME);
                //
                // break;
                //
                // case PambaSerialRmsController.NAME:
                // ControllerSerialPamba pamba = config.getControllers().getControllerPamba();
                // if (pamba.getLight() != null && pamba.getLight().isEnable())
                // {
                // cacheConfiguration(pamba.getLight(), controllerName, Light.NAME);
                // }
                // if (pamba.getScene() != null && pamba.getScene().isEnable())
                // {
                // cacheConfiguration(pamba.getScene(), controllerName, Scene.NAME);
                // }
                // if (pamba.getAc() != null && pamba.getAc().isEnable())
                // {
                // cacheConfiguration(pamba.getAc(), controllerName, AirCondition.NAME);
                // }
                // if (pamba.getService() != null && pamba.getService().isEnable())
                // {
                // cacheConfiguration(pamba.getService(), controllerName, "SERVICE");
                // }
                //
                // if (pamba.getDoor() != null && pamba.getDoor().isEnable())
                // {
                // cacheConfiguration(pamba.getDoor(), controllerName, Door.NAME);
                // }
                //
                // if (pamba.getKeyCard() != null && pamba.getKeyCard().isEnable())
                // {
                // cacheConfiguration(pamba.getKeyCard(), controllerName, PambaKeyCard.NAME);
                // }
                //
                // break;
                //
                // case HrcController.NAME:
                // ControllerHrc hrc = config.getControllers().getControllerHrc();
                // if (hrc.getLight() != null && hrc.getLight().isEnable())
                // {
                // cacheConfiguration(hrc.getLight(), controllerName, Light.NAME);
                // }
                // if (hrc.getAirCondition() != null && hrc.getAirCondition().isEnable())
                // {
                // cacheConfiguration(hrc.getAirCondition(), controllerName, AirCondition.NAME);
                // }
                // if (hrc.getService() != null && hrc.getService().isEnable())
                // {
                // cacheConfiguration(hrc.getService(), controllerName,
                // HrcServiceComponent.NAME);
                // }
                // if (hrc.getScene() != null && hrc.getScene().isEnable())
                // {
                // cacheConfiguration(hrc.getScene(), controllerName, Scene.NAME);
                // }
                //
                // if (hrc.getKeyCard() != null && hrc.getKeyCard().isEnable())
                // {
                // cacheConfiguration(hrc.getKeyCard(), controllerName,
                // HrcKeyCardComponent.NAME);
                // }
                //
                // break;
                //
                // case LutronTcpIpController.NAME:
                // ControllerLutronTcpIp controllerLutronTcpIp =
                // config.getControllers().getControllerLutronTcpIp();
                //
                // if (controllerLutronTcpIp.getScene() != null &&
                // controllerLutronTcpIp.getScene().isEnable())
                // {
                // cacheConfiguration(controllerLutronTcpIp.getScene(), controllerName,
                // Scene.NAME);
                // }
                //
                // if (controllerLutronTcpIp.getService() != null &&
                // controllerLutronTcpIp.getService().isEnable())
                // {
                // cacheConfiguration(controllerLutronTcpIp.getService(), controllerName,
                // LutronTcpIpService.NAME);
                // }
                // if (controllerLutronTcpIp.getThermostat() != null
                // && controllerLutronTcpIp.getThermostat().isEnable())
                // {
                // cacheConfiguration(controllerLutronTcpIp.getThermostat(), controllerName,
                // AirCondition.NAME);
                // }
                //
                // if (controllerLutronTcpIp.getDrape() != null &&
                // controllerLutronTcpIp.getDrape().isEnable())
                // {
                // cacheConfiguration(controllerLutronTcpIp.getDrape(), controllerName,
                // Drape.NAME);
                // }
                //
                // if (controllerLutronTcpIp.getLight() != null &&
                // controllerLutronTcpIp.getLight().isEnable())
                // {
                // cacheConfiguration(controllerLutronTcpIp.getLight(), controllerName,
                // Light.NAME);
                // }
                //
                // if (controllerLutronTcpIp.getCeilingFan() != null
                // && controllerLutronTcpIp.getCeilingFan().isEnable())
                // {
                // cacheConfiguration(controllerLutronTcpIp.getCeilingFan(), controllerName,
                // CeilingFan.NAME);
                // }
                // break;
                //
                // case DaikinAcController.NAME:
                // ControllerDaikinAirCondition thermostat =
                // config.getControllers().getControllerDaikinAirCondition();
                // if (thermostat.getAirCondition() != null &&
                // thermostat.getAirCondition().isEnable())
                // {
                // cacheConfiguration(thermostat.getAirCondition(), controllerName,
                // AirCondition.NAME);
                // }
                // break;
                //
                // case MsrPanicAlarmTcpIpController.NAME:
                // ControllerMsrPanicAlarmTcpIp panicAlarm =
                // config.getControllers().getControllerMsrPanicAlarmTcpIp();
                // if (panicAlarm.getPanicAlarm() != null &&
                // panicAlarm.getPanicAlarm().isEnable())
                // {
                // cacheConfiguration(panicAlarm.getPanicAlarm(), controllerName,
                // PanicAlarm.NAME);
                // }
                // break;
                //
                // case PambaTcpRmsController.NAME:
                //
                // ControllerPambaTcpIp pambaTcpIp =
                // config.getControllers().getControllerPambaTcpIp();
                // if (pambaTcpIp.getLight() != null && pambaTcpIp.getLight().isEnable())
                // {
                // cacheConfiguration(pambaTcpIp.getLight(), controllerName, Light.NAME);
                // }
                // if (pambaTcpIp.getScene() != null && pambaTcpIp.getScene().isEnable())
                // {
                // cacheConfiguration(pambaTcpIp.getScene(), controllerName, Scene.NAME);
                // }
                // if (pambaTcpIp.getAc() != null && pambaTcpIp.getAc().isEnable())
                // {
                // cacheConfiguration(pambaTcpIp.getAc(), controllerName, AirCondition.NAME);
                // }
                // if (pambaTcpIp.getService() != null && pambaTcpIp.getService().isEnable())
                // {
                // cacheConfiguration(pambaTcpIp.getService(), controllerName, "SERVICE");
                // }
                //
                // if (pambaTcpIp.getDoor() != null && pambaTcpIp.getDoor().isEnable())
                // {
                // cacheConfiguration(pambaTcpIp.getDoor(), controllerName, Door.NAME);
                // }
                //
                // if (pambaTcpIp.getKeyCard() != null && pambaTcpIp.getKeyCard().isEnable())
                // {
                // cacheConfiguration(pambaTcpIp.getKeyCard(), controllerName,
                // PambaTcpIpKeyCard.NAME);
                // }
                //
                // break;
                //
                case MsrThermostatTcpIpController.NAME:
                    ControllerMsrThermostatTcpIp msrThermostatTcpIp = config.getControllers()
                            .getControllerMsrThermostatTcpIp();
                    if (msrThermostatTcpIp.getAirCondition() != null
                            && msrThermostatTcpIp.getAirCondition().isEnable()) {
                        cacheConfiguration(msrThermostatTcpIp.getAirCondition(), controllerName, AirCondition.NAME);
                    }
                    break;
                // case InterelController.NAME:
                // ControllerInterel controllerInterel =
                // config.getControllers().getControllerInterel();
                //
                // if (controllerInterel.getLight() != null &&
                // controllerInterel.getLight().isEnable())
                // {
                // cacheConfiguration(controllerInterel.getLight(), controllerName, Light.NAME);
                // }
                // if (controllerInterel.getDrape() != null &&
                // controllerInterel.getDrape().isEnable())
                // {
                // cacheConfiguration(controllerInterel.getDrape(), controllerName, Drape.NAME);
                // }
                // if (controllerInterel.getDoor() != null &&
                // controllerInterel.getDoor().isEnable())
                // {
                // cacheConfiguration(controllerInterel.getDoor(), controllerName, Door.NAME);
                // }
                // if (controllerInterel.getAc() != null &&
                // controllerInterel.getAc().isEnable())
                // {
                // cacheConfiguration(controllerInterel.getAc(), controllerName,
                // AirCondition.NAME);
                // }
                // if (controllerInterel.getKeycard() != null &&
                // controllerInterel.getKeycard().isEnable())
                // {
                // cacheConfiguration(controllerInterel.getKeycard(), controllerName,
                // InterelKeyCard.NAME);
                // }
                // if (controllerInterel.getService() != null &&
                // controllerInterel.getService().isEnable())
                // {
                // cacheConfiguration(controllerInterel.getService(), controllerName,
                // InterelServiceComponent.NAME);
                // }
                // if (controllerInterel.getScene() != null &&
                // controllerInterel.getScene().isEnable())
                // {
                // cacheConfiguration(controllerInterel.getScene(), controllerName, Scene.NAME);
                // }
                // break;
                // case MsrSecurityServiceTcpipController.NAME:
                // TcpipControllerMsrSecurityService tcpipControllerMsrSecurityService =
                // config.getControllers().getTcpipControllerMsrSecurityService();
                // if (tcpipControllerMsrSecurityService.getService() != null &&
                // tcpipControllerMsrSecurityService.getService().isEnable())
                // {
                // cacheConfiguration(tcpipControllerMsrSecurityService.getService(),
                // controllerName, MsrSecurityServiceTcpipComponent.NAME);
                // }
                // break;
                default:
                    // ignore
            }
        }

    }

    /**
     * Load multi-operation configurations
     * 
     * @param config the SmartlerConfigBean
     * @throws OperationFailedException
     */
    private void loadMultiOperationConfiguration(SmartlerConfigBean config) throws OperationFailedException {

        try {
            List<Path> configMultiopsFilepaths = Files
                    .walk(Paths.get(CONFIG_ROOM_LOCATION), 2, FileVisitOption.FOLLOW_LINKS)
                    .filter(path -> Files.isRegularFile(path) && path.toString().endsWith(CONFIG_MULTIOPT_FILE_NAME))
                    .filter(path -> {
                        String parentName = path.getParent().getFileName().toString();
                        return parentName.matches("\\d+");
                    })
                    .collect(Collectors.toList());

            if (!CollectionUtils.isEmpty(configMultiopsFilepaths)) {
                for (Path path : configMultiopsFilepaths) {
                    try {
                        // Integer room = extractRoomNumber(path);
                        Integer room = CommonUtils.extractRoomNumberForPath(path, CONFIG_ROOM_LOCATION,
                                CONFIG_MULTIOPT_FILE_NAME);
                        log.debug("Multi Op extracted room=" + room + ", Path: " + path);

                        MultiOpsConfigBean mConfigBean = JaxbObjectFactory.unmarshal(MultiOpsConfigBean.class,
                                path.toFile());

                        for (MultiOperation multiOperation : mConfigBean.getMultiOperation()) {
                            List<MultiOperationWrapper> operations = new ArrayList<>();

                            for (Operation operation : multiOperation.getOprations()) {
                                RequestMessageBean bean = new RequestMessageBean();
                                bean.setId(operation.getId());
                                String electricalType = StringUtils.upperCase(operation.getComponent());
                                bean.setComp(electricalType);
                                bean.setOpt(operation.getName());
                                bean.setVal(operation.getValue());

                                String controllerName = retrieveControllerNameFromMappingId(electricalType,
                                        operation.getId());
                                MultiOperationWrapper wrapper = new MultiOperationWrapper(bean, controllerName,
                                        operation.getInitialDelayMs(), operation.isAsync());
                                operations.add(wrapper);

                            }
                            MultiOperationBean multiOptBean = new MultiOperationBean(multiOperation.getId(),
                                    multiOperation.getStartTime(), multiOperation.getEndTime());

                            multiOptBean.setAsync(multiOperation.isAsync());

                            if (roomWiseMultiOperationBeanMappings.containsKey(room)) {
                                Map<String, MultiOperationBean> multiOperationBeanMappings = roomWiseMultiOperationBeanMappings
                                        .get(room);
                                multiOperationBeanMappings.put(multiOperation.getId(), multiOptBean);
                            } else {
                                Map<String, MultiOperationBean> multiOperationBeanMappings = new HashMap<>();
                                multiOperationBeanMappings.put(multiOperation.getId(), multiOptBean);
                                roomWiseMultiOperationBeanMappings.put(room, multiOperationBeanMappings);
                            }

                            if (roomWiseMultiOperationMappings.containsKey(room)) {
                                Map<String, List<MultiOperationWrapper>> multiOperationMappings = roomWiseMultiOperationMappings
                                        .get(room);
                                multiOperationMappings.put(multiOperation.getId(), operations);
                            } else {
                                Map<String, List<MultiOperationWrapper>> multiOperationMappings = new HashMap<>();
                                multiOperationMappings.put(multiOperation.getId(), operations);
                                roomWiseMultiOperationMappings.put(room, multiOperationMappings);
                            }

                        }
                    } catch (MarshalUnmarshalException e) {
                        log.error(e.getMessage(), e);
                    }
                }
            } else {
                log.warn("No multiop file path found");
            }

            log.info(roomWiseMultiOperationBeanMappings);

        } catch (IOException e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * Cache all configurations based on component availability Logic: We are
     * storing mapping id with spring configured controller name based on electrical
     * type (i.e LIGHT, DRAPE) Map<String, Map<String, String>>
     * operationControllerMappings instance variable is using to store those values
     * 
     * properties individual electrical type i.e <light> or <drape> or <drape>: 1.
     * 'enable' property is identifying the type is active or not for that
     * controller 2. type can contains list of "component-id"s or might be blank if
     * ids are available then those will take priority otherwise "ALL" mapping ids
     * will be considerable against the electrical type 3. if any common mappings
     * found in between 2 controllers, the application will throw
     * ConfigurationException.
     * 
     * @param component      the
     *                       com.msr.smartler.core.beans.SmartlerConfigBean.Component
     * @param controllerName the String
     * @param electricalType the String
     * @throws ConfigurationException
     */
    private void cacheConfiguration(Component component, String controllerName, String electricalType)
            throws ConfigurationException {
        if (component != null && component.getReportingEnabled()) {
            Set<String> reportingElecTypes = reportingControllerCompMap.get(controllerName);
            if (reportingElecTypes == null) {
                reportingElecTypes = new HashSet<>();
                reportingControllerCompMap.put(controllerName, reportingElecTypes);
            }
            reportingElecTypes.add(electricalType);
        }
        Map<String, String> idsMap = operationControllerMappings.get(electricalType);
        if (idsMap == null) {
            idsMap = new HashMap<String, String>();
            operationControllerMappings.put(electricalType, idsMap);
        }

        List<String> ids = (component == null || component.getMappingIds().isEmpty())
                ? Arrays.asList(ALL_MAPPINGS_STRING)
                : component.getMappingIds();

        List<String> list = new ArrayList<String>(idsMap.keySet());
        list.retainAll(ids);

        if (list.isEmpty()) {
            for (String id : ids) {
                idsMap.put(id, controllerName);
            }
        } else {
            log.error("Found duplicate entry against " + electricalType + " type. Please check config-smartler.xml");
            throw new ConfigurationException(
                    "Found duplicate entry against " + electricalType + " type. Please check config-smartler.xml");
        }

    }

    /**
     * Retrieve controller name based on mapping id and electrical type from
     * application cache .
     * 
     * @param electricalType the String
     * @param mappingId      the String
     * @return the String
     * @throws OperationFailedException
     */
    private String retrieveControllerNameFromMappingId(final String electricalType, final String mappingId)
            throws OperationFailedException {

        Map<String, String> map = operationControllerMappings.get(electricalType);
        if (map != null) {
            if (map.containsKey(mappingId)) {
                return map.get(mappingId);
            } else if (map.containsKey(ALL_MAPPINGS_STRING)) {
                return map.get(ALL_MAPPINGS_STRING);
            }
        }
        throw new OperationFailedException(
                "Mapping Id " + mappingId + " is not configured with " + electricalType + " electrical type");
    }

    public void disposeActiveControllers() {
        for (String controllerId : activeControllers) {
            try {
                RmsController controller = (RmsController) getApplicationContext().getBean(controllerId);
                log.info("disposing " + controller.getName() + " controller");
                controller.dispose();
            } catch (Exception ignore) {
            }
        }
    }

    public Map<String, Set<String>> getReportingControllerCompMap() {
        return reportingControllerCompMap;
    }

    public Set<RmsController> getActiveControllerList() {
        return activeControllerList;
    }
}