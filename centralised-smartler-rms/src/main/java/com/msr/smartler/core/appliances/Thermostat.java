package com.msr.smartler.core.appliances;

// As coolmaster already implemeted as Aircondition in KNX, so in KNX aircondition is implemented as thermostat
public interface Thermostat extends AirCondition
{
    public static final String NAME              = "THERMOSTAT";
}
