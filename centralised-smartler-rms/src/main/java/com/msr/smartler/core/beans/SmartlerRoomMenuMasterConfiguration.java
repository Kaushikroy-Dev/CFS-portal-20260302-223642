package com.msr.smartler.core.beans;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "smartler-rooms-menu")
@XmlAccessorType(XmlAccessType.FIELD)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SmartlerRoomMenuMasterConfiguration {

	@XmlElement(name = "rooms")
    private Rooms rooms;
	
	public Rooms getRooms() {
		return rooms;
	}

	public void setRooms(Rooms rooms) {
		this.rooms = rooms;
	}

	@XmlAccessorType(XmlAccessType.FIELD)
	public static class Rooms
	{
		@XmlElement(name = "room")
        @JsonProperty("room")
        private List<Room> roomList = new ArrayList<>();

		public List<Room> getRoomList() {
			return roomList;
		}

		public void setRoomList(List<Room> roomList) {
			this.roomList = roomList;
		}
	}
	
	@JsonIgnoreProperties("editable")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @XmlAccessorType(XmlAccessType.FIELD)
	public static class Room
	{
		@XmlAttribute(name = "name")
        String  name;
		
		@XmlElement(name = "smartler-dynamic-menu")
	    private SmartlerDynamicMenu smartlerDynamicMenu;

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public SmartlerDynamicMenu getSmartlerDynamicMenu() {
			return smartlerDynamicMenu;
		}

		public void setSmartlerDynamicMenu(SmartlerDynamicMenu smartlerDynamicMenu) {
			this.smartlerDynamicMenu = smartlerDynamicMenu;
		}
	}
	
	@XmlAccessorType(XmlAccessType.FIELD)
    public static class SmartlerDynamicMenu
    {
		@XmlAttribute(name = "no-voice-command")
	    boolean  noVoiceCommand;
	    
	    @XmlElement(name = "menus")
	    private Menus menus;

	    @XmlElementWrapper(name = "comp-feedback-guide")
	    @XmlElement(name = "comp")
	    List<Comp>    componetFeedbackGuide = new ArrayList<>();

	    public List<Comp> getComponetFeedbackGuide()
	    {
	        return componetFeedbackGuide;
	    }

	    public Menus getMenus()
	    {
	        return menus;
	    }

	    public void setMenus(Menus menus)
	    {
	        this.menus = menus;
	    }

	    public boolean isNoVoiceCommand()
	    {
	        return noVoiceCommand;
	    }
    }
	
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Menus
    {
        @XmlElement(name = "menu")
        @JsonProperty("menu")
        private List<Menu> menuList = new ArrayList<>();

        public List<Menu> getMenuList()
        {
            return menuList;
        }

        public void setMenuList(List<Menu> menuList)
        {
            this.menuList = menuList;
        }
    }

    @JsonIgnoreProperties("editable")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Menu
    {

        @XmlAttribute(name = "name")
        String  name;

        @XmlAttribute(name = "img")
        String  img;

        @XmlAttribute(name = "activity")
        String  activity;

        @XmlAttribute(name = "type")
        Integer type = 0;

        public Integer getType()
        {
            return type;
        }

        public void setType(Integer type)
        {
            this.type = type;
        }

        @XmlAttribute(name = "editable")
        boolean         editable   = true;

        @XmlElement(name = "menu")
        @JsonProperty("menu")
        List<Menu>      roomMenus  = new ArrayList<>();

        @XmlElement(name = "component")
        @JsonProperty("component")
        List<Component> components = new ArrayList<>();

        public String getName()
        {
            return name;
        }

        public void setName(String name)
        {
            this.name = name;
        }

        public String getImg()
        {
            return img;
        }

        public void setImg(String img)
        {
            this.img = img;
        }

        public String getActivity()
        {
            return activity;
        }

        public void setActivity(String activity)
        {
            this.activity = activity;
        }

        public boolean isEditable()
        {
            return editable;
        }

        public void setEditable(boolean editable)
        {
            this.editable = editable;
        }

        public List<Component> getComponents()
        {
            return components;
        }

        public void setComponents(List<Component> components)
        {
            this.components = components;
        }

        public List<Menu> getRoomMenus()
        {
            return this.roomMenus;
        }

        public void setRoomMenus(List<Menu> roomMenus)
        {
            this.roomMenus = roomMenus;
        }

    }


    @JsonIgnoreProperties({"visible"})                   // making provision for omitting multiple fields if required in future
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Component
    {

        @XmlAttribute(name="active-off")
        @JsonProperty("active-off")
        Boolean aciveOff;
        
        @XmlAttribute(name = "id")
        String  id;

        @XmlAttribute(name = "type")
        String  type;

        @XmlAttribute(name = "timeOfDay")
        String  timeOfDay;

        @XmlAttribute(name = "subType")
        String  subType;

        @XmlAttribute(name = "value")
        String  value;

        @XmlAttribute(name = "camera-ip")
        @JsonProperty("camera-ip")
        String  cameraIp;

        @XmlAttribute(name = "camera-id")
        @JsonProperty("camera-id")
        String  cameraId;

        @XmlAttribute(name = "name")
        String  name;

        @XmlAttribute(name = "username")
        String  userName;

        @XmlAttribute(name = "password")
        String  password;

        @XmlAttribute(name = "master-type")
        @JsonProperty("master-type")
        String  masterType;

        @XmlElement(name = "on-button")
        @JsonProperty("on-button")
        Button  onButton;

        @XmlElement(name = "off-button")
        @JsonProperty("off-button")
        Button  offButton;

        @XmlElement(name = "opt")
        String  opt;

        @XmlAttribute(name = "visible")
        boolean visible = true;

        @XmlAttribute(name = "ignore_bell")
        @JsonProperty("ignore_bell")
        Boolean ignoreBell;

        @XmlAttribute(name = "img")
        String  imageIcon;

        @XmlAttribute(name = "feedback-disable")
        @JsonProperty("feedback-disable")
        Boolean feedbackDisabled;
        
        @XmlAttribute(name = "fan-speed")
        @JsonProperty("fan-speed")
        String  fanSpeed;
        
        @XmlAttribute(name = "mode")
        @JsonProperty("mode")
        String  mode;
        
        @XmlAttribute(name = "full-camera-url")
        @JsonProperty("full-camera-url")
        Boolean fullCameraUrl;

        public String getId()
        {
            return id;
        }

        public void setId(String id)
        {
            this.id = id;
        }

        public String getType()
        {
            return type;
        }

        public void setType(String type)
        {
            this.type = type;
        }

        public String getTimeOfDay()
        {
            return timeOfDay;
        }

        public void setTimeOfDay(String timeOfDay)
        {
            this.timeOfDay = timeOfDay;
        }

        public String getSubType()
        {
            return subType;
        }

        public void setSubType(String subType)
        {
            this.subType = subType;
        }

        public String getValue()
        {
            return value;
        }

        public void setValue(String value)
        {
            this.value = value;
        }

        public String getCameraIp()
        {
            return cameraIp;
        }

        public void setCameraIp(String cameraIp)
        {
            this.cameraIp = cameraIp;
        }

        public String getName()
        {
            return name;
        }

        public void setName(String name)
        {
            this.name = name;
        }

        public String getMasterType()
        {
            return masterType;
        }

        public void setMasterType(String masterType)
        {
            this.masterType = masterType;
        }

        public Button getOnButton()
        {
            return onButton;
        }

        public void setOnButton(Button onButton)
        {
            this.onButton = onButton;
        }

        public Button getOffButton()
        {
            return offButton;
        }

        public void setOffButton(Button offButton)
        {
            this.offButton = offButton;
        }

        public String getOpt()
        {
            return opt;
        }

        public void setOpt(String opt)
        {
            this.opt = opt;
        }

        public boolean isVisible()
        {
            return visible;
        }

        public void setVisible(boolean visible)
        {
            this.visible = visible;
        }

        public String getUserName()
        {
            return userName;
        }

        public void setUserName(String userName)
        {
            this.userName = userName;
        }

        public String getPassword()
        {
            return password;
        }

        public void setPassword(String password)
        {
            this.password = password;
        }

        public String getCameraId()
        {
            return cameraId;
        }

        public void setCameraId(String cameraId)
        {
            this.cameraId = cameraId;
        }

        public String getImageIcon()
        {
            return imageIcon;
        }

        public void setImageIcon(String imageIcon)
        {
            this.imageIcon = imageIcon;
        }

        public String getFanSpeed()
        {
            return fanSpeed;
        }

        public void setFanSpeed(String fanSpeed)
        {
            this.fanSpeed = fanSpeed;
        }

        public String getMode()
        {
            return mode;
        }

        public void setMode(String mode)
        {
            this.mode = mode;
        }

        public Boolean getAciveOff()
        {
            return aciveOff;
        }

        public void setAciveOff(Boolean aciveOff)
        {
            this.aciveOff = aciveOff;
        }

        public Boolean getIgnoreBell()
        {
            return ignoreBell;
        }

        public void setIgnoreBell(Boolean ignoreBell)
        {
            this.ignoreBell = ignoreBell;
        }

        public Boolean getFeedbackDisabled()
        {
            return feedbackDisabled;
        }

        public void setFeedbackDisabled(Boolean feedbackDisabled)
        {
            this.feedbackDisabled = feedbackDisabled;
        }

        public Boolean getFullCameraUrl()
        {
            return fullCameraUrl;
        }

        public void setFullCameraUrl(Boolean fullCameraUrl)
        {
            this.fullCameraUrl = fullCameraUrl;
        }
        
        
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Button
    {
        @XmlAttribute(name = "id")
        String id;

        @XmlAttribute(name = "opt")
        String opt;

        public String getId()
        {
            return id;
        }

        public void setId(String id)
        {
            this.id = id;
        }

        public String getOpt()
        {
            return opt;
        }

        public void setOpt(String opt)
        {
            this.opt = opt;
        }

    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Comp
    {
        @XmlAttribute(name = "type")
        String     type;

        @XmlAttribute(name = "feedback-available")
        boolean    feedbackAvalable;

        @XmlAttribute(name = "item-wise-availability")
        boolean    itemWiseAvailability;

        @XmlElement(name = "item")
        List<Item> items = new ArrayList<>();

        public String getType()
        {
            return type;
        }

        public boolean isFeedbackAvalable()
        {
            return feedbackAvalable;
        }

        public boolean isItemWiseAvailability()
        {
            return itemWiseAvailability;
        }

        public List<Item> getItems()
        {
            return items;
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Item
    {
        @XmlAttribute(name = "id")
        String  id;

        @XmlAttribute(name = "feedback-available")
        boolean feedbackAvalable;

        public String getId()
        {
            return id;
        }

        public boolean isFeedbackAvalable()
        {
            return feedbackAvalable;
        }
    }
}
