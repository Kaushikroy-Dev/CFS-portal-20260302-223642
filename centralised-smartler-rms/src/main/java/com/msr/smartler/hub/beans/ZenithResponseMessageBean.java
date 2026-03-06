package com.msr.smartler.hub.beans;

public class ZenithResponseMessageBean
{
    private String  comp;

    private String  id;

    private String  status;

    private String  val;

    private String  roomTemp;

    private String  actuatorValue;

    private Integer room;

    public ZenithResponseMessageBean()
    {
        super();
        // TODO Auto-generated constructor stub
    }

    public ZenithResponseMessageBean(String comp, String id, String status, String val, String roomTemp,
            String actuatorValue, Integer room)
    {
        super();
        this.comp = comp;
        this.id = id;
        this.status = status;
        this.val = val;
        this.roomTemp = roomTemp;
        this.actuatorValue = actuatorValue;
        this.room = room;
    }

    public String getComp()
    {
        return comp;
    }

    public void setComp(String comp)
    {
        this.comp = comp;
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getVal()
    {
        return val;
    }

    public void setVal(String val)
    {
        this.val = val;
    }

    public String getRoomTemp()
    {
        return roomTemp;
    }

    public void setRoomTemp(String roomTemp)
    {
        this.roomTemp = roomTemp;
    }

    public String getActuatorValue()
    {
        return actuatorValue;
    }

    public void setActuatorValue(String actuatorValue)
    {
        this.actuatorValue = actuatorValue;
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
        return "ZenithResponseMessageBean [comp=" + comp + ", id=" + id + ", status=" + status + ", val=" + val
                + ", roomTemp=" + roomTemp + ", actuatorValue=" + actuatorValue + ", room=" + room + "]";
    }

}
