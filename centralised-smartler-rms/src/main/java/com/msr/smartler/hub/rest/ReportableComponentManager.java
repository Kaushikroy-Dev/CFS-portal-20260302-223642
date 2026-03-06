package com.msr.smartler.hub.rest;

import static com.msr.smartler.core.ApplicationComponentFinder.getApplicationContext;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.core.ReportableComponentTypeWrapper;
import com.msr.smartler.core.ReportableComponentTypeWrapper.ReportableComponentType;
import com.msr.smartler.core.ReportableComponentTypeWrapper.ReportableController;
import com.msr.smartler.core.SmartlerReportingAgent;
import com.msr.smartler.core.beans.ReportableComponent;
import com.msr.smartler.core.beans.SmartlerDynamicMenu;
import com.msr.smartler.core.beans.SmartlerDynamicMenu.Component;
import com.msr.smartler.core.beans.SmartlerDynamicMenu.Menu;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.utils.JaxbObjectFactory;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;

@Service
public class ReportableComponentManager 
{
    private static Log   log 					= LogFactory.getLog(ReportableComponentManager.class);
    
    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String                              CONFIG_FILE_LOCATION;
    
    private String MENU_XML_PATH                = "config-menu.xml";

	@Autowired
    private RmsControllerLookup      lookup;
	
	public ReportableComponentTypeWrapper getReportableComponentSet()
	{
		Map<String,ReportableComponentType> typeWiseReportableComponentTypeMap = new HashMap<>();

		Map<String,Set<String>>	reportingControllerCompMap = lookup.getReportingControllerCompMap();
		
        for (String controllerName : reportingControllerCompMap.keySet())
        {
            SmartlerReportingAgent controller = (SmartlerReportingAgent) getApplicationContext().getBean(controllerName);
            Set<String> electricalTypeSet = reportingControllerCompMap.get(controllerName);
            for(String electricalType : electricalTypeSet)
            {
            	Map<String, List<ReportableComponent>> boardWiseComponent = controller.getBoardWiseComponent(electricalType);
            	
            	for(String boardId : boardWiseComponent.keySet())
            	{
            		List<ReportableComponent> reportableComponentList = boardWiseComponent.get(boardId);
            		populateNameForComponents(reportableComponentList);
            		
	            	ReportableComponentType reportableComponentType = typeWiseReportableComponentTypeMap.get(electricalType);
	            	
	            	if(reportableComponentType == null)
	            	{
	            		reportableComponentType = new ReportableComponentType();
	            		typeWiseReportableComponentTypeMap.put(electricalType, reportableComponentType);	            		
	            		reportableComponentType.setTypeName(electricalType);
	            	}	            	
	            	ReportableController reportableController = new ReportableController(controller.getControllerDisplayName(), boardId);
	            	reportableController.setReportableComponentList(reportableComponentList);
	            	
	            	reportableComponentType.getReportableControllers().add(reportableController);	            	
            	}
            }
        }
        
		ReportableComponentTypeWrapper retObj = null;
		
		if(!CollectionUtils.isEmpty(typeWiseReportableComponentTypeMap))
		{
			String controllerIpAddress = SmartlerPropertiesManager.getSmartlerIp();
			retObj = new ReportableComponentTypeWrapper();
			retObj.setControllerIpAddress(controllerIpAddress);
			retObj.setReportableCompTypeMap(typeWiseReportableComponentTypeMap);
		}
        
		return retObj;
	}
	
	@Deprecated
	private void populateNameForComponents(List<ReportableComponent> reportableComponentList)
	{
//		SmartlerDynamicMenuConfiguration dynamicMenuConfig = null;
//        try
//        {
//			  //TODO make it room specific
//            dynamicMenuConfig = JaxbObjectFactory.unmarshal(SmartlerDynamicMenuConfiguration.class,
//                    new File(CONFIG_FILE_LOCATION + MENU_XML_PATH));
//
//            List<Menu> menuList = dynamicMenuConfig.getMenus().getMenuList();
//            
//            for(ReportableComponent reportableComponent : reportableComponentList)
//            {
//            	setNameForComponent(reportableComponent, menuList);
//            }
//        }
//        catch (MarshalUnmarshalException e)
//        {
//            log.error("Can't parse the xml file " + MENU_XML_PATH + "...", e);
//        }
	}
	
	private void setNameForComponent(ReportableComponent reportableComponent, List<Menu> menuList)
	{
		String repCompId = reportableComponent.getId();
		for(Menu menu : menuList)
		{
			List<Component> menuCompList = menu.getComponents();
			for(Component menuComp : menuCompList)
			{
				if(repCompId.equals(menuComp.getId()))
				{
					reportableComponent.setName(menuComp.getName());
					return;
				}
			}
			if(!CollectionUtils.isEmpty(menu.getRoomMenus()))
			{
				setNameForComponent(reportableComponent, menu.getRoomMenus());
			}
		}
	}
}
