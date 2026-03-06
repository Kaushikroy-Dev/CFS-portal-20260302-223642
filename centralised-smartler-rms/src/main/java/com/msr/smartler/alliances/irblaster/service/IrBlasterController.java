package com.msr.smartler.alliances.irblaster.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.stream.Collectors;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.msr.smartler.alliances.irblaster.AcIrComponentConfigBean;
import com.msr.smartler.alliances.irblaster.AcIrComponentConfigBean.AC_TEMP_COMMAND_TYPE;
import com.msr.smartler.alliances.irblaster.IrBlasterCommandConfiguration;
import com.msr.smartler.alliances.irblaster.IrBlasterCommandConfiguration.IrCommand;
import com.msr.smartler.alliances.irblaster.IrBlasterConfigBean;
import com.msr.smartler.alliances.irblaster.IrBlasterConfiguration;
import com.msr.smartler.alliances.irblaster.IrBlasterConfiguration.IrBlasters;
import com.msr.smartler.alliances.irblaster.IrBlasterConfiguration.IrComponent;
import com.msr.smartler.alliances.irblaster.IrBlasterConfiguration.IrComponentType;
import com.msr.smartler.alliances.irblaster.IrComponentConfigBean;
import com.msr.smartler.alliances.irblaster.MsrIPIRConfigBean;
import com.msr.smartler.alliances.irblaster.ProxyIrblasterConfigBean;
import com.msr.smartler.alliances.irblaster.appliances.IrBlaster;
import com.msr.smartler.alliances.irblaster.appliances.MsrIPIR;
import com.msr.smartler.alliances.irblaster.appliances.ProxyIrblaster;
import com.msr.smartler.core.TcpIpRmsController;
import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.appliances.Electrical;
import com.msr.smartler.core.beans.DisplayableStatusBean;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.beans.ResponseMessageBean;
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

@Component("ir-blaster-controller")
@Lazy(value = true)
public class IrBlasterController extends TcpIpRmsController
{

    public static final String                                     NAME                                 = "ir-blaster-controller";

    private static final Log                                       log                                  = LogFactory
            .getLog(IrBlasterController.class);

    @Autowired
    private SessionHolder                                          sessionHolder;

    private static final String                                    IR_BLASTER_COMMANDS_CONFIG_FILE_NAME = "config-ir-blaster-commands.xml";

    private static final String                                    CONFIG_PROP_FILE                     = "config-ir-blaster.properties";

    private static final String                                    TV_MUTE_KEY                          = "TV_RINGER_VOL_MUTE";

    private static final String                                    TV_UNMUTE_KEY                        = "TV_RINGER_VOL_UNMUTE";

    @Value("${smartler.location.config.room.dir:/usr/local/smartler/config/rooms/}")
    private String                                                 CONFIG_ROOM_LOCATION;

    private String                                                 IR_BLASTER_CONFIG_FILE_NAME          = "config-ir-blaster.xml";

    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String                                                 CONFIG_FILE_LOCATION;

    @Value("${zenith.keycard-operation.irb.posting-url}")
    private String                                                 zenithTvOperationApi;

    private Integer                                                acDefaultTemperature                 = 25;

    private Map<String, String>                                    irCommandsKeyValueMap                = new HashMap<>();

    private final Map<Integer, Map<String, Properties>>            roomWiseCommandsRecource             = new HashMap<>();

    private final Map<Integer, Map<String, IrBlasterConfigBean>>   roomWiseIrBlasters                   = new HashMap<>();

    private final Map<Integer, Map<String, IrComponentConfigBean>> roomWiseComponents                   = new HashMap<>();

    private final Map<Integer, Map<String, Integer>>               roomWiseAcTempCache                  = new HashMap<>();

    @Override
    public void initialize() throws ControllerInitializedException
    {
        try
        {
            IrBlasterCommandConfiguration commandConfiguration = JaxbObjectFactory.unmarshal(
                    IrBlasterCommandConfiguration.class,
                    new File(CONFIG_FILE_LOCATION + IR_BLASTER_COMMANDS_CONFIG_FILE_NAME));

            //            IrBlasterConfiguration irBlasterConfiguration = JaxbObjectFactory.unmarshal(
            //                    IrBlasterConfiguration.class,
            //                    new File(CONFIG_ROOM_LOCATION+"628/" + IR_BLASTER_CONFIG_FILE_NAME));
            //            
            //            log.info(" ---- irBlasterConfiguration  ---- "+ irBlasterConfiguration);

            loadCommandConfiguration(commandConfiguration);

            cachePropertiesConfig();

            Map<Integer, IrBlasterConfiguration> irBlasterConfigurationMap = getRoomWiseIrBlasterConfigueration();

            cacheRoomWiseIrBlasterMappings(irBlasterConfigurationMap);

            connectAllIrBlasters(roomWiseIrBlasters);

            log.info(
                    "=========================================  IR Blaster Config Start =========================================");

            log.info(" ---- irCommandsKeyValueMap  ---- " + irCommandsKeyValueMap);

            log.info(" ---- roomWiseCommandsRecource  ---- " + roomWiseCommandsRecource);

            log.info(" ---- roomWiseIrBlasters  ---- " + roomWiseIrBlasters);

            log.info(" ---- roomWiseComponents  ---- " + roomWiseComponents);

            log.info(" ---- roomWiseAcTempCache  ---- " + roomWiseAcTempCache);

            log.info(
                    "-----------------------------------------  IR Blaster Config End ------------------------------------------");

        }
        catch (MarshalUnmarshalException | NumberFormatException | IOException | TcpIpException e)
        {
            log.error("IrBlasterController can't initiate", e);
            throw new ControllerInitializedException("IrBlasterController can't initiate", e);
        }

    }

    @Override
    public Electrical findElectricalInstanceForRoom(RequestMessageBean request, Integer hotelRoom)
            throws RequestFailedException
    {

        Map<String, IrComponentConfigBean> components = roomWiseComponents.get(hotelRoom);

        IrComponentConfigBean bean = components.get(request.getId());
        String operation = request.getOpt() != null ? getOperation(bean, request.getOpt(), hotelRoom) : null;

        if (request.getComp().equals(IrBlaster.NAME) && components.containsKey(request.getId()))
        {
            if (bean.getIrBlaster() instanceof MsrIPIRConfigBean)
            {
                log.debug("Irblster findElectricalInstance MsrIPIR operation : " + operation + " and Val = "
                        + request.getVal());
                return new MsrIPIR(this, bean, operation, request.getVal(), hotelRoom);
            }
            else if (bean.getIrBlaster() instanceof ProxyIrblasterConfigBean)
            {
                String[] aoperationArray = StringUtils.split(operation, "|");
                List<String> operationList = Arrays.asList(aoperationArray);
                return new ProxyIrblaster(((ProxyIrblasterConfigBean) bean.getIrBlaster()), operationList, hotelRoom,
                        zenithTvOperationApi);
            }
            else
            {

            }
        }

        throw new RequestFailedException(
                "Electrical IrComponent '" + request.getComp() + "' Not Supported By IrBlaster Controller.");

    }

    @Override
    public void broadcastFeedbackForRoom(Integer room, String... electricalTypes)
            throws StatusNotReadableException, OperationFailedException
    {
        List<ResponseMessageBean> list = getAllConfiguredMessageResponseBeansForRoom(room, electricalTypes);

        if (!list.isEmpty())
        {
            try
            {
                String jsonString = JsonObjectFactory.marshal(list);
                sessionHolder.send(jsonString);
            }
            catch (MarshalUnmarshalException e)
            {
                throw new OperationFailedException("Can't Unmarshal IrBlaster Response Objects. " + " room=" + room, e);
            }
        }

    }

    @Override
    public void reload() throws ControllerInitializedException
    {
        disconnect();
        irCommandsKeyValueMap.clear();
        roomWiseCommandsRecource.clear();
        roomWiseIrBlasters.clear();
        roomWiseComponents.clear();
        roomWiseAcTempCache.clear();

        initialize();

    }

    @Override
    public String getName()
    {
        return "IR Blaster";
    }

    @Override
    public Map<Integer, List<DisplayableStatusBean>> getRoomWiseMessageResponseBeans()
    {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    protected void retrieveInitialFeedBack(String ipAddress)
    {
        // not implemented for ir blaster

    }

    public final void writeProcessData(String ipAddress, String data, IrComponentConfigBean config)
    {
        String[] commands = StringUtils.split(data, "|");
        for (int i = 0; i < commands.length; i++)
        {
            super.writeProcessData(ipAddress, commands[i], null);
            if (i < (commands.length - 1))
            {
                try
                {
                    Thread.sleep(250);
                }
                catch (InterruptedException ignoring)
                {
                }
            }
        }

        if (config instanceof AcIrComponentConfigBean
                && ((AcIrComponentConfigBean) config).getCommandType() == AC_TEMP_COMMAND_TYPE.TEMP_CMD_SEPARATE)
        {
            try
            {
                broadcastFeedback(config.getRoomNumber(), ArrayUtils.EMPTY_STRING_ARRAY);
            }
            catch (StatusNotReadableException | OperationFailedException e)
            {
                log.error("Cant send feedback after ir operation ", e);
            }
        }
    }

    public void broadcastFeedback(Integer roomNumber, String... electricalTypes)
            throws StatusNotReadableException, OperationFailedException
    {
        List<ResponseMessageBean> list = getAllConfiguredMessageResponseBeansForRoom(roomNumber, electricalTypes);

        if (!list.isEmpty())
        {
            try
            {
                String jsonString = JsonObjectFactory.marshal(list);
                sessionHolder.send(jsonString);
            }
            catch (MarshalUnmarshalException e)
            {
                throw new OperationFailedException("Can't Unmarshal IrBlaster Response Objects.", e);
            }
        }
    }

    private List<ResponseMessageBean> getAllConfiguredMessageResponseBeansForRoom(Integer roomNumber,
            String... electricalTypes)
    {
        Map<String, Integer> acTempCache = roomWiseAcTempCache.get(roomNumber);

        List<ResponseMessageBean> list = new ArrayList<ResponseMessageBean>();
        for (String id : acTempCache.keySet())
        {
            list.add(new ResponseMessageBean(AirCondition.NAME, id, acTempCache.get(id) + "\u00B0 C"));
        }
        return list;
    }

    private void loadCommandConfiguration(IrBlasterCommandConfiguration commandConfiguration)
    {
        if (!Objects.isNull(commandConfiguration) && !CollectionUtils.isEmpty(commandConfiguration.getIrCommands()))
        {
            for (IrCommand command : commandConfiguration.getIrCommands())
            {
                irCommandsKeyValueMap.put(command.getKey(), command.getValue());
            }
        }
    }

    private void cachePropertiesConfig()
    {
        try (InputStream in = new FileInputStream(CONFIG_FILE_LOCATION + CONFIG_PROP_FILE))
        {
            Properties prop = new Properties();
            prop.load(in);

            acDefaultTemperature = Integer.parseInt(prop.getProperty("config.irblaster.ac.temperature.default"));
        }
        catch (Exception e)
        {
            log.error("config-ir-blaster.properties file loading error", e);
        }

    }

    private Map<Integer, IrBlasterConfiguration> getRoomWiseIrBlasterConfigueration() throws IOException
    {
        List<Path> roomMenuPath = Files.walk(Paths.get(CONFIG_ROOM_LOCATION), 2, FileVisitOption.FOLLOW_LINKS)
                .filter(path -> Files.isRegularFile(path) && path.toString().endsWith(IR_BLASTER_CONFIG_FILE_NAME))
                .collect(Collectors.toList());

        Map<Integer, IrBlasterConfiguration> roomWiseIrBlasterConfigurationMap = new HashMap<Integer, IrBlasterConfiguration>();

        for (Path path : roomMenuPath)
        {
            Integer roomNo = CommonUtils.extractRoomNumberForPath(path, CONFIG_ROOM_LOCATION,
                    IR_BLASTER_CONFIG_FILE_NAME);
            try
            {

                IrBlasterConfiguration irBlasterConfig = JaxbObjectFactory.unmarshal(IrBlasterConfiguration.class,
                        path.toFile());
                roomWiseIrBlasterConfigurationMap.put(roomNo, irBlasterConfig);
            }
            catch (MarshalUnmarshalException e)
            {
                log.debug("Unable to parse IR Blaster config xml file on path " + path.toString() + " for room no"
                        + roomNo + " " + e);
            }

        }

        return roomWiseIrBlasterConfigurationMap;
    }

    private void cacheRoomWiseIrBlasterMappings(Map<Integer, IrBlasterConfiguration> itBlasterRoomWiseConfigMap)
    {

        for (Map.Entry<Integer, IrBlasterConfiguration> irBlasterConfigEntry : itBlasterRoomWiseConfigMap.entrySet())
        {
            try
            {
                cacheIrBlasterMappings(irBlasterConfigEntry.getValue(), irBlasterConfigEntry.getKey());
            }
            catch (ConfigurationException e)
            {
                log.error("ERROR caching IR Blaster configure for room number " + irBlasterConfigEntry.getKey());
            }
        }

    }

    private void cacheIrBlasterMappings(IrBlasterConfiguration config, Integer roomNumber) throws ConfigurationException
    {

        Map<String, String> tempMap = new HashMap<>();
        // caching all properties files based on their ids
        if (config.getComponentTypes() != null)
        {
            Map<String, Properties> commandResource = new HashMap<>();

            for (IrComponentType type : config.getComponentTypes())
            {
                Properties prop = new Properties();
                tempMap.put(type.getId(), String.valueOf(type.getApplianceType()));

                if (!StringUtils.isEmpty(type.getResourcePath()))
                {
                    try (InputStream input = new FileInputStream(type.getResourcePath()))
                    {
                        prop.load(input);
                        commandResource.put(type.getId(), prop);
                    }
                    catch (IOException e)
                    {
                        log.error("Unable to load resource path", e);
                        throw new ConfigurationException("Unable to load resource path", e);
                    }
                }

            }

            roomWiseCommandsRecource.put(roomNumber, commandResource);
        }

        // caching the ir blaster instances
        IrBlasters blasters = config.getIrBlasters();
        if (blasters != null)
        {
            Map<String, IrBlasterConfigBean> irBlasters = new HashMap<>();

            for (IrBlasterConfiguration.MsrIPIR msrIpIrBlaster : blasters.getMsrIpIr())
            {
                MsrIPIRConfigBean bean = new MsrIPIRConfigBean(msrIpIrBlaster.getId(), msrIpIrBlaster.getIp(),
                        msrIpIrBlaster.getPort(), msrIpIrBlaster.getConnector());
                irBlasters.put(msrIpIrBlaster.getId(), bean);
            }
            for (IrBlasterConfiguration.ProxyIpIR proxyIpIR : blasters.getProxyIpIR())
            {
                ProxyIrblasterConfigBean bean = new ProxyIrblasterConfigBean(proxyIpIR.getId(), proxyIpIR.getStbIp(),
                        proxyIpIR.getPort());
                bean.setStbGuid(proxyIpIR.getStbGuid());
                irBlasters.put(proxyIpIR.getId(), bean);
            }
            roomWiseIrBlasters.put(roomNumber, irBlasters);
        }

        if (config.getComponents() != null)
        {

            Map<String, IrComponentConfigBean> components = new HashMap<>();

            Map<String, Integer> acTempCache = new HashMap<>();

            Map<String, Properties> commandsRecource = roomWiseCommandsRecource.get(roomNumber);

            Map<String, IrBlasterConfigBean> irBlasters = roomWiseIrBlasters.get(roomNumber);

            // building and caching ir blaster component
            for (IrComponent comp : config.getComponents())
            {
                Properties resource = commandsRecource.get(comp.getComponentTypeId());

                IrBlasterConfigBean blaster = irBlasters.get(comp.getIrBlasterId());

                if (blaster == null)
                {
                    log.error("Configure ir blaster id  not found");
                    throw new ConfigurationException("Configure ir blaster id not found");
                }
                else if (blaster != null && blaster instanceof MsrIPIRConfigBean && resource == null)
                {
                    log.error("Configure ir blaster id or command resource not found");
                    throw new ConfigurationException("Configure ir blaster id or command resource not found");
                }

                //                if (blaster == null || resource == null)
                //                {
                //                    log.error("Configure ir blaster id or command resource not found");
                //                    throw new ConfigurationException("Configure ir blaster id or command resource not found");
                //                }

                // worst code i hv written in last 5 years :(
                IrComponentConfigBean bean = null;
                String type = tempMap.get(comp.getComponentTypeId());
                switch (type)
                {
                    case "null":
                    case "TV":
                    case "Player":
                        bean = new IrComponentConfigBean(comp.getId(), irCommandsKeyValueMap, resource, blaster,
                                roomNumber);
                        break;

                    case "AC_RELATIVE":
                    case "AC_ABSOLUTE":
                    default:
                        acTempCache.put(comp.getId(), acDefaultTemperature);
                        bean = new AcIrComponentConfigBean(comp.getId(), irCommandsKeyValueMap, resource, blaster, type,
                                roomNumber);

                }

                components.put(comp.getId(), bean);

            }
            roomWiseAcTempCache.put(roomNumber, acTempCache);
            roomWiseComponents.put(roomNumber, components);
        }

    }

    private void connectAllIrBlasters(Map<Integer, Map<String, IrBlasterConfigBean>> roomWiseIrBlasters)
            throws NumberFormatException, TcpIpException
    {
        Map<String, String> tcpConnectorsMap = new HashMap<>();

        Map<String, Integer> ipToRoomMap = new HashMap<String, Integer>();

        for (Map<String, IrBlasterConfigBean> irBlasters : roomWiseIrBlasters.values())
        {
            for (IrBlasterConfigBean bean : irBlasters.values())
            {
                if (!tcpConnectorsMap.containsKey(bean.getIp()) && !(bean instanceof ProxyIrblasterConfigBean))
                {
                    tcpConnectorsMap.put(bean.getIp(), bean.getPort());

                }
            }

        }

        for (Map.Entry<Integer, Map<String, IrBlasterConfigBean>> entry : roomWiseIrBlasters.entrySet())
        {
            Integer roomNumber = entry.getKey();
            Map<String, IrBlasterConfigBean> irBlaster = entry.getValue();

            for (Map.Entry<String, IrBlasterConfigBean> bean : irBlaster.entrySet())
            {
                if (!tcpConnectorsMap.containsKey(bean.getValue().getIp())
                        && !(bean.getValue() instanceof ProxyIrblasterConfigBean))
                {
                    ipToRoomMap.put(bean.getValue().getIp(), roomNumber);

                }
            }
        }

        if (!tcpConnectorsMap.isEmpty())
        {

            connect(tcpConnectorsMap, ipToRoomMap);

        }

    }

    private String getOperation(IrComponentConfigBean bean, String opt, Integer hotelRoom)
    {

        if (bean instanceof AcIrComponentConfigBean)
        {
            Map<String, Integer> acTempCache = roomWiseAcTempCache.get(hotelRoom);

            switch (((AcIrComponentConfigBean) bean).getCommandType())
            {
                case TEMP_COM_COMMON:
                    break;

                case TEMP_CMD_SEPARATE:
                    int currentTemp = acTempCache.get(bean.getId());
                    switch (opt)
                    {
                        case "AC_TEMP_INC":
                            if (bean.getCommands().containsKey("AC_TEMP_" + (currentTemp + 1)))
                            {
                                currentTemp++;
                            }
                            acTempCache.put(bean.getId(), currentTemp);
                            opt = "AC_TEMP_" + currentTemp;
                            break;

                        case "AC_TEMP_DEC":
                            if (bean.getCommands().containsKey("AC_TEMP_" + (currentTemp - 1)))
                            {
                                currentTemp--;
                            }
                            acTempCache.put(bean.getId(), currentTemp);
                            opt = "AC_TEMP_" + currentTemp;
                            break;

                        case "AC_TEMP_DEFAULT":
                            acTempCache.put(bean.getId(), acDefaultTemperature);
                            opt = "AC_TEMP_" + acDefaultTemperature;
                            break;

                        default:
                            // will send the same command
                    }
            }
        }
        else if (bean.getIrBlaster() instanceof ProxyIrblasterConfigBean)
        {
            StringBuilder operation = new StringBuilder();
            switch (opt)
            {
                case TV_MUTE_KEY:
                    operation.append("TV_VOL_DOWN");
                    operation.append("|");
                    operation.append("TV_VOL_UP");
                    operation.append("|");
                    operation.append("TV_VOL_MUTE");
                    opt = operation.toString();
                    log.debug("Irblaster controller ");
                    break;
                case TV_UNMUTE_KEY:
                    operation.append("TV_VOL_DOWN");
                    operation.append("|");
                    operation.append("TV_VOL_UP");
                    opt = operation.toString();
                    break;
                //TODO - this is only for Sony - for General purpose sage, have to fix this
                // This manipulation is only required for Sony - currently keeping it commented for non-Sony (STBs)
                //                case "TV_POWER_ON":
                //                    operation.append("TV_POWER_OFF");
                //                    operation.append("|");
                //                    operation.append("TV_POWER_ON");  
                //                    opt = operation.toString();
                //                break;                
                default:
                    // will send the same command
            }
        }
        return opt;
    }

}
