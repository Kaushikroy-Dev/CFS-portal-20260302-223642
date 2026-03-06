package com.msr.smartler.alliances.smartswitch.services;

import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.alliances.irblaster.appliances.IrBlaster;
import com.msr.smartler.alliances.smartswitch.ElvSwitchConfigBean;
import com.msr.smartler.alliances.smartswitch.MasterSmartSwitchConfiguration;
import com.msr.smartler.alliances.smartswitch.MasterSmartSwitchConfiguration.Board;
import com.msr.smartler.alliances.smartswitch.SmartSwitchConfiguration;
import com.msr.smartler.alliances.smartswitch.SmartSwitchDoorConfigBean;
import com.msr.smartler.alliances.smartswitch.SmartSwitchDrapeConfigBean;
import com.msr.smartler.alliances.smartswitch.SmartSwitchKeyCard;
import com.msr.smartler.alliances.smartswitch.SmartSwitchKeyCardConfigBean;
import com.msr.smartler.alliances.smartswitch.SmartSwitchLightConfigBean;
import com.msr.smartler.alliances.smartswitch.SmartSwitchRingerConfigBean;
import com.msr.smartler.alliances.smartswitch.SmartSwitchServiceConfigBean;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchDcLight;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchDoor;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchDrape;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchLight;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchRinger;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchScene;
import com.msr.smartler.alliances.smartswitch.appliances.SmartSwitchServiceComponent;
import com.msr.smartler.alliances.smartswitch.event.SmartSwitchLinkListener;
import com.msr.smartler.core.ApplicationContextFinder;
import com.msr.smartler.core.CommandSource;
import com.msr.smartler.core.SmartlerReportingAgent;
import com.msr.smartler.core.TcpIpFeedbackListener;
import com.msr.smartler.core.TcpIpRmsController;
import com.msr.smartler.core.appliances.Door;
import com.msr.smartler.core.appliances.Drape;
import com.msr.smartler.core.appliances.Electrical;
import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.appliances.Scene;
import com.msr.smartler.core.appliances.SingleCommandAppliance;
import com.msr.smartler.core.beans.ConnectionStatus;
import com.msr.smartler.core.beans.ConnectionStatus.Connection;
import com.msr.smartler.core.beans.DisplayableStatusBean;
import com.msr.smartler.core.beans.DoorStatusBean;
import com.msr.smartler.core.beans.GuestStatus;
import com.msr.smartler.core.beans.KeyCardStatusBean;
import com.msr.smartler.core.beans.LightStatusBean;
import com.msr.smartler.core.beans.ReportableComponent;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.beans.ResponseMessageBean;
import com.msr.smartler.core.beans.RingerStatusBean;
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
import com.msr.smartler.core.ws.cache.SessionHolder;
import com.msr.smartler.hub.ws.ZenithMessageListener;

@Component("smart-switch-rms-controller")
@Lazy(value = true)
public class SmartSwitchController extends TcpIpRmsController implements ZenithMessageListener
{
    private static final Log                                              log                                  = LogFactory
            .getLog(SmartSwitchController.class);

    public static final String                                            NAME                                 = "smart-switch-rms-controller";

    private static final String                                           CONFIG_FILE_NAME                     = "config-smartswitch.xml";

    private Map<String, MasterSmartSwitchConfiguration.Board>             idToBoardMap                         = new HashMap<>();

    private Map<String, List<SmartSwitchLightConfigBean>>                 lightWithIpMap                       = new HashMap<>();

    //private Map<String, List<SmartSwitchServiceConfigBean>> serviceWithIpMap                = new HashMap<>();

    private Map<Integer, Map<String, List<SmartSwitchServiceConfigBean>>> roomWiseServiceWithIpMap             = new HashMap<>();

    private Map<String, List<SmartSwitchDoorConfigBean>>                  doorWithIpMap                        = new HashMap<>();

    // MSR Ligtht ID to Light Status Map
    //private Map<String, LightStatusBean>                    lightButtonStatus               = new HashMap<>();

    // MSR Door ID to Door Status Map
    //private Map<String, DoorStatusBean>                     doorButtonStatus                = new HashMap<>();

    private Map<String, String>                                           compWithId                           = new HashMap<>();

    //from IP get the list of Elv Switches associated with it
    private Map<String, List<ElvSwitchConfigBean>>                        ipToElvSwitchMap                     = new HashMap<>();

    // map<sceneId,map<boardid,scene Command string>
    //private Map<String, Map<String, String>>                scenesCommandMap                = new HashMap<>();
    private Map<Integer, Map<String, Map<String, String>>>                roomWiseScenesCommandMap             = new HashMap<>();

    private MasterSmartSwitchConfiguration                                config;

    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String                                                        CONFIG_FILE_LOCATION;

    @Value("${smartler.location.config.room.dir:/usr/local/smartler/config/rooms/}")
    private String                                                        CONFIG_ROOM_LOCATION;

    private String                                                        SMART_SWITCH_CONFIG_FILE_NAME        = "config-smartswitch.xml";

    //    private int                                                           port                                 = 0;

    public static final String                                            CMD_LIGHT_ON                         = "64";

    public static final String                                            CMD_LIGHT_OFF                        = "00";

    public static final String                                            CMD_DC_LIGHT_ON                      = "255";

    public static final String                                            CMD_DC_LIGHT_OFF                     = "00";

    public static final String                                            CMD_DOOR_OPEN                        = "64";

    public static final String                                            CMD_DOOR_CLOSE                       = "00";

    public static final String                                            SCENE_CMD_PLACE_HOLDER               = "80";

    public static final String                                            SCENE_CMD_DC_LIGHT_PLACE_HOLDER      = "280";

    public static final String                                            DUMMY_FEEDBACK                       = "[KEEPALIVE]";

    //private Map<String, SmartSwitchServiceConfigBean>       serviceButtonConfigMap          = new HashMap<>();

    private Map<Integer, Map<String, SmartSwitchServiceConfigBean>>       roomWiseServiceButtonConfigMap       = new HashMap<>();

    //private Map<String, ServiceStatusBean>                  serviceButtonStatus             = new HashMap<>();

    private Map<String, List<SmartSwitchDrapeConfigBean>>                 drapeWithIpMap                       = new HashMap<>();

    //private KeyCardStatusBean                               keyCardStatus;

    private Map<Integer, KeyCardStatusBean>                               roomWiseKeyCardStatus                = new HashMap<>();

    //private SmartSwitchKeyCardConfigBean                    smartSwitchKeyCardConfigBean;

    private Map<Integer, SmartSwitchKeyCardConfigBean>                    roomWiseSmartSwitchKeyCardConfigBean = new HashMap<>();

    //private int                                                           guestCheckinStatus;
    private Map<Integer, Integer>                                         roomWiseGuestCheckinStatus           = new HashMap<>();

    @Autowired
    private SessionHolder                                                 sessionHolder;

    private Map<String, Integer>                                          ipToRoomMap                          = new HashMap<>();

    private Map<Integer, Map<String, LightStatusBean>>                    roomWiseLightButtonStatus            = new HashMap<>();

    private Map<Integer, Map<String, DoorStatusBean>>                     roomWiseDoorButtonStatus             = new HashMap<>();

    private Map<Integer, Map<String, ServiceStatusBean>>                  roomWiseServiceStatus                = new HashMap<>();

    //    private Map<Integer, SmartSwitchConfiguration>                        roomWiseSmartSwitchConfigurationMap  = new HashMap<>();

    private Map<String, String>                                           ipAddressesMap                       = new HashMap<String, String>();

    private Map<String, List<SmartSwitchRingerConfigBean>>                ringerWithIpMap                      = new HashMap<>();

    private Map<Integer, Map<String, List<SmartSwitchRingerConfigBean>>>  roomWiseRingerWithIpMap              = new HashMap<>();

    private Map<Integer, Map<String, RingerStatusBean>>                   roomWiseRingerStatus                 = new HashMap<>();

    private Map<String, RingerStatusBean>                                 stbIpToRingerStatusBeanMap           = new HashMap<String, RingerStatusBean>();

    private Map<String, RingerStatusBean>                                 irBlasterIdToRingerStatusBeanMap     = new HashMap<String, RingerStatusBean>();

    private static final String                                           TV_MUTE_KEY                          = "TV_RINGER_VOL_MUTE";

    private static final String                                           TV_UNMUTE_KEY                        = "TV_RINGER_VOL_UNMUTE";

    @Value("${zenith.keycard-operation.irb.posting-url}")
    private String                                                        zenithTvOperationApi;

    @Override
    public void initialize() throws ControllerInitializedException
    {
        try
        {
            LocalDateTime t1 = LocalDateTime.now();
            //            config = JaxbObjectFactory.unmarshal(MasterSmartSwitchConfiguration.class,
            //                    new File(CONFIG_FILE_LOCATION + CONFIG_FILE_NAME));

            Map<Integer, SmartSwitchConfiguration> roomWiseSmartSwitchConfigurationMap = getRoomWiseSmartSwitchConfigueration();

            config = convertToMasterSmartSwitchConfiguration(roomWiseSmartSwitchConfigurationMap);

            //            port = Integer.parseInt(config.getPort());

            //            log.info("============= MASTER CONFIG FILE " + config.toString());

            cacheConfig(config);

            log.info(" IP ADDRESS MAP " + ipAddressesMap);

            connect();

            log.info(" -=-===-=-= MasterSmartSwitchConfiguration  " + config);

            LocalDateTime t2 = LocalDateTime.now();

            Duration duration = Duration.between(t1, t2);

            log.info("============= total time taken =============== " + duration.toMillis());

        }
        catch (TcpIpException | IOException e)
        {
            log.error("SmartSwitchController can't initiate", e);
            throw new ControllerInitializedException("SmartSwitchController can't initiate", e);
        }
    }

    @Override
    protected void retrieveInitialFeedBack(String ipAddress)
    {
        for (MasterSmartSwitchConfiguration.Board board : idToBoardMap.values())
        {
            Integer room = StringUtils.isEmpty(board.getIp()) ? null : ipToRoomMap.get(board.getIp());
            if (board.getIp().equals(ipAddress))
            {
                StringBuffer commandAsPerBoard = new StringBuffer();
                commandAsPerBoard.append("[");
                commandAsPerBoard.append(String.format("%02d", Integer.parseInt(board.getId())));
                commandAsPerBoard.append("-SC-00-70]");
                if (log.isDebugEnabled())
                {
                    log.debug("Sending command " + commandAsPerBoard.toString() + " to get initial feedback " + " room="
                            + room);
                }
                super.writeProcessData(board.getIp(), commandAsPerBoard.toString(), room);
            }

        }
    }

    @Override
    protected boolean isKeepAliveEnable(String ipAddress)
    {
        for (MasterSmartSwitchConfiguration.Board board : idToBoardMap.values())
        {
            if (board.getIp().equals(ipAddress))
            {
                return Boolean.parseBoolean(board.getIsKeepAliveEnable());
            }
        }
        return false;
    }

//    @Override
//    protected int getConnectionAvailabilityCheckIntervalInSec()
//    {
//        return config.getConnectionAvailabilityCheckIntervalSec();
//    }

    public void writeToCommPort(String command, String boardId)
    {
        Integer room = Objects.isNull(idToBoardMap.get(boardId)) ? null
                : StringUtils.isEmpty(idToBoardMap.get(boardId).getIp()) ? null
                        : ipToRoomMap.get(idToBoardMap.get(boardId).getIp());
        if (log.isDebugEnabled())
        {

            log.debug("Command sending to ip : " + idToBoardMap.get(boardId) + " is :" + command.toString() + " room="
                    + room);
        }
        log.info("Command sending to ip : " + idToBoardMap.get(boardId) + " is :" + command.toString() + " room="
                + room);

        super.writeProcessData(idToBoardMap.get(boardId).getIp(), command.toString(), room);
    }

    private void cacheConfig(MasterSmartSwitchConfiguration config)
    {
        for (MasterSmartSwitchConfiguration.SwitchBoards sbs : config.getSwitchBoards())
        {
            for (MasterSmartSwitchConfiguration.Board sb : sbs.getBoard())
            {
                idToBoardMap.put(sb.getId(), sb);
                ipToRoomMap.put(sb.getIp(), Integer.parseInt(sb.getRoom()));
            }
        }

        if (config.getLightMappings() != null)
        {
            for (MasterSmartSwitchConfiguration.Component comp : config.getLightMappings().getLights())
            {
                SmartSwitchLightConfigBean configBean = new SmartSwitchLightConfigBean();
                configBean.setBoardId(comp.getBoardId());
                configBean.setId(comp.getId());
                configBean.setAddress(comp.getAddress());

                List<SmartSwitchLightConfigBean> lightConfigs = lightWithIpMap
                        .get(idToBoardMap.get(comp.getBoardId()).getIp());

                if (lightConfigs == null)
                {
                    lightConfigs = new ArrayList<SmartSwitchLightConfigBean>();
                }
                lightConfigs.add(configBean);
                lightWithIpMap.put(idToBoardMap.get(comp.getBoardId()).getIp(), lightConfigs);

                compWithId.put(comp.getId(), Light.NAME);
            }
        }

        if (config.getElvSwitchMappings() != null)
        {
            for (MasterSmartSwitchConfiguration.ElvSwitch elvSwitch : config.getElvSwitchMappings().getElvSwitchs())
            {
                ElvSwitchConfigBean configBean = new ElvSwitchConfigBean();
                configBean.setBoardId(elvSwitch.getBoardId());
                configBean.setId(elvSwitch.getId());
                configBean.setAddress(elvSwitch.getAddress());
                configBean.setSmartSwitchId(elvSwitch.getSmartSwitchId());
                configBean.setComponentType(elvSwitch.getComponentType());

                List<ElvSwitchConfigBean> elvSwichesForIp = ipToElvSwitchMap
                        .get(idToBoardMap.get(elvSwitch.getBoardId()).getIp());

                if (elvSwichesForIp == null)
                {
                    elvSwichesForIp = new ArrayList<ElvSwitchConfigBean>();
                }
                elvSwichesForIp.add(configBean);
                ipToElvSwitchMap.put(idToBoardMap.get(elvSwitch.getBoardId()).getIp(), elvSwichesForIp);
            }
        }

        if (config.getDoorMappings() != null)
        {
            int lockIntervalSec = config.getDoorMappings().getLockInterValSec();
            for (MasterSmartSwitchConfiguration.Component comp : config.getDoorMappings().getDoors())
            {
                SmartSwitchDoorConfigBean configBean = new SmartSwitchDoorConfigBean();
                configBean.setLockIntervalSec(lockIntervalSec);
                configBean.setBoardId(comp.getBoardId());
                configBean.setId(comp.getId());
                configBean.setAddress(comp.getAddress());

                List<SmartSwitchDoorConfigBean> doorConfigBeans = doorWithIpMap
                        .get(idToBoardMap.get(comp.getBoardId()).getIp());

                if (doorConfigBeans == null)
                {
                    doorConfigBeans = new ArrayList<SmartSwitchDoorConfigBean>();
                }
                doorConfigBeans.add(configBean);
                doorWithIpMap.put(idToBoardMap.get(comp.getBoardId()).getIp(), doorConfigBeans);
                compWithId.put(comp.getId(), Door.NAME);

            }
        }

        if (config.getDrapeMappings() != null)
        {
            for (MasterSmartSwitchConfiguration.DrapeComponent component : config.getDrapeMappings().getDrapes())
            {
                SmartSwitchDrapeConfigBean configBean = new SmartSwitchDrapeConfigBean();
                configBean.setBoardId(component.getBoardId());
                configBean.setId(component.getId());
                configBean.setOpenAddress(component.getOpenAddress());
                configBean.setCloseAddress(component.getCloseAddress());

                List<SmartSwitchDrapeConfigBean> drapeConfigs = drapeWithIpMap
                        .get(idToBoardMap.get(component.getBoardId()).getIp());

                if (drapeConfigs == null)
                {
                    drapeConfigs = new ArrayList<SmartSwitchDrapeConfigBean>();
                }
                drapeConfigs.add(configBean);
                drapeWithIpMap.put(idToBoardMap.get(component.getBoardId()).getIp(), drapeConfigs);

                compWithId.put(component.getId(), Drape.NAME);
            }
        }

        if (config.getSceneMappings() != null)
        {

            List<MasterSmartSwitchConfiguration.SSConfigScene> scenes = config.getSceneMappings().getScenes();
            for (MasterSmartSwitchConfiguration.SSConfigScene scene : scenes)
            {
                Map<String, Map<String, String>> scenesCommandMap = new HashMap<>();
                String sceneId = scene.getSceneId();

                Map<String, List<String>> boardMap = new HashMap<String, List<String>>();

                List<MasterSmartSwitchConfiguration.Operation> operations = scene.getOperations();

                for (MasterSmartSwitchConfiguration.Operation operation : operations)
                {
                    String electricalComponenetId = operation.getId();

                    OutterLoop: for (String key : idToBoardMap.keySet())
                    {
                        List<SmartSwitchLightConfigBean> lightConfigs = lightWithIpMap
                                .get(idToBoardMap.get(key).getIp());

                        if (lightConfigs != null)
                        {
                            for (SmartSwitchLightConfigBean lconfig : lightConfigs)
                            {
                                if (lconfig.getId().equals(electricalComponenetId))
                                {
                                    int compCount = Integer.parseInt(idToBoardMap.get(key).getSwitchCount());
                                    MasterSmartSwitchConfiguration.Board board = idToBoardMap.get(lconfig.getBoardId());

                                    boolean isDcBoard = false;
                                    if (board.getIsDc() != null && Boolean.parseBoolean(board.getIsDc()))
                                        isDcBoard = true;

                                    List<String> compStatusList = boardMap.get(key);
                                    if (compStatusList == null)
                                    {
                                        String dummyVal[] = new String[compCount];

                                        if (isDcBoard)
                                        {
                                            Arrays.fill(dummyVal, SCENE_CMD_DC_LIGHT_PLACE_HOLDER);
                                        }
                                        else
                                        {
                                            Arrays.fill(dummyVal, SCENE_CMD_PLACE_HOLDER);
                                        }

                                        compStatusList = new ArrayList<String>(compCount);
                                        compStatusList = Arrays.asList(dummyVal);
                                        boardMap.put(key, compStatusList);
                                    }
                                    int switchAddress = Integer.parseInt(lconfig.getAddress());
                                    String numericInstruction = getNumericInstruction(operation, isDcBoard);
                                    compStatusList.set(switchAddress - 1, numericInstruction);
                                    break OutterLoop;
                                }
                            }
                        }

                    }
                }
                Map<String, String> sceneCommandMapForBoard = new HashMap<String, String>();
                for (String key : boardMap.keySet())
                {
                    if (log.isDebugEnabled())
                        log.debug("sceneId :" + sceneId + ",key : " + key + " => value = " + boardMap.get(key));
                    StringBuilder sceneCommand = new StringBuilder();
                    sceneCommand.append("[");
                    sceneCommand.append(String.format("%02d", Integer.parseInt(key)));
                    sceneCommand.append("-MC");
                    for (String compInstruction : boardMap.get(key))
                    {
                        sceneCommand.append("-");
                        sceneCommand.append(compInstruction);
                    }
                    sceneCommand.append("]");

                    sceneCommandMapForBoard.put(key, sceneCommand.toString());
                }

                scenesCommandMap.put(sceneId, sceneCommandMapForBoard);

                if (roomWiseScenesCommandMap.containsKey(scene.getRoomNo()))
                {
                    Map<String, Map<String, String>> scenesCommandMapOfRoom = roomWiseScenesCommandMap
                            .get(scene.getRoomNo());
                    scenesCommandMapOfRoom.putAll(scenesCommandMap);
                    roomWiseScenesCommandMap.put(scene.getRoomNo(), scenesCommandMapOfRoom);
                }
                else
                {
                    roomWiseScenesCommandMap.put(scene.getRoomNo(), scenesCommandMap);
                }

            } // for each scenes end

            //private Map<String, Map<String, String>>                scenesCommandMap                = new HashMap<>();
            //private Map<Integer, Map<String, Map<String, String>>>    roomWiseScenesCommandMap       = new HashMap<>();
            //            for (String sceneId : scenesCommandMap.keySet())
            //            {
            //                Map<String, String> boardWiseCommand = scenesCommandMap.get(sceneId);
            //                for (String boardId : boardWiseCommand.keySet())
            //                {
            //                    MasterSmartSwitchConfiguration.Board board = idToBoardMap.get(boardId);
            //                    Integer roomNumber = Integer.parseInt(board.getRoom());
            //
            //                    if (roomWiseScenesCommandMap.containsKey(roomNumber))
            //                    {
            //                        Map<String, Map<String, String>> scenesCommandMapOfRoom = roomWiseScenesCommandMap
            //                                .get(roomNumber);
            //
            //                        //check if scenesCommandMapOfRoom contains boardId to command map for current sceneId
            //                        if (scenesCommandMapOfRoom.containsKey(sceneId))
            //                        {
            //                            Map<String, String> boardWiseCommandTmp = scenesCommandMapOfRoom.get(sceneId);
            //                            //check if boardWiseCommandTmp contains current boardId to command map
            //                            if (boardWiseCommandTmp.containsKey(boardId))
            //                            {
            //                                boardWiseCommandTmp.put(boardId, boardWiseCommand.get(boardId));
            //                            }
            //                            else
            //                            {
            //                                boardWiseCommandTmp.put(boardId, boardWiseCommand.get(boardId));
            //                            }
            //                            scenesCommandMapOfRoom.put(sceneId, boardWiseCommandTmp);
            //                        }
            //                        else
            //                        {
            //                            scenesCommandMapOfRoom.put(sceneId, scenesCommandMap.get(sceneId));
            //                        }
            //
            //                        roomWiseScenesCommandMap.put(roomNumber, scenesCommandMapOfRoom);
            //                    }
            //                    else
            //                    {
            //                        Map<String, Map<String, String>> scenesCommandMapTmp = new HashMap<>();
            //
            //                        String boardIdTmp = boardId;
            //                        String commandTmp = boardWiseCommand.get(boardIdTmp);
            //
            //                        Map<String, String> boardWiseCommandTmp = new HashMap<>();
            //                        boardWiseCommandTmp.put(boardIdTmp, commandTmp);
            //                        scenesCommandMapTmp.put(sceneId, boardWiseCommandTmp);
            //
            //                        roomWiseScenesCommandMap.put(roomNumber, scenesCommandMapTmp);
            //                    }
            //                }
            //            }

            log.info("============ room wise scene  info " + roomWiseScenesCommandMap);
            //            for (Integer roomNumber : roomWiseScenesCommandMap.keySet())
            //            {
            //                for (String key : roomWiseScenesCommandMap.get(roomNumber).keySet())
            //                {
            //                    Map<String, String> boardWiseCommand = scenesCommandMap.get(key);
            //                    for (String board : boardWiseCommand.keySet())
            //                    {
            //                        if (log.isDebugEnabled())
            //                        {
            //                            log.debug("Room: " + roomNumber + " => Scene Id : " + key + "and Board = " + board
            //                                    + ", command = " + boardWiseCommand.get(board));
            //                        }
            //                    }
            //                }
            //            }
        }

        for (MasterSmartSwitchConfiguration.Service service : config.getServices())
        {
            String boardId = service.getBoardId();
            String room = idToBoardMap.containsKey(boardId) ? idToBoardMap.get(boardId).getRoom() : null;
            if (room != null)
            {
                Integer roomNumber = Integer.parseInt(room);

                SmartSwitchServiceConfigBean configBean = new SmartSwitchServiceConfigBean();
                configBean.setBoardId(service.getBoardId());
                configBean.setId(service.getId());
                configBean.setAddress(service.getAddress());
                configBean.setIgnoreBellBlinkingCounter(service.getIgnoreBellBlinkingCounter());
                configBean.setIgnorebellBlinkingInillisec(service.getIgnoreBellBlinkingCounter());
                List<SmartSwitchServiceConfigBean> serviceConfigBeans;

                if (roomWiseServiceWithIpMap.get(roomNumber) == null)
                {
                    serviceConfigBeans = new ArrayList<SmartSwitchServiceConfigBean>();
                    serviceConfigBeans.add(configBean);
                    Map<String, List<SmartSwitchServiceConfigBean>> serviceWithIpMap = new HashMap<>();
                    serviceWithIpMap.put(idToBoardMap.get(service.getBoardId()).getIp(), serviceConfigBeans);

                    roomWiseServiceWithIpMap.put(roomNumber, serviceWithIpMap);
                }
                else
                {
                    Map<String, List<SmartSwitchServiceConfigBean>> serviceWithIpMap = roomWiseServiceWithIpMap
                            .get(roomNumber);

                    if (serviceWithIpMap.get(idToBoardMap.get(service.getBoardId()).getIp()) == null)
                    {
                        serviceConfigBeans = new ArrayList<SmartSwitchServiceConfigBean>();
                        serviceConfigBeans.add(configBean);
                        serviceWithIpMap.put(idToBoardMap.get(service.getBoardId()).getIp(), serviceConfigBeans);
                        roomWiseServiceWithIpMap.put(roomNumber, serviceWithIpMap);
                    }
                    else
                    {
                        serviceConfigBeans = serviceWithIpMap.get(idToBoardMap.get(service.getBoardId()).getIp());
                        serviceConfigBeans.add(configBean);
                        serviceWithIpMap.put(idToBoardMap.get(service.getBoardId()).getIp(), serviceConfigBeans);
                        roomWiseServiceWithIpMap.put(roomNumber, serviceWithIpMap);
                    }
                }

                if (roomWiseServiceButtonConfigMap.containsKey(roomNumber))
                {
                    Map<String, SmartSwitchServiceConfigBean> serviceButtonConfigMap = roomWiseServiceButtonConfigMap
                            .get(roomNumber);
                    serviceButtonConfigMap.put(service.getId(), configBean);
                    roomWiseServiceButtonConfigMap.put(roomNumber, serviceButtonConfigMap);
                }
                else
                {
                    Map<String, SmartSwitchServiceConfigBean> serviceButtonConfigMap = new HashMap<>();
                    serviceButtonConfigMap.put(service.getId(), configBean);
                    roomWiseServiceButtonConfigMap.put(roomNumber, serviceButtonConfigMap);
                }

                compWithId.put(service.getId(), SmartSwitchServiceComponent.NAME);
            }

        }

        log.info("+++=== roomWiseServiceButtonConfigMap " + roomWiseServiceButtonConfigMap);

        log.info("KEY CARDS MAPPING " + config.getKeyCardMappings());
        for (MasterSmartSwitchConfiguration.KeyCardMapping keyCardMap : config.getKeyCardMappings())
        {
            String keycardId = keyCardMap.getId();
            String keyCardSwitchAddr = keyCardMap.getAddress();
            String boardId = keyCardMap.getBoardId();
            String ipAddress = idToBoardMap.get(boardId).getIp();
            Integer hotelRoom = ipToRoomMap.get(ipAddress);

            Map<String, List<String>> operationToMultiOptIdMap = new HashMap<String, List<String>>();

            for (MasterSmartSwitchConfiguration.KeyCard keyCard : keyCardMap.getKeyCards())
            {
                String operation = keyCard.getOperation();
                List<String> multiOperationIdList = new ArrayList<String>();
                for (MasterSmartSwitchConfiguration.MultiOperation multiOpt : keyCard.getMultiOperations())
                {
                    String multiOptId = multiOpt.getMultiOptId();
                    multiOperationIdList.add(multiOptId);
                }
                operationToMultiOptIdMap.put(operation, multiOperationIdList);
            }

            SmartSwitchKeyCardConfigBean smartSwitchKeyCardConfigBean = new SmartSwitchKeyCardConfigBean(keycardId,
                    keyCardSwitchAddr, ipAddress, operationToMultiOptIdMap, hotelRoom);
            roomWiseSmartSwitchKeyCardConfigBean.put(hotelRoom, smartSwitchKeyCardConfigBean);

            compWithId.put(smartSwitchKeyCardConfigBean.getId(), SmartSwitchKeyCard.NAME);

            //roomWiseKeyCardStatus.put(hotelRoom, getKeyCardComponentStatus());
        }

        log.info("+++++++++++++ list " + config.getRingerMapping().toString());
        if (config.getRingerMapping() != null)
        {
            for (MasterSmartSwitchConfiguration.Ringer comp : config.getRingerMapping().getRingers())
            {

                log.info(" ringer config " + comp.toString());
                SmartSwitchRingerConfigBean configBean = new SmartSwitchRingerConfigBean();
                configBean.setBoardId(comp.getBoardId());
                configBean.setId(comp.getId());
                configBean.setStbId(comp.getStbId());
                configBean.setPingEnabled(comp.isPingEnabled());
                configBean.setTvMuteCmd(comp.getTvMuteCmd());
                configBean.setTvUnMuteCmd(comp.getTvUnMuteCmd());
                configBean.setRoomNo(comp.getRoomNo());
                configBean.setStbGuId(comp.getStbGuId());
                configBean.setIrBlasterComponentId(comp.getIrBlasterComponentId());

                List<SmartSwitchRingerConfigBean> ringerConfigs = ringerWithIpMap
                        .get(idToBoardMap.get(comp.getBoardId()).getIp());

                if (ringerConfigs == null)
                {
                    ringerConfigs = new ArrayList<SmartSwitchRingerConfigBean>();
                }
                ringerConfigs.add(configBean);
                ringerWithIpMap.put(idToBoardMap.get(comp.getBoardId()).getIp(), ringerConfigs);

                Map<String, List<SmartSwitchRingerConfigBean>> roomRingerIpMap = roomWiseRingerWithIpMap
                        .get(comp.getRoomNo());

                if (roomRingerIpMap == null)
                {
                    roomRingerIpMap = new HashMap<String, List<SmartSwitchRingerConfigBean>>();
                }

                roomWiseRingerWithIpMap.put(comp.getRoomNo(), ringerWithIpMap);

                compWithId.put(comp.getId(), com.msr.smartler.core.appliances.Ringer.NAME);
            }
        }

        /*
        if (config.getKeyCardMapping() != null && config.getKeyCardMapping().getId() != null)
        {
            String keycardId = config.getKeyCardMapping().getId();
            String keyCardSwitchAddr = config.getKeyCardMapping().getAddress();
            String boardId = config.getKeyCardMapping().getBoardId();
            String ipAddress = idToBoardMap.get(boardId).getIp();
        
            Map<String, List<String>> operationToMultiOptIdMap = new HashMap<String, List<String>>();
        
            for (SmartSwitchConfiguration.KeyCard keyCard : config.getKeyCardMapping().getKeyCards())
            {
                String operation = keyCard.getOperation();
                List<String> multiOperationIdList = new ArrayList<String>();
                for (SmartSwitchConfiguration.MultiOperation multiOpt : keyCard.getMultiOperations())
                {
                    String multiOptId = multiOpt.getMultiOptId();
                    multiOperationIdList.add(multiOptId);
                }
                operationToMultiOptIdMap.put(operation, multiOperationIdList);
            }
            smartSwitchKeyCardConfigBean = new SmartSwitchKeyCardConfigBean(keycardId, keyCardSwitchAddr,ipAddress,
                    operationToMultiOptIdMap);
            compWithId.put(smartSwitchKeyCardConfigBean.getId(), SmartSwitchKeyCard.NAME);
            keyCardStatus = new KeyCardStatusBean();
        }*/
    }

    public boolean isMsrFormattedFeddback(String input)
    {
        if (input == null || input.isEmpty())
        {
            return false;
        }

        // TO Handle the bug in electronics end. to be removed in futures
        if ("[DOOR REMAIN OPEN]".equals(input))
        {
            return false;
        }

        return input.charAt(0) == '[' && input.charAt(input.length() - 1) == ']';
    }

    public void connect() throws TcpIpException
    {
        Set<String> boardIps = new HashSet<>();

        for (String boardId : idToBoardMap.keySet())
        {
            boardIps.add(idToBoardMap.get(boardId).getIp());
        }
        //        super.connect(boardIps, port);

        super.connect(ipAddressesMap, ipToRoomMap);

        super.addListener(new SmartSwitchLinkListener()
        {
            @Override
            public void feedbackReceived(String ipAddress, String result)
            {
                if (!isMsrFormattedFeddback(result))
                {
                    log.debug("Invalid Feedback format. so ignoring it " + result);
                    return;
                }

                result = result.substring(result.indexOf('['), result.indexOf(']') + 1);
                try
                {
                    Integer room = ipToRoomMap.get(ipAddress);
                    log.debug("Feedback received from SmartSwitch ( ipAddress = " + ipAddress + " room=" + room
                            + " ) : " + result);
                    //                    if (log.isDebugEnabled())
                    //                    {
                    //                        log.debug("Feedback received from SmartSwitch ( " + ipAddress + ") : " + result);
                    //                    }

                    if (DUMMY_FEEDBACK.equals(result))
                    {
                        return;
                    }

                    String feedBackValidationRegex = "\\[.{2}-RF-[0-9]{2}-[0-9A-F]{2}\\]";

                    //if (result.matches(feedBackValidationRegex))
                    if (true) // ignoring validation
                    {

                        if (result.endsWith("_RINGER]"))
                        {
                            processRingerOperation(ipAddress, result);
                        }
                        else
                        {
                            String formatedResultArr[] = result.substring(result.indexOf("[") + 1, result.indexOf("]"))
                                    .split("-");
                            if (formatedResultArr.length != 4) // it is a elv command ignore
                            {
                                log.debug("ELV switch Command " + " room=" + room + " " + result
                                        + "   processing request.....");
                                processRequest(ipAddress, result);
                                return;
                            }
                            //not relying on the board ID received on feedback
                            formatedResultArr[0] = getBoardIdForIP(ipAddress);
                            List<String> idListForAddress = getIdForAdress(formatedResultArr[0], formatedResultArr[2]);

                            for (String idForAddress : idListForAddress)
                            {
                                if (compWithId.containsKey(idForAddress))
                                {
                                    cacheFeedBack(formatedResultArr, compWithId.get(idForAddress), room);

                                }
                            }
                            if (idListForAddress.size() > 0)
                            {
                                //broadcastFeedback(Light.NAME, Door.NAME, SmartSwitchServiceComponent.NAME,SmartSwitchKeyCard.NAME);
                                if (room != null)
                                {
                                    //broadcastFeedback(Light.NAME, Door.NAME, SmartSwitchServiceComponent.NAME,SmartSwitchKeyCard.NAME);
                                    broadcastFeedbackForRoom(room, Light.NAME, Door.NAME,
                                            SmartSwitchServiceComponent.NAME, SmartSwitchKeyCard.NAME);
                                }
                            }
                        }

                    }
                    else
                    {
                        log.debug("Invalid Feedback received from SmartSwitch ( " + ipAddress + " room=" + room + ") : "
                                + result);
                    }

                }
                catch (NumberFormatException e)
                {
                    log.error("Cannot process feedback value :::" + e);
                }
                catch (StatusNotReadableException e)
                {
                    log.error("Status not readable in Bean class...", e);
                }
                catch (OperationFailedException e)
                {
                    log.error("Operation failed ...", e);
                }
            }
        });

    }

    @Deprecated
    private void processRequest(String ipAddress, String result)
    {
        log.debug("Elv Swith Result from ipaddress :" + ipAddress + ", and result is :" + result);
        String elvSwitchCommand = result.substring(1, result.length() - 1); // [ELV-01]

        String[] elvSwitchCommandComponents = elvSwitchCommand.split("-");

        String elvSwitchOption = elvSwitchCommandComponents[0];

        String elvSwitchAddress = elvSwitchCommandComponents[1];

        List<ElvSwitchConfigBean> elvSwichesForIp = ipToElvSwitchMap.get(ipAddress);

        ElvSwitchConfigBean elvSwitchWithSmartSwitch = null;

        for (ElvSwitchConfigBean elvSwitchBean : elvSwichesForIp)
        {
            if (elvSwitchAddress.equals(elvSwitchBean.getAddress()))
            {
                elvSwitchWithSmartSwitch = elvSwitchBean;
                break;
            }
        }
        if (elvSwitchWithSmartSwitch != null)
        {
            String componentType = elvSwitchWithSmartSwitch.getComponentType();
            RequestMessageBean requestMessageBean = null;
            switch (componentType)
            {
                case Light.NAME:
                    LightStatusBean lightStatusBean = getLightStatusBeanById(
                            elvSwitchWithSmartSwitch.getSmartSwitchId());

                    String lightCurrentStatus = lightStatusBean.getStatus();
                    String lightTargetStatus = Light.OPT_OFF;
                    if (Light.OPT_OFF.equals(lightCurrentStatus))
                    {
                        lightTargetStatus = Light.OPT_ON;
                    }
                    requestMessageBean = new RequestMessageBean();
                    requestMessageBean.setComp(Light.NAME);
                    requestMessageBean.setId(elvSwitchWithSmartSwitch.getSmartSwitchId());
                    requestMessageBean.setOpt(lightTargetStatus);
                    break;
                case Scene.NAME:
                    requestMessageBean = new RequestMessageBean();
                    requestMessageBean.setComp(Scene.NAME);
                    requestMessageBean.setId(elvSwitchWithSmartSwitch.getSmartSwitchId());
                    requestMessageBean.setOpt(SingleCommandAppliance.STATUS_ON);
                    break;
                case "MULTI_OPT":
                    requestMessageBean = new RequestMessageBean();
                    requestMessageBean.setComp("MULTI_OPT");
                    requestMessageBean.setId(elvSwitchWithSmartSwitch.getSmartSwitchId());
                    requestMessageBean.setOpt("MULTI_OPT");
                    break;
                default:
                    log.warn("Elv Switch option " + elvSwitchOption + " is not supported");
            }
            if (requestMessageBean != null)
            {
                ApplicationContext context = ApplicationContextFinder.getApplicationContext();
                RmsControllerLookup rmsControllerLookup = context.getBean(RmsControllerLookup.class);
                try
                {
                    String commandmessage = JsonObjectFactory.marshal(requestMessageBean, true);
                    //rmsControllerLookup.processRequest(commandmessage, CommandSource.LOCAL_REDIRECT);

                }
                catch (Exception e)
                {
                    log.error("cannot found secondary command for ELV " + e);
                }
            }

        }

    }

    private void processRequest(String ipAddress, String result, Integer hotelRoom)
    {
        log.debug(
                "Elv Swith Result from ipaddress :" + ipAddress + " room=" + hotelRoom + " , and result is :" + result);
        String elvSwitchCommand = result.substring(1, result.length() - 1); // [ELV-01]

        String[] elvSwitchCommandComponents = elvSwitchCommand.split("-");

        String elvSwitchOption = elvSwitchCommandComponents[0];

        String elvSwitchAddress = elvSwitchCommandComponents[1];

        List<ElvSwitchConfigBean> elvSwichesForIp = ipToElvSwitchMap.get(ipAddress);

        ElvSwitchConfigBean elvSwitchWithSmartSwitch = null;

        for (ElvSwitchConfigBean elvSwitchBean : elvSwichesForIp)
        {
            if (elvSwitchAddress.equals(elvSwitchBean.getAddress()))
            {
                elvSwitchWithSmartSwitch = elvSwitchBean;
                break;
            }
        }
        if (elvSwitchWithSmartSwitch != null)
        {
            String componentType = elvSwitchWithSmartSwitch.getComponentType();
            RequestMessageBean requestMessageBean = null;
            switch (componentType)
            {
                case Light.NAME:
                    LightStatusBean lightStatusBean = getLightStatusBeanById(
                            elvSwitchWithSmartSwitch.getSmartSwitchId());

                    String lightCurrentStatus = lightStatusBean.getStatus();
                    String lightTargetStatus = Light.OPT_OFF;
                    if (Light.OPT_OFF.equals(lightCurrentStatus))
                    {
                        lightTargetStatus = Light.OPT_ON;
                    }
                    requestMessageBean = new RequestMessageBean();
                    requestMessageBean.setComp(Light.NAME);
                    requestMessageBean.setId(elvSwitchWithSmartSwitch.getSmartSwitchId());
                    requestMessageBean.setOpt(lightTargetStatus);
                    break;
                case Scene.NAME:
                    requestMessageBean = new RequestMessageBean();
                    requestMessageBean.setComp(Scene.NAME);
                    requestMessageBean.setId(elvSwitchWithSmartSwitch.getSmartSwitchId());
                    requestMessageBean.setOpt(SingleCommandAppliance.STATUS_ON);
                    break;
                case "MULTI_OPT":
                    requestMessageBean = new RequestMessageBean();
                    requestMessageBean.setComp("MULTI_OPT");
                    requestMessageBean.setId(elvSwitchWithSmartSwitch.getSmartSwitchId());
                    requestMessageBean.setOpt("MULTI_OPT");
                    break;
                default:
                    log.warn("Elv Switch option " + elvSwitchOption + " is not supported");
            }
            if (requestMessageBean != null)
            {
                ApplicationContext context = ApplicationContextFinder.getApplicationContext();
                RmsControllerLookup rmsControllerLookup = context.getBean(RmsControllerLookup.class);
                try
                {
                    String commandmessage = JsonObjectFactory.marshal(requestMessageBean, true);
                    rmsControllerLookup.processRequest(commandmessage, CommandSource.LOCAL_REDIRECT, hotelRoom);

                }
                catch (Exception e)
                {
                    log.error("cannot found secondary command for ELV " + " room=" + hotelRoom + " " + e);
                }
            }

        }

    }

    @Override
    public Electrical findElectricalInstanceForRoom(RequestMessageBean request, Integer hotelRoom)
            throws RequestFailedException
    {

        if (log.isDebugEnabled())
            log.debug("Request came for command request.getComp() is :" + request.getComp() + ", ID: " + request.getId()
                    + " and room=" + hotelRoom);
        switch (request.getComp())
        {
            case Light.NAME:
                for (String boardIp : lightWithIpMap.keySet())
                {
                    List<SmartSwitchLightConfigBean> configBeans = lightWithIpMap.get(boardIp);

                    for (SmartSwitchLightConfigBean lConfigBean : configBeans)
                    {
                        MasterSmartSwitchConfiguration.Board board = idToBoardMap.get(lConfigBean.getBoardId());

                        boolean isDcBoard = false;
                        if (board.getIsDc() != null && Boolean.parseBoolean(board.getIsDc()))
                            isDcBoard = true;

                        String lightId = lConfigBean.getId();

                        if (lightId.equals(request.getId()))
                        {
                            if (isDcBoard)
                            {
                                int dimmingValueIntPercentage = (request.getVal() == null
                                        || Integer.parseInt(request.getVal()) < 1) ? 0
                                                : Integer.parseInt(request.getVal());
                                return new SmartSwitchDcLight(this, lConfigBean, dimmingValueIntPercentage);
                            }
                            else
                            {
                                int dimmingValueIntPct = (request.getVal() == null
                                        || Integer.parseInt(request.getVal()) < 1) ? 00
                                                : Integer.parseInt(request.getVal());

                                String dimmingValueInHex = String.format("%02X", dimmingValueIntPct);

                                return new SmartSwitchLight(this, lConfigBean, dimmingValueInHex);
                            }
                        }
                    }
                }
                break;
            case Scene.NAME:

                if (roomWiseScenesCommandMap.containsKey(hotelRoom))
                {
                    if (roomWiseScenesCommandMap.get(hotelRoom).containsKey(request.getId()))
                    {
                        Map<String, String> boardWiseCommand = roomWiseScenesCommandMap.get(hotelRoom)
                                .get(request.getId());
                        return new SmartSwitchScene(this, boardWiseCommand);
                    }
                }

                break;
            case Door.NAME:
                for (String boardIp : doorWithIpMap.keySet())
                {
                    List<SmartSwitchDoorConfigBean> doorConfigBeans = doorWithIpMap.get(boardIp);
                    for (SmartSwitchDoorConfigBean doorConfigBean : doorConfigBeans)
                    {
                        String doorId = doorConfigBean.getId();
                        if (StringUtils.equals(doorId, request.getId()))
                        {
                            return new SmartSwitchDoor(this, doorConfigBean);
                        }
                    }
                }
                break;

            case Drape.NAME:
                for (String boardIp : drapeWithIpMap.keySet())
                {
                    List<SmartSwitchDrapeConfigBean> drapeConfigBeans = drapeWithIpMap.get(boardIp);

                    for (SmartSwitchDrapeConfigBean drapeConfigBean : drapeConfigBeans)
                    {
                        String drapeId = drapeConfigBean.getId();

                        if (drapeId.equals(request.getId()))
                        {
                            return new SmartSwitchDrape(this, drapeConfigBean);
                        }
                    }
                }
                break;
            case SmartSwitchServiceComponent.NAME:
                for (String boardIp : roomWiseServiceWithIpMap.get(hotelRoom).keySet())
                {
                    List<SmartSwitchServiceConfigBean> serviceConfigBeans = roomWiseServiceWithIpMap.get(hotelRoom)
                            .get(boardIp);
                    for (SmartSwitchServiceConfigBean serviceConfigBean : serviceConfigBeans)
                    {
                        if (StringUtils.equals(request.getId(), serviceConfigBean.getId()))
                        {
                            return new SmartSwitchServiceComponent(this, serviceConfigBean);
                        }
                    }
                }
                break;
            case SmartSwitchKeyCard.NAME:

                SmartSwitchKeyCardConfigBean smartSwitchKeyCardConfigBean = roomWiseSmartSwitchKeyCardConfigBean
                        .get(hotelRoom);
                if (smartSwitchKeyCardConfigBean != null
                        && smartSwitchKeyCardConfigBean.getId().equals(request.getId()))
                {
                    String operation = request.getOpt();
                    return new SmartSwitchKeyCard(this, smartSwitchKeyCardConfigBean, operation);
                }
                break;
            default:
                //ignore
        }
        throw new RequestFailedException("Electrical Component '" + request.getComp() + " room=" + hotelRoom
                + "' Not Supported By SmartSwitch Controller.");
    }

    //	@Override
    //    @Deprecated
    //    public Electrical findElectricalInstance(RequestMessageBean request) throws RequestFailedException
    //    {
    //        if (log.isDebugEnabled())
    //            log.debug("Request came for command request.getComp() is :" + request.getComp());
    //        switch (request.getComp())
    //        {
    //            case Light.NAME:
    //                for (String boardIp : lightWithIpMap.keySet())
    //                {
    //                    List<SmartSwitchLightConfigBean> configBeans = lightWithIpMap.get(boardIp);
    //
    //                    for (SmartSwitchLightConfigBean lConfigBean : configBeans)
    //                    {
    //                        SmartSwitchConfiguration.Board board = idToBoardMap.get(lConfigBean.getBoardId());
    //
    //                        boolean isDcBoard = false;
    //                        if (board.getIsDc() != null && Boolean.parseBoolean(board.getIsDc()))
    //                            isDcBoard = true;
    //
    //                        String lightId = lConfigBean.getId();
    //
    //                        if (lightId.equals(request.getId()))
    //                        {
    //                            if (isDcBoard)
    //                            {
    //                                int dimmingValueIntPercentage = (request.getVal() == null || Integer.parseInt(request
    //                                        .getVal()) < 1) ? 0 : Integer.parseInt(request.getVal());
    //                                return new SmartSwitchDcLight(this, lConfigBean, dimmingValueIntPercentage);
    //                            }
    //                            else
    //                            {
    //                                int dimmingValueIntPct = (request.getVal() == null || Integer
    //                                        .parseInt(request.getVal()) < 1) ? 00 : Integer.parseInt(request.getVal());
    //
    //                                String dimmingValueInHex = String.format("%02X", dimmingValueIntPct);
    //
    //                                return new SmartSwitchLight(this, lConfigBean, dimmingValueInHex);
    //                            }
    //                        }
    //                    }
    //                }
    //                break;
    //            case Scene.NAME:
    //                if (scenesCommandMap.containsKey(request.getId()))
    //                {
    //                    Map<String, String> boardWiseCommand = scenesCommandMap.get(request.getId());
    //
    //                    return new SmartSwitchScene(this, boardWiseCommand);
    //
    //                }
    //                break;
    //            case Door.NAME:
    //                for (String boardIp : doorWithIpMap.keySet())
    //                {
    //                    List<SmartSwitchDoorConfigBean> doorConfigBeans = doorWithIpMap.get(boardIp);
    //                    for (SmartSwitchDoorConfigBean doorConfigBean : doorConfigBeans)
    //                    {
    //                        String doorId = doorConfigBean.getId();
    //                        if (StringUtils.equals(doorId, request.getId()))
    //                        {
    //                            return new SmartSwitchDoor(this, doorConfigBean);
    //                        }
    //                    }
    //                }
    //                break;
    //
    //            case Drape.NAME:
    //                for (String boardIp : drapeWithIpMap.keySet())
    //                {
    //                    List<SmartSwitchDrapeConfigBean> drapeConfigBeans = drapeWithIpMap.get(boardIp);
    //
    //                    for (SmartSwitchDrapeConfigBean drapeConfigBean : drapeConfigBeans)
    //                    {
    //                        String drapeId = drapeConfigBean.getId();
    //
    //                        if (drapeId.equals(request.getId()))
    //                        {
    //                            return new SmartSwitchDrape(this, drapeConfigBean);
    //                        }
    //                    }
    //                }
    //                break;
    //            case SmartSwitchServiceComponent.NAME:
    //                for(String boardIp : serviceWithIpMap.keySet())
    //                {
    //                    List<SmartSwitchServiceConfigBean> serviceConfigBeans = serviceWithIpMap.get(boardIp);
    //                    for(SmartSwitchServiceConfigBean serviceConfigBean : serviceConfigBeans)
    //                    {
    //                        if(StringUtils.equals(request.getId(), serviceConfigBean.getId()))
    //                        {
    //                            return new SmartSwitchServiceComponent(this, serviceConfigBean);
    //                        }
    //                    }
    //                }
    //                break;
    //            case SmartSwitchKeyCard.NAME:
    ////                if (smartSwitchKeyCardConfigBean != null
    ////                        && smartSwitchKeyCardConfigBean.getId().equals(request.getId()))
    ////                {
    ////                    String operation = request.getOpt();
    ////                    return new SmartSwitchKeyCard(this, smartSwitchKeyCardConfigBean, operation);
    ////                }
    //                break;
    //            default:
    //                //ignore
    //        }
    //        throw new RequestFailedException("Electrical Component '" + request.getComp()
    //                + "' Not Supported By SmartSwitch Controller.");
    //    }

    private void cacheFeedBack(String feedBackValArr[], String compName, Integer room)
    {
        String feedbackForBoard = feedBackValArr[0]; //MSR Board ID
        MasterSmartSwitchConfiguration.Board board = idToBoardMap.get(feedbackForBoard);
        Integer hotelRoom = Integer.parseInt(board.getRoom());

        boolean isDcBoard = false;
        if (board.getIsDc() != null && Boolean.parseBoolean(board.getIsDc()))
            isDcBoard = true;

        String feedbackForAddress = feedBackValArr[2];
        List<String> feedbackForIds = getIdForAdress(feedbackForBoard, feedbackForAddress);

        switch (compName)
        {
            case Light.NAME:
                for (String feedbackForId : feedbackForIds)
                {
                    //String lightIdentifier = feedbackForBoard + "-" + feedbackForId; // need the identifier for borad-lightid
                    String lightIdentifier = feedbackForId; // identifier is MSR lightid

                    LightStatusBean lBean = new LightStatusBean();

                    int percentValue = 0;
                    if (isDcBoard)
                    {
                        percentValue = (int) (Integer.valueOf(feedBackValArr[3]) / 2.55);
                    }
                    else
                    {
                        percentValue = Integer.valueOf(feedBackValArr[3], 16);
                    }

                    if (percentValue <= 100 && percentValue > 0)
                    {
                        lBean.setOn(percentValue);
                    }
                    else if (percentValue <= 0)
                    {
                        lBean.setOff();
                    }

                    Map<String, LightStatusBean> lightButtonStatus = roomWiseLightButtonStatus.get(room);
                    if (lightButtonStatus == null)
                    {
                        lightButtonStatus = new HashMap<>();
                        roomWiseLightButtonStatus.put(room, lightButtonStatus);
                    }
                    lightButtonStatus.put(lightIdentifier, lBean);

                }
                break;
            case Door.NAME:
                for (String feedbackForId : feedbackForIds)
                {
                    //String doorIdentifier = feedbackForBoard + "-" + feedbackForId; // need the identifier for borad-doorid]
                    String doorIdentifier = feedbackForId; // identifier is MSR  doorid]

                    DoorStatusBean doorStatusBean = new DoorStatusBean();
                    int resValueIn64Base = Integer.valueOf(feedBackValArr[3], 16);
                    if (resValueIn64Base <= 100 && resValueIn64Base > 0)
                    {
                        doorStatusBean.setStatus(Door.OPT_UNLOCK);
                    }
                    else if (resValueIn64Base <= 0)
                    {
                        doorStatusBean.setStatus(Door.OPT_LOCK);;
                    }

                    Map<String, DoorStatusBean> doorButtonStatus = roomWiseDoorButtonStatus.get(room);
                    if (doorButtonStatus == null)
                    {
                        doorButtonStatus = new HashMap<>();
                        roomWiseDoorButtonStatus.put(room, doorButtonStatus);
                    }
                    doorButtonStatus.put(doorIdentifier, doorStatusBean);

                }
                break;
            case SmartSwitchServiceComponent.NAME:
                for (String feedbackForId : feedbackForIds)
                {
                    //String lightIdentifier = feedbackForBoard + "-" + feedbackForId; // need the identifier for borad-lightid
                    String serviceIdentifier = feedbackForId; // identifier is MSR lightid

                    ServiceStatusBean serviceStatusBean = new ServiceStatusBean();
                    serviceStatusBean.setRoom(hotelRoom);
                    int percentValue = 0;
                    if (isDcBoard)
                    {
                        percentValue = (int) (Integer.valueOf(feedBackValArr[3]) / 2.55);
                    }
                    else
                    {
                        percentValue = Integer.valueOf(feedBackValArr[3], 16);
                    }

                    if (percentValue <= 100 && percentValue > 0)
                    {
                        serviceStatusBean.setStatus(SmartSwitchServiceComponent.STATUS_ON);
                    }
                    else if (percentValue <= 0)
                    {
                        serviceStatusBean.setStatus(SmartSwitchServiceComponent.STATUS_OFF);
                    }

                    Map<String, ServiceStatusBean> serviceButtonStatus = roomWiseServiceStatus.get(room);
                    if (serviceButtonStatus == null)
                    {
                        serviceButtonStatus = new HashMap<>();

                        roomWiseServiceStatus.put(room, serviceButtonStatus);
                    }
                    serviceButtonStatus.put(serviceIdentifier, serviceStatusBean);
                }
                break;
            case SmartSwitchKeyCard.NAME:
                int keyCardFeedBackValueIn64Base = Integer.valueOf(feedBackValArr[3], 16);
                processAfterSmartSwitchKeycardOperation(keyCardFeedBackValueIn64Base, hotelRoom);
                break;
            case SmartSwitchRinger.NAME:

                for (String feedbackForId : feedbackForIds)
                {
                    String ringerIdentifier = feedbackForId;

                    RingerStatusBean ringerStatusBean = new RingerStatusBean();

                    ringerStatusBean.setRoom(hotelRoom);

                    //TODO status
                    ringerStatusBean.setStatus(feedBackValArr[3]);

                    Map<String, RingerStatusBean> ringerStatus = roomWiseRingerStatus.get(room);
                    if (ringerStatus == null)
                    {
                        ringerStatus = new HashMap<>();
                        roomWiseRingerStatus.put(room, ringerStatus);
                    }
                    ringerStatus.put(ringerIdentifier, ringerStatusBean);

                }

                //TODO Send Call to Zenith

                break;

        }
    }

    private void processRingerOperation(String ipAddress, String message)
    {
        log.info("=======================  Ringer oeration initiated ======================");
        if (!Objects.isNull(ipAddressesMap.get(ipAddress)))
        {

            Integer room = ipToRoomMap.get(ipAddress);

            Map<String, List<SmartSwitchRingerConfigBean>> ipRingerListMap = roomWiseRingerWithIpMap.get(room);

            if (ipRingerListMap == null)
            {
                log.error("Invalid room for TV operations room no " + room);
                return;
            }

            List<SmartSwitchRingerConfigBean> smartSwitchRingerConfigBean = ipRingerListMap.get(ipAddress);

            log.info("Ringer found " + smartSwitchRingerConfigBean.toString());

            for (SmartSwitchRingerConfigBean ringer : smartSwitchRingerConfigBean)
            {
                List<String> irBlasterIds = ringer.getIrBlasterComponentIds();

                for (String irBlasterId : irBlasterIds)
                {

                    RingerStatusBean ringerStatusBean = irBlasterIdToRingerStatusBeanMap.get(irBlasterId);

                    if (message.equals(ringer.getTvMuteCmd()))
                    {
                        log.info("TV Mute operation is going to call for call for ir blaster  id " + irBlasterId
                                + " room=" + room);

                        if (Objects.isNull(ringerStatusBean) || Objects.isNull(ringerStatusBean.getStatus())
                                || ringerStatusBean.getStatus().equals(TV_UNMUTE_KEY))
                        {

                            String opt = TV_MUTE_KEY;

                            processIrBlasterRequest(room, irBlasterId, ringerStatusBean, opt);

                        }
                        else
                        {
                            log.debug("TV already Mute. So Again mute operation is ignored" + " room=" + room);
                        }
                    }
                    else if (message.equals(ringer.getTvUnMuteCmd()))
                    {
                        log.info("TV Unmute operation is going to call for call for ir blaster  id " + irBlasterId
                                + " room=" + room);

                        if (Objects.isNull(ringerStatusBean) || Objects.isNull(ringerStatusBean.getStatus())
                                || ringerStatusBean.getStatus().equals(TV_MUTE_KEY))
                        {
                            String opt = TV_UNMUTE_KEY;

                            processIrBlasterRequest(room, irBlasterId, ringerStatusBean, opt);

                        }
                        else
                        {
                            log.debug("TV already Mute. So Again mute operation is ignored" + " room=" + room);
                        }
                    }
                    else
                    {
                        log.debug("Invalid TV operation request for ringer operation" + " room=" + room);
                    }

                }

            }

            //            for (SmartSwitchRingerConfigBean ringer : smartSwitchRingerConfigBean)
            //            {
            //                List<String> stbs = ringer.getStbIds();
            //
            //                if (stbs.isEmpty() || stbs.size() == 0)
            //                {
            //                    stbs = ringer.getStbGuIds();
            //                }
            //
            //                log.info("stb ip found " + stbs);
            //
            //                for (String stbId : stbs)
            //                {
            //
            //                    RingerStatusBean ringerStatusBean = stbIpToRingerStatusBeanMap.get(stbId);
            //
            //                    log.info(" processing ringer " + ringer.toString());
            //
            //                    if (message.equals(ringer.getTvMuteCmd()))
            //                    {
            //                        log.info("TV Mute operation is going to call for call for stb ip " + stbId);
            //
            //                        if (Objects.isNull(ringerStatusBean) || Objects.isNull(ringerStatusBean.getStatus())
            //                                || ringerStatusBean.getStatus().equals(TV_UNMUTE_KEY))
            //                        {
            //                            List<String> operationList = getTvOperation(TV_MUTE_KEY);
            //                            postDataToZenith(stbId, operationList, room);
            //
            //                            if (Objects.isNull(ringerStatusBean))
            //                            {
            //                                ringerStatusBean = new RingerStatusBean();
            //                                ringerStatusBean.setRoom(room);
            //                                stbIpToRingerStatusBeanMap.put(stbId, ringerStatusBean);
            //                            }
            //
            //                            ringerStatusBean.setStatus(TV_MUTE_KEY);
            //                        }
            //                        else
            //                        {
            //                            log.debug("TV already Mute. So Again mute operation is ignored");
            //                        }
            //                    }
            //
            //                    else if (message.equals(ringer.getTvUnMuteCmd()))
            //                    {
            //                        log.info("TV Unmute operation is going to call for call for stb ip " + stbId);
            //
            //                        if (Objects.isNull(ringerStatusBean) || Objects.isNull(ringerStatusBean.getStatus())
            //                                || ringerStatusBean.getStatus().equals(TV_MUTE_KEY))
            //                        {
            //                            List<String> operationList = getTvOperation(TV_UNMUTE_KEY);
            //                            postDataToZenith(stbId, operationList, room);
            //
            //                            if (Objects.isNull(ringerStatusBean))
            //                            {
            //                                ringerStatusBean = new RingerStatusBean();
            //                                ringerStatusBean.setRoom(room);
            //                                stbIpToRingerStatusBeanMap.put(stbId, ringerStatusBean);
            //                            }
            //
            //                            ringerStatusBean.setStatus(TV_UNMUTE_KEY);
            //                        }
            //                        else
            //                        {
            //                            log.debug("TV already Unmute. So Again unmute operation is ignored");
            //                        }
            //                    }
            //                    else
            //                    {
            //                        log.info("");
            //                    }
            //
            //                }
            //
            //            }

        }
        else
        {
            log.info("ip not found in cache " + ipAddress);
        }

    }

    private void processIrBlasterRequest(Integer room, String irBlasterId, RingerStatusBean ringerStatusBean,
            String opt)
    {
        ApplicationContext context = ApplicationContextFinder.getApplicationContext();
        RmsControllerLookup rmsControllerLookup = context.getBean(RmsControllerLookup.class);

        RequestMessageBean messageBean = new RequestMessageBean();

        messageBean.setId(irBlasterId);
        messageBean.setComp(IrBlaster.NAME);
        messageBean.setOpt(opt);
        String commandmessage;
        try
        {
            commandmessage = JsonObjectFactory.marshal(messageBean, true);
            rmsControllerLookup.processRequest(commandmessage, CommandSource.LOCAL_REDIRECT, room);

            if (Objects.isNull(ringerStatusBean))
            {
                ringerStatusBean = new RingerStatusBean();
                ringerStatusBean.setRoom(room);
                irBlasterIdToRingerStatusBeanMap.put(irBlasterId, ringerStatusBean);
            }
            ringerStatusBean.setStatus(opt);
        }
        catch (MarshalUnmarshalException e)
        {
            log.error("ERROR while marshaling RequestMessageBean object for " + opt + " for ir blaster id "
                    + irBlasterId + " room=" + room + " ", e);
        }
    }

    private List<String> getTvOperation(String opt)
    {

        List<String> operationList = new ArrayList<String>();

        switch (opt)
        {
            case TV_MUTE_KEY:
                operationList.add("TV_VOL_DOWN");
                operationList.add("TV_VOL_UP");
                operationList.add("TV_VOL_MUTE");
                break;
            case TV_UNMUTE_KEY:
                operationList.add("TV_VOL_DOWN");
                operationList.add("TV_VOL_UP");
                break;
            default:
                // will send the same command
        }
        return operationList;
    }

    //    public String postDataToZenith(String stbIp, List<String> operationList)
    //    {
    //        //        String url = "http://192.168.82.1/smartler/" + stbIp + "/tv-operations.json";
    //
    //        String url = MessageFormat.format(zenithTvOperationApi, stbIp);
    //
    //        //        String url = "http://127.0.0.1/smartler/" + stbIp + "/tv-operations.json";
    //
    //        //        String url = "http://111.93.227.212/smartler/" + stbIp + "/tv-operations.json";
    //
    //        SimpleClientHttpRequestFactory clientHttpRequestFactory = new SimpleClientHttpRequestFactory();
    //
    //        //Connect timeout
    ////        clientHttpRequestFactory.setConnectTimeout(10_000);
    ////
    ////        //Read timeout
    ////        clientHttpRequestFactory.setReadTimeout(10_000);
    //
    //        RestTemplate restTemplate = new RestTemplate(clientHttpRequestFactory);
    //
    //        log.info("Sending Tv operations data to zenith : " + operationList + " and URL is : " + url);
    //
    //        HttpHeaders headers = new HttpHeaders();
    //        headers.setContentType(MediaType.APPLICATION_JSON);
    //        //
    //        HttpEntity<List<String>> requestEntity = new HttpEntity<>(operationList, headers);
    //
    //        //                try
    //        //                {
    //
    //        try
    //        {
    //            //            String responseData = restTemplate.postForObject(url, operationList, String.class);
    //            ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity,
    //                    String.class);
    //
    //            log.info("Response received from Zenith : " + responseEntity);
    //            return responseEntity.getBody();
    //        }
    //        catch (Exception e)
    //        {
    //            log.error("ERROR while calling zenith api " + e.getMessage() + "  ", e);
    //            return null;
    //        }
    //
    //        //    }
    //        //    catch (Exception e)
    //        //    {
    //        //        log.error("ERROR while calling zenith api " + e.getMessage() + "  ", e);
    //        //    }
    //
    //    }

    public String postDataToZenith(String stbIp, List<String> operationList, Integer roomNumber)
    {
        try
        {
            String url = MessageFormat.format(zenithTvOperationApi, String.valueOf(roomNumber), stbIp);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            log.info("Sending Tv operations data to zenith: " + operationList + " and URL is: " + url + " , room="
                    + roomNumber);

            WebClient webClient = WebClient.create();

            return webClient.post().uri(url).headers(httpHeaders -> httpHeaders.addAll(headers))
                    .body(BodyInserters.fromValue(operationList)).retrieve().bodyToMono(String.class)
                    .doOnSuccess(response -> log
                            .info("Response received from Zenith: " + response + " , room=" + roomNumber))
                    .timeout(Duration.ofSeconds(10)).block();

        }
        catch (Exception e)
        {
            log.error("Erorr calling zenith " + " room=" + roomNumber + e.getMessage(), e);
            return null;
        }

    }

    private void processAfterSmartSwitchKeycardOperation(int keyCardStatusvalue, Integer hotelRoom)
    {
        log.debug("processAfterSmartSwitchKeycardOperation called=>  keyCardStatusvalue: " + keyCardStatusvalue
                + ", room=" + hotelRoom);
        SmartSwitchKeyCardConfigBean smartSwitchKeyCardConfigBean = roomWiseSmartSwitchKeyCardConfigBean.get(hotelRoom);
        if (smartSwitchKeyCardConfigBean == null)
        {
            return;
        }
        String currStatus = null;

        if (keyCardStatusvalue > 0)
        {
            currStatus = SmartSwitchKeyCard.STATUS_ON;
        }
        else
        {
            currStatus = SmartSwitchKeyCard.STATUS_OFF;
        }

        String prevStatus = null;

        KeyCardStatusBean keyCardStatus = roomWiseKeyCardStatus.get(hotelRoom);

        log.debug("+++++++++++++++++ prev keyCardStatus " + keyCardStatus + " room=" + hotelRoom);

        if (keyCardStatus != null)
        {
            prevStatus = keyCardStatus.getStatus();
        }
        else
        {
            keyCardStatus = new KeyCardStatusBean();
        }

        log.debug("SmartSwitchKeyCard Prestatus : " + prevStatus + " and current status : " + currStatus + " room="
                + hotelRoom);

        if (prevStatus != null && !currStatus.equals(prevStatus))
        {
            RequestMessageBean msgBean = new RequestMessageBean();
            msgBean.setComp(SmartSwitchKeyCard.NAME);
            msgBean.setId(smartSwitchKeyCardConfigBean.getId());
            msgBean.setOpt(currStatus);

            ApplicationContext context = ApplicationContextFinder.getApplicationContext();
            RmsControllerLookup rmsControllerLookup = context.getBean(RmsControllerLookup.class);
            try
            {
                keyCardStatus.setStatus(currStatus);
                String commandmessage = JsonObjectFactory.marshal(msgBean, true);
                rmsControllerLookup.processRequest(commandmessage, CommandSource.LOCAL_REDIRECT, hotelRoom);

            }
            catch (Exception e)
            {
                log.error("Can't execute SmartSwitchKeyCard operation for status :" + msgBean.getOpt() + " room="
                        + hotelRoom + " ", e);
                keyCardStatus.setStatus(prevStatus);
            }
            roomWiseKeyCardStatus.put(hotelRoom, keyCardStatus);
        }
        else
        {
            log.debug("SmartSwitchKeyCard previous status : " + prevStatus + " new status : " + currStatus
                    + " are same / prevStatus is null  - so ignoring operation" + " room=" + hotelRoom);
            keyCardStatus.setStatus(currStatus);
            roomWiseKeyCardStatus.put(hotelRoom, keyCardStatus);
        }
    }

    private List<String> getIdForAdress(String feedbackForBoard, String feedbackForAddress)
    {
        List<String> idsForAddress = new ArrayList<String>();
        String boardIp = idToBoardMap.get(feedbackForBoard).getIp();
        Integer hotelRoom = Integer.parseInt(idToBoardMap.get(feedbackForBoard).getRoom());

        if (lightWithIpMap != null && !lightWithIpMap.isEmpty())
        {
            List<SmartSwitchLightConfigBean> configs = lightWithIpMap.get(boardIp);

            if (configs != null)
            {
                for (SmartSwitchLightConfigBean config : configs)
                {
                    if (config.getAddress().equals(feedbackForAddress))
                    {
                        idsForAddress.add(config.getId());
                    }
                }
            }

        }

        if (doorWithIpMap != null && !doorWithIpMap.isEmpty())
        {
            List<SmartSwitchDoorConfigBean> configBeans = doorWithIpMap.get(boardIp);
            if (configBeans != null)
            {
                for (SmartSwitchDoorConfigBean configBean : configBeans)
                {
                    if (StringUtils.equals(feedbackForAddress, configBean.getAddress()))
                    {
                        idsForAddress.add(configBean.getId());
                    }
                }
            }

        }

        if (roomWiseServiceWithIpMap.get(hotelRoom) != null && !roomWiseServiceWithIpMap.get(hotelRoom).isEmpty())
        {
            List<SmartSwitchServiceConfigBean> configBeans = roomWiseServiceWithIpMap.get(hotelRoom).get(boardIp);
            if (configBeans != null)
            {
                for (SmartSwitchServiceConfigBean configBean : configBeans)
                {
                    if (StringUtils.equals(feedbackForAddress, configBean.getAddress()))
                    {
                        idsForAddress.add(configBean.getId());
                    }
                }
            }
        }

        SmartSwitchKeyCardConfigBean smartSwitchKeyCardConfigBean = roomWiseSmartSwitchKeyCardConfigBean.get(hotelRoom);
        if (smartSwitchKeyCardConfigBean != null)
        {
            if (boardIp.equals(smartSwitchKeyCardConfigBean.getIpAddress())
                    && feedbackForAddress.equals(smartSwitchKeyCardConfigBean.getAddress()))
            {
                idsForAddress.add(smartSwitchKeyCardConfigBean.getId());
            }
        }

        //        if (ringerWithIpMap != null && !ringerWithIpMap.isEmpty())
        //        {
        //            List<SmartSwitchRingerConfigBean> configs = ringerWithIpMap.get(boardIp);
        //
        //            if (configs != null)
        //            {
        //                for (SmartSwitchRingerConfigBean config : configs)
        //                {
        //                    if (config.getAddress().equals(feedbackForAddress))
        //                    {
        //                        idsForAddress.add(config.getId());
        //                    }
        //                }
        //            }
        //
        //        }

        //        log.info("Total Components for Board Id "+ feedbackForBoard+" : "+idsForAddress.size());
        return idsForAddress;
    }

    //    @Override
    //    @Deprecated
    //    public void broadcastFeedback(String... electricalTypes) throws StatusNotReadableException,
    //            OperationFailedException
    //    {
    //    	/*
    //        if (electricalTypes == null)
    //        {
    //            return;
    //        }
    //
    //        List<ResponseMessageBean> list = getAllConfiguredMessageResponseBeans(electricalTypes);
    //        try
    //        {
    //            String jsonString = JsonObjectFactory.marshal(list);
    //            sessionHolder.send(jsonString);
    //        }
    //        catch (MarshalUnmarshalException e)
    //        {
    //            throw new OperationFailedException("Can't Unmarshal Knx Response Objects.", e);
    //        }
    //		*/
    //    }

    @Override
    public void broadcastFeedbackForRoom(Integer room, String... electricalTypes)
            throws StatusNotReadableException, OperationFailedException
    {

        if (electricalTypes == null || room == null)
        {
            return;
        }

        List<ResponseMessageBean> list = getAllConfiguredMessageResponseBeansForRoom(room, electricalTypes);

        try
        {
            List<ResponseMessageBean> modifiedlist = new ArrayList<>();
            for (ResponseMessageBean req : list)
            {
                req.setRoom(room);
                modifiedlist.add(req);
            }
            String jsonString = JsonObjectFactory.marshal(modifiedlist);
            sessionHolder.sendToRoom(jsonString, room);
        }
        catch (MarshalUnmarshalException e)
        {
            throw new OperationFailedException("Can't Unmarshal Knx Response Objects." + " room=" + room + " ", e);
        }

    }

    private List<ResponseMessageBean> getAllConfiguredMessageResponseBeansForRoom(Integer room,
            String... electricalTypes)
    {
        List<ResponseMessageBean> list = new ArrayList<ResponseMessageBean>();
        for (String electricalType : electricalTypes)
        {
            switch (electricalType)
            {
                case Light.NAME:
                    Map<String, LightStatusBean> lightStatusForRoom = roomWiseLightButtonStatus.get(room);
                    if (lightStatusForRoom != null)
                    {
                        for (String key : lightStatusForRoom.keySet())
                        {
                            LightStatusBean lsb = lightStatusForRoom.get(key);
                            //String identifier[] = key.split("-");
                            list.add(new ResponseMessageBean(Light.NAME, key, lsb.getStatus(),
                                    String.format("%02d", lsb.getRampValue())));
                        }
                    }
                    break;

                case Door.NAME:
                    Map<String, DoorStatusBean> doorStatusForRoom = roomWiseDoorButtonStatus.get(room);
                    if (doorStatusForRoom != null)
                    {
                        for (String key : doorStatusForRoom.keySet())
                        {
                            DoorStatusBean doorStatusBean = doorStatusForRoom.get(key);
                            //String identifier[] = key.split("-");
                            list.add(new ResponseMessageBean(Door.NAME, key, doorStatusBean.getStatus()));
                        }
                    }
                    break;

                case SmartSwitchServiceComponent.NAME:
                    Map<String, ServiceStatusBean> serviceStatusForRoom = roomWiseServiceStatus.get(room);
                    if (serviceStatusForRoom != null)
                    {
                        for (String key : serviceStatusForRoom.keySet())
                        {
                            ServiceStatusBean serviceStatusBean = serviceStatusForRoom.get(key);
                            list.add(new ResponseMessageBean(SmartSwitchServiceComponent.NAME, key,
                                    serviceStatusBean.getStatus()));

                        }
                    }
                    break;

                case SmartSwitchKeyCard.NAME:
                    SmartSwitchKeyCardConfigBean smartSwitchKeyCardConfigBean = roomWiseSmartSwitchKeyCardConfigBean
                            .get(room);
                    if (smartSwitchKeyCardConfigBean != null)
                    {
                        String keyCardId = smartSwitchKeyCardConfigBean.getId();

                        KeyCardStatusBean keyCardStatus = roomWiseKeyCardStatus.get(room);
                        if (keyCardStatus != null)
                        {
                            list.add(new ResponseMessageBean(SmartSwitchKeyCard.NAME, keyCardId,
                                    keyCardStatus.getStatus()));
                        }
                        else
                        {
                            log.debug("Could not find KeyCardStatusBean for room=" + room);
                        }
                    }
                    break;
            }
        }
        return list;

    }

    /*
    private List<ResponseMessageBean> getAllConfiguredMessageResponseBeans(String... electricalTypes)
    {
        List<ResponseMessageBean> list = new ArrayList<ResponseMessageBean>();
        for (String electricalType : electricalTypes)
        {
            switch (electricalType)
            {
                case Light.NAME:
                    for (String key : lightButtonStatus.keySet())
                    {
                        LightStatusBean lsb = lightButtonStatus.get(key);
                        //String identifier[] = key.split("-");
                        list.add(new ResponseMessageBean(Light.NAME, key, lsb.getStatus(), String.format("%02d",
                                lsb.getRampValue())));
                    }
                    break;
    
                case Door.NAME:
    
                    for (String key : doorButtonStatus.keySet())
                    {
                        DoorStatusBean doorStatusBean = doorButtonStatus.get(key);
                        //String identifier[] = key.split("-");
                        list.add(new ResponseMessageBean(Door.NAME, key, doorStatusBean.getStatus()));
                    }
                    break;
                case SmartSwitchServiceComponent.NAME:
                    for(String key : serviceButtonStatus.keySet())
                    {
                        ServiceStatusBean serviceStatusBean = serviceButtonStatus.get(key);
                        list.add(new ResponseMessageBean(SmartSwitchServiceComponent.NAME, key, serviceStatusBean.getStatus()));
                        
                    }
                    break;
                case SmartSwitchKeyCard.NAME:
                    if (smartSwitchKeyCardConfigBean != null)
                    {
                        String keyCardId = smartSwitchKeyCardConfigBean.getId();
    
                        list.add(new ResponseMessageBean(SmartSwitchSerialKeyCard.NAME, keyCardId,
                                keyCardStatus.getStatus()));
                    }
                    break;
           }
        }
        return list;
    
    }
    */

    @Override
    public void reload() throws ControllerInitializedException
    {
        disconnect();

        idToBoardMap.clear();
        lightWithIpMap.clear();
        doorWithIpMap.clear();
        drapeWithIpMap.clear();
        roomWiseLightButtonStatus.clear();
        roomWiseDoorButtonStatus.clear();
        roomWiseScenesCommandMap.clear();
        compWithId.clear();
        roomWiseServiceButtonConfigMap.clear();
        roomWiseServiceStatus.clear();
        roomWiseSmartSwitchKeyCardConfigBean.clear();
        roomWiseKeyCardStatus.clear();
        roomWiseRingerWithIpMap.clear();
        stbIpToRingerStatusBeanMap.clear();
        initialize();

    }

    private String getNumericInstruction(MasterSmartSwitchConfiguration.Operation operation, boolean isDcLight)
    {
        String instruction = operation.getInstruction();

        switch (instruction)
        {
            case "ON":
                if (isDcLight)
                {
                    return CMD_DC_LIGHT_ON;
                }
                else
                {
                    return CMD_LIGHT_ON;
                }
            case "OFF":
                return CMD_LIGHT_OFF;
            case "OPEN":
                return CMD_DOOR_OPEN;
            case "LOCK":
                return CMD_DOOR_CLOSE;

            default:
                String dimmingVal = null;
                if (isDcLight)
                {
                    int intDimValue = Integer.parseInt(operation.getDimingValue());
                    dimmingVal = String.valueOf((int) (intDimValue * 2.55));
                }
                else
                {
                    dimmingVal = String.format("%02X", Integer.parseInt(operation.getDimingValue()));//Integer.toHexString(Integer.parseInt(operation.getDimingValue()));
                }
                return dimmingVal;

        }
    }

    private String getBoardIdForIP(String boardIpAddress)
    {
        for (String key : idToBoardMap.keySet())
        {
            MasterSmartSwitchConfiguration.Board boardFromMap = idToBoardMap.get(key);
            if (boardIpAddress.equals(boardFromMap.getIp()))
                return key;
        }
        return null;
    }

    @Override
    public String getName()
    {
        return "Smart Switch";
    }

    public LightStatusBean getLightStatusBeanById(String lightId)
    {
        LightStatusBean lightStatusBean = null;
        for (Integer room : roomWiseLightButtonStatus.keySet())
        {
            if (roomWiseLightButtonStatus.get(room).containsKey(lightId))
                lightStatusBean = roomWiseLightButtonStatus.get(room).get(lightId);
        }

        return lightStatusBean;
    }

    public DoorStatusBean getDoorStatusBeanById(String doorId)
    {
        DoorStatusBean doorStatusBean = null;
        for (Integer room : roomWiseDoorButtonStatus.keySet())
        {
            if (roomWiseDoorButtonStatus.get(room).containsKey(doorId))
                doorStatusBean = roomWiseDoorButtonStatus.get(room).get(doorId);
        }

        return doorStatusBean;
    }

    public ServiceStatusBean getServiceStatusBean(String serviceId, Integer roomNumber)
    {
        return roomWiseServiceStatus.get(roomNumber).get(serviceId);
    }

    @Override
    public ConnectionStatus retrieveConnectionStatus()
    {
        ConnectionStatus status = super.retrieveConnectionStatus();

        Map<String, Board> ipToBoardMap = new HashMap<>();

        List<String> connectedIps = new ArrayList<String>();
        for (Connection con : status.getConnections())
        {
            connectedIps.add(con.getId());
            if (ipToRoomMap.containsKey(con.getId()))
            {
                con.setRoom(ipToRoomMap.get(con.getId()));
            }
        }

        for (String boardId : idToBoardMap.keySet())
        {
            Board board = idToBoardMap.get(boardId);

            if (!connectedIps.contains(board.getIp()))
            {

                status.addConnection(
                        new ConnectionStatus.Connection(board.getIp(), false, ipToRoomMap.get(board.getIp()),
                                StringUtils.isEmpty(board.getName()) ? SmartlerReportingAgent.DEFAULT_CONTROLLER_IP_NAME
                                        : board.getName()));
            }
            else
            {
                ipToBoardMap.put(board.getIp(), board);
            }

        }
        for (Connection con : status.getConnections())
        {
            if (ipToBoardMap.containsKey(con.getId()))
            {
                con.setName(ipToBoardMap.get(con.getId()).getName());
            }
        }

        return status;
    }

    @Override
    public Map<String, List<ReportableComponent>> getBoardWiseComponent(String electricalType)
    {
        Map<String, List<ReportableComponent>> retMap = new HashMap<>();

        if (Light.NAME.equals(electricalType))
        {
            Map<String, MasterSmartSwitchConfiguration.Board> localIdToBoardMap = new HashMap<>();
            for (MasterSmartSwitchConfiguration.SwitchBoards sbs : config.getSwitchBoards())
            {
                for (MasterSmartSwitchConfiguration.Board sb : sbs.getBoard())
                {
                    localIdToBoardMap.put(sb.getId(), sb);
                }
            }

            for (MasterSmartSwitchConfiguration.Component comp : config.getLightMappings().getLights())
            {
                String boardId = comp.getBoardId();
                MasterSmartSwitchConfiguration.Board board = localIdToBoardMap.get(boardId);
                if (board != null)
                {
                    String ipAddress = board.getIp();
                    List<ReportableComponent> compListUnderBoard = retMap.get(ipAddress);
                    if (compListUnderBoard == null)
                    {
                        compListUnderBoard = new ArrayList<>();
                        retMap.put(ipAddress, compListUnderBoard);
                    }
                    ReportableComponent reportableComponent = new ReportableComponent();
                    reportableComponent.setId(comp.getId());
                    reportableComponent.setAddress(comp.getAddress());
                    compListUnderBoard.add(reportableComponent);
                }
            }
        }
        else
        {
            log.info("For Smart Switch only Light is implemented for reporting");
        }

        return retMap;
    }

    // TODO This method has to remove later

    public TcpIpFeedbackListener getFirstListener()
    {
        return super.getListeners().get(0);
    }

    public KeyCardStatusBean getKeyCardComponentStatus(Integer room)
    {
        return roomWiseKeyCardStatus.get(room);
    }

    //    @Override
    //    public void processZenithMessage(ZenithMessageBean msgBean)
    //    {
    //        if ("checkin".equalsIgnoreCase(msgBean.getOperation()))
    //        {
    //            if (guestCheckinStatus <= GuestStatus.CHECKED_OUT.getStatus())
    //            {
    //                guestCheckinStatus = GuestStatus.FIRST_ENTRY_DUE.getStatus();
    //            }
    //        }
    //
    //        if ("checkout".equalsIgnoreCase(msgBean.getOperation()))
    //        {
    //            guestCheckinStatus = GuestStatus.CHECKED_OUT.getStatus();
    //        }
    //    }

    @Override
    public void processZenithMessageForRoom(ZenithMessageBean msgBean, Integer room)
    {
        if ("checkin".equalsIgnoreCase(msgBean.getOperation()))
        {
            if (roomWiseGuestCheckinStatus.get(room) == null)
            {
                log.info("+++++++++ operation checkin room not in cache room=" + room);
                int guestCheckinStatus = GuestStatus.FIRST_ENTRY_DUE.getStatus();
                roomWiseGuestCheckinStatus.put(room, guestCheckinStatus);

            }
            else
            {
                int guestCheckinStatus = roomWiseGuestCheckinStatus.get(room).intValue();
                log.info("+++++++++ operation checkin room found in cache room=" + room + " last status "
                        + guestCheckinStatus);
                if (guestCheckinStatus <= GuestStatus.CHECKED_OUT.getStatus())
                {
                    guestCheckinStatus = GuestStatus.FIRST_ENTRY_DUE.getStatus();
                    roomWiseGuestCheckinStatus.put(room, guestCheckinStatus);
                }
            }
        }

        if ("checkout".equalsIgnoreCase(msgBean.getOperation()))
        {
            int guestCheckinStatus = GuestStatus.CHECKED_OUT.getStatus();
            log.info("+++++++++ operation checkout room found in cache room=" + room + " last status "
                    + guestCheckinStatus);
            roomWiseGuestCheckinStatus.put(room, guestCheckinStatus);
        }
        if ("wakeup".equalsIgnoreCase(msgBean.getOperation()))
        {

            RmsControllerLookup rmsControllerLookup = ApplicationContextFinder.getApplicationContext()
                    .getBean(RmsControllerLookup.class);

            RequestMessageBean requestMessageBean = new RequestMessageBean();
            requestMessageBean.setComp("MULTI_OPT");
            requestMessageBean.setId("WAKEUP");
            requestMessageBean.setOpt("MULTI_OPT");

            try
            {
                String commandmessage = JsonObjectFactory.marshal(requestMessageBean, true);
                rmsControllerLookup.processRequest(commandmessage, CommandSource.LOCAL, msgBean.getRoom());
            }
            catch (MarshalUnmarshalException e)
            {
                log.error("ERROR Occurred drape operation after wakeup alarm " + " room=" + room + " ", e);
            }
        }
    }

    //    public int getGuestCheckinStatus()
    //    {
    //        return guestCheckinStatus;
    //    }

    public int getGuestCheckinStatusForRoom(Integer room)
    {
        return roomWiseGuestCheckinStatus.containsKey(room) ? roomWiseGuestCheckinStatus.get(room).intValue() : 0;
    }

    //    public void setGuestCheckinStatus(int status)
    //    {
    //        this.guestCheckinStatus = status;
    //    }

    public void setGuestCheckinStatusForRoom(int status, Integer room)
    {
        roomWiseGuestCheckinStatus.put(room, status);
    }

    public SmartSwitchServiceConfigBean getServiceComponentConfigBeanByIdForRoom(String id, Integer room)
    {
        if (roomWiseServiceButtonConfigMap.containsKey(room))
        {
            return roomWiseServiceButtonConfigMap.get(room).get(id);
        }
        return null;
    }

    //    @Deprecated
    //    @Override
    //    public List<DisplayableStatusBean> getMessageResponseBeans()
    //    {
    //        List<DisplayableStatusBean> retList = new ArrayList<>();
    //        
    //        List<ResponseMessageBean> responseBeans = getAllConfiguredMessageResponseBeansForRoom(null,Light.NAME, Door.NAME,
    //                SmartSwitchServiceComponent.NAME, SmartSwitchKeyCard.NAME);
    //        for (ResponseMessageBean responseBean : responseBeans)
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
        Set<Integer> roomList = getAllRooms();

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

    private Set<Integer> getAllRooms()
    {
        Set<Integer> retSet = new HashSet<>();
        for (String ip : ipToRoomMap.keySet())
        {
            retSet.add(ipToRoomMap.get(ip));
        }

        return retSet;
    }

    public Integer getRoomByBoardId(String boardId)
    {
        return Integer.parseInt(idToBoardMap.get(boardId).getRoom());
    }

    private Map<Integer, SmartSwitchConfiguration> getRoomWiseSmartSwitchConfigueration() throws IOException
    {
        List<Path> roomMenuPath = Files.walk(Paths.get(CONFIG_ROOM_LOCATION), 2, FileVisitOption.FOLLOW_LINKS)
                .filter(path -> Files.isRegularFile(path) && path.toString().endsWith(SMART_SWITCH_CONFIG_FILE_NAME))
                .collect(Collectors.toList());

        Map<Integer, SmartSwitchConfiguration> roomWiseSmartSwitchConfigurationMap = new HashMap<Integer, SmartSwitchConfiguration>();

        for (Path path : roomMenuPath)
        {
            Integer roomNo = CommonUtils.extractRoomNumberForPath(path, CONFIG_ROOM_LOCATION,
                    SMART_SWITCH_CONFIG_FILE_NAME);
            try
            {

                SmartSwitchConfiguration samrtSwitchConfig = JaxbObjectFactory.unmarshal(SmartSwitchConfiguration.class,
                        path.toFile());
                roomWiseSmartSwitchConfigurationMap.put(roomNo, samrtSwitchConfig);
            }
            catch (Exception e)
            {
                log.debug("Unable to parse smart switch config xml file for room=" + roomNo + " " + e);
            }

        }

        return roomWiseSmartSwitchConfigurationMap;
    }

    private MasterSmartSwitchConfiguration convertToMasterSmartSwitchConfiguration(
            Map<Integer, SmartSwitchConfiguration> roomWiseSmartSwitchConfigurationMap)
    {
        MasterSmartSwitchConfiguration masterSmartSwitchConfigurations = new MasterSmartSwitchConfiguration();

        // switch board default
        masterSmartSwitchConfigurations.setSwitchBoards(new ArrayList<MasterSmartSwitchConfiguration.SwitchBoards>());

        // light default
        List<com.msr.smartler.alliances.smartswitch.MasterSmartSwitchConfiguration.Component> lightList = new ArrayList<MasterSmartSwitchConfiguration.Component>();
        MasterSmartSwitchConfiguration.LightMappings lightMappings = new MasterSmartSwitchConfiguration.LightMappings();
        lightMappings.setLights(lightList);

        masterSmartSwitchConfigurations.setLightMappings(lightMappings);

        // drape default
        List<com.msr.smartler.alliances.smartswitch.MasterSmartSwitchConfiguration.DrapeComponent> drapeList = new ArrayList<MasterSmartSwitchConfiguration.DrapeComponent>();
        MasterSmartSwitchConfiguration.DrapeMappings drapeMappings = new MasterSmartSwitchConfiguration.DrapeMappings();
        drapeMappings.setDrapes(drapeList);

        masterSmartSwitchConfigurations.setDrapeMappings(drapeMappings);

        // elv switch default
        List<MasterSmartSwitchConfiguration.ElvSwitch> elvSwitchs = new ArrayList<MasterSmartSwitchConfiguration.ElvSwitch>();

        MasterSmartSwitchConfiguration.ElvSwitchMappings elvSwitchMappings = new MasterSmartSwitchConfiguration.ElvSwitchMappings();
        elvSwitchMappings.setElvSwitchs(elvSwitchs);
        masterSmartSwitchConfigurations.setElvSwitchMappings(elvSwitchMappings);

        // door default
        List<MasterSmartSwitchConfiguration.Component> doorList = new ArrayList<MasterSmartSwitchConfiguration.Component>();
        MasterSmartSwitchConfiguration.DoorMappings doorMappings = new MasterSmartSwitchConfiguration.DoorMappings();
        doorMappings.setDoors(doorList);

        masterSmartSwitchConfigurations.setDoorMappings(doorMappings);

        // service default

        List<MasterSmartSwitchConfiguration.Service> serviceList = new ArrayList<MasterSmartSwitchConfiguration.Service>();

        masterSmartSwitchConfigurations.setServices(serviceList);

        // scene default

        List<MasterSmartSwitchConfiguration.SSConfigScene> ssConfifList = new ArrayList<MasterSmartSwitchConfiguration.SSConfigScene>();
        MasterSmartSwitchConfiguration.ScenesMapping scenesMapping = new MasterSmartSwitchConfiguration.ScenesMapping();
        scenesMapping.setScenes(ssConfifList);
        masterSmartSwitchConfigurations.setSceneMappings(scenesMapping);

        // key deafult

        List<MasterSmartSwitchConfiguration.KeyCardMapping> keyCardMappings = new ArrayList<MasterSmartSwitchConfiguration.KeyCardMapping>();

        masterSmartSwitchConfigurations.setKeyCardMappings(keyCardMappings);

        for (Map.Entry<Integer, SmartSwitchConfiguration> config : roomWiseSmartSwitchConfigurationMap.entrySet())
        {
            Integer roomInteger = config.getKey();

            try
            {
                // switch board

                if (!Objects.isNull(config.getValue().getConnectionAvailabilityCheckIntervalSec()))
                {
                    masterSmartSwitchConfigurations.setConnectionAvailabilityCheckIntervalSec(
                            config.getValue().getConnectionAvailabilityCheckIntervalSec());
                }

                List<MasterSmartSwitchConfiguration.SwitchBoards> masterSwitchBoards = new ArrayList<MasterSmartSwitchConfiguration.SwitchBoards>();

                if (config.getValue() != null && !CollectionUtils.isEmpty(config.getValue().getSwitchBoards()))
                {
                    masterSwitchBoards = config.getValue().getSwitchBoards().stream().map(sbs -> {

                        log.info("==================   ALL BOARDS " + " room=" + roomInteger + " " + sbs.getBoard());

                        List<MasterSmartSwitchConfiguration.Board> masterBoards = sbs.getBoard().stream().map(sb -> {
                            MasterSmartSwitchConfiguration.Board masterBoard = new MasterSmartSwitchConfiguration.Board();
                            BeanUtils.copyProperties(sb, masterBoard);
                            if (Objects.isNull(sb.getIp()) || Objects.isNull(sb.getPort()))
                            {
                                log.debug("Missing ip or port ip = " + sb.getIp() + " port " + sb.getPort() + " room="
                                        + roomInteger);
                            }
                            else
                            {
                                ipAddressesMap.put(sb.getIp(), sb.getPort());
                            }

                            masterBoard.setRoom(String.valueOf(config.getKey()));
                            return masterBoard;
                        }).collect(Collectors.toList());

                        log.info("==================   ALL MASTER BOARDS " + masterBoards + " room=" + roomInteger);
                        MasterSmartSwitchConfiguration.SwitchBoards masterSwitchBoard = new MasterSmartSwitchConfiguration.SwitchBoards();
                        masterSwitchBoard.setBoard(masterBoards);

                        return masterSwitchBoard;

                    }).collect(Collectors.toList());

                }
                masterSmartSwitchConfigurations.getSwitchBoards().addAll(masterSwitchBoards);

                // light

                List<MasterSmartSwitchConfiguration.Component> lights = new ArrayList<MasterSmartSwitchConfiguration.Component>();

                if (config.getValue() != null && config.getValue().getLightMappings() != null
                        && !CollectionUtils.isEmpty(config.getValue().getLightMappings().getLights()))
                {
                    lights = config.getValue().getLightMappings().getLights().stream().map(light -> {
                        MasterSmartSwitchConfiguration.Component masterComponent = new MasterSmartSwitchConfiguration.Component();
                        BeanUtils.copyProperties(light, masterComponent);
                        return masterComponent;
                    }).collect(Collectors.toList());

                }
                masterSmartSwitchConfigurations.getLightMappings().getLights().addAll(lights);

                // drape

                List<MasterSmartSwitchConfiguration.DrapeComponent> drapesComponents = new ArrayList<MasterSmartSwitchConfiguration.DrapeComponent>();

                if (config.getValue() != null && config.getValue().getDrapeMappings() != null
                        && !CollectionUtils.isEmpty(config.getValue().getDrapeMappings().getDrapes()))
                {
                    drapesComponents = config.getValue().getDrapeMappings().getDrapes().stream().map(drape -> {
                        MasterSmartSwitchConfiguration.DrapeComponent drapeComponent = new MasterSmartSwitchConfiguration.DrapeComponent();
                        BeanUtils.copyProperties(drape, drapeComponent);
                        return drapeComponent;
                    }).collect(Collectors.toList());

                }
                masterSmartSwitchConfigurations.getDrapeMappings().getDrapes().addAll(drapesComponents);

                // Elv Switch

                List<MasterSmartSwitchConfiguration.ElvSwitch> elvSwitchList = new ArrayList<MasterSmartSwitchConfiguration.ElvSwitch>();

                if (config.getValue() != null && config.getValue().getElvSwitchMappings() != null
                        && !CollectionUtils.isEmpty(config.getValue().getElvSwitchMappings().getElvSwitchs()))
                {
                    elvSwitchList = config.getValue().getElvSwitchMappings().getElvSwitchs().stream().map(elvs -> {
                        MasterSmartSwitchConfiguration.ElvSwitch elv = new MasterSmartSwitchConfiguration.ElvSwitch();
                        BeanUtils.copyProperties(elvs, elv);
                        return elv;
                    }).collect(Collectors.toList());
                }

                masterSmartSwitchConfigurations.getElvSwitchMappings().getElvSwitchs().addAll(elvSwitchList);

                // Door

                List<MasterSmartSwitchConfiguration.Component> doors = new ArrayList<MasterSmartSwitchConfiguration.Component>();

                if (config.getValue() != null && config.getValue().getDoorMappings() != null
                        && !CollectionUtils.isEmpty(config.getValue().getDoorMappings().getDoors()))
                {
                    doors = config.getValue().getDoorMappings().getDoors().stream().map(d -> {
                        MasterSmartSwitchConfiguration.Component masterComponent = new MasterSmartSwitchConfiguration.Component();
                        BeanUtils.copyProperties(d, masterComponent);
                        return masterComponent;
                    }).collect(Collectors.toList());
                }

                masterSmartSwitchConfigurations.getDoorMappings().getDoors().addAll(doors);

                // Service

                List<MasterSmartSwitchConfiguration.Service> services = new ArrayList<MasterSmartSwitchConfiguration.Service>();

                if (config.getValue() != null && !CollectionUtils.isEmpty(config.getValue().getServices()))
                {
                    services = config.getValue().getServices().stream().map(s -> {
                        MasterSmartSwitchConfiguration.Service masterService = new MasterSmartSwitchConfiguration.Service();
                        BeanUtils.copyProperties(s, masterService);
                        return masterService;
                    }).collect(Collectors.toList());
                }

                masterSmartSwitchConfigurations.getServices().addAll(services);

                // Scene 

                log.info(" config " + config.getValue().getSceneMappings().toString() + " room=" + roomInteger);

                List<MasterSmartSwitchConfiguration.SSConfigScene> configScenes = new ArrayList<MasterSmartSwitchConfiguration.SSConfigScene>();

                if (config.getValue() != null && config.getValue().getSceneMappings() != null
                        && !CollectionUtils.isEmpty(config.getValue().getSceneMappings().getScenes()))
                {
                    configScenes = config.getValue().getSceneMappings().getScenes().stream().map(s -> {

                        List<MasterSmartSwitchConfiguration.Operation> operations = s.getOperations().stream()
                                .map(op -> {
                                    MasterSmartSwitchConfiguration.Operation masterOperation = new MasterSmartSwitchConfiguration.Operation();
                                    BeanUtils.copyProperties(op, masterOperation);
                                    return masterOperation;
                                }).collect(Collectors.toList());

                        MasterSmartSwitchConfiguration.SSConfigScene masterSSConfig = new MasterSmartSwitchConfiguration.SSConfigScene();
                        BeanUtils.copyProperties(s, masterSSConfig);
                        masterSSConfig.setOperations(operations);
                        masterSSConfig.setRoomNo(config.getKey());
                        return masterSSConfig;
                    }).collect(Collectors.toList());
                }

                log.info("++++++++++++++++++++++++++++++++ for room=" + config.getKey() + " configScenes "
                        + configScenes.toString());

                masterSmartSwitchConfigurations.getSceneMappings().getScenes().addAll(configScenes);

                // key card

                List<MasterSmartSwitchConfiguration.KeyCardMapping> keyCardMappingList = null;

                if (Objects.isNull(masterSmartSwitchConfigurations.getRingerMapping()))
                {
                    keyCardMappingList = new ArrayList<>();
                }
                else
                {
                    keyCardMappingList = masterSmartSwitchConfigurations.getKeyCardMappings();
                }

                if (config.getValue() != null && !CollectionUtils.isEmpty(config.getValue().getKeyCardMappings()))
                {
                    keyCardMappingList = config.getValue().getKeyCardMappings().stream().map(kcm -> {

                        List<MasterSmartSwitchConfiguration.KeyCard> keyCards = kcm.getKeyCards().stream().map(kc -> {

                            List<MasterSmartSwitchConfiguration.MultiOperation> multiOperations = kc
                                    .getMultiOperations().stream().map(mo -> {
                                        MasterSmartSwitchConfiguration.MultiOperation masterMultiOperation = new MasterSmartSwitchConfiguration.MultiOperation();

                                        BeanUtils.copyProperties(mo, masterMultiOperation);
                                        return masterMultiOperation;
                                    }).collect(Collectors.toList());

                            MasterSmartSwitchConfiguration.KeyCard masteKeyCard = new MasterSmartSwitchConfiguration.KeyCard();

                            BeanUtils.copyProperties(kc, masteKeyCard);

                            masteKeyCard.setMultiOperations(multiOperations);

                            return masteKeyCard;
                        }).collect(Collectors.toList());

                        MasterSmartSwitchConfiguration.KeyCardMapping masterKeyCardMapping = new MasterSmartSwitchConfiguration.KeyCardMapping();
                        BeanUtils.copyProperties(kcm, masterKeyCardMapping);
                        masterKeyCardMapping.setRoom(config.getKey());
                        masterKeyCardMapping.setKeyCards(keyCards);
                        return masterKeyCardMapping;
                    }).collect(Collectors.toList());
                }

                masterSmartSwitchConfigurations.getKeyCardMappings().addAll(keyCardMappingList);

                // ringer

                MasterSmartSwitchConfiguration.RingerMapping ringerMapping = null;

                if (Objects.isNull(masterSmartSwitchConfigurations.getRingerMapping()))
                {
                    ringerMapping = new MasterSmartSwitchConfiguration.RingerMapping();
                }
                else
                {
                    ringerMapping = masterSmartSwitchConfigurations.getRingerMapping();
                }

                List<MasterSmartSwitchConfiguration.Ringer> ringers = null;

                if (Objects.isNull(ringerMapping.getRingers()))
                {
                    ringers = new ArrayList<MasterSmartSwitchConfiguration.Ringer>();
                }
                else
                {
                    ringers = ringerMapping.getRingers();
                }

                if (config.getValue() != null && !Objects.isNull(config.getValue().getRingerMapping()))
                {

                    List<MasterSmartSwitchConfiguration.Ringer> ringersList = config.getValue().getRingerMapping()
                            .getRingers().stream().map(ringer -> {
                                MasterSmartSwitchConfiguration.Ringer masterRinger = new MasterSmartSwitchConfiguration.Ringer();
                                BeanUtils.copyProperties(ringer, masterRinger);
                                masterRinger.setRoomNo(config.getKey());
                                return masterRinger;
                            }).collect(Collectors.toList());
                    ringers.addAll(ringersList);
                }

                ringerMapping.setRingers(ringers);

                masterSmartSwitchConfigurations.setRingerMapping(ringerMapping);

            }
            catch (Exception e)
            {
                log.error("Error while processing Smart switch config data for room=" + config.getKey());
            }

        }

        return masterSmartSwitchConfigurations;
    }

}
