package com.msr.smartler.alliances.knx;

import java.util.HashMap;
import java.util.Map;

public class KnxThermostatConfigBean
{
    private String               onOffAddress;

    private String               fanLowAddress;

    private String               fanMidAddress;

    private String               fanHighAddress;

    private String               fanInitialFeedBackAddress;

    private String               fanFeedBackAddress;

    private String               defaultFanSpeed;

    private String               tempAddress;

    private String               tempFeedBackAddress;

    private String               heatCoolAddress;

    private String               heatFeedbackAddress;

    private String               coolFeedbackAddress;

    private double               tempChangeStep;

    private String               fanSpeedLowValue;

    private String               fanSpeedMidValue;

    private String               fanSpeedHighValue;

    private Map<Integer, String> fanSpeedConstantMap = new HashMap<Integer, String>();

    public KnxThermostatConfigBean(KnxTcpConfiguration.Thermostat comp)
    {
        this.onOffAddress = comp.getOnOffAddress();
        this.fanLowAddress = comp.getFanLowAddress();
        this.fanMidAddress = comp.getFanMidAddress();
        this.fanHighAddress = comp.getFanHighAddress();
        this.fanInitialFeedBackAddress = comp.getFanInitialFeedBackAddress();
        this.fanFeedBackAddress = comp.getFanFeedBackAddress();
        this.defaultFanSpeed = comp.getDefaultFanSpeed();
        this.tempAddress = comp.getTempAddress();
        this.tempFeedBackAddress = comp.getTempFeedBackAddress();
        this.heatCoolAddress = comp.getHeatCoolAddress();
        this.heatFeedbackAddress = comp.getHeatFeedBackAddress();
        this.coolFeedbackAddress = comp.getCoolFeedBackAddress();
        this.tempChangeStep = Double.parseDouble(comp.getTempChangeStep());
        this.fanSpeedLowValue = comp.getFanSpeedLowValue();
        this.fanSpeedMidValue = comp.getFanSpeedMidValue();
        this.fanSpeedHighValue = comp.getFanSpeedHighValue();

    }

    public String getOnOffAddress()
    {
        return onOffAddress;
    }

    public String getFanLowAddress()
    {
        return fanLowAddress;
    }

    public String getFanMidAddress()
    {
        return fanMidAddress;
    }

    public String getFanHighAddress()
    {
        return fanHighAddress;
    }

    public String getFanInitialFeedBackAddress()
    {
        return fanInitialFeedBackAddress;
    }

    public String getFanFeedBackAddress()
    {
        return fanFeedBackAddress;
    }

    public String getDefaultFanSpeed()
    {
        return defaultFanSpeed;
    }

    public String getTempAddress()
    {
        return tempAddress;
    }

    public String getTempFeedBackAddress()
    {
        return tempFeedBackAddress;
    }

    public String getHeatCoolAddress()
    {
        return heatCoolAddress;
    }

    public String getHeatFeedbackAddress()
    {
        return heatFeedbackAddress;
    }

    public String getCoolFeedbackAddress()
    {
        return coolFeedbackAddress;
    }

    public double getTempChangeStep()
    {
        return tempChangeStep;
    }

    public String getFanSpeedLowValue()
    {

        return fanSpeedLowValue;
    }

    public String getFanSpeedMidValue()
    {
        return fanSpeedMidValue;
    }

    public String getFanSpeedHighValue()
    {
        return fanSpeedHighValue;
    }

    public Map<Integer, String> getFanSpeedConstantMap()
    {
        return fanSpeedConstantMap;
    }

}
