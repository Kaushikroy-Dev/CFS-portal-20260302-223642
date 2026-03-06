package com.msr.smartler.core;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.msr.smartler.core.appliances.AcWithHeating;
import com.msr.smartler.core.appliances.AcWithOperationalMode;
import com.msr.smartler.core.appliances.AcWithSwing;
import com.msr.smartler.core.appliances.AirCondition;
import com.msr.smartler.core.appliances.CeilingFan;
import com.msr.smartler.core.appliances.Door;
import com.msr.smartler.core.appliances.Drape;
import com.msr.smartler.core.appliances.Electrical;
import com.msr.smartler.core.appliances.Light;
import com.msr.smartler.core.appliances.SingleCommandAppliance;
import com.msr.smartler.core.appliances.StatePreserverElectrical;
import com.msr.smartler.core.appliances.StatefulElectrical;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.appliances.commands.PreservePreviousStateCommand;
import com.msr.smartler.core.appliances.commands.ResetToPrevStateCommand;
import com.msr.smartler.core.appliances.commands.SingleCommandExecutor;
import com.msr.smartler.core.appliances.commands.ac.AcFanSpeedCommand;
import com.msr.smartler.core.appliances.commands.ac.AcOffCommand;
import com.msr.smartler.core.appliances.commands.ac.AcOnCommand;
import com.msr.smartler.core.appliances.commands.ac.AcSetCoolingModeCommand;
import com.msr.smartler.core.appliances.commands.ac.AcSetHeatingModeCommand;
import com.msr.smartler.core.appliances.commands.ac.AcSetModeCommand;
import com.msr.smartler.core.appliances.commands.ac.AcSetTempCommand;
import com.msr.smartler.core.appliances.commands.ac.AcSwingOffCommand;
import com.msr.smartler.core.appliances.commands.ac.AcSwingOnCommand;
import com.msr.smartler.core.appliances.commands.ac.AcTempDecCommand;
import com.msr.smartler.core.appliances.commands.ac.AcTempIncCommand;
import com.msr.smartler.core.appliances.commands.ceilingfan.CeilingFanOffCommand;
import com.msr.smartler.core.appliances.commands.ceilingfan.CeilingFanOnCommand;
import com.msr.smartler.core.appliances.commands.ceilingfan.CeilingFanSetSpeedCommand;
import com.msr.smartler.core.appliances.commands.door.DoorLockCommand;
import com.msr.smartler.core.appliances.commands.door.DoorUnlockCommand;
import com.msr.smartler.core.appliances.commands.drape.DrapeCloseCommand;
import com.msr.smartler.core.appliances.commands.drape.DrapeOpenCommand;
import com.msr.smartler.core.appliances.commands.drape.DrapeStopCommand;
import com.msr.smartler.core.appliances.commands.light.LightDimmingCommand;
import com.msr.smartler.core.appliances.commands.light.LightOffCommand;
import com.msr.smartler.core.appliances.commands.light.LightOnCommand;
import com.msr.smartler.core.beans.DisplayableStatusBean;
import com.msr.smartler.core.beans.ReportableComponent;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.exceptions.RequestFailedException;

/**
 * class RmsControllerSupport.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 23, 2016
 */

public abstract class RmsControllerSupport implements RmsController, SmartlerReportingAgent
{
    @SuppressWarnings("unused")
    private static Log log = LogFactory.getLog(RmsControllerSupport.class);

    @Override
    public Command findOperation(Electrical electrical, RequestMessageBean request) throws RequestFailedException
    {
        String opt = null;

        if (request != null)
            opt = request.getOpt();

        if (electrical instanceof Light)
        {
            switch (opt)
            {
                case Light.OPT_ON:
                    return getLightOnCommand(electrical);
                case Light.OPT_OFF:
                    return getLightOffCommand(electrical);
                case Light.OPT_DIM:
                case Light.OPT_DIM_DOWN:
                case Light.OPT_DIM_UP:
                case Light.OPT_DIM_STOP:
                    return getLightDimmingCommand(electrical);
                // currently implementing Statefulness for Light only
                case StatefulElectrical.OPT_STATE:
                    if (electrical instanceof StatefulElectrical)
                    {
                        return getResetToPrevStateCommand((StatefulElectrical) electrical);
                    }
                    else
                    {
                        throw new RequestFailedException("Electrical " + electrical.getName() + " with ID "
                                + request.getId() + " is not suitable for stateful operation");
                    }
            }
        }
        else if (electrical instanceof Drape)
        {
            switch (opt)
            {
                case Drape.OPT_OPEN:
                    return getDrapeOpenCommand(electrical);
                case Drape.OPT_CLOSE:
                    return getDrapeCloseCommand(electrical);
                case Drape.OPT_STOP:
                    return getDrapeStopCommand(electrical);
            }
        }
        else if (electrical instanceof Door)
        {
            switch (opt)
            {
                case Door.OPT_UNLOCK:
                    return getDoorUnlockCommand(electrical);
                case Door.OPT_LOCK:
                    return getDoorLockCommand(electrical);
            }
        }

        else if (electrical instanceof CeilingFan)
        {
            switch (opt)
            {
                case CeilingFan.OPT_ON:
                    return getCeilingFanOnCommand(electrical);

                case CeilingFan.OPT_OFF:
                    return getCeilingFanOffCommand(electrical);

                case CeilingFan.OPT_SPEED_CONTROL:
                    return getCeilingFanSetSpeedCommand(electrical);
            }
        }

        else if (electrical instanceof AirCondition)
        {
            switch (opt)
            {
                case AirCondition.OPT_ON:
                    return getAcOnCommand(electrical);

                case AirCondition.OPT_OFF:
                    return getAcOffCommand(electrical);

                case AirCondition.OPT_INC_TEMP:
                    return getAcTempIncCommand(electrical);

                case AirCondition.OPT_DEC_TEMP:
                    return getAcTempDecCommand(electrical);

                case AirCondition.OPT_SET_TEMP:
                    return getAcTempSetCommand(electrical);

                case AirCondition.OPT_FAN_SPEED:
                    return getAcFanSpeedSetCommand(electrical);
                
                case AcWithHeating.OPT_HEATING:
                    return getAcSetHeatingModeCommand(electrical);
                
                case AcWithHeating.OPT_COOLING:
                    return getAcSetCoolingModeCommand(electrical);
               
                case StatefulElectrical.OPT_STATE:
                    if (electrical instanceof StatefulElectrical)
                    {
                        return getResetToPrevStateCommand((StatefulElectrical) electrical);
                    }
                    else
                    {
                        throw new RequestFailedException("Electrical " + electrical.getName() + " with ID "
                                + request.getId() + " is not suitable for stateful operation");
                    }
                case StatePreserverElectrical.OPT_PRESERVE:
                    if (electrical instanceof StatePreserverElectrical)
                    {
                        return getPreserveCurrentStateCommand((StatePreserverElectrical) electrical);
                    }
                    else
                    {
                        throw new RequestFailedException("Electrical " + electrical.getName() + " with ID "
                                + request.getId() + " is not suitable for state preserving operation");
                    }
                case AcWithOperationalMode.OPT_SET_MODE:
                    return getAcModeSetCommand(electrical);

                case AcWithSwing.OPT_SWING_ON:
                    return getAcSwingOnCommand(electrical);

                case AcWithSwing.OPT_SWING_OFF:
                    return getAcSwingOffCommand(electrical);

            }
        }

        else if (electrical instanceof SingleCommandAppliance)
        {
            return getSingleCommandExecutor(electrical);
        }

        throw new RequestFailedException(
                "Can't find operation for " + electrical.getName() + " Operation Name : " + opt);
    }

    private Command getSingleCommandExecutor(Electrical electrical)
    {
        return new SingleCommandExecutor((SingleCommandAppliance) electrical);
    }

    private Command getAcTempSetCommand(Electrical electrical)
    {
        return new AcSetTempCommand((AirCondition) electrical);
    }

    private Command getAcFanSpeedSetCommand(Electrical electrical)
    {
        return new AcFanSpeedCommand((AirCondition) electrical);
    }

    private Command getAcOnCommand(Electrical electrical)
    {
        return new AcOnCommand((AirCondition) electrical);
    }

    private Command getAcOffCommand(Electrical electrical)
    {
        return new AcOffCommand((AirCondition) electrical);
    }

    private Command getAcTempDecCommand(Electrical electrical)
    {
        return new AcTempDecCommand((AirCondition) electrical);
    }

    private Command getAcTempIncCommand(Electrical electrical)
    {
        return new AcTempIncCommand((AirCondition) electrical);
    }

    private Command getAcSetHeatingModeCommand(Electrical electrical)
    {
        return new AcSetHeatingModeCommand((AcWithHeating) electrical);
    }

    private Command getAcSetCoolingModeCommand(Electrical electrical)
    {
        return new AcSetCoolingModeCommand((AcWithHeating) electrical);
    }

    private Command getAcModeSetCommand(Electrical electrical)
    {
        return new AcSetModeCommand((AcWithOperationalMode) electrical);
    }

    private Command getAcSwingOnCommand(Electrical electrical)
    {
        return new AcSwingOnCommand((AcWithSwing) electrical);
    }

    private Command getAcSwingOffCommand(Electrical electrical)
    {
        return new AcSwingOffCommand((AcWithSwing) electrical);
    }

    protected LightOnCommand getLightOnCommand(Electrical electrical)
    {
        return new LightOnCommand((Light) electrical);
    }

    protected LightOffCommand getLightOffCommand(Electrical electrical)
    {
        return new LightOffCommand((Light) electrical);
    }

    protected LightDimmingCommand getLightDimmingCommand(Electrical electrical)
    {
        return new LightDimmingCommand((Light) electrical);
    }

    protected DrapeOpenCommand getDrapeOpenCommand(Electrical electrical)
    {
        return new DrapeOpenCommand((Drape) electrical);
    }

    protected DrapeCloseCommand getDrapeCloseCommand(Electrical electrical)
    {
        return new DrapeCloseCommand((Drape) electrical);
    }

    protected DrapeStopCommand getDrapeStopCommand(Electrical electrical)
    {
        return new DrapeStopCommand((Drape) electrical);
    }

    protected DoorUnlockCommand getDoorUnlockCommand(Electrical electrical)
    {
        return new DoorUnlockCommand((Door) electrical);
    }

    protected DoorLockCommand getDoorLockCommand(Electrical electrical)
    {
        return new DoorLockCommand((Door) electrical);
    }

    private Command getCeilingFanOffCommand(Electrical electrical)
    {
        return new CeilingFanOffCommand((CeilingFan) electrical);
    }

    private Command getCeilingFanSetSpeedCommand(Electrical electrical)
    {
        return new CeilingFanSetSpeedCommand((CeilingFan) electrical);
    }

    private Command getCeilingFanOnCommand(Electrical electrical)
    {
        return new CeilingFanOnCommand((CeilingFan) electrical);
    }

    protected ResetToPrevStateCommand getResetToPrevStateCommand(StatefulElectrical statefulElectrical)
    {
        return new ResetToPrevStateCommand(statefulElectrical);
    }

    protected PreservePreviousStateCommand getPreserveCurrentStateCommand(
            StatePreserverElectrical statePreserverElectrical)
    {
        return new PreservePreviousStateCommand(statePreserverElectrical);
    }
    
    @Override
    public Map<String, List<ReportableComponent>> getBoardWiseComponent(String electricalType)
    {
    	// actual implementation to be done in the respective Controller class
    	return new HashMap<>();
    }
    
    public String getControllerDisplayName()
    {
    	// in case any manipulation in display name is needed it is to be done in the respective Controller class
    	return getName();
    }
    
//    @Override
//    public List<DisplayableStatusBean> getMessageResponseBeans()
//    {
//        //actual implementation to be done in the respective controlers
//        return Collections.EMPTY_LIST;
//    }
}
