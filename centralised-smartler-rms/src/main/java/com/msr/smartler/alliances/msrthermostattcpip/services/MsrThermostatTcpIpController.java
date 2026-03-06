package com.msr.smartler.alliances.msrthermostattcpip.services;

import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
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
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.msr.smartler.alliances.msrthermostattcpip.MasterMsrThermostatTcpIpConfiguration;
import com.msr.smartler.alliances.msrthermostattcpip.MasterMsrThermostatTcpIpConfiguration.TempMode;
import com.msr.smartler.alliances.msrthermostattcpip.MsrThermostatTcpIpConfigBean;
import com.msr.smartler.alliances.msrthermostattcpip.MsrThermostatTcpIpConfiguration;
import com.msr.smartler.alliances.msrthermostattcpip.appliances.MsrTcpIpThermostat;
import com.msr.smartler.core.SmartlerReportingAgent;
import com.msr.smartler.core.TcpIpFeedbackListener;
import com.msr.smartler.core.TcpIpRmsController;
import com.msr.smartler.core.appliances.AcWithOperationalMode;
import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.appliances.AirCondition.FanSpeed;
import com.msr.smartler.core.appliances.Electrical;
import com.msr.smartler.core.appliances.StatePreserverElectrical;
import com.msr.smartler.core.appliances.StatefulElectrical;
import com.msr.smartler.core.beans.AcStatusBean;
import com.msr.smartler.core.beans.ConnectionStatus;
import com.msr.smartler.core.beans.ConnectionStatus.Connection;
import com.msr.smartler.core.beans.DisplayableStatusBean;
import com.msr.smartler.core.beans.MsrAcResponseMessageBean;
import com.msr.smartler.core.beans.MsrAcStatusBean;
import com.msr.smartler.core.beans.MsrAcTempMode;
import com.msr.smartler.core.beans.ReportableComponent;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.exceptions.ConfigurationException;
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

@Component("msr-thermostat-tcpip-controller")
@Lazy(value = true)
public class MsrThermostatTcpIpController extends TcpIpRmsController
{

    private Log                                                                log                                 = LogFactory
            .getLog(MsrThermostatTcpIpController.class);

    @Autowired
    private SessionHolder                                                      sessionHolder;

    public static final int                                                    OFF                                 = 0;

    public static final int                                                    LOW                                 = 1;

    public static final int                                                    MID                                 = 2;

    public static final int                                                    HIGH                                = 3;

    public static final int                                                    DEFAULT_AC_TEMP                     = 18;

    public static final String                                                 NAME                                = "msr-thermostat-tcpip-controller";

    private static final String                                                CONFIG_FILE_NAME                    = "config-msr-thermostat-tcpip.xml";

    private static Map<String, List<MsrThermostatTcpIpConfigBean>>             ipToMsrThermostatTcpIpConfigBeanMap = new HashMap<>();

    //private Map<String, PreservableAcStatusBean>                         thermostatStatusMap                 = new HashMap<String, PreservableAcStatusBean>();

    private Map<Integer, Map<String, MsrAcStatusBean>>                         roomWiseThermostatStatusMap         = new HashMap<>();

    private Map<String, MasterMsrThermostatTcpIpConfiguration.ThermostatBoard> idToBoardMap                        = new HashMap<>();

    private Map<String, String>                                                compWithId                          = new HashMap<>();

    private MasterMsrThermostatTcpIpConfiguration                              config;

    public static final String                                                 DUMMY_FEEDBACK                      = "[KEEPALIVE]";

    //    private int                                                          port                                = 0;

    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String                                                             CONFIG_FILE_LOCATION;

    @Value("${smartler.location.config.room.dir:/usr/local/smartler/config/rooms/}")
    private String                                                             CONFIG_ROOM_LOCATION;

    private Map<String, Integer>                                               ipToRoomMap                         = new HashMap<>();

    private Map<String, String>                                                boardIdToIpMap                      = new HashMap<>();

    private Map<String, String>                                                ipAddressPortMap                    = new HashMap<String, String>();

    @Override
    public String getName()
    {
        return "msr-thermostat-tcpip-controller";
    }

    @Override
    public void initialize() throws ControllerInitializedException
    {
        try
        {
            log.debug(" ====== +++++++++  Thermostat config initiate ");
            //            config = JaxbObjectFactory.unmarshal(MsrThermostatTcpIpConfiguration.class,
            //                    new File(CONFIG_FILE_LOCATION + CONFIG_FILE_NAME));
            //            port = Integer.parseInt(config.getPort());

            Map<Integer, MsrThermostatTcpIpConfiguration> roomWiseThremostatConfiguration = getRoomWiseThermostatConfigueration();

            config = convertToMasterMsrTcpIdComfiguration(roomWiseThremostatConfiguration);

            log.debug("====  CONFIG " + config.toString());

            cacheConfig(config);
            connect();

            //            for (MsrThermostatTcpIpConfiguration.ThermostatBoard board : idToThermostatBoardMap.values())
            //            {
            //                String boardIpAddress =board.getIpAddress();
            //                connect(boardIpAddress, Integer.parseInt(config.getPort()));
            //            }
            //            addListener(listener);

        }
        catch (TcpIpException | ConfigurationException | IOException e)
        {
            log.error("MsrThermostatTcpIpController can't initiate", e);
            throw new ControllerInitializedException("MsrThermostatTcpIpController can't initiate", e);
        }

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
            boardIps.add(idToBoardMap.get(boardId).getIpAddress());
        }
        //        super.connect(boardIps, port);
        super.connect(ipAddressPortMap, ipToRoomMap);

        super.addListener(new MsrThermostatTcpIpFeedbackListener()
        {
            @Override
            public void feedbackReceived(String ipAddress, String result)
            {
                if (!isMsrFormattedFeddback(result))
                {
                    log.debug("Invalid Feedback format. so ignoring it " + result);
                    return;
                }
                //result = result.substring(result.indexOf('['), result.indexOf(']') + 1);
                try
                {
                    Integer room = ipToRoomMap.get(ipAddress);

                    if (log.isDebugEnabled())
                    {
                        log.debug(
                                "Feedback received from MsrThermostatTcpIpController ( " + ipAddress + ") : " + result);
                    }

                    if (DUMMY_FEEDBACK.equals(result))
                    {
                        return;
                    }

                    if (StringUtils.isNotBlank(result) && result.indexOf('[') >= 0)
                    {
                        String thermostatFeedback = result.substring(result.indexOf('[') + 1, result.indexOf(']')); // [01-TF-00-00]
                        log.debug("Stripped Feedback : " + thermostatFeedback + "from ip : " + ipAddress);

                        String[] thermostatFeedbackComponents = thermostatFeedback.split("-");

                        if (thermostatFeedbackComponents.length < 4)
                        {
                            log.warn("Invalid feedback received from MsrTcpIpThermostat. Abort processing...");
                            return;
                        }

                        String feedbackType = thermostatFeedbackComponents[1];
                        if (!StringUtils.equals(feedbackType, "TF"))
                        {
                            log.debug("Invalid feedback from MSR Tcpip thermostat ip : " + ipAddress
                                    + " Abort processing...");
                            return;
                        }
                        // String boardId = getBoardIdForIP(ipAddress);

                        List<MsrThermostatTcpIpConfigBean> configBeans = ipToMsrThermostatTcpIpConfigBeanMap
                                .get(ipAddress);

                        log.debug("configBeans list size is : " + configBeans.size());

                        for (MsrThermostatTcpIpConfigBean configBean : configBeans)
                        {
                            cacheFeedBack(configBean, thermostatFeedbackComponents, room);
                        }
                        try
                        {
                            broadcastFeedbackForRoom(room, AirCondition.NAME);
                        }
                        catch (StatusNotReadableException | OperationFailedException e)
                        {
                            log.error("Unable to broadcast MSR tcpip thermostat ip : " + ipAddress
                                    + " feedback caused : ", e);
                        }
                    }
                    else
                    {
                        log.debug(
                                "Invalid Feedback received from MSR tcpip thermostat ( " + ipAddress + ") : " + result);
                        return;
                    }
                }
                catch (Exception e)
                {
                    log.error("Error in processing feedback for Msr thermostat ip ", e);
                }

            }
        });

    }

    private void cacheConfig(MasterMsrThermostatTcpIpConfiguration config) throws ConfigurationException
    {

        for (MasterMsrThermostatTcpIpConfiguration.SwitchBoards sbs : config.getSwitchBoards())
        {
            for (MasterMsrThermostatTcpIpConfiguration.ThermostatBoard sb : sbs.getThermostatBoards())
            {
                idToBoardMap.put(sb.getId(), sb);
                ipToRoomMap.put(sb.getIpAddress(), Integer.parseInt(sb.getRoom()));
            }
        }

        log.info(" ++++++ ipToRoomMap " + ipToRoomMap);

        if (config.getThermostatMappings() != null)
        {

            for (MasterMsrThermostatTcpIpConfiguration.ThermostatMapping themostatMapping : config
                    .getThermostatMappings())
            {
                for (MasterMsrThermostatTcpIpConfiguration.Thermostat msrThermostat : themostatMapping.getThermostats())
                {
                    MsrThermostatTcpIpConfigBean configBean = new MsrThermostatTcpIpConfigBean();
                    configBean.setId(msrThermostat.getId());
                    configBean.setBoardId(msrThermostat.getBoardId());
                    configBean.setAddress(msrThermostat.getAddress());
                    configBean.setMinTemp(msrThermostat.getMinTemp());
                    configBean.setMaxTemp(msrThermostat.getMaxTemp());
                    configBean.setStep(msrThermostat.getStep());
                    log.info("========================================================  modes of thermostat "
                            + msrThermostat.getTempModes());

                    for (TempMode mode : msrThermostat.getTempModes())
                    {
                        log.info("========================================================  modes " + mode);
                        configBean.addMode(mode.getName(), mode.getValue());
                    }

                    log.info("========================================================  configBean mode "
                            + configBean.getModeNameValueMap());
                    List<MsrThermostatTcpIpConfigBean> thermostatConfigs = ipToMsrThermostatTcpIpConfigBeanMap
                            .get(idToBoardMap.get(msrThermostat.getBoardId()).getIpAddress());

                    if (thermostatConfigs == null)
                    {
                        thermostatConfigs = new ArrayList<MsrThermostatTcpIpConfigBean>();
                    }
                    thermostatConfigs.add(configBean);
                    ipToMsrThermostatTcpIpConfigBeanMap.put(idToBoardMap.get(msrThermostat.getBoardId()).getIpAddress(),
                            thermostatConfigs);
                    compWithId.put(msrThermostat.getId(), AirCondition.NAME);
                    MsrAcStatusBean statusBean = new MsrAcStatusBean();

                    String ip = idToBoardMap.get(msrThermostat.getBoardId()) != null
                            ? idToBoardMap.get(msrThermostat.getBoardId()).getIpAddress()
                            : null;
                    if (ip != null)
                    {
                        Integer room = ipToRoomMap.get(ip);
                        if (roomWiseThermostatStatusMap.containsKey(room))
                        {
                            Map<String, MsrAcStatusBean> roomThermostats = roomWiseThermostatStatusMap.get(room);
                            roomThermostats.put(msrThermostat.getId(), statusBean);
                            roomWiseThermostatStatusMap.put(room, roomThermostats);
                        }
                        else
                        {
                            Map<String, MsrAcStatusBean> roomThermostats = new HashMap<>();
                            roomThermostats.put(msrThermostat.getId(), statusBean);
                            roomWiseThermostatStatusMap.put(room, roomThermostats);
                        }
                    }

                }
            }
        }

    }

    private void cacheFeedBack(MsrThermostatTcpIpConfigBean thermostat, String thermostatFeedbackComponents[],
            Integer room)
    {
        //String thermostatAddress = thermostatFeedbackComponents[0];  //Always came with 01 so ignoring

        int fanSpeed = Integer.parseInt(thermostatFeedbackComponents[2]);

        double acTemperature = Double.parseDouble(thermostatFeedbackComponents[3]);

        Map<String, MsrAcStatusBean> thermostatStatusMap = roomWiseThermostatStatusMap.get(room);

        MsrAcStatusBean statusBean = thermostatStatusMap.get(thermostat.getId());

        statusBean.setTemperature(acTemperature);
        switch (fanSpeed)
        {
            case OFF:
                statusBean.setOff();
                break;

            case LOW:
                statusBean.setStatusFan(String.valueOf(FanSpeed.LOW));
                break;

            case MID:
                statusBean.setStatusFan(String.valueOf(FanSpeed.MID));
                break;

            case HIGH:
                statusBean.setStatusFan(String.valueOf(FanSpeed.HIGH));
                break;

            default:
                statusBean.setStatusFan(String.valueOf(FanSpeed.LOW));
                break;
        }

        if (thermostatFeedbackComponents.length >= 5)
        {
            double roomTemperature = Double.parseDouble(thermostatFeedbackComponents[4]);
            log.debug("---------------- recieved room temp " + roomTemperature);
            statusBean.setRoomTemperature(roomTemperature);
        }
        if (thermostatFeedbackComponents.length == 6)
        {
            MsrAcTempMode msrAcTempMode = new MsrAcTempMode();

            String mode = thermostatFeedbackComponents[5];
            String modeName = thermostat.getModeNameByValue(mode);

            msrAcTempMode.setName(modeName);
            msrAcTempMode.setValue(mode);
            statusBean.setTempMode(msrAcTempMode);
        }
    }

    @Override
    protected void retrieveInitialFeedBack(String ipAddress)
    {
        for (MasterMsrThermostatTcpIpConfiguration.ThermostatBoard board : idToBoardMap.values())
        {
            Integer room = StringUtils.isEmpty(board.getIpAddress()) ? null : ipToRoomMap.get(board.getIpAddress());
            if (board.getIpAddress().equals(ipAddress))
            {
                StringBuffer commandAsPerBoard = new StringBuffer();
                commandAsPerBoard.append("[");
                commandAsPerBoard.append(String.format("%02d", Integer.parseInt("01")));
                commandAsPerBoard.append("-TS-00-70]");
                log.debug("Sending command to msr tcpip thermostat ip :  " + ipAddress + " : "
                        + commandAsPerBoard.toString() + " to get initial feedback");

                super.writeProcessData(board.getIpAddress(), commandAsPerBoard.toString(), room);
            }

        }
    }

    //    @Override
    //    @Deprecated
    //    public void broadcastFeedback(String... electricalTypes) throws StatusNotReadableException, OperationFailedException
    //    {
    //        if (electricalTypes == null)
    //        {
    //            return;
    //        }
    //
    //        List<AcResponseMessageBean> list = getAllConfiguredMessageResponseBeans(electricalTypes);
    //
    //        try
    //        {
    //            String jsonString = JsonObjectFactory.marshal(list);
    //            log.debug("MsrTcpipThermostat Feedback : " + jsonString);
    //            sessionHolder.send(jsonString);
    //        }
    //        catch (MarshalUnmarshalException e)
    //        {
    //            throw new OperationFailedException("Can't Unmarshal MsrTcpipThermostat Response Objects.", e);
    //        }
    //
    //    }

    //    private List<AcResponseMessageBean> getAllConfiguredMessageResponseBeans(String... electricalTypes)
    //    {
    //        List<AcResponseMessageBean> list = new ArrayList<>();
    //
    //        for (String key : thermostatStatusMap.keySet())
    //        {
    //            AcStatusBean bean = thermostatStatusMap.get(key);
    //            list.add(new AcResponseMessageBean(AirCondition.NAME, key, bean.getStatusFan(), bean.getFormattedTemp(),
    //                    null, bean.getFormattedRoomTemp()));
    //
    //        }
    //        return list;
    //    }

    private List<MsrAcResponseMessageBean> getAllConfiguredMessageResponseBeansForRoom(Integer room,
            String... electricalTypes)
    {
        List<MsrAcResponseMessageBean> list = new ArrayList<>();
        Map<String, MsrAcStatusBean> thermostatStatusMap = roomWiseThermostatStatusMap.get(room);
        for (String key : thermostatStatusMap.keySet())
        {
            MsrAcStatusBean bean = thermostatStatusMap.get(key);
            log.debug("------------- MsrAcStatusBean room temp " + bean.getRoomTemperature());

            if (Objects.isNull(bean.getTempMode()))
            {
                list.add(new MsrAcResponseMessageBean(AirCondition.NAME, key, bean.getStatusFan(),
                        bean.getFormattedTemp(), null, bean.getFormattedRoomTemp(), null));
            }
            else
            {
                list.add(new MsrAcResponseMessageBean(AirCondition.NAME, key, bean.getStatusFan(),
                        bean.getFormattedTemp(), null, bean.getFormattedRoomTemp(), bean.getTempMode().getName()));
            }

        }
        return list;
    }

    @Override
    public void reload() throws ControllerInitializedException
    {
        super.disconnect();
        idToBoardMap.clear();
        ipToMsrThermostatTcpIpConfigBeanMap.clear();
        roomWiseThermostatStatusMap.clear();

        initialize();
    }

    public void writeData(String command, String boardId)
    {
        Integer room = Objects.isNull(idToBoardMap.get(boardId)) ? null
                : StringUtils.isEmpty(idToBoardMap.get(boardId).getIpAddress()) ? null
                        : ipToRoomMap.get(idToBoardMap.get(boardId).getIpAddress());
        log.debug("Command sending to ip : " + idToBoardMap.get(boardId).getIpAddress() + " is :" + command.toString());
        super.writeProcessData(idToBoardMap.get(boardId).getIpAddress(), command.toString(), room);
    }

    public AcStatusBean getAcStatusBeanForId(String id)
    {
        AcStatusBean acStatusBean = null;
        for (Integer room : roomWiseThermostatStatusMap.keySet())
        {
            if (roomWiseThermostatStatusMap.get(room).containsKey(id))
                acStatusBean = roomWiseThermostatStatusMap.get(room).get(id);
        }
        return acStatusBean;
    }

    @Override
    protected boolean isKeepAliveEnable(String ipAddress)
    {
        log.debug(" isKeepAliveEnable called for ip " + ipAddress);
        for (MasterMsrThermostatTcpIpConfiguration.ThermostatBoard board : idToBoardMap.values())
        {
            if (board.getIpAddress().equals(ipAddress))
            {
                log.debug(" keep alive enbled for ip " + ipAddress);
                return board.getIsKeepAliveEnable();
            }
        }
        log.debug(" keep alive disabled for ip " + ipAddress);
        return false;
    }

    @Override
    public Map<String, List<ReportableComponent>> getBoardWiseComponent(String electricalType)
    {
        Map<String, List<ReportableComponent>> retMap = new HashMap<>();

        if (AirCondition.NAME.equals(electricalType))
        {
            Map<String, MasterMsrThermostatTcpIpConfiguration.ThermostatBoard> localIdToBoardMap = new HashMap<>();
            for (MasterMsrThermostatTcpIpConfiguration.SwitchBoards sbs : config.getSwitchBoards())
            {
                for (MasterMsrThermostatTcpIpConfiguration.ThermostatBoard thermostatBoard : sbs.getThermostatBoards())
                {
                    localIdToBoardMap.put(thermostatBoard.getId(), thermostatBoard);
                }
            }

            for (MasterMsrThermostatTcpIpConfiguration.ThermostatMapping thermostat : config.getThermostatMappings())
            {
                for (MasterMsrThermostatTcpIpConfiguration.Thermostat msrThermostat : thermostat.getThermostats())
                {
                    String boardId = msrThermostat.getBoardId();
                    MasterMsrThermostatTcpIpConfiguration.ThermostatBoard board = localIdToBoardMap.get(boardId);
                    if (board != null)
                    {
                        String ipAddress = board.getIpAddress();
                        List<ReportableComponent> compListUnderBoard = retMap.get(ipAddress);
                        if (compListUnderBoard == null)
                        {
                            compListUnderBoard = new ArrayList<>();
                            retMap.put(ipAddress, compListUnderBoard);
                        }
                        ReportableComponent reportableComponent = new ReportableComponent();
                        reportableComponent.setId(msrThermostat.getId());
                        reportableComponent.setAddress(msrThermostat.getAddress());
                        compListUnderBoard.add(reportableComponent);
                    }
                }

            }
        }
        else
        {
            log.warn("For MSRTcpipThermostat AirCondition is implemented for reporting");
        }

        return retMap;
    }

    //    @Override
    //    public List<DisplayableStatusBean> getMessageResponseBeans()
    //    {
    //        
    //        List<DisplayableStatusBean> retList = new ArrayList<>();
    //        
    //        List<AcResponseMessageBean> responseBeans = getAllConfiguredMessageResponseBeans(AirCondition.NAME);
    //        for(AcResponseMessageBean responseBean : responseBeans)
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

        Map<Integer, List<DisplayableStatusBean>> respMap = new HashMap<>();
        for (Integer room : getAllRooms())
        {
            List<DisplayableStatusBean> retList = new ArrayList<>();

            List<MsrAcResponseMessageBean> responseBeans = getAllConfiguredMessageResponseBeansForRoom(room,
                    AirCondition.NAME);
            for (MsrAcResponseMessageBean responseBean : responseBeans)
            {
                DisplayableStatusBean displayableStatusBean = new DisplayableStatusBean();
                BeanUtils.copyProperties(responseBean, displayableStatusBean);
                retList.add(displayableStatusBean);
            }

            respMap.put(room, retList);
        }

        return respMap;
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

    //TODO - This is written for testing purpose only. Must be commented after testing
    public TcpIpFeedbackListener getFirstListener()
    {
        return getListeners().get(0);
    }

    @Override
    public Electrical findElectricalInstanceForRoom(RequestMessageBean request, Integer hotelRoom)
            throws RequestFailedException
    {

        switch (request.getComp())
        {

            case AirCondition.NAME:
                for (String boardIp : ipToMsrThermostatTcpIpConfigBeanMap.keySet())
                {
                    List<MsrThermostatTcpIpConfigBean> configBeans = ipToMsrThermostatTcpIpConfigBeanMap.get(boardIp);

                    Integer room = ipToRoomMap.get(boardIp);

                    for (MsrThermostatTcpIpConfigBean thermostatConfigBean : configBeans)
                    {
                        String thermostatId = thermostatConfigBean.getId();

                        if (thermostatId.equals(request.getId()))
                        {
                            if (request.getOpt().equals(AirCondition.OPT_FAN_SPEED))
                            {
                                return new MsrTcpIpThermostat(this, thermostatConfigBean,
                                        FanSpeed.valueOf(request.getVal()));
                            }
                            else if (request.getOpt().equals(AirCondition.OPT_OFF))
                            {
                                return new MsrTcpIpThermostat(this, thermostatConfigBean);
                            }

                            else if (request.getOpt().equals(AirCondition.OPT_SET_TEMP))
                            {
                                Map<String, MsrAcStatusBean> thermostatStatusMap = roomWiseThermostatStatusMap
                                        .get(hotelRoom);
                                MsrAcStatusBean statusBean = thermostatStatusMap.get(request.getId());
                                statusBean.setTemperature(Double.parseDouble(request.getVal()));
                                return new MsrTcpIpThermostat(this, thermostatConfigBean, statusBean);
                            }
                            else if (request.getOpt().equals(AirCondition.OPT_ON)
                                    || request.getOpt().equals(AirCondition.OPT_INC_TEMP)
                                    || request.getOpt().equals(AirCondition.OPT_DEC_TEMP))
                            {
                                Map<String, MsrAcStatusBean> thermostatStatusMap = roomWiseThermostatStatusMap
                                        .get(hotelRoom);
                                MsrAcStatusBean statusBean = thermostatStatusMap.get(request.getId());
                                return new MsrTcpIpThermostat(this, thermostatConfigBean, statusBean);
                            }
                            else if (request.getOpt().equals(StatePreserverElectrical.OPT_PRESERVE)
                                    || request.getOpt().equals(StatefulElectrical.OPT_STATE))
                            {
                                Map<String, MsrAcStatusBean> thermostatStatusMap = roomWiseThermostatStatusMap
                                        .get(hotelRoom);
                                MsrAcStatusBean statusBean = thermostatStatusMap.get(request.getId());

                                return new MsrTcpIpThermostat(this, thermostatConfigBean, statusBean);
                            }
                            else if (request.getOpt().equals(AcWithOperationalMode.OPT_SET_MODE))
                            {
                                Map<String, MsrAcStatusBean> thermostatStatusMap = roomWiseThermostatStatusMap
                                        .get(hotelRoom);
                                MsrAcStatusBean statusBean = thermostatStatusMap.get(request.getId());

                                MsrAcTempMode msrAcTempMode = new MsrAcTempMode();

                                String modeValue = thermostatConfigBean.getModeValueByName(request.getVal());
                                msrAcTempMode.setName(request.getVal());
                                msrAcTempMode.setValue(modeValue);
                                statusBean.setTempMode(msrAcTempMode);
                                return new MsrTcpIpThermostat(this, thermostatConfigBean, statusBean);
                            }
                        }
                    }
                }
                break;

            default:
                //ignore

        }
        throw new RequestFailedException(
                "Electrical Component '" + request.getComp() + "' Not Supported By MsrTcpipThermostat Controller.");
    }

    @Override
    public void broadcastFeedbackForRoom(Integer room, String... electricalTypes)
            throws StatusNotReadableException, OperationFailedException
    {
        if (electricalTypes == null)
        {
            return;
        }

        List<MsrAcResponseMessageBean> list = getAllConfiguredMessageResponseBeansForRoom(room, electricalTypes);

        try
        {
            List<MsrAcResponseMessageBean> listModified = new ArrayList<>();
            if (!CollectionUtils.isEmpty(list))
            {
                for (MsrAcResponseMessageBean res : list)
                {
                    res.setRoom(room);
                    listModified.add(res);
                }

                String jsonString = JsonObjectFactory.marshal(listModified);
                log.debug("MsrTcpipThermostat Feedback : " + jsonString);
                //sessionHolder.send(jsonString);
                sessionHolder.sendToRoom(jsonString, room);
            }
        }
        catch (MarshalUnmarshalException e)
        {
            throw new OperationFailedException(
                    "Can't Unmarshal MsrTcpipThermostat Response Objects. " + " room=" + room, e);
        }

    }

    private Map<Integer, MsrThermostatTcpIpConfiguration> getRoomWiseThermostatConfigueration() throws IOException
    {
        List<Path> roomMenuPath = Files.walk(Paths.get(CONFIG_ROOM_LOCATION), 2, FileVisitOption.FOLLOW_LINKS)
                .filter(path -> Files.isRegularFile(path) && path.toString().endsWith(CONFIG_FILE_NAME))
                .collect(Collectors.toList());

        Map<Integer, MsrThermostatTcpIpConfiguration> roomWiseSmartSwitchConfigurationMap = new HashMap<Integer, MsrThermostatTcpIpConfiguration>();

        for (Path path : roomMenuPath)
        {
            Integer roomNo = CommonUtils.extractRoomNumberForPath(path, CONFIG_ROOM_LOCATION, CONFIG_FILE_NAME);
            try
            {

                MsrThermostatTcpIpConfiguration samrtSwitchConfig = JaxbObjectFactory
                        .unmarshal(MsrThermostatTcpIpConfiguration.class, path.toFile());
                roomWiseSmartSwitchConfigurationMap.put(roomNo, samrtSwitchConfig);
            }
            catch (Exception e)
            {
                log.debug("Unable to parse thermostat config xml file for room no " + roomNo + " " + e);
            }

        }

        return roomWiseSmartSwitchConfigurationMap;
    }

    private MasterMsrThermostatTcpIpConfiguration convertToMasterMsrTcpIdComfiguration(
            Map<Integer, MsrThermostatTcpIpConfiguration> roomWiseThremostatConfiguration)
    {
        MasterMsrThermostatTcpIpConfiguration masterMsrThermostatTcpIpConfiguration = new MasterMsrThermostatTcpIpConfiguration();

        // switch board default

        masterMsrThermostatTcpIpConfiguration
                .setSwitchBoards(new ArrayList<MasterMsrThermostatTcpIpConfiguration.SwitchBoards>());

        // thermostat default

        List<MasterMsrThermostatTcpIpConfiguration.ThermostatMapping> masterthermostatMappings = new ArrayList<MasterMsrThermostatTcpIpConfiguration.ThermostatMapping>();
        masterMsrThermostatTcpIpConfiguration.setThermostatMappings(masterthermostatMappings);

        for (Map.Entry<Integer, MsrThermostatTcpIpConfiguration> config : roomWiseThremostatConfiguration.entrySet())
        {
            try
            {
                // switch board

                List<MasterMsrThermostatTcpIpConfiguration.SwitchBoards> masterSwitchBoardList = new ArrayList<MasterMsrThermostatTcpIpConfiguration.SwitchBoards>();

                if (!Objects.isNull(config.getValue()) && !CollectionUtils.isEmpty(config.getValue().getSwitchBoards()))
                {
                    masterSwitchBoardList = config.getValue().getSwitchBoards().stream().map(sb -> {

                        List<MasterMsrThermostatTcpIpConfiguration.ThermostatBoard> masterThermostatBoards = new ArrayList<MasterMsrThermostatTcpIpConfiguration.ThermostatBoard>();

                        if (!CollectionUtils.isEmpty(sb.getThermostatBoards()))
                        {
                            masterThermostatBoards = sb.getThermostatBoards().stream().map(tb -> {
                                MasterMsrThermostatTcpIpConfiguration.ThermostatBoard masterThermostatBoard = new MasterMsrThermostatTcpIpConfiguration.ThermostatBoard();
                                BeanUtils.copyProperties(tb, masterThermostatBoard);
                                masterThermostatBoard.setIsKeepAliveEnable(tb.isKeepAliveEnable());

                                if (Objects.isNull(tb.getIpAddress()) || Objects.isNull(tb.getPort()))
                                {
                                    log.debug(
                                            " Missing IP or PORT ip: " + tb.getIpAddress() + " PORT : " + tb.getPort());
                                }
                                else
                                {
                                    ipAddressPortMap.put(tb.getIpAddress(), tb.getPort());
                                }
                                masterThermostatBoard.setPort(tb.getPort());
                                masterThermostatBoard.setRoom(String.valueOf(config.getKey()));
                                return masterThermostatBoard;
                            }).collect(Collectors.toList());
                        }

                        MasterMsrThermostatTcpIpConfiguration.SwitchBoards masterSwitchBoards = new MasterMsrThermostatTcpIpConfiguration.SwitchBoards();

                        masterSwitchBoards.setThermostatBoards(masterThermostatBoards);

                        return masterSwitchBoards;

                    }).collect(Collectors.toList());
                }
                masterMsrThermostatTcpIpConfiguration.getSwitchBoards().addAll(masterSwitchBoardList);

                // thermostat board

                List<MasterMsrThermostatTcpIpConfiguration.ThermostatMapping> masterThermostatMappings = new ArrayList<MasterMsrThermostatTcpIpConfiguration.ThermostatMapping>();

                if (!Objects.isNull(config.getValue())
                        && !CollectionUtils.isEmpty(config.getValue().getThermostatMappings()))
                {
                    masterThermostatMappings = config.getValue().getThermostatMappings().stream().map(tm -> {

                        List<MasterMsrThermostatTcpIpConfiguration.Thermostat> masterThermostats = new ArrayList<MasterMsrThermostatTcpIpConfiguration.Thermostat>();

                        if (!CollectionUtils.isEmpty(tm.getThermostats()))
                        {
                            masterThermostats = tm.getThermostats().stream().map(t -> {
                                MasterMsrThermostatTcpIpConfiguration.Thermostat masterThermostat = new MasterMsrThermostatTcpIpConfiguration.Thermostat();
                                BeanUtils.copyProperties(t, masterThermostat);
                                List<TempMode> tempModes = t.getTempModes().stream().map(mode -> {
                                    TempMode tempMode = new TempMode();
                                    tempMode.setName(mode.getName());
                                    tempMode.setValue(mode.getValue());
                                    return tempMode;
                                }).collect(Collectors.toList());

                                masterThermostat.setTempModes(tempModes);
                                return masterThermostat;
                            }).collect(Collectors.toList());
                        }

                        MasterMsrThermostatTcpIpConfiguration.ThermostatMapping masterThermostatMapping = new MasterMsrThermostatTcpIpConfiguration.ThermostatMapping();
                        BeanUtils.copyProperties(tm, masterThermostatMapping);
                        masterThermostatMapping.setThermostats(masterThermostats);
                        return masterThermostatMapping;
                    }).collect(Collectors.toList());
                }

                masterMsrThermostatTcpIpConfiguration.getThermostatMappings().addAll(masterThermostatMappings);

            }
            catch (Exception e)
            {
                log.error(
                        "Unable to prcoss thermostat config file for room no : " + config.getKey() + " error ==> " + e);
            }
        }

        return masterMsrThermostatTcpIpConfiguration;
    }

    @Override
    public ConnectionStatus retrieveConnectionStatus()
    {
        ConnectionStatus status = super.retrieveConnectionStatus();

        List<String> connectedIps = new ArrayList<String>();
        for (Connection con : status.getConnections())
        {
            connectedIps.add(con.getId());
            if (ipToRoomMap.containsKey(con.getId()))
            {
                con.setRoom(ipToRoomMap.get(con.getId()));
                con.setName(SmartlerReportingAgent.DEFAULT_CONTROLLER_IP_NAME);
            }
        }

        for (String board : idToBoardMap.keySet())
        {
            String ipAddress = idToBoardMap.get(board).getIpAddress();

            if (!connectedIps.contains(ipAddress))
            {
                status.addConnection(new ConnectionStatus.Connection(ipAddress, false, ipToRoomMap.get(ipAddress),
                        SmartlerReportingAgent.DEFAULT_CONTROLLER_IP_NAME));
            }

        }

        return status;
    }

}