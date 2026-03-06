package com.msr.smartler.core;

import java.util.List;
import java.util.Map;

import com.msr.smartler.core.appliances.Electrical;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.beans.DisplayableStatusBean;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.exceptions.ControllerInitializedException;
import com.msr.smartler.core.exceptions.OperationFailedException;
import com.msr.smartler.core.exceptions.RequestFailedException;
import com.msr.smartler.core.exceptions.StatusNotReadableException;

/**
 * class RmsController.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 16, 2016
 */

public interface RmsController
{
	
	public Electrical findElectricalInstanceForRoom(RequestMessageBean request, Integer hotelRoom) throws RequestFailedException;

    public Command findOperation(Electrical electrical, RequestMessageBean request) throws RequestFailedException;

    public void broadcastFeedbackForRoom(Integer room, String... electricalTypes) throws StatusNotReadableException, OperationFailedException;

    public void initialize() throws ControllerInitializedException;

    public void reload() throws ControllerInitializedException;
    
    public void dispose();

    public String getName();
    
    public Map<Integer, List<DisplayableStatusBean>> getRoomWiseMessageResponseBeans();
}