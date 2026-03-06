package com.msr.smartler.core.beans;

import com.msr.smartler.core.appliances.AirCondition;

/**
 * class AcStatusBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 19, 2016
 */

public class AcStatusBean
{
    public static final String FAN_OFF              = "OFF";

    public static final String FAN_LOW              = "LOW";

    public static final String FAN_MID              = "MID";

    public static final String FAN_HIGH             = "HIGH";

    public static final String TEMP_UNIT_CELSIUS    = "C";

    public static final String TEMP_UNIT_FAHRENHEIT = "F";

    private String             status               = AirCondition.OPT_OFF;

    private String             statusFan            = FAN_OFF;

    private String             temperatureUnit      = TEMP_UNIT_CELSIUS;

    private Double             temperature          = 0d;
    
    private Double             roomTemperature      = 0d;

    public String getStatus()
    {
        return status;
    }

    public void setOn(Double value)
    {
        this.status = AirCondition.OPT_ON;
        temperature = value;
    }

    public void setOn()
    {
        this.status = AirCondition.OPT_ON;
    }

    public void setOff()
    {
        this.status = AirCondition.OPT_OFF;
        this.statusFan = FAN_OFF;
    }

    public void setError()
    {
        this.status = "ERROR";
    }

    public Double getTemperature()
    {
        return temperature;
    }

    public void setTemperature(Double temperature)
    {
        this.temperature = temperature;
    }

    public String getStatusFan()
    {
        return statusFan;
    }

    public void setStatusFan(String statusFan)
    {
        this.statusFan = statusFan;
        this.status = AirCondition.OPT_ON;
    }

    public String getTemperatureUnit()
    {
        return temperatureUnit;
    }

    public void setTemperatureUnit(String temperatureUnit)
    {
        this.temperatureUnit = temperatureUnit;
    }

    public Double getRoomTemperature()
    {
        return roomTemperature;
    }

    public void setRoomTemperature(Double roomTemperature)
    {
        this.roomTemperature = roomTemperature;
    }

	public String getFormattedTemp()
    {
        //If else commented because in Honeywell AC if fan status going off temp need to show
//        if (getStatus().equals("OFF"))
//        {
//            return "";
//        }
//        else
//        {
//           return  getTemperature() + "\u00B0 " + getTemperatureUnit();
//        }
        
        return  String.format("%.1f", getTemperature()) + "\u00B0 " + getTemperatureUnit();
    }

	public String getFormattedRoomTemp()
    {
        return  String.format("%.1f", getRoomTemperature()) + "\u00B0 " + getTemperatureUnit();
    }
}
