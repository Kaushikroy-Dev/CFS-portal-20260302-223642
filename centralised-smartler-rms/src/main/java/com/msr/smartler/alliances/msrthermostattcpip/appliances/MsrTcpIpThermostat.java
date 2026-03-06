package com.msr.smartler.alliances.msrthermostattcpip.appliances;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.alliances.msrthermostattcpip.MsrThermostatTcpIpConfigBean;
import com.msr.smartler.alliances.msrthermostattcpip.services.MsrThermostatTcpIpController;
import com.msr.smartler.core.appliances.AcWithOperationalMode;
import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.appliances.StatePreserverElectrical;
import com.msr.smartler.core.appliances.StatefulElectrical;
import com.msr.smartler.core.beans.AcStatusBean;
import com.msr.smartler.core.beans.MsrAcStatusBean;
import com.msr.smartler.core.beans.PreservableAcStatusBean;
import com.msr.smartler.core.exceptions.OperationFailedException;

public class MsrTcpIpThermostat implements AirCondition, StatefulElectrical, StatePreserverElectrical, AcWithOperationalMode
{
    private final double                 MAX_PERMITTED_AC_TEMP = 32;

    private final double                 MIN_PERMITTED_AC_TEMP = 18;

    private Log                          log                   = LogFactory.getLog(MsrTcpIpThermostat.class);

    private String                       minTempBoundary;

    private String                       maxTempBoundary;

    private MsrThermostatTcpIpController controller;

    private MsrThermostatTcpIpConfigBean thermostatTcpIpConfigBean;

    private FanSpeed                     fanSpeed;

    private double                       setTempValue;

    private MsrAcStatusBean                 statusBean;

    public MsrTcpIpThermostat(MsrThermostatTcpIpController controller, MsrThermostatTcpIpConfigBean config)
    {
        this.controller = controller;
        this.thermostatTcpIpConfigBean = config;
    }

    public MsrTcpIpThermostat(MsrThermostatTcpIpController controller, MsrThermostatTcpIpConfigBean config,
            FanSpeed fanSpeed)
    {
        this.controller = controller;
        this.thermostatTcpIpConfigBean = config;
        this.fanSpeed = fanSpeed;
    }

    public MsrTcpIpThermostat(MsrThermostatTcpIpController controller, MsrThermostatTcpIpConfigBean config,
            MsrAcStatusBean statusBean)
    {
        this.controller = controller;
        this.thermostatTcpIpConfigBean = config;
        this.statusBean = statusBean;
        this.minTempBoundary = config.getMinTemp();
        this.maxTempBoundary = config.getMaxTemp();
        this.setTempValue = getAcTemperatureWithLimit(statusBean.getTemperature());
        statusBean.setTemperature(setTempValue);
    }

    @Override
    public String getName()
    {
        return NAME;
    }

    @Override
    public void on(Integer room) throws OperationFailedException
    {
        String thermostatAddress = thermostatTcpIpConfigBean.getAddress();
        String formattedNumericFanSpeed = getFormattedNumericFanSpeed(String.valueOf(fanSpeed));
        if (StringUtils.equals(formattedNumericFanSpeed, "00"))
        {
            formattedNumericFanSpeed = "01"; // Default start at low
        }

        String formattedThermostatAddress = String.format("%02d", Integer.parseInt(thermostatAddress));

        String command = "[" + formattedThermostatAddress + "-TC-" + "F" + "-" + formattedNumericFanSpeed + "]"; //[01-TC-F-01]

        log.debug("MsrTcpipThermostat ON command is going to write : " + command + " room=" + room);

        controller.writeData(command, thermostatTcpIpConfigBean.getBoardId());

    }

    @Override
    public void off(Integer room) throws OperationFailedException
    {
        String thermostatAddress = thermostatTcpIpConfigBean.getAddress();
        String formattedNumericFanSpeed = "00";

        String formattedThermostatAddress = String.format("%02d", Integer.parseInt(thermostatAddress));

        String command = "[" + formattedThermostatAddress + "-TC-" + "F" + "-" + formattedNumericFanSpeed + "]"; //[01-TC-F-00]
        log.debug("MsrTcpipThermostat OFF command is going to write : " + command + " room=" + room);

        controller.writeData(command, thermostatTcpIpConfigBean.getBoardId());
    }

    @Override
    public void setTemperature(Integer room) throws OperationFailedException
    {
        String thermostatAddress = thermostatTcpIpConfigBean.getAddress();

        String formattedTemValue = getFormattedTempValueForCommand(setTempValue);

        String formattedThermostatAddress = String.format("%02d", Integer.parseInt(thermostatAddress));

        String command = "[" + formattedThermostatAddress + "-TC-" + "T" + "-" + formattedTemValue + "]"; //[01-TC-T-20]

        log.debug("MsrTcpipThermostat set temp command is going to write : " + command + " room=" + room);
        controller.writeData(command, thermostatTcpIpConfigBean.getBoardId());

    }

    @Override
    public void incTemperature(Integer room) throws OperationFailedException
    {
        String thermostatAddress = thermostatTcpIpConfigBean.getAddress();

        double step = StringUtils.isBlank(thermostatTcpIpConfigBean.getStep()) ? 1d
                : Double.parseDouble(thermostatTcpIpConfigBean.getStep());

        log.debug("MsrTcpIpThermostat -> step = " + step);

        double increasedTemp = getAcTemperatureWithLimit(setTempValue + step);

        String formattedTempValue = getFormattedTempValueForCommand(increasedTemp);

        String formattedThermostatAddress = String.format("%02d", Integer.parseInt(thermostatAddress));

        String command = "[" + formattedThermostatAddress + "-TC-" + "T" + "-" + formattedTempValue + "]";
        statusBean.setTemperature(new Double(setTempValue));
        log.debug("MsrTcpipThermostat incTemperature command is going to write : " + command + " room=" + room);
        controller.writeData(command, thermostatTcpIpConfigBean.getBoardId());

    }

    @Override
    public void decTemperature(Integer room) throws OperationFailedException
    {
        String thermostatAddress = thermostatTcpIpConfigBean.getAddress();

        double step = StringUtils.isBlank(thermostatTcpIpConfigBean.getStep()) ? 1d
                : Double.parseDouble(thermostatTcpIpConfigBean.getStep());

        log.debug("MsrTcpIpThermostat -> step = " + step);

        double reducedTemp = getAcTemperatureWithLimit(setTempValue - step);

        String formattedTemValue = getFormattedTempValueForCommand(reducedTemp);

        String formattedThermostatAddress = String.format("%02d", Integer.parseInt(thermostatAddress));

        String command = "[" + formattedThermostatAddress + "-TC-" + "T" + "-" + formattedTemValue + "]";
        statusBean.setTemperature(new Double(setTempValue));
        log.debug("MsrTcpipThermostat decTemperature command is going to write : " + command + " room=" + room);
        controller.writeData(command, thermostatTcpIpConfigBean.getBoardId());

    }

    @Override
    public void setDefaultTemperature(Integer room) throws OperationFailedException
    {
        // nothing to do ignore

    }

    @Override
    public void setFanSpeed(Integer room) throws OperationFailedException
    {
        String thermostatAddress = thermostatTcpIpConfigBean.getAddress();
        String formattedNumericFanSpeed = getFormattedNumericFanSpeed(String.valueOf(fanSpeed));
        String formattedThermostatAddress = String.format("%02d", Integer.parseInt(thermostatAddress));

        if (fanSpeed == null)
        {
            throw new OperationFailedException("Speed Type Not Specify");
        }
        else
        {
            String command = "[" + formattedThermostatAddress + "-TC-" + "F" + "-" + formattedNumericFanSpeed + "]";

            log.debug("MsrTcpipThermostat set fanspeed command is going to write : " + command + " room=" + room);
            controller.writeData(command, thermostatTcpIpConfigBean.getBoardId());
        }

    }

    private double getAcTemperatureWithLimit(double targetTemp)
    {
        double retVal = 0;

        double minLimit = minTempBoundary != null ? Double.parseDouble(minTempBoundary) : MIN_PERMITTED_AC_TEMP;
        double maxLimit = maxTempBoundary != null ? Double.parseDouble(maxTempBoundary) : MAX_PERMITTED_AC_TEMP;

        if (targetTemp > maxLimit)
        {
            retVal = maxLimit;
        }
        else if (targetTemp < minLimit)
        {
            retVal = minLimit;
        }
        else
        {
            retVal = targetTemp;
        }

        return retVal;
    }

    private String getFormattedNumericFanSpeed(String readableStatus)
    {
        switch (readableStatus)
        {
            case AcStatusBean.FAN_OFF:
                return "00";

            case AcStatusBean.FAN_LOW:
                return "01";

            case AcStatusBean.FAN_MID:
                return "02";

            case AcStatusBean.FAN_HIGH:
                return "03";
        }
        return "00";
    }

    // we need to send double value to 2 digit string and temp will be always between 18 and 32
    private String getFormattedTempValueForCommand(double temp)
    {
        String tmpValAsString = String.valueOf(temp);
        return tmpValAsString;

        //want to process temperature with decimal value
        //return StringUtils.substringBefore(tmpValAsString, ".");
    }

    @Override
    public void preserveCurrentState(Integer room) throws OperationFailedException
    {
        if (statusBean != null)
        {
            ((PreservableAcStatusBean) statusBean).setPrevStatus(statusBean.getStatus());
            ((PreservableAcStatusBean) statusBean).setPrevStatusFan(statusBean.getStatusFan());
            ((PreservableAcStatusBean) statusBean).setPrevTemperature(statusBean.getTemperature());

            log.debug("After saving prev state => previous status : "
                    + ((PreservableAcStatusBean) statusBean).getPrevStatus() + " # prev Fan status : "
                    + ((PreservableAcStatusBean) statusBean).getPrevStatusFan() + " # prev temp : "
                    + ((PreservableAcStatusBean) statusBean).getPrevTemperature());
        }
        else
        {
            throw new OperationFailedException("No current status is available to preserve room=" + room);
        }

    }

    @Override
    public void resetToPrevState(Integer room) throws OperationFailedException
    {
        if (statusBean != null)
        {
            String prevStatus = ((PreservableAcStatusBean) statusBean).getPrevStatus();
            if (prevStatus != null)
            {
                log.debug("Before retrieving prev state => previous status : "
                        + ((PreservableAcStatusBean) statusBean).getPrevStatus() + " # prev Fan status : "
                        + ((PreservableAcStatusBean) statusBean).getPrevStatusFan() + " # prev temp : "
                        + ((PreservableAcStatusBean) statusBean).getPrevTemperature() + " room=" + room);

                this.setTempValue = ((PreservableAcStatusBean) statusBean).getPrevTemperature();

                String strFanSpeed = ((PreservableAcStatusBean) statusBean).getPrevStatusFan();
                this.fanSpeed = FanSpeed.valueOf(strFanSpeed);

                statusBean.setStatusFan(strFanSpeed);

                if (prevStatus.equals(AirCondition.OPT_ON))
                {
                    statusBean.setOn(setTempValue);
                }
                else
                {
                    statusBean.setOff();
                }
            }
            else
            {
                log.info("No previous state found. So setting value to current state..." + " room=" + room);
            }

            if (AirCondition.OPT_ON.equals(statusBean.getStatus()))
            {
                on(room);
            }
            else
            {
                off(room);
            }
            setTemperature(room);
        }
        else
        {
            throw new OperationFailedException("No current status is available to set");
        }

    }
    
    @Override
    public void setMode(Integer room) throws OperationFailedException
    {
        String thermostatAddress = thermostatTcpIpConfigBean.getAddress();

        //        String formattedTemValue = getFormattedTempValueForCommand(setTempValue);

        String formattedThermostatAddress = String.format("%02d", Integer.parseInt(thermostatAddress));

        String command = "[" + formattedThermostatAddress + "-TC-" + "M" + "-" + statusBean.getTempMode().getValue() + "]"; //[01-TC-T-20]
        log.debug("MsrTcpipThermostat set mode command is going to write : " + command + " room=" + room);
        controller.writeData(command, thermostatTcpIpConfigBean.getBoardId());

    }
}
