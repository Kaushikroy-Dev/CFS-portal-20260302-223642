package com.msr.smartler.alliances.smartswitch;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "smart-switch-configuration")
@XmlAccessorType(XmlAccessType.FIELD)
public class SmartSwitchConfiguration
{

    @XmlAttribute(name = "connection-availability-check-interval-sec")
    private Integer              connectionAvailabilityCheckIntervalSec = 10;

    @XmlElement(name = "switch-boards")
    private List<SwitchBoards>   switchBoards                           = new ArrayList<SwitchBoards>();

    @XmlElement(name = "lights-mappings")
    private LightMappings        lightMappings;

    @XmlElement(name = "elv-switch-mappings")
    private ElvSwitchMappings    elvSwitchMappings;

    @XmlElement(name = "scenes")
    private ScenesMapping        sceneMappings                          = null;

    @XmlElement(name = "door-mappings")
    private DoorMappings         doorMappings;

    @XmlElement(name = "drapes-mappings")
    private DrapeMappings        drapeMappings;

    @XmlElementWrapper(name = "service-mappings")
    @XmlElement(name = "service")
    private List<Service>        services                               = new ArrayList<Service>();

    @XmlElementWrapper(name = "key-card-mappings")
    @XmlElement(name = "key-card-mapping")
    private List<KeyCardMapping> keyCardMappings                        = new ArrayList<KeyCardMapping>();

    @XmlElement(name = "ringer-mappings")
    private RingerMapping        ringerMapping;

    public RingerMapping getRingerMapping()
    {
        return ringerMapping;
    }

    public Integer getConnectionAvailabilityCheckIntervalSec()
    {
        return connectionAvailabilityCheckIntervalSec;
    }

    public List<SwitchBoards> getSwitchBoards()
    {
        return switchBoards;
    }

    public LightMappings getLightMappings()
    {
        return lightMappings;
    }

    public ElvSwitchMappings getElvSwitchMappings()
    {
        return elvSwitchMappings;
    }

    public ScenesMapping getSceneMappings()
    {
        return sceneMappings;
    }

    public DoorMappings getDoorMappings()
    {
        return doorMappings;
    }

    public DrapeMappings getDrapeMappings()
    {
        return drapeMappings;
    }

    public List<Service> getServices()
    {
        return services;
    }

    public List<KeyCardMapping> getKeyCardMappings()
    {
        return keyCardMappings;
    }

    public static class SwitchBoards
    {
        @XmlElement(name = "board")
        List<Board> board = new ArrayList<Board>();

        public List<Board> getBoard()
        {
            return board;
        }

        @Override
        public String toString()
        {
            return "SwitchBoards [board=" + board + "]";
        }

        
    }

    public static class LightMappings
    {
        @XmlElement(name = "light")
        private List<Component> lights = new ArrayList<Component>();

        public List<Component> getLights()
        {
            return lights;
        }

    }

    public static class ElvSwitchMappings
    {
        @XmlElement(name = "elv-switch")
        private List<ElvSwitch> elvSwitchs = new ArrayList<ElvSwitch>();

        public List<ElvSwitch> getElvSwitchs()
        {
            return elvSwitchs;
        }

    }

    public static class Service
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "address")
        String address;

        @XmlAttribute(name = "board-id")
        String boardId;

        @XmlAttribute(name = "ignorebell-blinking-counter")
        String ignoreBellBlinkingCounter;

        @XmlAttribute(name = "ignorebell-blinking-in-millisec")
        String ignorebellBlinkingInillisec;

        public String getId()
        {
            return id;
        }

        public String getAddress()
        {
            return address;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public String getIgnoreBellBlinkingCounter()
        {
            return ignoreBellBlinkingCounter;
        }

        public String getIgnorebellBlinkingInillisec()
        {
            return ignorebellBlinkingInillisec;
        }

    }

    public static class ScenesMapping
    {
        @XmlElement(name = "scene")
        private List<SSConfigScene> scenes = new ArrayList<SSConfigScene>();

        public List<SSConfigScene> getScenes()
        {
            return scenes;
        }

    }

    public static class DoorMappings
    {
        @XmlAttribute(name = "lock-interval-sec")
        private int             lockInterValSec;

        @XmlElement(name = "door")
        private List<Component> doors = new ArrayList<Component>();

        public List<Component> getDoors()
        {
            return doors;
        }

        public int getLockInterValSec()
        {
            return lockInterValSec;
        }

    }

    public static class SSConfigScene
    {
        @XmlAttribute(name = "id")
        private String          sceneId;

        @XmlElement(name = "operation")
        private List<Operation> operations = new ArrayList<Operation>();

        public String getSceneId()
        {
            return sceneId;
        }

        public List<Operation> getOperations()
        {
            return operations;
        }

    }

    public static class Operation
    {

        @XmlAttribute(name = "id")
        private String id;

        @XmlAttribute(name = "name")
        private String instruction;

        @XmlAttribute(name = "dimingValue", required = false)
        private String dimingValue;

        public String getDimingValue()
        {
            return dimingValue;
        }

        public String getId()
        {
            return id;
        }

        public String getInstruction()
        {
            return instruction;
        }

    }

    public static class Board
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "ip")
        String ip;

        @XmlAttribute(name = "port")
        String port;

        @XmlAttribute(name = "switch-count")
        String switchCount;

        @XmlAttribute(name = "is-dc")
        String isDc;

        @XmlAttribute(name = "keep-alive-enable")
        String isKeepAliveEnable = "false";

        @XmlAttribute(name = "name")
        String name;

        public String getSwitchCount()
        {
            return switchCount;
        }

        public String getId()
        {
            return id;
        }

        public String getIp()
        {
            return ip;
        }

        public String getIsDc()
        {
            return isDc;
        }

        public boolean isKeepAliveEnable()
        {
            return Boolean.parseBoolean(isKeepAliveEnable);
        }

        public String getPort()
        {
            return port;
        }

        public String getName()
        {
            return name;
        }

        @Override
        public String toString()
        {
            return "Board [id=" + id + ", ip=" + ip + ", port=" + port + ", switchCount=" + switchCount + ", isDc="
                    + isDc + ", isKeepAliveEnable=" + isKeepAliveEnable + ", name=" + name + "]";
        }
        
        

    }

    public static class Component
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "address")
        String address;

        @XmlAttribute(name = "board-id")
        String boardId;

        public String getBoardId()
        {
            return boardId;
        }

        public String getId()
        {
            return id;
        }

        public String getAddress()
        {
            return address;
        }

    }

    public static class ElvSwitch
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "address")
        String address;

        @XmlAttribute(name = "board-id")
        String boardId;

        @XmlAttribute(name = "smart-switch-id")
        String smartSwitchId;

        @XmlAttribute(name = "component-type")
        String componentType;

        public String getId()
        {
            return id;
        }

        public String getAddress()
        {
            return address;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public String getSmartSwitchId()
        {
            return smartSwitchId;
        }

        public String getComponentType()
        {
            return componentType;
        }
    }

    public static class DrapeMappings
    {
        @XmlElement(name = "drape")
        private List<DrapeComponent> drapes = new ArrayList<DrapeComponent>();

        public List<DrapeComponent> getDrapes()
        {
            return drapes;
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class DrapeComponent
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "open-address")
        String openAddress;

        @XmlAttribute(name = "close-address")
        String closeAddress;

        @XmlAttribute(name = "board-id")
        String boardId;

        public String getId()
        {
            return id;
        }

        public void setId(String id)
        {
            this.id = id;
        }

        public String getOpenAddress()
        {
            return openAddress;
        }

        public void setOpenAddress(String openAddress)
        {
            this.openAddress = openAddress;
        }

        public String getCloseAddress()
        {
            return closeAddress;
        }

        public void setCloseAddress(String closeAddress)
        {
            this.closeAddress = closeAddress;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public void setBoardId(String boardId)
        {
            this.boardId = boardId;
        }

    }

    public static class KeyCardMapping
    {
        @XmlAttribute(name = "id")
        String        id;

        @XmlAttribute(name = "address")
        String        address;

        @XmlAttribute(name = "board-id")
        String        boardId;

        @XmlElement(name = "key-card")
        List<KeyCard> keyCards = new ArrayList<KeyCard>();

        public String getId()
        {
            return id;
        }

        public String getAddress()
        {
            return address;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public List<KeyCard> getKeyCards()
        {
            return keyCards;
        }
    }

    public static class KeyCard
    {
        @XmlAttribute(name = "operation")
        String               operation;

        @XmlElement(name = "multi-operation")
        List<MultiOperation> multiOperations = new ArrayList<MultiOperation>();

        public String getOperation()
        {
            return operation;
        }

        public List<MultiOperation> getMultiOperations()
        {
            return multiOperations;
        }
    }

    public static class MultiOperation
    {
        @XmlAttribute(name = "id")
        String multiOptId;

        public String getMultiOptId()
        {
            return multiOptId;
        }
    }

    public static class RingerMapping
    {
        @XmlElement(name = "ringer")
        private List<Ringer> ringers = new ArrayList<Ringer>();

        public List<Ringer> getRingers()
        {
            return ringers;
        }
    }

    public static class Ringer
    {

        @XmlAttribute(name = "id")
        private String  Id;

        //        @XmlAttribute(name = "address")
        //        String          address;

        @XmlAttribute(name = "stb-id")
        private String  stbId;

        @XmlAttribute(name = "stb-guid")
        private String  stbGuId;
        
        @XmlAttribute(name = "irblaster-component-id")
        private String irBlasterComponentId;

        @XmlAttribute(name = "board-id")
        String          boardId;

        //        @XmlAttribute(name = "irblaster-component-id")
        //        private String  irBlasterComponentId;

        @XmlAttribute(name = "tv-mute-command")
        private String  tvMuteCmd;

        @XmlAttribute(name = "tv-unmute-command")
        private String  tvUnMuteCmd;

        @XmlAttribute(name = "ping-enabled")
        private boolean pingEnabled;

        public String getId()
        {
            return Id;
        }

        public List<String> getStbIds()
        {
            if (stbId != null)
            {
                return Arrays.asList(stbId.split(","));
            }
            return new ArrayList<String>(0);
        }

        public List<String> getStbGuIds()
        {
            if (stbGuId != null)
            {
                return Arrays.asList(stbGuId.split(","));
            }
            return new ArrayList<String>(0);
        }

        public String getTvMuteCmd()
        {
            return tvMuteCmd;
        }

        public String getTvUnMuteCmd()
        {
            return tvUnMuteCmd;
        }

        public boolean isPingEnabled()
        {
            return pingEnabled;
        }

        public String getStbId()
        {
            return stbId;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public String getStbGuId()
        {
            return stbGuId;
        }

        public String getIrBlasterComponentId()
        {
            return irBlasterComponentId;
        }

        
        
    }

}
