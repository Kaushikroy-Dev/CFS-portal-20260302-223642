package com.msr.smartler.alliances.smartswitch;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MasterSmartSwitchConfiguration
{

    private String               port;

    private Integer              connectionAvailabilityCheckIntervalSec = 10;

    private List<SwitchBoards>   switchBoards                           = new ArrayList<SwitchBoards>();

    private LightMappings        lightMappings;

    private ElvSwitchMappings    elvSwitchMappings;

    private ScenesMapping        sceneMappings                          = null;

    private DoorMappings         doorMappings;

    private DrapeMappings        drapeMappings;

    //    @XmlElement(name = "service-mappings")
    //    private ServiceMappings    serviceMappings;

    private List<Service>        services                               = new ArrayList<Service>();

    private List<KeyCardMapping> keyCardMappings                        = new ArrayList<KeyCardMapping>();

    private RingerMapping        ringerMapping;

    public String getPort()
    {
        return port;
    }

    public void setPort(String port)
    {
        this.port = port;
    }

    public Integer getConnectionAvailabilityCheckIntervalSec()
    {
        return connectionAvailabilityCheckIntervalSec;
    }

    public void setConnectionAvailabilityCheckIntervalSec(Integer connectionAvailabilityCheckIntervalSec)
    {
        this.connectionAvailabilityCheckIntervalSec = connectionAvailabilityCheckIntervalSec;
    }

    public List<SwitchBoards> getSwitchBoards()
    {
        return switchBoards;
    }

    public void setSwitchBoards(List<SwitchBoards> switchBoards)
    {
        this.switchBoards = switchBoards;
    }

    public LightMappings getLightMappings()
    {
        return lightMappings;
    }

    public void setLightMappings(LightMappings lightMappings)
    {
        this.lightMappings = lightMappings;
    }

    public ElvSwitchMappings getElvSwitchMappings()
    {
        return elvSwitchMappings;
    }

    public void setElvSwitchMappings(ElvSwitchMappings elvSwitchMappings)
    {
        this.elvSwitchMappings = elvSwitchMappings;
    }

    public ScenesMapping getSceneMappings()
    {
        return sceneMappings;
    }

    public void setSceneMappings(ScenesMapping sceneMappings)
    {
        this.sceneMappings = sceneMappings;
    }

    public DoorMappings getDoorMappings()
    {
        return doorMappings;
    }

    public void setDoorMappings(DoorMappings doorMappings)
    {
        this.doorMappings = doorMappings;
    }

    public DrapeMappings getDrapeMappings()
    {
        return drapeMappings;
    }

    public void setDrapeMappings(DrapeMappings drapeMappings)
    {
        this.drapeMappings = drapeMappings;
    }

    public List<Service> getServices()
    {
        return services;
    }

    public void setServices(List<Service> services)
    {
        this.services = services;
    }

    public List<KeyCardMapping> getKeyCardMappings()
    {
        return keyCardMappings;
    }

    public void setKeyCardMappings(List<KeyCardMapping> keyCardMappings)
    {
        this.keyCardMappings = keyCardMappings;
    }

    public RingerMapping getRingerMapping()
    {
        return ringerMapping;
    }

    public void setRingerMapping(RingerMapping ringerMapping)
    {
        this.ringerMapping = ringerMapping;
    }

    @Override
    public String toString()
    {
        return "MasterSmartSwitchConfiguration [port=" + port + ", connectionAvailabilityCheckIntervalSec="
                + connectionAvailabilityCheckIntervalSec + ", switchBoards=" + switchBoards + ", lightMappings="
                + lightMappings + ", elvSwitchMappings=" + elvSwitchMappings + ", sceneMappings=" + sceneMappings
                + ", doorMappings=" + doorMappings + ", drapeMappings=" + drapeMappings + ", services=" + services
                + ", keyCardMappings=" + keyCardMappings + "]";
    }

    public static class SwitchBoards
    {

        List<Board> board = new ArrayList<Board>();

        public List<Board> getBoard()
        {
            return board;
        }

        public void setBoard(List<Board> board)
        {
            this.board = board;
        }

        @Override
        public String toString()
        {
            return "SwitchBoards [board=" + board + "]";
        }

    }

    public static class LightMappings
    {

        private List<Component> lights = new ArrayList<Component>();

        public List<Component> getLights()
        {
            return lights;
        }

        public void setLights(List<Component> lights)
        {
            this.lights = lights;
        }

        @Override
        public String toString()
        {
            return "LightMappings [lights=" + lights + "]";
        }

    }

    public static class ElvSwitchMappings
    {

        private List<ElvSwitch> elvSwitchs = new ArrayList<ElvSwitch>();

        public List<ElvSwitch> getElvSwitchs()
        {
            return elvSwitchs;
        }

        public void setElvSwitchs(List<ElvSwitch> elvSwitchs)
        {
            this.elvSwitchs = elvSwitchs;
        }

        @Override
        public String toString()
        {
            return "ElvSwitchMappings [elvSwitchs=" + elvSwitchs + "]";
        }

    }

    public static class Service
    {

        String id;

        String address;

        String boardId;

        String ignoreBellBlinkingCounter;

        String ignorebellBlinkingInillisec;

        public String getId()
        {
            return id;
        }

        public void setId(String id)
        {
            this.id = id;
        }

        public String getAddress()
        {
            return address;
        }

        public void setAddress(String address)
        {
            this.address = address;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public void setBoardId(String boardId)
        {
            this.boardId = boardId;
        }

        public String getIgnoreBellBlinkingCounter()
        {
            return ignoreBellBlinkingCounter;
        }

        public void setIgnoreBellBlinkingCounter(String ignoreBellBlinkingCounter)
        {
            this.ignoreBellBlinkingCounter = ignoreBellBlinkingCounter;
        }

        public String getIgnorebellBlinkingInillisec()
        {
            return ignorebellBlinkingInillisec;
        }

        public void setIgnorebellBlinkingInillisec(String ignorebellBlinkingInillisec)
        {
            this.ignorebellBlinkingInillisec = ignorebellBlinkingInillisec;
        }

        @Override
        public String toString()
        {
            return "Service [id=" + id + ", address=" + address + ", boardId=" + boardId
                    + ", ignoreBellBlinkingCounter=" + ignoreBellBlinkingCounter + ", ignorebellBlinkingInillisec="
                    + ignorebellBlinkingInillisec + "]";
        }

    }

    public static class ScenesMapping
    {

        private List<SSConfigScene> scenes = new ArrayList<SSConfigScene>();

        public List<SSConfigScene> getScenes()
        {
            return scenes;
        }

        public void setScenes(List<SSConfigScene> scenes)
        {
            this.scenes = scenes;
        }

        @Override
        public String toString()
        {
            return "ScenesMapping [scenes=" + scenes + "]";
        }

    }

    public static class DoorMappings
    {

        private int             lockInterValSec;

        private List<Component> doors = new ArrayList<Component>();

        public int getLockInterValSec()
        {
            return lockInterValSec;
        }

        public void setLockInterValSec(int lockInterValSec)
        {
            this.lockInterValSec = lockInterValSec;
        }

        public List<Component> getDoors()
        {
            return doors;
        }

        public void setDoors(List<Component> doors)
        {
            this.doors = doors;
        }

        @Override
        public String toString()
        {
            return "DoorMappings [lockInterValSec=" + lockInterValSec + ", doors=" + doors + "]";
        }

    }

    public static class SSConfigScene
    {

        private String          sceneId;

        private Integer         roomNo;

        private List<Operation> operations = new ArrayList<Operation>();

        public String getSceneId()
        {
            return sceneId;
        }

        public void setSceneId(String sceneId)
        {
            this.sceneId = sceneId;
        }

        public List<Operation> getOperations()
        {
            return operations;
        }

        public void setOperations(List<Operation> operations)
        {
            this.operations = operations;
        }

        public Integer getRoomNo()
        {
            return roomNo;
        }

        public void setRoomNo(Integer roomNo)
        {
            this.roomNo = roomNo;
        }

        @Override
        public String toString()
        {
            return "SSConfigScene [sceneId=" + sceneId + ", room=" + roomNo + ", operations=" + operations + "]";
        }

    }

    public static class Operation
    {

        private String id;

        private String instruction;

        private String dimingValue;

        public String getId()
        {
            return id;
        }

        public void setId(String id)
        {
            this.id = id;
        }

        public String getInstruction()
        {
            return instruction;
        }

        public void setInstruction(String instruction)
        {
            this.instruction = instruction;
        }

        public String getDimingValue()
        {
            return dimingValue;
        }

        public void setDimingValue(String dimingValue)
        {
            this.dimingValue = dimingValue;
        }

        @Override
        public String toString()
        {
            return "Operation [id=" + id + ", instruction=" + instruction + ", dimingValue=" + dimingValue + "]";
        }

    }

    public static class Board
    {

        String id;

        String ip;

        String port;

        String switchCount;

        String isDc;

        String isKeepAliveEnable = "false";

        String room;
        
        String name;

        public String getId()
        {
            return id;
        }

        public void setId(String id)
        {
            this.id = id;
        }

        public String getIp()
        {
            return ip;
        }

        public void setIp(String ip)
        {
            this.ip = ip;
        }

        public String getSwitchCount()
        {
            return switchCount;
        }

        public void setSwitchCount(String switchCount)
        {
            this.switchCount = switchCount;
        }

        public String getIsDc()
        {
            return isDc;
        }

        public void setIsDc(String isDc)
        {
            this.isDc = isDc;
        }

        public String getIsKeepAliveEnable()
        {
            return isKeepAliveEnable;
        }

        public void setIsKeepAliveEnable(String isKeepAliveEnable)
        {
            this.isKeepAliveEnable = isKeepAliveEnable;
        }

        public String getRoom()
        {
            return room;
        }

        public void setRoom(String room)
        {
            this.room = room;
        }

        public String getPort()
        {
            return port;
        }

        public void setPort(String port)
        {
            this.port = port;
        }
        
        

        public String getName()
        {
            return name;
        }

        public void setName(String name)
        {
            this.name = name;
        }

        @Override
        public String toString()
        {
            return "Board [id=" + id + ", ip=" + ip + ", port=" + port + ", switchCount=" + switchCount + ", isDc="
                    + isDc + ", isKeepAliveEnable=" + isKeepAliveEnable + ", room=" + room + ", name=" + name + "]";
        }

       

    }

    public static class Component
    {

        String id;

        String address;

        String boardId;

        public String getId()
        {
            return id;
        }

        public void setId(String id)
        {
            this.id = id;
        }

        public String getAddress()
        {
            return address;
        }

        public void setAddress(String address)
        {
            this.address = address;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public void setBoardId(String boardId)
        {
            this.boardId = boardId;
        }

        @Override
        public String toString()
        {
            return "Component [id=" + id + ", address=" + address + ", boardId=" + boardId + "]";
        }

    }

    public static class ElvSwitch
    {

        String id;

        String address;

        String boardId;

        String smartSwitchId;

        String componentType;

        public String getId()
        {
            return id;
        }

        public void setId(String id)
        {
            this.id = id;
        }

        public String getAddress()
        {
            return address;
        }

        public void setAddress(String address)
        {
            this.address = address;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public void setBoardId(String boardId)
        {
            this.boardId = boardId;
        }

        public String getSmartSwitchId()
        {
            return smartSwitchId;
        }

        public void setSmartSwitchId(String smartSwitchId)
        {
            this.smartSwitchId = smartSwitchId;
        }

        public String getComponentType()
        {
            return componentType;
        }

        public void setComponentType(String componentType)
        {
            this.componentType = componentType;
        }

        @Override
        public String toString()
        {
            return "ElvSwitch [id=" + id + ", address=" + address + ", boardId=" + boardId + ", smartSwitchId="
                    + smartSwitchId + ", componentType=" + componentType + "]";
        }

    }

    public static class DrapeMappings
    {

        private List<DrapeComponent> drapes = new ArrayList<DrapeComponent>();

        public List<DrapeComponent> getDrapes()
        {
            return drapes;
        }

        public void setDrapes(List<DrapeComponent> drapes)
        {
            this.drapes = drapes;
        }

        @Override
        public String toString()
        {
            return "DrapeMappings [drapes=" + drapes + "]";
        }

    }

    public static class DrapeComponent
    {

        String id;

        String openAddress;

        String closeAddress;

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

        @Override
        public String toString()
        {
            return "DrapeComponent [id=" + id + ", openAddress=" + openAddress + ", closeAddress=" + closeAddress
                    + ", boardId=" + boardId + "]";
        }

    }

    public static class KeyCardMapping
    {

        String        id;

        String        address;

        String        boardId;

        Integer       room;

        List<KeyCard> keyCards = new ArrayList<KeyCard>();

        public String getId()
        {
            return id;
        }

        public void setId(String id)
        {
            this.id = id;
        }

        public String getAddress()
        {
            return address;
        }

        public void setAddress(String address)
        {
            this.address = address;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public void setBoardId(String boardId)
        {
            this.boardId = boardId;
        }

        public List<KeyCard> getKeyCards()
        {
            return keyCards;
        }

        public void setKeyCards(List<KeyCard> keyCards)
        {
            this.keyCards = keyCards;
        }
        
        

        public Integer getRoom()
        {
            return room;
        }

        public void setRoom(Integer room)
        {
            this.room = room;
        }

        @Override
        public String toString()
        {
            return "KeyCardMapping [id=" + id + ", address=" + address + ", boardId=" + boardId + ", room=" + room
                    + ", keyCards=" + keyCards + "]";
        }

       

    }

    public static class KeyCard
    {

        String               operation;

        List<MultiOperation> multiOperations = new ArrayList<MultiOperation>();

        public String getOperation()
        {
            return operation;
        }

        public void setOperation(String operation)
        {
            this.operation = operation;
        }

        public List<MultiOperation> getMultiOperations()
        {
            return multiOperations;
        }

        public void setMultiOperations(List<MultiOperation> multiOperations)
        {
            this.multiOperations = multiOperations;
        }

        @Override
        public String toString()
        {
            return "KeyCard [operation=" + operation + ", multiOperations=" + multiOperations + "]";
        }

    }

    public static class MultiOperation
    {

        String multiOptId;

        public String getMultiOptId()
        {
            return multiOptId;
        }

        public void setMultiOptId(String multiOptId)
        {
            this.multiOptId = multiOptId;
        }

        @Override
        public String toString()
        {
            return "MultiOperation [multiOptId=" + multiOptId + "]";
        }

    }

    public static class RingerMapping
    {

        private List<Ringer> ringers = new ArrayList<Ringer>();

        public List<Ringer> getRingers()
        {
            return ringers;
        }

        public void setRingers(List<Ringer> ringers)
        {
            this.ringers = ringers;
        }

        @Override
        public String toString()
        {
            return "RingerMapping [ringers=" + ringers + "]";
        }

    }

    public static class Ringer
    {

        private String  Id;

        private String  stbId;

        private String  stbGuId;

        private String  boardId;

        private String  tvMuteCmd;

        private String  tvUnMuteCmd;

        private boolean pingEnabled;
        
        private String irBlasterComponentId;

        private Integer roomNo;

        public String getId()
        {
            return Id;
        }

        public List<String> getIrBlasterIds()
        {
            if (irBlasterComponentId != null)
            {
                return Arrays.asList(irBlasterComponentId.split(","));
            }
            return new ArrayList<String>(0);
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

        public Integer getRoomNo()
        {
            return roomNo;
        }

        public void setRoomNo(Integer roomNo)
        {
            this.roomNo = roomNo;
        }

        public void setId(String id)
        {
            Id = id;
        }

        public void setTvMuteCmd(String tvMuteCmd)
        {
            this.tvMuteCmd = tvMuteCmd;
        }

        public void setTvUnMuteCmd(String tvUnMuteCmd)
        {
            this.tvUnMuteCmd = tvUnMuteCmd;
        }

        public void setPingEnabled(boolean pingEnabled)
        {
            this.pingEnabled = pingEnabled;
        }

        public String getStbId()
        {
            return stbId;
        }

        public void setStbIp(String stbIp)
        {
            this.stbId = stbIp;
        }

        public String getBoardId()
        {
            return boardId;
        }

        public void setBoardId(String boardId)
        {
            this.boardId = boardId;
        }

        public String getStbGuId()
        {
            return stbGuId;
        }

        public void setStbGuId(String stbGuId)
        {
            this.stbGuId = stbGuId;
        }

        public void setStbId(String stbId)
        {
            this.stbId = stbId;
        }
        
        

        public String getIrBlasterComponentId()
        {
            return irBlasterComponentId;
        }

        public void setIrBlasterComponentId(String irBlasterComponentId)
        {
            this.irBlasterComponentId = irBlasterComponentId;
        }

        @Override
        public String toString()
        {
            return "Ringer [Id=" + Id + ", stbId=" + stbId + ", stbGuId=" + stbGuId + ", boardId=" + boardId
                    + ", tvMuteCmd=" + tvMuteCmd + ", tvUnMuteCmd=" + tvUnMuteCmd + ", pingEnabled=" + pingEnabled
                    + ", irBlasterComponentId=" + irBlasterComponentId + ", room=" + roomNo + "]";
        }

        

    }

}
