package com.msr.smartler.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.msr.smartler.core.beans.ReportableComponent;

public class ReportableComponentTypeWrapper 
{
	private String controllerIpAddress;
	
	private Map<String,ReportableComponentType> reportableCompTypeMap = new HashMap<>();
	
	public String getControllerIpAddress() 
	{
		return controllerIpAddress;
	}

	public void setControllerIpAddress(String controllerIpAddress) 
	{
		this.controllerIpAddress = controllerIpAddress;
	}

	public Map<String, ReportableComponentType> getReportableCompTypeMap() 
	{
		return reportableCompTypeMap;
	}

	public void setReportableCompTypeMap(Map<String, ReportableComponentType> reportableCompTypeMap) 
	{
		this.reportableCompTypeMap = reportableCompTypeMap;
	}

	public static class ReportableComponentType
	{
		private String typeName;
		
		private List<ReportableController> reportableControllers = new ArrayList<>();
		
		public String getTypeName() 
		{
			return typeName;
		}

		public void setTypeName(String typeName) 
		{
			this.typeName = typeName;
		}

		public List<ReportableController> getReportableControllers() 
		{
			return reportableControllers;
		}

		public void setReportableControllers(List<ReportableController> reportableControllers) 
		{
			this.reportableControllers = reportableControllers;
		}

		
	}
	
	public static class ReportableController
	{
		private String boardId; // Ip Address or Sl. port name of the board
		
		private String controllername; // Name of the logical Controoler e.g. "smart-switch-rms-controller"
		
		private boolean status;
		
		public ReportableController()
		{
			
		}

		public ReportableController(String controllername, String boardId)
		{
			this.controllername = controllername;
			this.boardId = boardId;
		}
		
		private List<ReportableComponent> reportableComponentList = new ArrayList<>();
		
		public String getBoardId() 
		{
			return boardId;
		}

		public void setBoardId(String boardId) 
		{
			this.boardId = boardId;
		}

		public String getControllername() 
		{
			return controllername;
		}

		public void setControllername(String controllername) 
		{
			this.controllername = controllername;
		}

		public List<ReportableComponent> getReportableComponentList() 
		{
			return reportableComponentList;
		}

		public void setReportableComponentList(List<ReportableComponent> reportableComponentList) 
		{
			this.reportableComponentList = reportableComponentList;
		}

		public boolean isStatus() {
			return status;
		}

		public void setStatus(boolean status) {
			this.status = status;
		}
	}
}
