package com.msr.smartler.alliances.knx.services;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;

import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.alliances.knx.KnxCeilingFanConfigBean;
import com.msr.smartler.alliances.knx.KnxCoolMasterConfigBean;
import com.msr.smartler.alliances.knx.KnxDoorConfigBean;
import com.msr.smartler.alliances.knx.KnxDrapeConfigBean;
import com.msr.smartler.alliances.knx.KnxLightConfigBean;
import com.msr.smartler.alliances.knx.KnxPanicAlarmConfigBean;
import com.msr.smartler.alliances.knx.KnxSceneConfigBean;
import com.msr.smartler.alliances.knx.KnxTcpConfiguration;
import com.msr.smartler.alliances.knx.KnxTcpKeyCardConfigBean;
import com.msr.smartler.alliances.knx.KnxTcpServiceComponentConfigBean;
import com.msr.smartler.alliances.knx.KnxThermostatConfigBean;
import com.msr.smartler.alliances.knx.appliances.KnxCeilingFan;
import com.msr.smartler.alliances.knx.appliances.KnxCoolMaster;
import com.msr.smartler.alliances.knx.appliances.KnxPanicAlarm;
import com.msr.smartler.alliances.knx.appliances.KnxTcpDoor;
import com.msr.smartler.alliances.knx.appliances.KnxTcpDrape;
import com.msr.smartler.alliances.knx.appliances.KnxTcpKeyCardComponent;
import com.msr.smartler.alliances.knx.appliances.KnxTcpLight;
import com.msr.smartler.alliances.knx.appliances.KnxTcpScene;
import com.msr.smartler.alliances.knx.appliances.KnxTcpServiceComponent;
import com.msr.smartler.alliances.knx.appliances.KnxThermoStat;
import com.msr.smartler.alliances.knx.beans.KnxAcStatusBean;
import com.msr.smartler.alliances.knx.beans.PanicAlarmZenithRestBean;
import com.msr.smartler.alliances.smartswitch.SmartSwitchKeyCard;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchScene;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchServiceComponent;
import com.msr.smartler.core.ApplicationContextFinder;
import com.msr.smartler.core.CommandSource;
import com.msr.smartler.core.TcpIpRmsController;
import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.appliances.AirCondition.FanSpeed;
import com.msr.smartler.core.appliances.CeilingFan;
import com.msr.smartler.core.appliances.Door;
import com.msr.smartler.core.appliances.Drape;
import com.msr.smartler.core.appliances.Electrical;
import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.appliances.Scene;
import com.msr.smartler.core.appliances.StatePreserverElectrical;
import com.msr.smartler.core.appliances.StatefulElectrical;
import com.msr.smartler.core.beans.AcStatusBean;
import com.msr.smartler.core.beans.CeilingFanStatusBean;
import com.msr.smartler.core.beans.ConnectionStatus;
import com.msr.smartler.core.beans.DisplayableStatusBean;
import com.msr.smartler.core.beans.GuestStatus;
import com.msr.smartler.core.beans.KeyCardStatusBean;
import com.msr.smartler.core.beans.LightStatusBean;
import com.msr.smartler.core.beans.PanicAlarmStatusBean;
import com.msr.smartler.core.beans.PreservableAcStatusBean;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.beans.ResponseMessageBean;
import com.msr.smartler.core.beans.ServiceStatusBean;
import com.msr.smartler.core.beans.ZenithMessageBean;
import com.msr.smartler.core.exceptions.ControllerInitializedException;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.exceptions.OperationFailedException;
import com.msr.smartler.core.exceptions.RequestFailedException;
import com.msr.smartler.core.exceptions.StatusNotReadableException;
import com.msr.smartler.core.exceptions.TcpIpException;
import com.msr.smartler.core.utils.CommonUtils;
import com.msr.smartler.core.utils.JaxbObjectFactory;
import com.msr.smartler.core.utils.JsonObjectFactory;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;
import com.msr.smartler.core.ws.cache.SessionHolder;
import com.msr.smartler.hub.ws.ZenithMessageListener;

import tuwien.auto.calimero.GroupAddress;
import tuwien.auto.calimero.dptxlator.DPTXlator8BitUnsigned;
import tuwien.auto.calimero.exception.KNXException;
import tuwien.auto.calimero.link.KNXNetworkLink;
import tuwien.auto.calimero.link.KNXNetworkLinkIP;
import tuwien.auto.calimero.link.medium.TPSettings;
import tuwien.auto.calimero.process.ProcessCommunicator;
import tuwien.auto.calimero.process.ProcessCommunicatorImpl;

/**
 * class KnxTcpRmsController.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 8, 2016
 */

@Component("knx-tcp-rms-controller")
@Lazy(value = true)
public class KnxTcpRmsController extends TcpIpRmsController implements ZenithMessageListener
{
    private static final Log                                            log                                            = LogFactory
            .getLog(KnxTcpRmsController.class);

    public static final String                                          NAME                                           = "knx-tcp-rms-controller";

    private static final String                                         CONFIG_FILE_NAME                               = "config-knx.xml";

    //private Map<String, KnxLightConfigBean>               lightButtonConfigMap                   = new HashMap<>();
    private Map<Integer, Map<String, KnxLightConfigBean>>               roomWiseLightButtonConfigMap                   = new HashMap<>();

    //private Map<String, KnxDrapeConfigBean>               drapeButtonConfigMap                   = new HashMap<>(3);
    private Map<Integer, Map<String, KnxDrapeConfigBean>>               roomWiseDrapeButtonConfigMap                   = new HashMap<>();

    //private Map<String, KnxCeilingFanConfigBean>          ceilingFanIdConfigBeanMap              = new HashMap<>();
    private Map<Integer, Map<String, KnxCeilingFanConfigBean>>          roomWiseCeilingFanIdConfigBeanMap              = new HashMap<>();

    //private Map<String, KnxDoorConfigBean>                doorConfigMap                          = new HashMap<String, KnxDoorConfigBean>();
    private Map<Integer, Map<String, KnxDoorConfigBean>>                roomWiseDoorConfigMap                          = new HashMap<>();

    //private Map<String, KnxCoolMasterConfigBean>          coolMasterButtonConfigMap              = new HashMap<>();
    private Map<Integer, Map<String, KnxCoolMasterConfigBean>>          roomWiseCoolMasterButtonConfigMap              = new HashMap<>();

    //private Map<String, KnxThermostatConfigBean>          thermostatButtonConfigMap              = new HashMap<>();
    private Map<Integer, Map<String, KnxThermostatConfigBean>>          roomWiseThermostatButtonConfigMap              = new HashMap<>();

    private Map<String, KnxTcpServiceComponentConfigBean>               serviceButtonConfigMap                         = new HashMap<>();

    private Map<Integer, Map<String, KnxTcpServiceComponentConfigBean>> roomWiseServiceButtonConfigMap                 = new HashMap<>();

    private Map<String, LightStatusBean>                                lightStatus                                    = new HashMap<>();

    private Map<Integer, Map<String, LightStatusBean>>                  roomWiseLightStatus                            = new HashMap<>();

    private Map<String, CeilingFanStatusBean>                           ceilingfanStatusMap                            = new HashMap<>();

    private Map<Integer, Map<String, CeilingFanStatusBean>>             roomWiseCeilingfanStatusMap                    = new HashMap<>();

    private List<String>                                                fanSwitchFeedbackAddressList                   = new ArrayList<>();

    private Map<Integer, List<String>>                                  roomWiseFanSwitchFeedbackAddressList           = new HashMap<>();

    private List<String>                                                fanSpeedFeedbackAddressList                    = new ArrayList<>();

    private Map<Integer, List<String>>                                  roomWiseFanSpeedFeedbackAddressList            = new HashMap<>();

    //    private Map<String, ServiceStatusBean>                              serviceComponentStatus                         = new HashMap<>();

    private Map<Integer, Map<String, ServiceStatusBean>>                roomWiseServiceComponentStatus                 = new HashMap<>();

    //    private Map<String, KeyCardStatusBean>                              keyCardStatus                                  = new HashMap<>();

    private Map<Integer, Map<String, KeyCardStatusBean>>                roomWiseKeyCardStatus                          = new HashMap<>();

    private Map<String, AcStatusBean>                                   coolMasterStatus                               = new HashMap<>();

    private Map<Integer, Map<String, AcStatusBean>>                     roomWiseCoolMasterStatus                       = new HashMap<>();

    private Map<String, PreservableAcStatusBean>                        thermostatStatus                               = new HashMap<>();

    private Map<Integer, Map<String, PreservableAcStatusBean>>          roomWiseThermostatStatus                       = new HashMap<>();

    private Set<String>                                                 lightDimmingAddressSet                         = new HashSet<String>();

    private Map<Integer, Set<String>>                                   roomWiseLightDimmingAddressSet                 = new HashMap<>();

    private Set<String>                                                 coolmasterTempAddressSet                       = new HashSet<String>();

    private Map<Integer, Set<String>>                                   roomWiseCoolmasterTempAddressSet               = new HashMap<>();

    private Set<String>                                                 thermostatTempAddressSet                       = new HashSet<String>();

    private Map<Integer, Set<String>>                                   roomWiseThermostatTempAddressSet               = new HashMap<>();

    private Set<String>                                                 thermostatFanAddressSet                        = new HashSet<String>();

    private Map<Integer, Set<String>>                                   roomWiseThermostatFanAddressSet                = new HashMap<>();

    private Map<String, KnxThermostatConfigBean>                        thermostatSwitchFbAddressConfigBeanMap         = new HashMap<>();

    private Map<Integer, Map<String, KnxThermostatConfigBean>>          roomWiseThermostatSwitchFbAddressConfigBeanMap = new HashMap<>();

    //    private static KnxTcpKeyCardConfigBean                              knxTcpKeyCardConfigBean;

    private Map<Integer, KnxTcpKeyCardConfigBean>                       roomWiseKeyCardConfigBean                      = new HashMap<Integer, KnxTcpKeyCardConfigBean>();

    private Map<Integer, Map<String, KnxSceneConfigBean>>               roomWiseSceneConfigBean                        = new HashMap<>();

    private String                                                      knxKeyCardStaus                                = null;

    //private KNXNetworkLink                                knxLink                                = null;
    private Map<String, KNXNetworkLink>                                 allKnxLinkMap                                  = new HashMap<>();

    //private ProcessCommunicator                           pc                                     = null;
    private Map<String, ProcessCommunicator>                            allPcMap                                       = new HashMap<>();

    private Map<ProcessCommunicator, String>                            allPcToIpMap                                   = new HashMap<>();

    private boolean                                                     isInitialFeedbackRecieved                      = false;

    private Map<String, Boolean>                                        allIsInitialFeedbackRecievedMap                = new HashMap<>();

    private boolean                                                     isKnxConnected                                 = false;

    private Map<String, Boolean>                                        allIsKnxConnectedMap                           = new HashMap<>();

    private InetSocketAddress                                           knxSocketAddress                               = null;

    private Map<Integer, InetSocketAddress>                             roomWiseKnxSocketAddress                       = new HashMap<>();

    private Map<String, Integer>                                        knxIpToRoomMap                                 = new HashMap<>();

    private String                                                      localBindIp                                    = null;

    private Map<Integer, String>                                        roomWiseLocalBindIp                            = new HashMap<>();

    private static final int                                            KNX_FAN_SPEED_STEP_1                           = 1;

    private static final int                                            KNX_FAN_SPEED_STEP_2                           = 2;

    private static final int                                            KNX_FAN_SPEED_STEP_3                           = 3;

    private static final int                                            KNX_FAN_SPEED_STEP_4                           = 4;

    private static final int                                            KNX_FAN_SPEED_STEP_5                           = 5;

    private static final int                                            KNX_FAN_DEFAULT_FULL_SPEED                     = 100;
    // to support implementation in CeilingFanStatus bean

    private Set<String>                                                 thermostatHeatAddressSet                       = new HashSet<String>();

    private Map<Integer, Set<String>>                                   roomWiseThermostatHeatAddressSet               = new HashMap<>();

    private Set<String>                                                 thermostatCoolAddressSet                       = new HashSet<String>();

    private Map<Integer, Set<String>>                                   roomWiseThermostatCoolAddressSet               = new HashMap<>();

    private Map<Integer, Map<String, KnxPanicAlarmConfigBean>>          roomWisePanicAlarmConfigMap                    = new HashMap<>();

    private Map<Integer, Map<String, PanicAlarmStatusBean>>             roomWisePanicAlarmStatus                       = new HashMap<>();

    private Map<Integer, Map<String, KnxPanicAlarmConfigBean>>          roomWisePanicAlarmAddressConfigMap             = new HashMap<>();

    //@Autowired
    //private KnxTcpDataReceiveListener                     listener;
    private ExecutorService                                             executor                                       = Executors
            .newSingleThreadExecutor();

    private int                                                         guestCheckinStatus;

    @Autowired
    private SessionHolder                                               sessionHolder;

    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String                                                      CONFIG_FILE_LOCATION;

    @Value("${smartler.location.config.room.dir:/usr/local/smartler/config/rooms/}")
    private String                                                      CONFIG_ROOM_LOCATION;

    @Value("${smartler.config.knx.panicalarm.zenith.posting.url}")
    private String                                                      panicAlarmZenithUrl;

    @Value("${smartler.config.knx.panicalarm.zenith.posting.enable:false}")
    private boolean                                                     panicAlarmZenithCallEnable;

    Map<Integer, KnxTcpConfiguration>                                   configRoomWiseMaster                           = new HashMap<>();

    @Override
    public void initialize() throws ControllerInitializedException
    {
        try
        {
            //KnxTcpConfiguration config = JaxbObjectFactory.unmarshal(KnxTcpConfiguration.class, new File(CONFIG_FILE_LOCATION + CONFIG_FILE_NAME));
            Map<Integer, KnxTcpConfiguration> configRoomWise = getRoomWiseKnxTcpConfiguration();
            configRoomWiseMaster = configRoomWise;
            log.debug("configRoomWiseMaster: " + configRoomWiseMaster);
            // caching required configuration
            //cacheMappings(config);
            cacheMappingsRoomWise(configRoomWise);

            // build knx socket address           
            //knxSocketAddress = new InetSocketAddress(config.getServerIp(), config.getPort());
            if (!CollectionUtils.isEmpty(configRoomWise))
            {
                configRoomWise.forEach((k, v) -> {
                    roomWiseKnxSocketAddress.put(k, new InetSocketAddress(v.getServerIp(), v.getPort()));
                    knxIpToRoomMap.put(v.getServerIp(), k);
                    allIsInitialFeedbackRecievedMap.put(v.getServerIp(), false);
                });

                log.info("roomWiseKnxSocketAddress: " + roomWiseKnxSocketAddress);
                log.info("knxIpToRoomMap: " + knxIpToRoomMap);
                log.info("allIsInitialFeedbackRecievedMap: " + allIsInitialFeedbackRecievedMap);

                log.info("roomWiseKeyCardConfigBean: " + roomWiseKeyCardConfigBean);
                log.info("roomWiseKeyCardStatus: " + roomWiseKeyCardStatus);

            }

            //localBindIp = config.getLocalBindIp();
            if (!CollectionUtils.isEmpty(configRoomWise))
            {
                configRoomWise.forEach((k, v) -> {
                    roomWiseLocalBindIp.put(k, v.getLocalBindIp());
                });
            }
            log.info("roomWiseLocalBindIp: " + roomWiseLocalBindIp);
            // initiate connection check process
            initiateConnectionProcess();
        }
        catch (MarshalUnmarshalException | IOException e)
        {
            disconnect();
            log.error("KnxTcpRmsController can't initiate", e);
            throw new ControllerInitializedException("KnxTcpRmsController can't initiate", e);
        }

    }

    public Integer getRoomForKnxIp(String knxIp) throws IOException
    {
        Integer room = knxIpToRoomMap.get(knxIp);
        if (room == null)
            throw new IOException("Could not find any room for knx IP: " + knxIp);

        return room;
    }

    public String getRoomIp(Integer room)
    {
        for (Map.Entry<String, Integer> entry : knxIpToRoomMap.entrySet())
        {
            if (entry.getValue().equals(room))
            {
                return entry.getKey();
            }
        }
        return null;
    }

    private Map<Integer, KnxTcpConfiguration> getRoomWiseKnxTcpConfiguration() throws IOException
    {
        List<Path> roomMenuPath = Files.walk(Paths.get(CONFIG_ROOM_LOCATION), 2, FileVisitOption.FOLLOW_LINKS)
                .filter(path -> Files.isRegularFile(path) && path.toString().endsWith(CONFIG_FILE_NAME))
                .collect(Collectors.toList());

        log.debug("roomMenuPath: " + roomMenuPath);
        Map<Integer, KnxTcpConfiguration> roomWiseKnxConfigurationMap = new HashMap<Integer, KnxTcpConfiguration>();

        for (Path path : roomMenuPath)
        {
            Integer roomNo = CommonUtils.extractRoomNumberForPath(path, CONFIG_ROOM_LOCATION, CONFIG_FILE_NAME);
            try
            {
                KnxTcpConfiguration configKnx = JaxbObjectFactory.unmarshal(KnxTcpConfiguration.class, path.toFile());

                roomWiseKnxConfigurationMap.put(roomNo, configKnx);
            }
            catch (Exception e)
            {
                log.error("Unable to parse smart switch config xml file for room no " + roomNo + " for reason "
                        + e.getMessage(), e);
            }

        }

        return roomWiseKnxConfigurationMap;
    }

    protected void connect(String serverIp, Integer port) throws TcpIpException
    {
        KNXNetworkLink knxLink = null;
        ProcessCommunicator pc = null;

        log.info("Connecting to server Ip: " + serverIp + ", port: " + port);
        Integer room = knxIpToRoomMap.get(serverIp);
        log.info("Found Room against the ip: " + serverIp + " is: " + room);
        String localIpToBind = roomWiseLocalBindIp.get(room);
        log.info("local IP to bind from map: " + localIpToBind);
        //localIpToBind = (localBindIp == null) ? SmartlerPropertiesManager.getSmartlerIp() : localBindIp;
        //log.info("Resolved local IP to bind: " + localIpToBind);

        InetSocketAddress local = new InetSocketAddress(localIpToBind, 0);
        InetSocketAddress remote = new InetSocketAddress(serverIp, port);

        knxSocketAddress = remote;
        roomWiseKnxSocketAddress.put(room, remote);

        try
        {
            knxLink = new KNXNetworkLinkIP(KNXNetworkLinkIP.TUNNELING, local, remote, false, TPSettings.TP1);
            log.info("------------------------ connected");
            pc = new ProcessCommunicatorImpl(knxLink);
            log.info("connection established with ip " + serverIp + " at port " + port + " for room=" + room);
        }
        catch (KNXException | InterruptedException e)
        {
            log.error(
                    "failed to established connection with ip " + serverIp + " at port " + port + " for room=" + room);
            log.error(e);
            throw new TcpIpException("Knx unable to connect. reason :" + e.getMessage(), e);
        }
        finally
        {
            allKnxLinkMap.put(serverIp, knxLink);

            allPcMap.put(serverIp, pc);

            pc.addProcessListener(new KnxTcpDataReceiveListener(this, pc, room));
            allPcToIpMap.put(pc, serverIp);

            // isKnxConnected = true;
            allIsKnxConnectedMap.put(serverIp, true);
        }
    }

    public String getIpforProcessCommunicator(ProcessCommunicator pc)
    {
        return allPcToIpMap.get(pc);
    }

    private void cacheMappingsRoomWise(Map<Integer, KnxTcpConfiguration> configRoomWise)
            throws MarshalUnmarshalException
    {
        if (!CollectionUtils.isEmpty(configRoomWise))
        {
            for (Integer roomnumber : configRoomWise.keySet())
            {
                KnxTcpConfiguration config = configRoomWise.get(roomnumber);

                if (config.getLightMappings() != null && !CollectionUtils.isEmpty(config.getLightMappings()))
                {
                    for (KnxTcpConfiguration.Light comp : config.getLightMappings())
                    {
                        KnxLightConfigBean bean = null;

                        if (StringUtils.isNotEmpty(comp.getDimmingAddress()))
                        {
                            bean = new KnxLightConfigBean(comp.getSwitchAddress(), comp.getSwitchFeedbackAddress(),
                                    comp.getDimmingAddress(), comp.getDimmingFeedbackAddress());

                        }
                        else
                        {
                            bean = new KnxLightConfigBean(comp.getSwitchAddress(), comp.getSwitchFeedbackAddress());
                        }

                        Map<String, KnxLightConfigBean> lightButtonConfigMap = roomWiseLightButtonConfigMap
                                .get(roomnumber);
                        if (lightButtonConfigMap == null)
                        {
                            lightButtonConfigMap = new HashMap<>();
                            roomWiseLightButtonConfigMap.put(roomnumber, lightButtonConfigMap);
                        }
                        lightButtonConfigMap.put(comp.getId(), bean);

                        // setting same status bean object reference against dimming and on/off addresses
                        LightStatusBean statusBean = new LightStatusBean();
                        Map<String, LightStatusBean> lightStatus = roomWiseLightStatus.get(roomnumber);
                        if (lightStatus == null)
                        {
                            lightStatus = new HashMap<>();
                            roomWiseLightStatus.put(roomnumber, lightStatus);
                        }
                        lightStatus.put(comp.getSwitchFeedbackAddress(), statusBean);

                        if (StringUtils.isNotEmpty(comp.getDimmingFeedbackAddress()))
                        {
                            statusBean.setDimmable(); // marked the light is configured as dimaable

                            lightStatus.put(comp.getDimmingFeedbackAddress(), statusBean);
                            Set<String> lightDimmingAddressSet = roomWiseLightDimmingAddressSet.get(roomnumber);
                            if (lightDimmingAddressSet == null)
                            {
                                lightDimmingAddressSet = new HashSet<>();
                                roomWiseLightDimmingAddressSet.put(roomnumber, lightDimmingAddressSet);
                            }
                            lightDimmingAddressSet.add(comp.getDimmingFeedbackAddress()); // only caching  the dimming  addresses
                        }
                    }
                }
                if (config.getDrapeMappings() != null && !CollectionUtils.isEmpty(config.getDrapeMappings()))
                {

                    for (KnxTcpConfiguration.Drape comp : config.getDrapeMappings())
                    {
                        KnxDrapeConfigBean bean = new KnxDrapeConfigBean(comp.getOpenCloseAddress(),
                                comp.getStopAddress());
                        Map<String, KnxDrapeConfigBean> drapeButtonConfigMap = roomWiseDrapeButtonConfigMap
                                .get(roomnumber);
                        if (drapeButtonConfigMap == null)
                        {
                            drapeButtonConfigMap = new HashMap<>();
                            roomWiseDrapeButtonConfigMap.put(roomnumber, drapeButtonConfigMap);
                        }
                        drapeButtonConfigMap.put(comp.getId(), bean);
                    }
                }
                if (config.getCeilingFanMappings() != null && !CollectionUtils.isEmpty(config.getCeilingFanMappings()))
                {

                    for (KnxTcpConfiguration.CeilingFan fan : config.getCeilingFanMappings())
                    {
                        KnxCeilingFanConfigBean bean = new KnxCeilingFanConfigBean(fan.getId(), fan.getSwitchAddress(),
                                fan.getSwitchFeedbackAddress(), fan.getSpeedSetAddress(),
                                fan.getSpeedFeedbackAddress());
                        Map<String, KnxCeilingFanConfigBean> ceilingFanIdConfigBeanMap = roomWiseCeilingFanIdConfigBeanMap
                                .get(roomnumber);
                        if (ceilingFanIdConfigBeanMap == null)
                        {
                            ceilingFanIdConfigBeanMap = new HashMap<>();
                            roomWiseCeilingFanIdConfigBeanMap.put(roomnumber, ceilingFanIdConfigBeanMap);
                        }
                        ceilingFanIdConfigBeanMap.put(fan.getId(), bean);

                        CeilingFanStatusBean fanStatusBean = new CeilingFanStatusBean();
                        Map<String, CeilingFanStatusBean> ceilingfanStatusMap = roomWiseCeilingfanStatusMap
                                .get(roomnumber);
                        if (ceilingfanStatusMap == null)
                        {
                            ceilingfanStatusMap = new HashMap<>();
                            roomWiseCeilingfanStatusMap.put(roomnumber, ceilingfanStatusMap);
                        }
                        ceilingfanStatusMap.put(bean.getSwitchFeedbackAddress(), fanStatusBean);

                        List<String> fanSwitchFeedbackAddressList = roomWiseFanSwitchFeedbackAddressList
                                .get(roomnumber);
                        if (fanSwitchFeedbackAddressList == null)
                        {
                            fanSwitchFeedbackAddressList = new ArrayList<>();
                            roomWiseFanSwitchFeedbackAddressList.put(roomnumber, fanSwitchFeedbackAddressList);
                        }
                        fanSwitchFeedbackAddressList.add(bean.getSwitchFeedbackAddress());

                        ceilingfanStatusMap.put(bean.getSpeedFeedbackAddress(), fanStatusBean);

                        List<String> fanSpeedFeedbackAddressList = roomWiseFanSpeedFeedbackAddressList.get(roomnumber);
                        if (fanSpeedFeedbackAddressList == null)
                        {
                            fanSpeedFeedbackAddressList = new ArrayList<>();
                            roomWiseFanSpeedFeedbackAddressList.put(roomnumber, fanSpeedFeedbackAddressList);
                        }
                        fanSpeedFeedbackAddressList.add(bean.getSpeedFeedbackAddress());
                    }
                }

                if (config.getDoorMappings() != null && !CollectionUtils.isEmpty(config.getDoorMappings().getDoors()))
                {
                    int lockIntervalSec = 0;
                    String strLockIntervalSec = config.getDoorMappings().getLockIntervalSec();
                    if (!StringUtils.isEmpty(strLockIntervalSec))
                    {
                        lockIntervalSec = Integer.parseInt(strLockIntervalSec);
                    }
                    for (KnxTcpConfiguration.Door doorComp : config.getDoorMappings().getDoors())
                    {
                        KnxDoorConfigBean bean = new KnxDoorConfigBean(doorComp.getId(), doorComp.getSwitchAddress(),
                                lockIntervalSec);
                        Map<String, KnxDoorConfigBean> doorConfigMap = roomWiseDoorConfigMap.get(roomnumber);
                        if (doorConfigMap == null)
                        {
                            doorConfigMap = new HashMap<>();
                            roomWiseDoorConfigMap.put(roomnumber, doorConfigMap);
                        }
                        doorConfigMap.put(doorComp.getId(), bean);
                    }
                }
                if (config.getAcCoolMasterMappings() != null
                        && !CollectionUtils.isEmpty(config.getAcCoolMasterMappings()))
                {
                    for (KnxTcpConfiguration.AcCoolMaster comp : config.getAcCoolMasterMappings())
                    {

                        KnxCoolMasterConfigBean bean = new KnxCoolMasterConfigBean(comp.getOnOffAddress(),
                                comp.getOnOffFeedbackAddress(), comp.getTempSettingAddress(),
                                comp.getTempSettingFeedbackAddress());

                        if (comp.getDefaultTemp() != null)
                        {
                            bean.setDefaultTemp(comp.getDefaultTemp());
                        }
                        Map<String, KnxCoolMasterConfigBean> coolMasterButtonConfigMap = roomWiseCoolMasterButtonConfigMap
                                .get(roomnumber);
                        if (coolMasterButtonConfigMap == null)
                        {
                            coolMasterButtonConfigMap = new HashMap<>();
                            roomWiseCoolMasterButtonConfigMap.put(roomnumber, coolMasterButtonConfigMap);
                        }
                        coolMasterButtonConfigMap.put(comp.getId(), bean);

                        // setting same status bean object reference against dimming and on/off addresses
                        AcStatusBean statusBean = new AcStatusBean();
                        Map<String, AcStatusBean> coolMasterStatus = roomWiseCoolMasterStatus.get(roomnumber);
                        if (coolMasterStatus == null)
                        {
                            coolMasterStatus = new HashMap<>();
                            roomWiseCoolMasterStatus.put(roomnumber, coolMasterStatus);
                        }
                        coolMasterStatus.put(comp.getOnOffFeedbackAddress(), statusBean);
                        coolMasterStatus.put(comp.getTempSettingFeedbackAddress(), statusBean);

                        Set<String> coolmasterTempAddressSet = roomWiseCoolmasterTempAddressSet.get(roomnumber);
                        if (coolmasterTempAddressSet == null)
                        {
                            coolmasterTempAddressSet = new HashSet<>();
                            roomWiseCoolmasterTempAddressSet.put(roomnumber, coolmasterTempAddressSet);
                        }
                        coolmasterTempAddressSet.add(comp.getTempSettingFeedbackAddress());

                    }
                }
                if (config.getThermostatMappings() != null && !CollectionUtils.isEmpty(config.getThermostatMappings()))
                {
                    for (KnxTcpConfiguration.Thermostat comp : config.getThermostatMappings())
                    {
                        KnxThermostatConfigBean bean = new KnxThermostatConfigBean(comp);
                        Map<Integer, String> fanSpeedConstantMap = bean.getFanSpeedConstantMap();

                        if (StringUtils.isNotEmpty(bean.getFanSpeedLowValue()))
                        {
                            fanSpeedConstantMap.put(Integer.parseInt(bean.getFanSpeedLowValue()),
                                    String.valueOf(FanSpeed.LOW));
                        }
                        else
                        {
                            fanSpeedConstantMap.put(1, String.valueOf(FanSpeed.LOW));
                        }
                        if (StringUtils.isNotEmpty(bean.getFanSpeedMidValue()))
                        {
                            fanSpeedConstantMap.put(Integer.parseInt(bean.getFanSpeedMidValue()),
                                    String.valueOf(FanSpeed.MID));
                        }
                        else
                        {
                            fanSpeedConstantMap.put(2, String.valueOf(FanSpeed.MID));
                        }

                        if (StringUtils.isNotEmpty(bean.getFanSpeedHighValue()))
                        {
                            fanSpeedConstantMap.put(Integer.parseInt(bean.getFanSpeedHighValue()),
                                    String.valueOf(FanSpeed.HIGH));
                        }
                        else
                        {
                            fanSpeedConstantMap.put(3, String.valueOf(FanSpeed.HIGH));
                        }
                        Map<String, KnxThermostatConfigBean> thermostatButtonConfigMap = roomWiseThermostatButtonConfigMap
                                .get(roomnumber);
                        if (thermostatButtonConfigMap == null)
                        {
                            thermostatButtonConfigMap = new HashMap<>();
                            roomWiseThermostatButtonConfigMap.put(roomnumber, thermostatButtonConfigMap);
                        }
                        thermostatButtonConfigMap.put(comp.getId(), bean);

                        Map<String, KnxThermostatConfigBean> thermostatSwitchFbAddressConfigBeanMap = roomWiseThermostatSwitchFbAddressConfigBeanMap
                                .get(roomnumber);
                        if (thermostatSwitchFbAddressConfigBeanMap == null)
                        {
                            thermostatSwitchFbAddressConfigBeanMap = new HashMap<>();
                            roomWiseThermostatSwitchFbAddressConfigBeanMap.put(roomnumber,
                                    thermostatSwitchFbAddressConfigBeanMap);
                        }
                        thermostatSwitchFbAddressConfigBeanMap.put(comp.getFanFeedBackAddress(), bean);

                        //TO DO KnxAcStatusBean insted of AcStatusBean
                        //                AcStatusBean statusBean = new AcStatusBean();
                        KnxAcStatusBean statusBean = new KnxAcStatusBean();
                        Map<String, PreservableAcStatusBean> thermostatStatus = roomWiseThermostatStatus
                                .get(roomnumber);
                        if (thermostatStatus == null)
                        {
                            thermostatStatus = new HashMap<>();
                            roomWiseThermostatStatus.put(roomnumber, thermostatStatus);
                        }
                        thermostatStatus.put(comp.getFanFeedBackAddress(), statusBean);
                        thermostatStatus.put(comp.getTempFeedBackAddress(), statusBean);
                        thermostatStatus.put(comp.getHeatFeedBackAddress(), statusBean);
                        thermostatStatus.put(comp.getCoolFeedBackAddress(), statusBean);
                        // put same status bean against HeatFeedbackAddress and CoolFeedabckAddress

                        Set<String> thermostatFanAddressSet = roomWiseThermostatFanAddressSet.get(roomnumber);
                        if (thermostatFanAddressSet == null)
                        {
                            thermostatFanAddressSet = new HashSet<>();
                            roomWiseThermostatFanAddressSet.put(roomnumber, thermostatFanAddressSet);
                        }
                        thermostatFanAddressSet.add(comp.getFanInitialFeedBackAddress());
                        thermostatFanAddressSet.add(comp.getFanFeedBackAddress());

                        Set<String> thermostatTempAddressSet = roomWiseThermostatTempAddressSet.get(roomnumber);
                        if (thermostatTempAddressSet == null)
                        {
                            thermostatTempAddressSet = new HashSet<>();
                            roomWiseThermostatTempAddressSet.put(roomnumber, thermostatTempAddressSet);
                        }
                        thermostatTempAddressSet.add(comp.getTempAddress());
                        thermostatTempAddressSet.add(comp.getTempFeedBackAddress());

                        Set<String> thermostatHeatAddressSet = roomWiseThermostatHeatAddressSet.get(roomnumber);
                        if (thermostatHeatAddressSet == null)
                        {
                            thermostatHeatAddressSet = new HashSet<>();
                            roomWiseThermostatHeatAddressSet.put(roomnumber, thermostatHeatAddressSet);
                        }
                        thermostatHeatAddressSet.add(comp.getHeatFeedBackAddress());

                        Set<String> thermostatCoolAddressSet = roomWiseThermostatCoolAddressSet.get(roomnumber);
                        if (thermostatCoolAddressSet == null)
                        {
                            thermostatCoolAddressSet = new HashSet<>();
                            roomWiseThermostatCoolAddressSet.put(roomnumber, thermostatCoolAddressSet);
                        }
                        thermostatCoolAddressSet.add(comp.getCoolFeedBackAddress());
                        /*
                         * This will uncomment after knowing how to set temp
                         * thermostatStatus.put(comp.getTempFeedbackAddress(), statusBean);
                         * 
                         * thermostatTempAddressSet.add(comp.getTempSettingFeedbackAddress());
                         */

                    }
                }

                if (config.getServiceMappings() != null)
                {
                    for (KnxTcpConfiguration.Service service : config.getServiceMappings())
                    {
                        KnxTcpServiceComponentConfigBean bean = new KnxTcpServiceComponentConfigBean(
                                service.getSwitchAddress(), service.getSwitchFeedbackAddress(), service.getId(),
                                service.getIgnoreBellBlinkingCounter(), service.getIgnorebellBlinkingInillisec());
                        Map<String, KnxTcpServiceComponentConfigBean> serviceButtonConfigMap = roomWiseServiceButtonConfigMap
                                .get(roomnumber);
                        if (serviceButtonConfigMap == null)
                        {
                            serviceButtonConfigMap = new HashMap<>();
                            roomWiseServiceButtonConfigMap.put(roomnumber, serviceButtonConfigMap);
                        }
                        serviceButtonConfigMap.put(service.getId(), bean);
                        ServiceStatusBean statusBean = new ServiceStatusBean();

                        Map<String, ServiceStatusBean> serviceComponentStatus = roomWiseServiceComponentStatus
                                .get(roomnumber);
                        if (serviceComponentStatus == null)
                        {
                            serviceComponentStatus = new HashMap<>();
                            roomWiseServiceComponentStatus.put(roomnumber, serviceComponentStatus);
                        }
                        serviceComponentStatus.put(bean.getSwitchFeedbackAddress(), statusBean);
                    }
                }

                if (config.getKeyCardMapping() != null && config.getKeyCardMapping().getId() != null)
                {
                    String keycardId = config.getKeyCardMapping().getId();
                    String keyCardSwitchFeedBackAddr = config.getKeyCardMapping().getSwitchFeedbackAddress();

                    Map<String, List<String>> operationToMultiOptIdMap = new HashMap<String, List<String>>();

                    for (KnxTcpConfiguration.KeyCard keyCard : config.getKeyCardMapping().getKeyCards())
                    {
                        String operation = keyCard.getOperation();
                        List<String> multiOperationIdList = new ArrayList<String>();
                        for (KnxTcpConfiguration.MultiOperation multiOpt : keyCard.getMultiOperations())
                        {
                            String multiOptId = multiOpt.getMultiOptId();
                            multiOperationIdList.add(multiOptId);
                        }
                        operationToMultiOptIdMap.put(operation, multiOperationIdList);

                    }
                    KnxTcpKeyCardConfigBean knxTcpKeyCardConfigBean = new KnxTcpKeyCardConfigBean(keycardId,
                            keyCardSwitchFeedBackAddr, operationToMultiOptIdMap);

                    roomWiseKeyCardConfigBean.put(roomnumber, knxTcpKeyCardConfigBean);

                    KeyCardStatusBean statusBean = new KeyCardStatusBean();
                    Map<String, KeyCardStatusBean> keyCardStatus = roomWiseKeyCardStatus.get(roomnumber);
                    if (keyCardStatus == null)
                    {
                        keyCardStatus = new HashMap<>();
                        roomWiseKeyCardStatus.put(roomnumber, keyCardStatus);
                    }
                    keyCardStatus.put(keyCardSwitchFeedBackAddr, statusBean);
                }

                if (config.getPanicAlarms() != null && !CollectionUtils.isEmpty(config.getPanicAlarms()))
                {
                    //                    private Map<Integer, Map<String, KnxPanicAlarmConfigBean>>          roomWisePanicAlarmConfigMap                    = new HashMap<>();
                    //
                    //                    private Map<Integer, Map<String, PanicAlarmStatusBean>>             roomWisePanicAlarmStatus                               = new HashMap<>();
                    //
                    //                    private Map<Integer, Map<String, KnxPanicAlarmConfigBean>>          roomWisePanicAlarmAddressConfigMap                     = new HashMap<>();

                    for (KnxTcpConfiguration.PanicAlarm panicAlarm : config.getPanicAlarms())
                    {
                        KnxPanicAlarmConfigBean bean = new KnxPanicAlarmConfigBean(panicAlarm.getId(),
                                panicAlarm.getSwitchAddress(), panicAlarm.getSwitchFeedbackAddress());

                        //                        panicAlarmConfigMap.put(panicAlarm.getId(), bean);

                        Map<String, KnxPanicAlarmConfigBean> panicAlarmConfigMap = roomWisePanicAlarmConfigMap
                                .get(roomnumber);
                        if (panicAlarmConfigMap == null)
                        {
                            panicAlarmConfigMap = new HashMap<String, KnxPanicAlarmConfigBean>();
                            roomWisePanicAlarmConfigMap.put(roomnumber, panicAlarmConfigMap);
                        }
                        panicAlarmConfigMap.put(panicAlarm.getId(), bean);

                        //                        panicAlarmAddressConfigMap.put(panicAlarm.getSwitchFeedbackAddress(), bean);
                        Map<String, KnxPanicAlarmConfigBean> panicAlarmAddressConfigMap = roomWisePanicAlarmAddressConfigMap
                                .get(roomnumber);

                        if (panicAlarmAddressConfigMap == null)
                        {
                            panicAlarmAddressConfigMap = new HashMap<String, KnxPanicAlarmConfigBean>();
                            roomWisePanicAlarmAddressConfigMap.put(roomnumber, panicAlarmAddressConfigMap);
                        }
                        panicAlarmAddressConfigMap.put(panicAlarm.getSwitchFeedbackAddress(), bean);

                        PanicAlarmStatusBean panicAlarmStatusBean = new PanicAlarmStatusBean();

                        //                        panicAlarmStatus.put(panicAlarm.getSwitchFeedbackAddress(), panicAlarmStatusBean);

                        Map<String, PanicAlarmStatusBean> panicAlarmStatus = roomWisePanicAlarmStatus.get(roomnumber);

                        if (panicAlarmStatus == null)
                        {
                            panicAlarmStatus = new HashMap<String, PanicAlarmStatusBean>();
                            roomWisePanicAlarmStatus.put(roomnumber, panicAlarmStatus);
                        }
                        panicAlarmStatus.put(panicAlarm.getSwitchFeedbackAddress(), panicAlarmStatusBean);
                    }
                }

                if (config.getSceneMappings() != null && !CollectionUtils.isEmpty(config.getSceneMappings()))
                {
                    //                    private Map<Integer, Map<String, KnxPanicAlarmConfigBean>>          roomWisePanicAlarmConfigMap                    = new HashMap<>();
                    //
                    //                    private Map<Integer, Map<String, PanicAlarmStatusBean>>             roomWisePanicAlarmStatus                               = new HashMap<>();
                    //
                    //                    private Map<Integer, Map<String, KnxPanicAlarmConfigBean>>          roomWisePanicAlarmAddressConfigMap                     = new HashMap<>();

                    for (KnxTcpConfiguration.Scene scene : config.getSceneMappings())
                    {
                        //                        KnxPanicAlarmConfigBean bean = new KnxPanicAlarmConfigBean(panicAlarm.getId(),
                        //                                panicAlarm.getSwitchAddress(), panicAlarm.getSwitchFeedbackAddress());

                        KnxSceneConfigBean bean = new KnxSceneConfigBean(scene.getSwitchAddress());

                        //                        panicAlarmConfigMap.put(panicAlarm.getId(), bean);

                        Map<String, KnxSceneConfigBean> sceneConfigMap = roomWiseSceneConfigBean.get(roomnumber);
                        if (sceneConfigMap == null)
                        {
                            sceneConfigMap = new HashMap<String, KnxSceneConfigBean>();
                            roomWiseSceneConfigBean.put(roomnumber, sceneConfigMap);
                        }
                        sceneConfigMap.put(scene.getId(), bean);

                    }
                }

            }
        }
        else
        {
            log.debug("Unable to cache  config room wise as configRoomWise is empty");
        }
    }

    //    private void cacheMappings(KnxTcpConfiguration config) throws MarshalUnmarshalException
    //    {
    //        if (config.getLightMappings() != null && !CollectionUtils.isEmpty(config.getLightMappings()))
    //        {
    //            for (KnxTcpConfiguration.Light comp : config.getLightMappings())
    //            {
    //                KnxLightConfigBean bean = null;
    //
    //                if (StringUtils.isNotEmpty(comp.getDimmingAddress()))
    //                {
    //                    bean = new KnxLightConfigBean(comp.getSwitchAddress(), comp.getSwitchFeedbackAddress(),
    //                            comp.getDimmingAddress(), comp.getDimmingFeedbackAddress());
    //
    //                }
    //                else
    //                {
    //                    bean = new KnxLightConfigBean(comp.getSwitchAddress(), comp.getSwitchFeedbackAddress());
    //                }
    //
    //                lightButtonConfigMap.put(comp.getId(), bean);
    //
    //                // setting same status bean object reference against dimming and on/off addresses
    //                LightStatusBean statusBean = new LightStatusBean();
    //                lightStatus.put(comp.getSwitchFeedbackAddress(), statusBean);
    //
    //                if (StringUtils.isNotEmpty(comp.getDimmingFeedbackAddress()))
    //                {
    //                    statusBean.setDimmable(); // marked the light is configured as dimaable
    //
    //                    lightStatus.put(comp.getDimmingFeedbackAddress(), statusBean);
    //                    lightDimmingAddressSet.add(comp.getDimmingFeedbackAddress()); // only caching  the dimming  addresses
    //                }
    //            }
    //        }
    //        if (config.getDrapeMappings() != null && !CollectionUtils.isEmpty(config.getDrapeMappings()))
    //        {
    //
    //            for (KnxTcpConfiguration.Drape comp : config.getDrapeMappings())
    //            {
    //                KnxDrapeConfigBean bean = new KnxDrapeConfigBean(comp.getOpenCloseAddress(), comp.getStopAddress());
    //                drapeButtonConfigMap.put(comp.getId(), bean);
    //            }
    //        }
    //        if (config.getCeilingFanMappings() != null && !CollectionUtils.isEmpty(config.getCeilingFanMappings()))
    //        {
    //
    //            for (KnxTcpConfiguration.CeilingFan fan : config.getCeilingFanMappings())
    //            {
    //                KnxCeilingFanConfigBean bean = new KnxCeilingFanConfigBean(fan.getId(), fan.getSwitchAddress(),
    //                        fan.getSwitchFeedbackAddress(), fan.getSpeedSetAddress(), fan.getSpeedFeedbackAddress());
    //                ceilingFanIdConfigBeanMap.put(fan.getId(), bean);
    //
    //                CeilingFanStatusBean fanStatusBean = new CeilingFanStatusBean();
    //                ceilingfanStatusMap.put(bean.getSwitchFeedbackAddress(), fanStatusBean);
    //                fanSwitchFeedbackAddressList.add(bean.getSwitchFeedbackAddress());
    //
    //                ceilingfanStatusMap.put(bean.getSpeedFeedbackAddress(), fanStatusBean);
    //                fanSpeedFeedbackAddressList.add(bean.getSpeedFeedbackAddress());
    //            }
    //        }
    //
    //        if (config.getDoorMappings() != null && !CollectionUtils.isEmpty(config.getDoorMappings().getDoors()))
    //        {
    //            int lockIntervalSec = 0;
    //            String strLockIntervalSec = config.getDoorMappings().getLockIntervalSec();
    //            if (!StringUtils.isEmpty(strLockIntervalSec))
    //            {
    //                lockIntervalSec = Integer.parseInt(strLockIntervalSec);
    //            }
    //            for (KnxTcpConfiguration.Door doorComp : config.getDoorMappings().getDoors())
    //            {
    //                KnxDoorConfigBean bean = new KnxDoorConfigBean(doorComp.getId(), doorComp.getSwitchAddress(),
    //                        lockIntervalSec);
    //                doorConfigMap.put(doorComp.getId(), bean);
    //            }
    //        }
    //        if (config.getAcCoolMasterMappings() != null && !CollectionUtils.isEmpty(config.getAcCoolMasterMappings()))
    //        {
    //            for (KnxTcpConfiguration.AcCoolMaster comp : config.getAcCoolMasterMappings())
    //            {
    //
    //                KnxCoolMasterConfigBean bean = new KnxCoolMasterConfigBean(comp.getOnOffAddress(),
    //                        comp.getOnOffFeedbackAddress(), comp.getTempSettingAddress(),
    //                        comp.getTempSettingFeedbackAddress());
    //
    //                if (comp.getDefaultTemp() != null)
    //                {
    //                    bean.setDefaultTemp(comp.getDefaultTemp());
    //                }
    //
    //                coolMasterButtonConfigMap.put(comp.getId(), bean);
    //
    //                // setting same status bean object reference against dimming and on/off addresses
    //                AcStatusBean statusBean = new AcStatusBean();
    //                coolMasterStatus.put(comp.getOnOffFeedbackAddress(), statusBean);
    //                coolMasterStatus.put(comp.getTempSettingFeedbackAddress(), statusBean);
    //
    //                coolmasterTempAddressSet.add(comp.getTempSettingFeedbackAddress());
    //
    //            }
    //        }
    //        if (config.getThermostatMappings() != null && !CollectionUtils.isEmpty(config.getThermostatMappings()))
    //        {
    //            for (KnxTcpConfiguration.Thermostat comp : config.getThermostatMappings())
    //            {
    //                KnxThermostatConfigBean bean = new KnxThermostatConfigBean(comp);
    //                Map<Integer, String> fanSpeedConstantMap = bean.getFanSpeedConstantMap();
    //
    //                if (StringUtils.isNotEmpty(bean.getFanSpeedLowValue()))
    //                {
    //                    fanSpeedConstantMap.put(Integer.parseInt(bean.getFanSpeedLowValue()), String.valueOf(FanSpeed.LOW));
    //                }
    //                else
    //                {
    //                    fanSpeedConstantMap.put(1, String.valueOf(FanSpeed.LOW));
    //                }
    //                if (StringUtils.isNotEmpty(bean.getFanSpeedMidValue()))
    //                {
    //                    fanSpeedConstantMap.put(Integer.parseInt(bean.getFanSpeedMidValue()), String.valueOf(FanSpeed.MID));
    //                }
    //                else
    //                {
    //                    fanSpeedConstantMap.put(2, String.valueOf(FanSpeed.MID));
    //                }
    //
    //                if (StringUtils.isNotEmpty(bean.getFanSpeedHighValue()))
    //                {
    //                    fanSpeedConstantMap.put(Integer.parseInt(bean.getFanSpeedHighValue()),
    //                            String.valueOf(FanSpeed.HIGH));
    //                }
    //                else
    //                {
    //                    fanSpeedConstantMap.put(3, String.valueOf(FanSpeed.HIGH));
    //                }
    //
    //                thermostatButtonConfigMap.put(comp.getId(), bean);
    //                thermostatSwitchFbAddressConfigBeanMap.put(comp.getFanFeedBackAddress(), bean);
    //
    //                //TO DO KnxAcStatusBean insted of AcStatusBean
    //                //                AcStatusBean statusBean = new AcStatusBean();
    //                KnxAcStatusBean statusBean = new KnxAcStatusBean();
    //                thermostatStatus.put(comp.getFanFeedBackAddress(), statusBean);
    //                thermostatStatus.put(comp.getTempFeedBackAddress(), statusBean);
    //                thermostatStatus.put(comp.getHeatFeedBackAddress(), statusBean);
    //                thermostatStatus.put(comp.getCoolFeedBackAddress(), statusBean);
    //                // put same status bean against HeatFeedbackAddress and CoolFeedabckAddress
    //
    //                thermostatFanAddressSet.add(comp.getFanInitialFeedBackAddress());
    //                thermostatFanAddressSet.add(comp.getFanFeedBackAddress());
    //
    //                thermostatTempAddressSet.add(comp.getTempAddress());
    //                thermostatTempAddressSet.add(comp.getTempFeedBackAddress());
    //                thermostatHeatAddressSet.add(comp.getHeatFeedBackAddress());
    //                thermostatCoolAddressSet.add(comp.getCoolFeedBackAddress());
    //                /*
    //                 * This will uncomment after knowing how to set temp
    //                 * thermostatStatus.put(comp.getTempFeedbackAddress(), statusBean);
    //                 * 
    //                 * thermostatTempAddressSet.add(comp.getTempSettingFeedbackAddress());
    //                 */
    //
    //            }
    //        }
    //
    //        if (config.getServiceMappings() != null)
    //        {
    //            for (KnxTcpConfiguration.Service service : config.getServiceMappings())
    //            {
    //                KnxTcpServiceComponentConfigBean bean = new KnxTcpServiceComponentConfigBean(service.getSwitchAddress(),
    //                        service.getSwitchFeedbackAddress(), service.getId(), service.getIgnoreBellBlinkingCounter(),
    //                        service.getIgnorebellBlinkingInillisec());
    //                serviceButtonConfigMap.put(service.getId(), bean);
    //                ServiceStatusBean statusBean = new ServiceStatusBean();
    //                serviceComponentStatus.put(bean.getSwitchFeedbackAddress(), statusBean);
    //            }
    //        }
    //
    //        if (config.getKeyCardMapping() != null && config.getKeyCardMapping().getId() != null)
    //        {
    //            String keycardId = config.getKeyCardMapping().getId();
    //            String keyCardSwitchFeedBackAddr = config.getKeyCardMapping().getSwitchFeedbackAddress();
    //
    //            Map<String, List<String>> operationToMultiOptIdMap = new HashMap<String, List<String>>();
    //
    //            for (KnxTcpConfiguration.KeyCard keyCard : config.getKeyCardMapping().getKeyCards())
    //            {
    //                String operation = keyCard.getOperation();
    //                List<String> multiOperationIdList = new ArrayList<String>();
    //                for (KnxTcpConfiguration.MultiOperation multiOpt : keyCard.getMultiOperations())
    //                {
    //                    String multiOptId = multiOpt.getMultiOptId();
    //                    multiOperationIdList.add(multiOptId);
    //                }
    //                operationToMultiOptIdMap.put(operation, multiOperationIdList);
    //            }
    //            knxTcpKeyCardConfigBean = new KnxTcpKeyCardConfigBean(keycardId, keyCardSwitchFeedBackAddr,
    //                    operationToMultiOptIdMap);
    //
    //            KeyCardStatusBean statusBean = new KeyCardStatusBean();
    //            keyCardStatus.put(keyCardSwitchFeedBackAddr, statusBean);
    //        }
    //
    //    }

    protected void retrieveInitialFeedBack(String ipAddress)
    {
        log.info("retrieveInitialFeedBack called for ipAddress: " + ipAddress);
        log.info("start stage retrieveInitialFeedBack allPcMap: " + allPcMap);
        if (!CollectionUtils.isEmpty(roomWiseServiceButtonConfigMap))
        {
            for (Integer room : roomWiseServiceButtonConfigMap.keySet())
            {
                String knxIp = roomWiseKnxSocketAddress.get(room).getHostName();
                log.info("retrieveInitialFeedBack for service knxIp: " + knxIp + " room=" + room);
                for (KnxTcpServiceComponentConfigBean comp : roomWiseServiceButtonConfigMap.get(room).values())
                {
                    try
                    {
                        String switchFeedbackAddress = comp.getSwitchFeedbackAddress();
                        if (comp.getId().equals(KnxTcpServiceComponent.IGNOREBELL_SERVICE_NAME))
                        {
                            log.debug("Ignoring KNX service status reason is IGNORE-BELL has not any feedback address");
                            continue;
                        }

                        ProcessCommunicator pc = allPcMap.get(knxIp);
                        if (Objects.isNull(pc))
                        {
                            log.info("process communicator is null for knx ip " + knxIp + " room=" + room);
                            continue;
                        }
                        if (pc.readBool(new GroupAddress(switchFeedbackAddress)))
                        {
                            //serviceComponentStatus.get(switchFeedbackAddress).setStatus(KnxTcpServiceComponent.STATUS_ON);
                            roomWiseServiceComponentStatus.get(room).get(switchFeedbackAddress)
                                    .setStatus(KnxTcpServiceComponent.STATUS_ON);
                        }
                        else
                        {
                            //serviceComponentStatus.get(switchFeedbackAddress).setStatus(KnxTcpServiceComponent.STATUS_OFF);
                            roomWiseServiceComponentStatus.get(room).get(switchFeedbackAddress)
                                    .setStatus(KnxTcpServiceComponent.STATUS_OFF);
                        }

                    }
                    catch (KNXException | InterruptedException e)
                    {
                        log.error("Can't retrieve Knx service status. Address : " + comp.getSwitchFeedbackAddress(), e);
                    }

                }

            }
        }
        else
        {
            log.info("can't retrieve initial feedback for service as roomWiseServiceButtonConfigMap is empty");
        }

        if (!CollectionUtils.isEmpty(roomWiseLightButtonConfigMap))
        {
            for (Integer room : roomWiseLightButtonConfigMap.keySet())
            {
                String knxIp = roomWiseKnxSocketAddress.get(room).getHostName();
                for (KnxLightConfigBean comp : roomWiseLightButtonConfigMap.get(room).values())
                {
                    log.info("retrieveInitialFeedBack for light knxIp: " + knxIp + " room=" + room);
                    try
                    {
                        String switchFeedbackAddress = comp.getSwitchFeedbackAddress();
                        String dimmingFeedbackAddress = comp.getDimmingFeedbackAddress();

                        ProcessCommunicator pc = allPcMap.get(knxIp);
                        if (Objects.isNull(pc))
                        {
                            log.info("process communicator is null for knx ip " + knxIp + " room=" + room);
                            continue;
                        }
                        if (StringUtils.isNotEmpty(dimmingFeedbackAddress))
                        {
                            int dimValue = pc.readUnsigned(new GroupAddress(dimmingFeedbackAddress),
                                    DPTXlator8BitUnsigned.DPT_SCALING.getID());

                            if (dimValue > 0)
                            {
                                roomWiseLightStatus.get(room).get(switchFeedbackAddress).setOn(dimValue);
                            }
                            else
                            {
                                roomWiseLightStatus.get(room).get(switchFeedbackAddress).setOff();
                            }
                        }
                        else if (pc.readBool(new GroupAddress(switchFeedbackAddress)))
                        {
                            roomWiseLightStatus.get(room).get(switchFeedbackAddress).setOn();
                        }
                        else
                        {
                            roomWiseLightStatus.get(room).get(switchFeedbackAddress).setOff();
                        }
                    }
                    catch (KNXException | InterruptedException e)
                    {
                        log.error("Can't retrieve Knx light status. Address : " + comp.getSwitchFeedbackAddress()
                                + " Or Dimming Address" + comp.getDimmingFeedbackAddress(), e);
                    }
                }
            }
        }
        else
        {
            log.info("can't retrieve initial feedback for light as roomWiseLightButtonConfigMap is empty");
        }

        if (!CollectionUtils.isEmpty(roomWiseThermostatButtonConfigMap))
        {
            for (Integer room : roomWiseThermostatButtonConfigMap.keySet())
            {

                String knxIp = roomWiseKnxSocketAddress.get(room).getHostName();
                log.info("retrieveInitialFeedBack for thermostat knxIp: " + knxIp + " room=" + room);
                for (KnxThermostatConfigBean comp : roomWiseThermostatButtonConfigMap.get(room).values())
                {
                    int initOnOffStatus = 0;
                    String fanInitialFeedBackAddress = comp.getFanInitialFeedBackAddress();
                    String fanFeedBackAddress = comp.getFanFeedBackAddress();

                    String tempFeedBackAddress = comp.getTempFeedBackAddress();

                    if (isExistThermostatFanAddressSet(fanInitialFeedBackAddress, knxIp))
                    {
                        ProcessCommunicator pc = allPcMap.get(knxIp);
                        if (Objects.isNull(pc))
                        {
                            log.info("process communicator is null for knx ip " + knxIp + " room=" + room);
                            continue;
                        }
                        try
                        {

                            initOnOffStatus = Math.abs(pc.readControl(new GroupAddress(fanFeedBackAddress)));
                            //int status = (int)pc.readFloat(new GroupAddress(fanFeedBackAddress), true);
                            processAfterThermoststInitFeedBack(initOnOffStatus, fanFeedBackAddress, comp, knxIp);
                        }
                        catch (KNXException | InterruptedException e)
                        {
                            try
                            {
                                log.debug("Can't retrieve Knx thermostat status from initial feedback Address : "
                                        + comp.getFanInitialFeedBackAddress(), e);
                                initOnOffStatus = Math.abs(pc.readControl(new GroupAddress(fanInitialFeedBackAddress)));
                                processAfterThermoststInitFeedBack(initOnOffStatus, fanFeedBackAddress, comp, knxIp);
                            }
                            catch (KNXException | InterruptedException e1)
                            {
                                log.error("Can't retrieve Knx thermostat status from feedback Address : "
                                        + comp.getFanFeedBackAddress(), e1);
                            }

                        }
                    }
                    else
                    {
                        if (isExistsThermostatTempAddress(tempFeedBackAddress, knxIp))
                        {
                            ProcessCommunicator pc = allPcMap.get(knxIp);
                            if (Objects.isNull(pc))
                            {
                                log.info("process communicator is null for knx ip " + knxIp + " room=" + room);
                                continue;
                            }
                            try
                            {
                                double currentTempValue = (double) Math
                                        .abs(pc.readControl(new GroupAddress(tempFeedBackAddress)));

                                if (log.isDebugEnabled())
                                {
                                    log.debug("Thermostat current temp : " + currentTempValue + " for address :"
                                            + tempFeedBackAddress);
                                }
                                currentTempValue = (currentTempValue < 16) ? 16 : currentTempValue;
                                //getThermostatStatus(fanFeedBackAddress).setTemperature(currentTempValue);
                                getThermostatStatus(tempFeedBackAddress, knxIp).setTemperature(currentTempValue);
                            }
                            catch (KNXException | InterruptedException e)
                            {
                                log.error("Error in fetching feedback from temparature feedback address :: "
                                        + tempFeedBackAddress);
                            }

                        }

                    }
                }
            }
        }

        else
        {
            log.info("can't retrieve initial feedback for thermostart as roomWiseThermostatButtonConfigMap is empty");
        }

        if (!CollectionUtils.isEmpty(roomWiseCeilingFanIdConfigBeanMap))
        {
            for (Integer room : roomWiseCeilingFanIdConfigBeanMap.keySet())
            {
                String knxIp = roomWiseKnxSocketAddress.get(room).getHostName();
                log.info("retrieveInitialFeedBack for ceiling knxIp: " + knxIp + " room=" + room);
                for (KnxCeilingFanConfigBean bean : roomWiseCeilingFanIdConfigBeanMap.get(room).values())
                {
                    try
                    {
                        String switchFeedbackAddress = bean.getSwitchFeedbackAddress();
                        String speedFeedbackAddress = bean.getSpeedFeedbackAddress();

                        if (isExistCeilingFanFeedbackAddress(switchFeedbackAddress, knxIp))
                        {
                            CeilingFanStatusBean fanStatus = getCeilingFanStatus(switchFeedbackAddress, knxIp);
                            // setting ON-OFF status
                            ProcessCommunicator pc = allPcMap.get(knxIp);
                            if (Objects.isNull(pc))
                            {
                                log.info("process communicator is null for knx ip " + knxIp + " room=" + room);
                                continue;
                            }
                            boolean isFanOnStatus = pc.readBool(new GroupAddress(switchFeedbackAddress));

                            if (log.isDebugEnabled())
                                log.debug("Initial feedback for switchFeedbackAddress : " + switchFeedbackAddress
                                        + " is : " + isFanOnStatus);

                            if (isFanOnStatus)
                            {

                                int intFanSpeed = pc.readUnsigned(new GroupAddress(speedFeedbackAddress),
                                        DPTXlator8BitUnsigned.DPT_VALUE_1_UCOUNT.getID());
                                if (log.isDebugEnabled())
                                    log.debug("Initial Fan speed for switchFeedbackAddress : " + switchFeedbackAddress
                                            + " fan speed is : " + intFanSpeed);

                                if (intFanSpeed == 0)
                                {
                                    intFanSpeed = getDefaultCeilingFanSpeed();
                                }
                                fanStatus.setOn(intFanSpeed);
                            }
                            else
                            {
                                if (log.isDebugEnabled())
                                {
                                    log.debug("Received initial feedback for switchFeedbackAddress "
                                            + switchFeedbackAddress + " as OFF");
                                }
                                fanStatus.setOff();
                            }
                        }
                    }
                    catch (KNXException | InterruptedException e)
                    {
                        log.error("Can't retrieve Knx Ceiling Fan status. Address : " + bean.getSwitchFeedbackAddress(),
                                e);
                    }
                }
            }
        }
        else
        {
            log.info("can't retrieve initial feedback for ceiling fan as roomWiseCeilingFanIdConfigBeanMap is empty");
        }

        //List<KnxCoolMasterConfigBean> acs = new ArrayList<>();
        // retrieving coolmaster initial status
        if (!CollectionUtils.isEmpty(roomWiseCoolMasterButtonConfigMap))
        {
            for (Integer room : roomWiseCoolMasterButtonConfigMap.keySet())
            {
                String knxIp = roomWiseKnxSocketAddress.get(room).getHostName();
                log.info("retrieveInitialFeedBack for cool master knxIp: " + knxIp + " room=" + room);
                for (KnxCoolMasterConfigBean comp : roomWiseCoolMasterButtonConfigMap.get(room).values())
                {
                    try
                    {
                        String acOnOffFeedbackAddress = comp.getOnOffFeedbackAddress();
                        String acTempFeedbackAddress = comp.getTempSettingFeedbackAddress();
                        ProcessCommunicator pc = allPcMap.get(knxIp);
                        if (Objects.isNull(pc))
                        {
                            log.info("process communicator is null for knx ip " + knxIp + " room=" + room);
                            continue;
                        }
                        if (pc.readBool(new GroupAddress(acOnOffFeedbackAddress)))
                        {
                            float temp = pc.readFloat(new GroupAddress(acTempFeedbackAddress), true);

                            if (log.isDebugEnabled())
                            {
                                log.debug("Initial feedback Coolmaster AC ON [" + acTempFeedbackAddress
                                        + "] current temp :" + temp);
                            }
                            roomWiseCoolMasterStatus.get(room).get(acOnOffFeedbackAddress).setOn((double) temp);
                        }
                        else
                        {
                            if (log.isDebugEnabled())
                            {
                                log.debug("Initial feedback Coolmaster AC OFF [" + acTempFeedbackAddress + "]");
                            }
                            roomWiseCoolMasterStatus.get(room).get(acOnOffFeedbackAddress).setOff();
                        }

                    }
                    catch (KNXException | InterruptedException e)
                    {
                        log.error("Can't retrieve Knx coolmaster status. On/Off Address : "
                                + comp.getOnOffFeedbackAddress() + " Or get Temp Address"
                                + comp.getTempSettingFeedbackAddress(), e);
                    }

                }
            }
        }
        else
        {
            log.info(
                    "can't retrieve initial feedback for cool master fan as roomWiseCoolMasterButtonConfigMap is empty");
        }

        if (!CollectionUtils.isEmpty(roomWiseKeyCardConfigBean))
        {
            for (Integer room : roomWiseKeyCardConfigBean.keySet())
            {
                KnxTcpKeyCardConfigBean knxKeyCardConfigBean = roomWiseKeyCardConfigBean.get(room);
                String knxIp = roomWiseKnxSocketAddress.get(room).getHostName();
                log.info("retrieveInitialFeedBack for panic alarm knxIp: " + knxIp + " room=" + room);

                try
                {
                    String feedBackAddress = knxKeyCardConfigBean.getSwitchFeedbackAddress();

                    ProcessCommunicator pc = allPcMap.get(knxIp);
                    if (Objects.isNull(pc))
                    {
                        log.info("process communicator is null for knx ip " + knxIp + " room=" + room);
                        continue;
                    }

                    boolean onStatus = pc.readBool(new GroupAddress(feedBackAddress));
                    log.info(" intial panic alarm status " + onStatus);

                    Map<String, KeyCardStatusBean> keyCardStatusBean = roomWiseKeyCardStatus.get(room);

                    if (keyCardStatusBean == null)
                    {
                        keyCardStatusBean = new HashMap<String, KeyCardStatusBean>();
                        roomWiseKeyCardStatus.put(room, keyCardStatusBean);
                    }

                    if (onStatus)
                    {

                        keyCardStatusBean.get(feedBackAddress).setStatus(KnxTcpKeyCardComponent.STATUS_ON);

                    }
                    else
                    {
                        keyCardStatusBean.get(feedBackAddress).setStatus(KnxTcpKeyCardComponent.STATUS_OFF);
                    }
                }
                catch (KNXException | InterruptedException e)
                {
                    log.error("Can't retrieve Knx panic alarm status. On/Off Address : "
                            + knxKeyCardConfigBean.getSwitchFeedbackAddress(), e);
                }

            }

        }
        else
        {
            log.info("can't retrieve initial feedback for panica alarm as roomWisePanicAlarmConfigMap is empty");
        }

        if (!CollectionUtils.isEmpty(roomWisePanicAlarmConfigMap))
        {
            for (Integer room : roomWisePanicAlarmConfigMap.keySet())
            {
                Map<String, KnxPanicAlarmConfigBean> knxPanicAlarmConfigBeanMap = roomWisePanicAlarmConfigMap.get(room);
                String knxIp = roomWiseKnxSocketAddress.get(room).getHostName();
                log.info("retrieveInitialFeedBack for panic alarm knxIp: " + knxIp + " room=" + room);
                for (KnxPanicAlarmConfigBean panicAlarmConfigBean : knxPanicAlarmConfigBeanMap.values())
                {

                    try
                    {
                        String feedBackAddress = panicAlarmConfigBean.getSwitchFeedbackAddress();

                        ProcessCommunicator pc = allPcMap.get(knxIp);
                        if (Objects.isNull(pc))
                        {
                            log.info("process communicator is null for knx ip " + knxIp + " room=" + room);
                            continue;
                        }

                        boolean onStatus = pc.readBool(new GroupAddress(feedBackAddress));
                        log.info(" intial panic alarm status " + onStatus);

                        Map<String, PanicAlarmStatusBean> panicAlarmStatus = roomWisePanicAlarmStatus.get(room);

                        if (panicAlarmStatus == null)
                        {
                            panicAlarmStatus = new HashMap<String, PanicAlarmStatusBean>();
                            roomWisePanicAlarmStatus.put(room, panicAlarmStatus);
                        }

                        if (onStatus)
                        {

                            panicAlarmStatus.get(feedBackAddress).setOn();
                            sendPanicAlarmtoZenith(room);
                            processAfterKnxPanicAlarmOperation(panicAlarmConfigBean, room); // if panic alarm is on then process to off it
                        }
                        else
                        {
                            panicAlarmStatus.get(feedBackAddress).setOff();
                        }
                    }
                    catch (KNXException | InterruptedException e)
                    {
                        log.error("Can't retrieve Knx panic alarm status. On/Off Address : "
                                + panicAlarmConfigBean.getSwitchFeedbackAddress(), e);
                    }

                }
            }

        }
        else
        {
            log.info("can't retrieve initial feedback for panica alarm as roomWisePanicAlarmConfigMap is empty");
        }

        for (Integer room : roomWiseLightStatus.keySet())
        {
            Map<String, LightStatusBean> lightStatus = roomWiseLightStatus.get(room);
            for (String key : lightStatus.keySet())
            {
                LightStatusBean bean = lightStatus.get(key);
                log.debug("Status for Light address : " + key + " is :: " + bean.getStatus() + " room=" + room);
            }
        }

        for (Integer room : roomWiseThermostatStatus.keySet())
        {
            Map<String, PreservableAcStatusBean> thermostatStatus = roomWiseThermostatStatus.get(room);
            for (String key : thermostatStatus.keySet())
            {
                AcStatusBean bean = thermostatStatus.get(key);
                log.debug(
                        "Status for Thermost Fan address :" + key + " is ::: " + bean.getStatusFan() + " room=" + room);
                log.debug("Status for Thermost Fan address :" + key + " current temparature is ::: "
                        + bean.getTemperature() + " room=" + room);
            }
        }

        for (Integer room : roomWiseCeilingfanStatusMap.keySet())
        {
            Map<String, CeilingFanStatusBean> ceilingfanStatusMap = roomWiseCeilingfanStatusMap.get(room);
            for (String key : ceilingfanStatusMap.keySet())
            {
                CeilingFanStatusBean statusBean = ceilingfanStatusMap.get(key);
                log.debug("Status for Ceiling Fan address : " + key + " is :: " + statusBean.getStatus() + " room="
                        + room);
            }
        }
    }

    public void sendPanicAlarmtoZenith(Integer room)
    {
        executor.execute(new ZenithNotifierForPanicAlarmResponse(room));
    }

    public void processAfterKnxPanicAlarmOperation(KnxPanicAlarmConfigBean knxPanicAlarmConfigBean, Integer room)
    {
        if (knxPanicAlarmConfigBean == null)
            return;

        String panicAlarmFeedbackAddress = knxPanicAlarmConfigBean.getSwitchFeedbackAddress();

        RequestMessageBean msgBean = new RequestMessageBean();
        msgBean.setComp(KnxPanicAlarm.NAME);
        msgBean.setId(knxPanicAlarmConfigBean.getId());
        msgBean.setOpt(KnxPanicAlarm.OPT_OFF);

        log.debug("RequestMessageBean for OFF panic alarm :  " + msgBean);

        ApplicationContext context = ApplicationContextFinder.getApplicationContext();
        RmsControllerLookup rmsControllerLookup = context.getBean(RmsControllerLookup.class);
        try
        {
            String commandmessage = JsonObjectFactory.marshal(msgBean, true);
            rmsControllerLookup.processRequest(commandmessage, CommandSource.LOCAL_REDIRECT, room);

            Map<String, PanicAlarmStatusBean> panicAlarmStatus = roomWisePanicAlarmStatus.get(room);

            if (panicAlarmStatus == null)
            {
                panicAlarmStatus = new HashMap<String, PanicAlarmStatusBean>();
                roomWisePanicAlarmStatus.put(room, panicAlarmStatus);
            }

            panicAlarmStatus.get(panicAlarmFeedbackAddress).setOff();

        }
        catch (Exception e)
        {
            log.error("Can't execute Knx Panic Alarm Off operation for : " + panicAlarmFeedbackAddress + " for status :"
                    + msgBean.getOpt(), e);
        }
    }

    public void processAfterKnxKeycardOperation(Integer room)
    {
        KnxTcpKeyCardConfigBean knxTcpKeyCardConfigBean = roomWiseKeyCardConfigBean.get(room);
        if (knxTcpKeyCardConfigBean == null)
            return;

        String keycardFeedbackAddress = knxTcpKeyCardConfigBean.getSwitchFeedbackAddress();
        //        KeyCardStatusBean statusBean = keyCardStatus.get(keycardFeedbackAddress);

        Map<String, KeyCardStatusBean> keyCardStatus = roomWiseKeyCardStatus.get(room);

        KeyCardStatusBean statusBean = keyCardStatus.get(keycardFeedbackAddress);

        log.debug("Key CArd Status : " + statusBean.getStatus());

        RequestMessageBean msgBean = new RequestMessageBean();
        msgBean.setComp(KnxTcpKeyCardComponent.NAME);
        msgBean.setId(knxTcpKeyCardConfigBean.getId());
        msgBean.setOpt(statusBean.getStatus());

        ApplicationContext context = ApplicationContextFinder.getApplicationContext();
        RmsControllerLookup rmsControllerLookup = context.getBean(RmsControllerLookup.class);
        try
        {
            if (knxKeyCardStaus == null || !knxKeyCardStaus.equals(msgBean.getOpt()))
            {
                knxKeyCardStaus = msgBean.getOpt();
                String commandmessage = JsonObjectFactory.marshal(msgBean, true);

                rmsControllerLookup.processRequest(commandmessage, CommandSource.LOCAL_REDIRECT, room);
            }
            else
            {
                log.info("Keycard prevuious status : " + knxKeyCardStaus + " new status : " + msgBean.getOpt()
                        + " are same - so ignoring operation");
            }

        }
        catch (Exception e)
        {
            log.error("Can't execute Knx Keycard operation for : " + keycardFeedbackAddress + " for status :"
                    + msgBean.getOpt(), e);
        }
    }

    private void processAfterThermoststInitFeedBack(int initOnOffStatus, String feedbackAddress,
            KnxThermostatConfigBean comp, String knxIp)
    {
        if (initOnOffStatus > -1)
        {
            switch (initOnOffStatus)
            {
                case 1:

                    if (isExistThermostatFanAddressSet(feedbackAddress, knxIp))
                    {
                        getThermostatStatus(feedbackAddress, knxIp).setOn();
                        //int fanSpeedStatus = Math.abs(pc.readControl(new GroupAddress(fanFeedBackAddress)));
                        //getThermostatStatus(fanFeedBackAddress).setStatusFan(getStrKnxThermostatFanStaus(fanSpeedStatus));
                        // getThermostatStatus(fanFeedBackAddress).setStatusFan(String.valueOf(FanSpeed.MID)); default setting MID speed
                        if (comp.getDefaultFanSpeed() != StringUtils.EMPTY)
                            getThermostatStatus(feedbackAddress, knxIp).setStatusFan(comp.getDefaultFanSpeed());
                        else
                            getThermostatStatus(feedbackAddress, knxIp).setStatusFan(String.valueOf(FanSpeed.MID));

                        if (log.isDebugEnabled())
                        {
                            log.debug("KNX Thermostat FAN State is : " + initOnOffStatus + " for address :"
                                    + feedbackAddress + " with Fan speed :: "
                                    + getThermostatStatus(feedbackAddress, knxIp).getStatusFan());
                        }
                    }
                    else
                    {
                        if (log.isDebugEnabled())
                        {
                            log.debug("KNX Thermostat FAN Speed Feedback address : " + feedbackAddress
                                    + " not found from cache");
                        }
                    }
                    break;
                case 0:
                    getThermostatStatus(feedbackAddress, knxIp).setOff();
            }

        }
        else
        {
            if (log.isDebugEnabled())
            {
                log.debug("Wrong KNX Thermostat Status found for address :" + feedbackAddress);
            }

        }
    }

    //    private void processAfterThermoststInitFeedBack(int initOnOffStatus, String feedbackAddress,
    //            KnxThermostatConfigBean comp)
    //    {
    //        if (initOnOffStatus > -1)
    //        {
    //            switch (initOnOffStatus)
    //            {
    //                case 1:
    //
    //                    if (isExistThermostatFanAddressSet(feedbackAddress))
    //                    {
    //                        getThermostatStatus(feedbackAddress).setOn();
    //                        //int fanSpeedStatus = Math.abs(pc.readControl(new GroupAddress(fanFeedBackAddress)));
    //                        //getThermostatStatus(fanFeedBackAddress).setStatusFan(getStrKnxThermostatFanStaus(fanSpeedStatus));
    //                        // getThermostatStatus(fanFeedBackAddress).setStatusFan(String.valueOf(FanSpeed.MID)); default setting MID speed
    //                        if (comp.getDefaultFanSpeed() != StringUtils.EMPTY)
    //                            getThermostatStatus(feedbackAddress).setStatusFan(comp.getDefaultFanSpeed());
    //                        else
    //                            getThermostatStatus(feedbackAddress).setStatusFan(String.valueOf(FanSpeed.MID));
    //
    //                        if (log.isDebugEnabled())
    //                        {
    //                            log.debug("KNX Thermostat FAN State is : " + initOnOffStatus + " for address :"
    //                                    + feedbackAddress + " with Fan speed :: "
    //                                    + getThermostatStatus(feedbackAddress).getStatusFan());
    //                        }
    //                    }
    //                    else
    //                    {
    //                        if (log.isDebugEnabled())
    //                        {
    //                            log.debug("KNX Thermostat FAN Speed Feedback address : " + feedbackAddress
    //                                    + " not found from cache");
    //                        }
    //                    }
    //                    break;
    //                case 0:
    //                    getThermostatStatus(feedbackAddress).setOff();
    //            }
    //
    //        }
    //        else
    //        {
    //            if (log.isDebugEnabled())
    //            {
    //                log.debug("Wrong KNX Thermostat Status found for address :" + feedbackAddress);
    //            }
    //
    //        }
    //    }

    @Override
    public Electrical findElectricalInstanceForRoom(RequestMessageBean request, Integer hotelRoom)
            throws RequestFailedException
    {
        switch (request.getComp())
        {
            case Light.NAME:
                if (roomWiseLightButtonConfigMap.get(hotelRoom).containsKey(request.getId()))
                {
                    KnxLightConfigBean config = roomWiseLightButtonConfigMap.get(hotelRoom).get(request.getId());
                    String knxIp = roomWiseKnxSocketAddress.get(hotelRoom).getHostName();
                    ProcessCommunicator pc = allPcMap.get(knxIp);
                    if (request.getOpt().equals(Light.OPT_DIM))
                    {
                        int dimmingValue = Integer.parseInt(request.getVal());

                        return new KnxTcpLight(this, pc, config, dimmingValue);
                    }
                    else
                    {
                        return new KnxTcpLight(this, pc, config);
                    }
                }
                break;

            case Drape.NAME:
                if (roomWiseDrapeButtonConfigMap.get(hotelRoom).containsKey(request.getId()))
                {
                    String knxIp = roomWiseKnxSocketAddress.get(hotelRoom).getHostName();
                    ProcessCommunicator pc = allPcMap.get(knxIp);
                    KnxDrapeConfigBean config = roomWiseDrapeButtonConfigMap.get(hotelRoom).get(request.getId());
                    return new KnxTcpDrape(this, pc, config);
                }
                break;

            case Door.NAME:
                if (roomWiseDoorConfigMap.get(hotelRoom).containsKey(request.getId()))
                {
                    String knxIp = roomWiseKnxSocketAddress.get(hotelRoom).getHostName();
                    ProcessCommunicator pc = allPcMap.get(knxIp);
                    KnxDoorConfigBean config = roomWiseDoorConfigMap.get(hotelRoom).get(request.getId());
                    return new KnxTcpDoor(this, pc, config);
                }
                break;

            case AirCondition.NAME:
                if (roomWiseCoolMasterButtonConfigMap.get(hotelRoom).containsKey(request.getId()))
                {
                    String knxIp = roomWiseKnxSocketAddress.get(hotelRoom).getHostName();
                    ProcessCommunicator pc = allPcMap.get(knxIp);
                    KnxCoolMasterConfigBean config = roomWiseCoolMasterButtonConfigMap.get(hotelRoom)
                            .get(request.getId());

                    if (request.getOpt().equals(AirCondition.OPT_SET_TEMP))
                    {
                        int tempValue = Integer.parseInt(request.getVal());
                        return new KnxCoolMaster(pc, config, tempValue);
                    }
                    else
                    {
                        return new KnxCoolMaster(pc, config);
                    }

                }
                else if (roomWiseThermostatButtonConfigMap.get(hotelRoom).containsKey(request.getId()))
                {
                    String knxIp = roomWiseKnxSocketAddress.get(hotelRoom).getHostName();
                    ProcessCommunicator pc = allPcMap.get(knxIp);
                    KnxThermostatConfigBean config = roomWiseThermostatButtonConfigMap.get(hotelRoom)
                            .get(request.getId());
                    if (request.getOpt().equals(AirCondition.OPT_FAN_SPEED))
                    {
                        return new KnxThermoStat(this, pc, config, FanSpeed.valueOf(request.getVal()));
                    }
                    else if (request.getOpt().equals(AirCondition.OPT_OFF))
                    {
                        return new KnxThermoStat(this, pc, config);
                    }

                    else if (request.getOpt().equals(AirCondition.OPT_SET_TEMP))
                    {
                        AcStatusBean statusBean = roomWiseThermostatStatus.get(hotelRoom)
                                .get(config.getTempFeedBackAddress());
                        statusBean.setTemperature(Double.parseDouble(request.getVal()));
                        return new KnxThermoStat(this, pc, config, statusBean);
                    }
                    else if (request.getOpt().equals(AirCondition.OPT_ON)
                            || request.getOpt().equals(AirCondition.OPT_INC_TEMP)
                            || request.getOpt().equals(AirCondition.OPT_DEC_TEMP))
                    {
                        AcStatusBean statusBean = roomWiseThermostatStatus.get(hotelRoom)
                                .get(config.getTempFeedBackAddress());
                        return new KnxThermoStat(this, pc, config, statusBean);
                    }
                    else if (request.getOpt().equals(StatePreserverElectrical.OPT_PRESERVE)
                            || request.getOpt().equals(StatefulElectrical.OPT_STATE))
                    {
                        PreservableAcStatusBean statusBean = roomWiseThermostatStatus.get(hotelRoom)
                                .get(config.getTempFeedBackAddress());

                        return new KnxThermoStat(this, pc, config, statusBean);
                    }

                }

                break;
            case KnxTcpServiceComponent.NAME:
                if (roomWiseServiceButtonConfigMap.get(hotelRoom).containsKey(request.getId()))
                {
                    String knxIp = roomWiseKnxSocketAddress.get(hotelRoom).getHostName();
                    ProcessCommunicator pc = allPcMap.get(knxIp);
                    KnxTcpServiceComponentConfigBean config = roomWiseServiceButtonConfigMap.get(hotelRoom)
                            .get(request.getId());
                    //TODO need to pass room number below by adding room to config/ this class itself
                    return new KnxTcpServiceComponent(this, config, pc);
                }
                break;
            case CeilingFan.NAME:
                if (roomWiseCeilingFanIdConfigBeanMap.get(hotelRoom).containsKey(request.getId()))
                {
                    String knxIp = roomWiseKnxSocketAddress.get(hotelRoom).getHostName();
                    ProcessCommunicator pc = allPcMap.get(knxIp);
                    KnxCeilingFanConfigBean config = roomWiseCeilingFanIdConfigBeanMap.get(hotelRoom)
                            .get(request.getId());

                    if (request.getOpt().equals(CeilingFan.OPT_SPEED_CONTROL))
                    {
                        switch (request.getVal())
                        {
                            case CeilingFan.SPEED_LOW:
                                return new KnxCeilingFan(this, pc, config, KNX_FAN_SPEED_STEP_1);
                            case CeilingFan.SPEED_MID:
                                return new KnxCeilingFan(this, pc, config, KNX_FAN_SPEED_STEP_2);
                            case CeilingFan.SPEED_MID_HIGH:
                                return new KnxCeilingFan(this, pc, config, KNX_FAN_SPEED_STEP_3);
                            case CeilingFan.SPEED_HIGH:
                                return new KnxCeilingFan(this, pc, config, KNX_FAN_SPEED_STEP_4);
                            case CeilingFan.SPEED_HIGH_HIGH:
                            default:
                                return new KnxCeilingFan(this, pc, config, KNX_FAN_SPEED_STEP_5);
                        }
                    }
                    else
                    {
                        return new KnxCeilingFan(this, pc, config);
                    }
                }
                break;
            case KnxTcpKeyCardComponent.NAME:
            {
                KnxTcpKeyCardConfigBean knxTcpKeyCardConfigBean = roomWiseKeyCardConfigBean.get(hotelRoom);
                if (knxTcpKeyCardConfigBean != null && knxTcpKeyCardConfigBean.getId().equals(request.getId()))
                {
                    String knxIp = roomWiseKnxSocketAddress.get(hotelRoom).getHostName();
                    ProcessCommunicator pc = allPcMap.get(knxIp);
                    String operation = request.getOpt();
                    return new KnxTcpKeyCardComponent(this, knxTcpKeyCardConfigBean, pc, operation);
                }
            }

                break;

            case KnxPanicAlarm.NAME:
                if (roomWisePanicAlarmConfigMap.containsKey(hotelRoom)
                        && roomWisePanicAlarmConfigMap.get(hotelRoom).containsKey(request.getId()))
                {
                    String operation = request.getOpt();
                    KnxPanicAlarmConfigBean knxPanicAlarmConfigBean = roomWisePanicAlarmConfigMap.get(hotelRoom)
                            .get(request.getId());
                    String knxIp = roomWiseKnxSocketAddress.get(hotelRoom).getHostName();
                    ProcessCommunicator pc = allPcMap.get(knxIp);
                    return new KnxPanicAlarm(this, knxPanicAlarmConfigBean, pc, operation);
                }
                break;
            case Scene.NAME:

                if (roomWiseSceneConfigBean.containsKey(hotelRoom))
                {
                    if (roomWiseSceneConfigBean.get(hotelRoom).containsKey(request.getId()))
                    {
                        KnxSceneConfigBean configBean = roomWiseSceneConfigBean.get(hotelRoom).get(request.getId());
                        String knxIp = roomWiseKnxSocketAddress.get(hotelRoom).getHostName();
                        ProcessCommunicator pc = allPcMap.get(knxIp);
                        return new KnxTcpScene(pc, configBean.getSwitchAddress());
                    }
                }

                break;

        }
        throw new RequestFailedException(
                "Electrical Component '" + request.getComp() + "' Not Supported By KnxTcp Controller.");
    }

    @Override
    public void broadcastFeedbackForRoom(Integer room, String... electricalTypes)
            throws StatusNotReadableException, OperationFailedException
    {
        if (electricalTypes == null)
        {
            return;
        }

        List<ResponseMessageBean> list = getAllConfiguredMessageResponseBeansForRoom(room, electricalTypes);

        try
        {
            String jsonString = JsonObjectFactory.marshal(list);
            //sessionHolder.send(jsonString);
            sessionHolder.sendToRoom(jsonString, room);
        }
        catch (MarshalUnmarshalException e)
        {
            throw new OperationFailedException("Can't Unmarshal Knx Response Objects. " + " room=" + room, e);
        }

    }

    private List<ResponseMessageBean> getAllConfiguredMessageResponseBeansForRoom(Integer room,
            String... electricalTypes)
    {
        List<ResponseMessageBean> list = new ArrayList<>();
        for (String electricalType : electricalTypes)
        {

            switch (electricalType)
            {
                case Light.NAME:

                    if (roomWiseLightButtonConfigMap.containsKey(room))
                    {
                        for (Entry<String, KnxLightConfigBean> entry : roomWiseLightButtonConfigMap.get(room)
                                .entrySet())
                        {
                            String lightId = entry.getKey();
                            LightStatusBean bean = roomWiseLightStatus.get(room)
                                    .get(entry.getValue().getSwitchFeedbackAddress());

                            list.add(new ResponseMessageBean(Light.NAME, lightId, bean.getStatus(),
                                    String.valueOf(bean.getRampValue())));
                        }
                    }
                    break;

                case CeilingFan.NAME:

                    if (roomWiseCeilingFanIdConfigBeanMap.containsKey(room))
                    {
                        for (Entry<String, KnxCeilingFanConfigBean> entry : roomWiseCeilingFanIdConfigBeanMap.get(room)
                                .entrySet())
                        {
                            String fanId = entry.getKey();
                            CeilingFanStatusBean statusBean = roomWiseCeilingfanStatusMap.get(room)
                                    .get(entry.getValue().getSwitchFeedbackAddress());
                            String status = statusBean.getStatus();
                            int rampValue = statusBean.getSpeedValue();
                            String statusValue = CeilingFan.OPT_OFF;
                            switch (rampValue)
                            {
                                case KNX_FAN_SPEED_STEP_1:
                                    statusValue = CeilingFan.SPEED_LOW;
                                    break;
                                case KNX_FAN_SPEED_STEP_2:
                                    statusValue = CeilingFan.SPEED_MID;
                                    break;

                                case KNX_FAN_SPEED_STEP_3:
                                    statusValue = CeilingFan.SPEED_MID_HIGH;
                                    break;

                                case KNX_FAN_SPEED_STEP_4:
                                    statusValue = CeilingFan.SPEED_HIGH;
                                    break;

                                case KNX_FAN_SPEED_STEP_5:
                                case KNX_FAN_DEFAULT_FULL_SPEED:
                                    statusValue = CeilingFan.SPEED_HIGH_HIGH;
                                    break;
                            }

                            list.add(new ResponseMessageBean(CeilingFan.NAME, fanId, status, statusValue));
                        }
                    }

                    break;

                case AirCondition.NAME:
                    if (roomWiseCoolMasterButtonConfigMap.containsKey(room)
                            && !roomWiseCoolMasterButtonConfigMap.get(room).isEmpty())
                    {
                        for (Entry<String, KnxCoolMasterConfigBean> entry : roomWiseCoolMasterButtonConfigMap.get(room)
                                .entrySet())
                        {
                            String acId = entry.getKey();
                            AcStatusBean bean = roomWiseCoolMasterStatus.get(room)
                                    .get(entry.getValue().getOnOffFeedbackAddress());

                            list.add(new ResponseMessageBean(AirCondition.NAME, acId, bean.getStatus(),
                                    String.valueOf(bean.getTemperature())));
                        }
                    }
                    else
                    {
                        if (roomWiseThermostatButtonConfigMap.containsKey(room))
                        {
                            for (Entry<String, KnxThermostatConfigBean> entry : roomWiseThermostatButtonConfigMap
                                    .get(room).entrySet())
                            {
                                String acId = entry.getKey();
                                AcStatusBean statusBean = roomWiseThermostatStatus.get(room)
                                        .get(entry.getValue().getFanFeedBackAddress());
                                list.add(new ResponseMessageBean(AirCondition.NAME, acId, statusBean.getStatusFan(),
                                        statusBean.getFormattedTemp()));
                            }
                        }
                    }
                    break;
                case KnxTcpServiceComponent.NAME:
                    if (roomWiseServiceButtonConfigMap.containsKey(room))
                    {
                        for (Entry<String, KnxTcpServiceComponentConfigBean> entry : roomWiseServiceButtonConfigMap
                                .get(room).entrySet())
                        {
                            String serviceIdId = entry.getKey();
                            ServiceStatusBean bean = roomWiseServiceComponentStatus.get(room)
                                    .get(entry.getValue().getSwitchFeedbackAddress());
                            list.add(new ResponseMessageBean(KnxTcpServiceComponent.NAME, serviceIdId,
                                    bean.getStatus()));
                        }
                    }
                    break;
                case KnxTcpKeyCardComponent.NAME:
                {
                    KnxTcpKeyCardConfigBean knxTcpKeyCardConfigBean = roomWiseKeyCardConfigBean.get(room);
                    log.info("---------1 knxTcpKeyCardConfigBean " + knxTcpKeyCardConfigBean);
                    if (knxTcpKeyCardConfigBean != null)
                    {
                        String keyCardId = knxTcpKeyCardConfigBean.getId();
                        Map<String, KeyCardStatusBean> keyCardStatus = roomWiseKeyCardStatus.get(room);

                        log.info("---------2 keyCardStatus " + keyCardStatus);
                        KeyCardStatusBean keyCardStatusBean = keyCardStatus
                                .get(knxTcpKeyCardConfigBean.getSwitchFeedbackAddress());
                        list.add(new ResponseMessageBean(KnxTcpKeyCardComponent.NAME, keyCardId,
                                keyCardStatusBean.getStatus()));
                    }
                }

                    break;
            }
        }
        return list;
    }

    @Override
    public void reload() throws ControllerInitializedException
    {
        disconnect();

        //lightButtonConfigMap.clear();
        roomWiseLightButtonConfigMap.clear();

        //drapeButtonConfigMap.clear();
        roomWiseDrapeButtonConfigMap.clear();

        //doorConfigMap.clear();
        roomWiseDoorConfigMap.clear();

        //thermostatButtonConfigMap.clear();
        roomWiseThermostatButtonConfigMap.clear();

        //serviceButtonConfigMap.clear();
        roomWiseServiceButtonConfigMap.clear();

        //serviceComponentStatus.clear();
        roomWiseServiceComponentStatus.clear();

        //lightStatus.clear();
        roomWiseLightStatus.clear();

        //lightDimmingAddressSet.clear();
        roomWiseLightDimmingAddressSet.clear();

        //thermostatTempAddressSet.clear();
        roomWiseThermostatTempAddressSet.clear();

        //isInitialFeedbackRecieved = false;
        allIsInitialFeedbackRecievedMap.clear();

        //ceilingFanIdConfigBeanMap.clear();
        roomWiseCeilingFanIdConfigBeanMap.clear();

        //ceilingfanStatusMap.clear();
        roomWiseCeilingfanStatusMap.clear();

        //fanSwitchFeedbackAddressList.clear();
        roomWiseFanSwitchFeedbackAddressList.clear();

        //fanSpeedFeedbackAddressList.clear();
        roomWiseFanSpeedFeedbackAddressList.clear();

        //        knxTcpKeyCardConfigBean = null;
        roomWiseKeyCardConfigBean.clear();

        //keyCardStatus.clear();
        roomWiseKeyCardStatus.clear();

        //thermostatHeatAddressSet.clear();
        roomWiseThermostatHeatAddressSet.clear();

        //thermostatCoolAddressSet.clear();
        roomWiseThermostatCoolAddressSet.clear();

        //thermostatStatus.clear();
        roomWiseThermostatStatus.clear();

        //thermostatSwitchFbAddressConfigBeanMap.clear();
        roomWiseThermostatSwitchFbAddressConfigBeanMap.clear();

        roomWisePanicAlarmAddressConfigMap.clear();

        roomWisePanicAlarmConfigMap.clear();

        roomWisePanicAlarmStatus.clear();

        initialize();

    }

    @Override
    protected void makeAndRepairConnection()
    {
        log.info("----------------------------  makeAndRepairConnection called at " + LocalDateTime.now());
        if (!CollectionUtils.isEmpty(roomWiseKnxSocketAddress))
        {
            for (Integer room : roomWiseKnxSocketAddress.keySet())
            {
                InetSocketAddress knxSocketAddress = roomWiseKnxSocketAddress.get(room);

                // Original Code Block for single knx start here
                try
                {
                    String knxAddress = knxSocketAddress.getAddress().getHostName();
                    Boolean isKnxConnected = allIsKnxConnectedMap.get(knxAddress);
                    if (isKnxConnected == null)
                    {
                        isKnxConnected = false;
                        allIsKnxConnectedMap.put(knxAddress, isKnxConnected);
                    }

                    boolean isKnxReachable = knxSocketAddress.getAddress().isReachable(2000);
                    if (isKnxReachable && isKnxConnected)
                    {
                        KNXNetworkLink knxLink = allKnxLinkMap.get(knxAddress);
                        if (knxLink != null)
                        {
                            if (!knxLink.isOpen())
                            {
                                isKnxConnected = false;
                                allIsKnxConnectedMap.put(knxAddress, isKnxConnected);
                                ProcessCommunicator pc = allPcMap.get(knxAddress);
                                //TODO create disconnect for specific knx controller
                                disconnect(pc, knxLink, knxAddress);

                                log.info(
                                        "Periodical Knx status schedule finds that KNX link is down. Trying to recover this connection for knx address: "
                                                + knxAddress);
                            }
                            else
                            {
                                return; // means every thing is fine
                            }
                        }
                        else
                        {
                            //Could not find knx link for knxAddress knxAddress
                            log.warn("Could not find knx link for knxAddress: " + knxAddress);
                        }

                    }

                    if (isKnxReachable && !isKnxConnected) // time to repair lost connection
                    {
                        try
                        {
                            // reconnect knx connection
                            connect(knxSocketAddress.getHostName(), knxSocketAddress.getPort());
                            log.info("Connection success now retrieving InitialFeedBack for knx ip: " + knxAddress);
                            // caching initial  status
                            retrieveInitialFeedBack(knxSocketAddress.getHostName());
                            allIsInitialFeedbackRecievedMap.put(knxAddress, true);
                            log.info("retrieveInitialFeedBack success for knx ip: " + knxAddress);
                        }
                        catch (TcpIpException e)
                        {
                            log.warn("Unable to reconnect Knx module for address: " + knxAddress
                                    + ", though connection is available. reason :" + e.getMessage());
                            //isInitialFeedbackRecieved = false;
                            allIsInitialFeedbackRecievedMap.put(knxAddress, false);
                        }

                    }
                    else if (!isKnxReachable && isKnxConnected) // time to deactivate connection flag
                    {
                        isKnxConnected = false;
                        allIsKnxConnectedMap.put(knxAddress, false);
                        log.warn("Unable to connect knx ip module from " + new Date() + " for address: " + knxAddress);
                    }
                    else
                    {
                        if (log.isDebugEnabled())
                        {
                            log.debug("Knx Ip module is NOT reachable.");
                        }
                    }
                }
                catch (Exception e)
                {
                    log.error("Error from Knx checkAndRepairConnection()", e);
                }
                // Original Code Block for single knx ends here

            }
        }
    }

    public void disconnect()
    {
        log.info("initiating disconnect process");
        for (Map.Entry<String, ProcessCommunicator> entry : allPcMap.entrySet())
        {
            log.info("Going to diconnect ProcessCommunicator for ip " + entry.getKey());
            ProcessCommunicator pc = entry.getValue();
            if (pc != null)
            {
                pc.detach();
                pc = null;
            }

        }

        for (Map.Entry<String, KNXNetworkLink> entry : allKnxLinkMap.entrySet())
        {
            log.info("Going to close KNXNetworkLink for ip " + entry.getKey());
            KNXNetworkLink knxLink = entry.getValue();
            if (knxLink != null)
            {
                knxLink.close();
                knxLink = null;

            }
        }
        //TODO need to uncomment below logic in central smarlter way
        //        if (pc != null)
        //        {
        //            this.pc.detach();
        //            this.pc = null;
        //        }

        //        if (this.knxLink != null)
        //        {
        //            this.knxLink.close();
        //            this.knxLink = null;
        //
        //        }

    }

    public void disconnect(ProcessCommunicator pc, KNXNetworkLink knxLink, String serverIp)
    {

        log.info("Going to diconnect ProcessCommunicator for ip " + serverIp);
        if (pc != null)
        {
            pc.detach();
            pc = null;
        }
        else
        {
            log.info("unable to diconnect ProcessCommunicator for ip " + serverIp + " as ProcessCommunicator is null");
        }

        if (knxLink != null)
        {
            log.info("Going to close KNXNetworkLink for ip " + serverIp);
            knxLink.close();
            knxLink = null;

        }
        else
        {
            log.info("unable to close KNXNetworkLink for ip " + serverIp + " as KNXNetworkLink is null");
        }

    }

    @Override
    public ConnectionStatus retrieveConnectionStatus()
    {
        //Map<Integer, InetSocketAddress> roomWiseKnxSocketAddress;
        ConnectionStatus status = new ConnectionStatus(getName());
        if (!CollectionUtils.isEmpty(roomWiseKnxSocketAddress))
        {
            roomWiseKnxSocketAddress.forEach((k, v) -> {
                Boolean isKnxConnected = allIsKnxConnectedMap.get(v.getHostName());
                status.addConnection(
                        new ConnectionStatus.Connection(knxSocketAddress.getHostName(), new Boolean(isKnxConnected)));
            });
        }
        return status;
    }

    //    protected boolean isInitialFeedbackRecieved()
    //    {
    //        return isInitialFeedbackRecieved;
    //    }

    protected boolean isInitialFeedbackRecieved(String knsAddress)
    {
        //log.debug("isInitialFeedbackRecieved for: " + knsAddress);
        log.debug("current allIsInitialFeedbackRecievedMap map: " + allIsInitialFeedbackRecievedMap);
        return allIsInitialFeedbackRecievedMap.get(knsAddress);
    }

    //    protected boolean isExistCoolMasterStatus(String groupAddress)
    //    {
    //        return coolMasterStatus.containsKey(groupAddress);
    //    }

    protected boolean isExistCoolMasterStatus(String groupAddress, String knxIp)
    {
        //return coolMasterStatus.containsKey(groupAddress);
        if (roomWiseCoolMasterStatus.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseCoolMasterStatus.get(knxIpToRoomMap.get(knxIp)).containsKey(groupAddress);
        }
        else
            return false;

    }

    //    protected AcStatusBean getCoolMasterStatus(String groupAddress)
    //    {
    //        return coolMasterStatus.get(groupAddress);
    //    }

    protected AcStatusBean getCoolMasterStatus(String groupAddress, String knxIp)
    {
        //return coolMasterStatus.get(groupAddress);
        return roomWiseCoolMasterStatus.get(knxIpToRoomMap.get(knxIp)).get(groupAddress);
    }

    //    protected boolean isExistCoolmasterTempAddressSet(String groupAddress)
    //    {
    //        return coolmasterTempAddressSet.contains(groupAddress);
    //    }

    protected boolean isExistCoolmasterTempAddressSet(String groupAddress, String knxIp)
    {
        //return coolmasterTempAddressSet.contains(groupAddress);
        if (roomWiseCoolmasterTempAddressSet.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseCoolmasterTempAddressSet.get(knxIpToRoomMap.get(knxIp)).contains(groupAddress);
        }
        return false;
    }

    //    protected boolean isExistLightStatus(String groupAddress)
    //    {
    //        return lightStatus.containsKey(groupAddress);
    //    }

    protected boolean isExistLightStatus(String groupAddress, String knxIp)
    {
        //return lightStatus.containsKey(groupAddress);
        if (roomWiseLightStatus.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseLightStatus.get(knxIpToRoomMap.get(knxIp)).containsKey(groupAddress);
        }
        else
            return false;

    }

    //    protected boolean isExistKeYCardFeedbackAddress(String groupAddress)
    //    {
    //        return keyCardStatus.containsKey(groupAddress);
    //    }

    protected boolean isExistKeYCardFeedbackAddress(String groupAddress, String knxIp)
    {
        //return keyCardStatus.containsKey(groupAddress);
        //        log.info("-------searching for key card groupAddress " + groupAddress + " knxIp " + knxIp + " room="
        //                + knxIpToRoomMap.get(knxIp));

        //        log.info("roomWiseKeyCardStatus " + roomWiseKeyCardStatus);

        if (roomWiseKeyCardStatus.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            //            log.info("roomWiseKeyCardStatus " + roomWiseKeyCardStatus + " found "
            //                    + roomWiseKeyCardStatus.get(knxIpToRoomMap.get(knxIp)).containsKey(groupAddress));
            return roomWiseKeyCardStatus.get(knxIpToRoomMap.get(knxIp)).containsKey(groupAddress);
        }
        else
        {
            //            log.info("roomWiseKeyCardStatus " + roomWiseKeyCardStatus.containsKey(knxIpToRoomMap.get(knxIp)) + " knxIp "
            //                    + knxIp + " room=" + knxIpToRoomMap.get(knxIp));
        }
        return false;
    }

    //    protected boolean isExistServiceComponeStatus(String groupAddress)
    //    {
    //        return serviceComponentStatus.containsKey(groupAddress);
    //    }

    protected boolean isExistServiceComponeStatus(String groupAddress, String knxIp)
    {
        //return serviceComponentStatus.containsKey(groupAddress);
        if (roomWiseServiceComponentStatus.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseServiceComponentStatus.get(knxIpToRoomMap.get(knxIp)).containsKey(groupAddress);
        }
        return false;

    }

    //    protected boolean isExistCeilingFanFeedbackAddress(String groupAddress)
    //    {
    //        Set ceilingFanAddressSet = ceilingfanStatusMap.keySet();
    //        if (!CollectionUtils.isEmpty(ceilingFanAddressSet))
    //        {
    //            return ceilingFanAddressSet.contains(groupAddress);
    //        }
    //        else
    //        {
    //            return false;
    //        }
    //    }

    protected boolean isExistCeilingFanFeedbackAddress(String groupAddress, String knxIp)
    {
        if (roomWiseCeilingfanStatusMap.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            Set ceilingFanAddressSet = roomWiseCeilingfanStatusMap.get(knxIpToRoomMap.get(knxIp)).keySet();
            if (!CollectionUtils.isEmpty(ceilingFanAddressSet))
            {
                return ceilingFanAddressSet.contains(groupAddress);
            }
            else
            {
                return false;
            }
        }
        return false;
    }

    //    public boolean isExistingFanSwitchFeedbackAddress(String groupAddress)
    //    {
    //        return fanSwitchFeedbackAddressList.contains(groupAddress);
    //    }

    public boolean isExistingFanSwitchFeedbackAddress(String groupAddress, String knxIp)
    {
        //return fanSwitchFeedbackAddressList.contains(groupAddress);
        if (roomWiseFanSpeedFeedbackAddressList.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseFanSpeedFeedbackAddressList.get(knxIpToRoomMap.get(knxIp)).contains(groupAddress);
        }
        return false;
    }

    //    public boolean isExistingFanSpeedFeedbackAddress(String groupAddress)
    //    {
    //        return fanSpeedFeedbackAddressList.contains(groupAddress);
    //    }

    public boolean isExistingFanSpeedFeedbackAddress(String groupAddress, String knxIp)
    {
        //return fanSpeedFeedbackAddressList.contains(groupAddress);
        return roomWiseFanSpeedFeedbackAddressList.get(knxIpToRoomMap.get(knxIp)).contains(groupAddress);
    }

    //    public CeilingFanStatusBean getCeilingFanStatus(String groupAddress)
    //    {
    //        return ceilingfanStatusMap.get(groupAddress);
    //    }

    public CeilingFanStatusBean getCeilingFanStatus(String groupAddress, String knxIp)
    {
        //return ceilingfanStatusMap.get(groupAddress);
        return roomWiseCeilingfanStatusMap.get(knxIpToRoomMap.get(knxIp)).get(groupAddress);
    }

    //    public LightStatusBean getLightStatus(String groupAddress)
    //    {
    //        return lightStatus.get(groupAddress);
    //    }

    public LightStatusBean getLightStatus(String groupAddress, String knxIp)
    {
        //return lightStatus.get(groupAddress);
        return roomWiseLightStatus.get(knxIpToRoomMap.get(knxIp)).get(groupAddress);
    }

    //    public ServiceStatusBean getServieComponentStatus(String groupAddress)
    //    {
    //        return serviceComponentStatus.get(groupAddress);
    //    }

    public ServiceStatusBean getServieComponentStatus(String groupAddress, String knxIp)
    {
        //return serviceComponentStatus.get(groupAddress);
        return roomWiseServiceComponentStatus.get(knxIpToRoomMap.get(knxIp)).get(groupAddress);
    }

    //    public KeyCardStatusBean getKeyCardComponentStatus(String groupAddress)
    //    {
    //        return keyCardStatus.get(groupAddress);
    //    }

    public KeyCardStatusBean getKeyCardComponentStatus(String groupAddress, String knxIp)
    {
        //return keyCardStatus.get(groupAddress);
        return roomWiseKeyCardStatus.get(knxIpToRoomMap.get(knxIp)).get(groupAddress);
    }

    protected boolean isExistLightDimmingAddressSet(String groupAddress)
    {
        return lightDimmingAddressSet.contains(groupAddress);
    }

    protected boolean isExistLightDimmingAddressSet(String groupAddress, String knxIp)
    {
        //return lightDimmingAddressSet.contains(groupAddress);
        if (roomWiseLightDimmingAddressSet.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseLightDimmingAddressSet.get(knxIpToRoomMap.get(knxIp)).contains(groupAddress);
        }
        return false;
    }

    //    protected boolean isExistThermostatStatus(String groupAddress)
    //    {
    //        return thermostatStatus.containsKey(groupAddress);
    //    }

    protected boolean isExistThermostatStatus(String groupAddress, String knxIp)
    {
        //return thermostatStatus.containsKey(groupAddress);
        if (roomWiseThermostatStatus.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseThermostatStatus.get(knxIpToRoomMap.get(knxIp)).containsKey(groupAddress);
        }
        return false;

    }

    //    protected boolean isExistThermostatFanAddressSet(String groupAddress)
    //    {
    //        return thermostatFanAddressSet.contains(groupAddress);
    //    }

    protected boolean isExistThermostatFanAddressSet(String groupAddress, String knxIp)
    {
        //return thermostatFanAddressSet.contains(groupAddress);
        if (roomWiseThermostatFanAddressSet.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseThermostatFanAddressSet.get(knxIpToRoomMap.get(knxIp)).contains(groupAddress);
        }
        return false;
    }

    //    protected boolean isExistsThermostatTempAddress(String groupAddress)
    //    {
    //        return thermostatTempAddressSet.contains(groupAddress);
    //    }

    protected boolean isExistsThermostatTempAddress(String groupAddress, String knxIp)
    {
        //return thermostatTempAddressSet.contains(groupAddress);
        if (roomWiseThermostatTempAddressSet.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseThermostatTempAddressSet.get(knxIpToRoomMap.get(knxIp)).contains(groupAddress);
        }
        return false;
    }

    //    protected AcStatusBean getThermostatStatus(String groupAddress)
    //    {
    //        return thermostatStatus.get(groupAddress);
    //    }

    protected AcStatusBean getThermostatStatus(String groupAddress, String knxIp)
    {
        //return thermostatStatus.get(groupAddress);
        return roomWiseThermostatStatus.get(knxIpToRoomMap.get(knxIp)).get(groupAddress);
    }

    //    public KnxThermostatConfigBean getThermostatSwitchFbAddressConfigBeanMap(String groupAddress)
    //    {
    //        return thermostatSwitchFbAddressConfigBeanMap.get(groupAddress);
    //    }

    public KnxThermostatConfigBean getThermostatSwitchFbAddressConfigBeanMap(String groupAddress, String knxIp)
    {
        //return thermostatSwitchFbAddressConfigBeanMap.get(groupAddress);
        return roomWiseThermostatSwitchFbAddressConfigBeanMap.get(knxIpToRoomMap.get(knxIp)).get(groupAddress);
    }

    //    protected boolean isExistsThermostatHeatAddress(String groupAddress)
    //    {
    //        return thermostatHeatAddressSet.contains(groupAddress);
    //    }

    protected boolean isExistsThermostatHeatAddress(String groupAddress, String knxIp)
    {
        //return thermostatHeatAddressSet.contains(groupAddress);
        if (roomWiseThermostatHeatAddressSet.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseThermostatHeatAddressSet.get(knxIpToRoomMap.get(knxIp)).contains(groupAddress);
        }
        return false;
    }

    //    protected boolean isExistsThermostatCoolAddress(String groupAddress)
    //    {
    //        return thermostatCoolAddressSet.contains(groupAddress);
    //    }

    protected boolean isExistsThermostatCoolAddress(String groupAddress, String knxIp)
    {
        //return thermostatCoolAddressSet.contains(groupAddress);
        if (roomWiseThermostatCoolAddressSet.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWiseThermostatCoolAddressSet.get(knxIpToRoomMap.get(knxIp)).contains(groupAddress);
        }
        return false;
    }

    //    protected boolean isExistsPanicAlarmAdress(String groupAddress)
    //    {
    //        return panicAlarmAddressConfigMap.containsKey(groupAddress);
    //    }

    protected boolean isExistsPanicAlarmAdress(String groupAddress, String knxIp)
    {
        //        log.info("-------------- searching for " + groupAddress + " knxIp " + knxIp + " room="
        //                + knxIpToRoomMap.get(knxIp));
        if (roomWisePanicAlarmAddressConfigMap.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            //            log.info("---------roomWisePanicAlarmAddressConfigMap  " + roomWisePanicAlarmAddressConfigMap);
            //            log.info("-------------- " + groupAddress + " knxIp" + knxIp + " found"
            //                    + roomWisePanicAlarmAddressConfigMap.get(knxIpToRoomMap.get(knxIp)).containsKey(groupAddress));
            return roomWisePanicAlarmAddressConfigMap.get(knxIpToRoomMap.get(knxIp)).containsKey(groupAddress);
        }
        //        log.info("-------------- not found " + groupAddress + " knxIp" + knxIp);
        return false;
    }

    //    protected KnxPanicAlarmConfigBean getPanicAlarmConfigBean(String feedbackAddress)
    //    {
    //        return panicAlarmAddressConfigMap.get(feedbackAddress);
    //    }

    protected KnxPanicAlarmConfigBean getPanicAlarmConfigBean(String feedbackAddress, String knxIp)
    {
        if (roomWisePanicAlarmAddressConfigMap.containsKey(knxIpToRoomMap.get(knxIp)))
        {
            return roomWisePanicAlarmAddressConfigMap.get(knxIpToRoomMap.get(knxIp)).get(feedbackAddress);
        }
        else
        {
            return null;
        }

    }

    @Override
    public String getName()
    {
        return "Knx Tcp";
    }

    //    public KnxTcpServiceComponentConfigBean getKnxTcpServiceComponentConfigBeanById(String id)
    //    {
    //        return serviceButtonConfigMap.get(id);
    //    }

    public KnxTcpServiceComponentConfigBean getKnxTcpServiceComponentConfigBeanById(String id, Integer room)
    {
        return roomWiseServiceButtonConfigMap.containsKey(room) ? roomWiseServiceButtonConfigMap.get(room).get(id)
                : null;
    }

    public int getDefaultCeilingFanSpeed()
    {
        return KNX_FAN_SPEED_STEP_3;
    }

    public int getIgnorebellBlinkingCounter()
    {

        return Integer.valueOf(SmartlerPropertiesManager.getBlinkingCounter());
    }

    public int getIgnorebellBlinkingTimeInMillisec()
    {

        return Integer.valueOf(SmartlerPropertiesManager.getBlinkingmillisec());
    }

    //    @Override
    //    public void processZenithMessage(ZenithMessageBean msgBean)
    //    {
    //        if("checkOut".equalsIgnoreCase(msgBean.getOperation()))
    //        {
    //            for(String key : thermostatStatus.keySet())
    //            {
    //                PreservableAcStatusBean statusBean = thermostatStatus.get(key);
    //                statusBean.setPrevStatus(null);
    //                statusBean.setPrevStatusFan(null);
    //                statusBean.setPrevTemperature(0d);
    //            }
    //        }
    //    }

    @Override
    public void processZenithMessageForRoom(ZenithMessageBean msgBean, Integer room)
    {
        if ("checkin".equalsIgnoreCase(msgBean.getOperation()))
        {
            if (guestCheckinStatus <= GuestStatus.CHECKED_OUT.getStatus())
            {
                guestCheckinStatus = GuestStatus.FIRST_ENTRY_DUE.getStatus();
            }
        }

        if ("checkout".equalsIgnoreCase(msgBean.getOperation()))
        {
            for (String key : thermostatStatus.keySet())
            {
                PreservableAcStatusBean statusBean = thermostatStatus.get(key);
                statusBean.setPrevStatus(null);
                statusBean.setPrevStatusFan(null);
                statusBean.setPrevTemperature(0d);
            }
            guestCheckinStatus = GuestStatus.CHECKED_OUT.getStatus();
        }
    }

    public int getGuestCheckinStatus()
    {
        return guestCheckinStatus;
    }

    public void setGuestCheckinStatus(int status)
    {
        this.guestCheckinStatus = status;
    }

    //    @Override
    //    public List<DisplayableStatusBean> getMessageResponseBeans()
    //    {
    //        List<DisplayableStatusBean> retList = new ArrayList<>();
    //        
    //        List<ResponseMessageBean> responseBeans = getAllConfiguredMessageResponseBeans(Light.NAME, AirCondition.NAME,
    //                KnxTcpServiceComponent.NAME, CeilingFan.NAME, KnxTcpKeyCardComponent.NAME);
    //        for(ResponseMessageBean responseBean : responseBeans)
    //        {
    //            DisplayableStatusBean displayableStatusBean = new DisplayableStatusBean();
    //            BeanUtils.copyProperties(responseBean, displayableStatusBean);
    //            retList.add(displayableStatusBean);
    //        }
    //        return retList;
    //    }

    @Override
    public Map<Integer, List<DisplayableStatusBean>> getRoomWiseMessageResponseBeans()
    {
        Map<Integer, List<DisplayableStatusBean>> response = new HashMap<>();
        Set<Integer> roomList = configRoomWiseMaster.keySet();

        for (Integer room : roomList)
        {
            List<DisplayableStatusBean> retList = new ArrayList<>();

            List<ResponseMessageBean> responseBeans = getAllConfiguredMessageResponseBeansForRoom(room, Light.NAME,
                    Door.NAME, SmartSwitchServiceComponent.NAME, SmartSwitchKeyCard.NAME);
            for (ResponseMessageBean responseBean : responseBeans)
            {
                DisplayableStatusBean displayableStatusBean = new DisplayableStatusBean();
                BeanUtils.copyProperties(responseBean, displayableStatusBean);
                retList.add(displayableStatusBean);
            }
            response.put(room, retList);
        }

        return response;
    }

    private class ZenithNotifierForPanicAlarmResponse implements Runnable
    {

        Integer room;

        public ZenithNotifierForPanicAlarmResponse(Integer room)
        {
            room = room;
        }

        @Override
        public void run()
        {
            String smartlerServerIp = SmartlerPropertiesManager.getSmartlerIp();
            PanicAlarmZenithRestBean serviceBean = new PanicAlarmZenithRestBean();
            serviceBean.setSmartlerServerIp(smartlerServerIp);
            serviceBean.setRoom(room);

            log.info(" PanicAlarmZenithRestBean  " + serviceBean);

            if (panicAlarmZenithCallEnable)
            {

                if (!StringUtils.isEmpty(panicAlarmZenithUrl))
                {

                    try
                    {
                        RestTemplate restTemplate = new RestTemplate();

                        log.info("Executor sending Panic Alarm response to Zenith Url : " + panicAlarmZenithUrl
                                + " with request body: " + serviceBean);

                        String responseData = restTemplate.postForObject(panicAlarmZenithUrl, serviceBean,
                                String.class);
                        log.debug("Response received from Zenith : " + responseData);
                    }
                    catch (Exception e)
                    {
                        log.error("------ CALL ZENITH API FOR PANIC ALARM FAILED ---- ", e);
                    }

                }
                else
                {
                    log.info("Panic Alarm Zenith call url not found");
                }

            }
            else
            {
                log.info("Panic Alarm Zenith call disabled");
            }

        }
    }

}