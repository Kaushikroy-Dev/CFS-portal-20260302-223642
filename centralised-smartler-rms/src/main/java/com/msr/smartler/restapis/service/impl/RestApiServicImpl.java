package com.msr.smartler.restapis.service.impl;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.core.RmsController;
import com.msr.smartler.core.beans.DisplayableStatusBean;
import com.msr.smartler.core.beans.SmartlerDynamicMenu;
import com.msr.smartler.core.beans.VoiceCommandConfig;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.utils.JaxbObjectFactory;
import com.msr.smartler.menu.MenuService;
import com.msr.smartler.restapis.service.RestApiService;

import jakarta.annotation.PostConstruct;

@Service
public class RestApiServicImpl implements RestApiService
{
    private static final Logger              log                  = LoggerFactory.getLogger(RestApiServicImpl.class);

    @Autowired
    private RmsControllerLookup              lookup;
    
    @Autowired
    MenuService 							 menuService;

    private String                           voiceCommandJsonString;

    private SmartlerDynamicMenu dynamicMenuConfig;
    
    private Map<String, String>              componentIdToNameMap = new HashMap<>();

    private final String                     MENU_XML             = "config-menu.xml";
    
    private final String                     VOICE_COMMAND_XML    = "config-voice-command.xml";

    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String                           CONFIG_FILE_LOCATION;
    
    @PostConstruct
    private void init()
    {
        cacheSmartlerDynamicMenuConfiguration();
        cacheVoiceCommandConfig();
    }
    
    private void cacheSmartlerDynamicMenuConfiguration()
    {
//        try
//        {
//            dynamicMenuConfig = JaxbObjectFactory.unmarshal(SmartlerDynamicMenu.class,
//                    new File(CONFIG_FILE_LOCATION+MENU_XML));
//
//            for(Room room: dynamicMenuConfig.getRooms().getRoomList())
//            {
//            	for (Menu areaMenu : room.getSmartlerDynamicMenu().getMenus().getMenuList())
//                {
//                    for (Menu roomMenu : areaMenu.getRoomMenus())
//                    {
//                        Component addComp = null;
//                        List<Component> removeComponents = new ArrayList<Component>();
//                        for (Component comp : roomMenu.getComponents())
//                        {
//                            if (StringUtils.equals(comp.getType(), ComponentType.IRBLASTER.getComponentType()))
//                            {
//                                String tempComponent = comp.getType();
//                                comp.setType(comp.getSubType());
//                                comp.setSubType(tempComponent);
//                            }
//
//                            if (StringUtils.equals(comp.getType(), ComponentType.CAMERA.getComponentType()))
//                            {
//                                String tempComponent = comp.getType();
//
//                                comp.setType(tempComponent);
//                                comp.setSubType(comp.getSubType());
//
//                                String cameraIp = comp.getCameraIp();
//                                if (cameraIp != null)
//                                {
//                                    comp.setCameraIp(cameraIp);
//                                }
//                                String userName = comp.getUserName();
//                                String password = comp.getPassword();
//                                comp.setUserName(userName);
//                                comp.setPassword(password);
//                            }
//
//                            if (comp.getMasterType() != null && !("none".equals(comp.getMasterType())))
//                            {
//
//                                if (comp.getMasterType().equals("combined"))
//                                {
//                                    Button onButton = new Button();
//                                    Button offButton = new Button();
//                                    onButton.setOpt("ON");
//                                    onButton.setId(comp.getId());
//
//                                    offButton.setOpt("OFF");
//                                    offButton.setId(comp.getId());
//
//                                    comp.setId("master");
//                                    comp.setName("Master");
//                                    comp.setMasterType(null);
//                                    comp.setOnButton(onButton);
//                                    comp.setOffButton(offButton);
//                                }
//                                else
//                                {
//                                    if (addComp == null)
//                                    {
//                                        addComp = new Component();
//                                        addComp.setMasterType(null);
//                                        addComp.setId("master");
//                                        addComp.setName("Master");
//                                        addComp.setType("LIGHT");
//                                    }
//                                    if (comp.getMasterType().equals("master-on"))
//                                    {
//                                        Button onButton = new Button();
//                                        onButton.setId(comp.getId());
//                                        onButton.setOpt(comp.getType());
//                                        addComp.setOnButton(onButton);
//                                    }
//                                    else
//                                    {
//                                        Button offButton = new Button();
//                                        offButton.setId(comp.getId());
//                                        offButton.setOpt(comp.getType());
//                                        addComp.setOffButton(offButton);
//                                    }
//
//                                    removeComponents.add(comp);
//                                }
//
//                            }
//                            else
//                            {
//                                if (StringUtils.equals(comp.getType(), ComponentType.MULTI_OPT.name())
//                                        || StringUtils.equals(comp.getType(), ComponentType.SCENE.name()))
//                                {
//                                    comp.setOpt(comp.getType());
//                                    comp.setType("MOOD");
//
//                                }
//                            }
//
//                            if (!comp.isVisible() && !removeComponents.contains(comp))
//                                removeComponents.add(comp);
//
//                        }
//                        List<Component> allComponents = roomMenu.getComponents();
//                        for (Component removeComp : removeComponents)
//                        {
//                            if (allComponents.contains(removeComp))
//                                allComponents.remove(removeComp);
//                        }
//
//                        if (addComp != null)
//                            allComponents.add(addComp);
//                        
//                        //caching id to name map
//                        for(Component compnent : allComponents)
//                        {
//                            componentIdToNameMap.put(compnent.getId(), compnent.getName());
//                        }
//
//                        roomMenu.setComponents(allComponents);
//
//                    }
//
//                    if (areaMenu.getComponents() != null)
//                    {
//                        // Need to change for common functionality under room menu
//                        // and area menu
//                        Component addAreaComp = null;
//                        List<Component> removeAreaComponents = new ArrayList<Component>();
//                        for (Component areaComp : areaMenu.getComponents())
//                        {
//                            if (StringUtils.equals(areaComp.getType(), ComponentType.IRBLASTER.getComponentType()))
//                            {
//                                String tempComponent = areaComp.getType();
//                                areaComp.setType(areaComp.getSubType());
//                                areaComp.setSubType(tempComponent);
//                            }
//
//                            if (StringUtils.equals(areaComp.getType(), ComponentType.CAMERA.getComponentType()))
//                            {
//                                String tempComponent = areaComp.getType();
//                                areaComp.setType(tempComponent);
//                                areaComp.setSubType(areaComp.getSubType());
//                            }
//                            if (areaComp.getMasterType() != null && !("none".equals(areaComp.getMasterType())))
//                            {
//
//                                if (areaComp.getMasterType().equals("combined"))
//                                {
//                                    Button onButton = new Button();
//                                    Button offButton = new Button();
//                                    onButton.setOpt("ON");
//                                    onButton.setId(areaComp.getId());
//
//                                    offButton.setOpt("OFF");
//                                    offButton.setId(areaComp.getId());
//
//                                    areaComp.setId("master");
//                                    areaComp.setName("Master");
//                                    areaComp.setMasterType(null);
//                                    areaComp.setOnButton(onButton);
//                                    areaComp.setOffButton(offButton);
//                                }
//                                else
//                                {
//                                    if (addAreaComp == null)
//                                    {
//                                        addAreaComp = new Component();
//                                        addAreaComp.setMasterType(null);
//                                        if (areaMenu.getType() == 2)
//                                        {
//                                            addAreaComp.setId("GLOBAL-MASTER");
//                                            addAreaComp.setType("GLOBAL-MASTER");
//                                            addAreaComp.setFeedbackDisabled(areaComp.getFeedbackDisabled());
//
//                                        }
//                                        else
//                                        {
//                                            addAreaComp.setId("master");
//                                            addAreaComp.setType("LIGHT");
//                                        }
//                                        addAreaComp.setName("Master");
//
//                                    }
//                                    if (areaComp.getMasterType().equals("master-on"))
//                                    {
//                                        Button onButton = new Button();
//                                        onButton.setId(areaComp.getId());
//                                        onButton.setOpt(areaComp.getType());
//                                        addAreaComp.setOnButton(onButton);
//                                    }
//                                    else
//                                    {
//                                        Button offButton = new Button();
//                                        offButton.setId(areaComp.getId());
//                                        offButton.setOpt(areaComp.getType());
//                                        addAreaComp.setOffButton(offButton);
//                                    }
//
//                                    removeAreaComponents.add(areaComp);
//                                }
//
//                            }
//                            else
//                            {
//                                if (StringUtils.equals(areaComp.getType(), ComponentType.MULTI_OPT.name())
//                                        || StringUtils.equals(areaComp.getType(), ComponentType.SCENE.name()))
//                                {
//                                    areaComp.setOpt(areaComp.getType());
//                                    areaComp.setType("MOOD");
//                                }
//                            }
//
//                            if (!areaComp.isVisible() && !removeAreaComponents.contains(areaComp))
//                                removeAreaComponents.add(areaComp);
//
//                        }
//                        List<Component> allAreaComponents = areaMenu.getComponents();
//                        for (Component removeComp : removeAreaComponents)
//                        {
//                            if (allAreaComponents.contains(removeComp))
//                                allAreaComponents.remove(removeComp);
//                        }
//
//                        if (addAreaComp != null)
//                            allAreaComponents.add(addAreaComp);
//                        
//                        //caching id to name map
//                        for(Component compnent : allAreaComponents)
//                        {
//                            componentIdToNameMap.put(compnent.getId(), compnent.getName());
//                        }
//                        
//                        areaMenu.setComponents(allAreaComponents);
//                    }
//
//                    int areaMenuCount = areaMenu.getRoomMenus().size();
//                    if (areaMenuCount == 1)
//                    {
//                        if (log.isDebugEnabled())
//                            log.debug("AreaMenuCount = " + areaMenuCount + " for areaMenu = " + areaMenu.getName());
//                        Menu dummyMenu = new Menu();
//                        areaMenu.getRoomMenus().add(dummyMenu);
//                    }
//
//                }
//            }
//            
//        }
//        catch (JSONException e)
//        {
//            log.error("cannot translate xml to json.........", e);
//        }
//        catch (MarshalUnmarshalException e)
//        {
//            log.error("Can't parse the xml file to json...", e);
//        }
    }
    
    private void cacheVoiceCommandConfig()
    {
        try
        {

            VoiceCommandConfig voiceCommandConfig = JaxbObjectFactory.unmarshal(VoiceCommandConfig.class,
                    new File(CONFIG_FILE_LOCATION+VOICE_COMMAND_XML));
            ObjectMapper objectMapper = new ObjectMapper();
            voiceCommandJsonString = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(voiceCommandConfig);

            if (log.isDebugEnabled())
            {
                log.debug("voiceCommandConfiguration after parsed to Json:::::: " + voiceCommandJsonString);
            }
        }
        catch (MarshalUnmarshalException | JsonProcessingException e)
        {
            log.error("Error while marshalling VoiceCommandConfig ", e);
        }
    }
    
//    @Override
//    public SmartlerDynamicMenuConfiguration getSmartlerDynamicMenuConfiguration()
//    {
//        return dynamicMenuConfig;
//    }
    
	@Override
	public SmartlerDynamicMenu getSmartlerDynamicMenuForRoom(Integer roomNumber) {

		return menuService.getMenuForRoom(roomNumber);
	}

	@Override
    public String getNameForId(String compId)
    {
        return componentIdToNameMap.get(compId);
    }
    
    @Override
    public String getVoiceCommandConfigString()
    {
        return voiceCommandJsonString;
    }
    
//    @Override
//    public List<DisplayableStatusBean> getMessageResponseBeans()
//    {
//        List<DisplayableStatusBean> retList = new ArrayList<>();
//        
//        Set<RmsController> activeControllers = lookup.getActiveControllerList();
//        log.debug("Active controllers : ");
//        if(!CollectionUtils.isEmpty(activeControllers))
//        {
//            for(RmsController activeController : activeControllers)
//            {
//                log.debug(activeController.getName());
//                List<DisplayableStatusBean> responseList = activeController.getMessageResponseBeans();
//                if(!CollectionUtils.isEmpty(responseList))
//                {
//                    log.debug("No of components found : {}",responseList.size());
//                    for(DisplayableStatusBean responseBean : responseList)
//                    {
//                        responseBean.setName(getNameForId(responseBean.getId()));
//                        retList.add(responseBean);
//                    }
//                }
//                else
//                {
//                    log.debug("No component found");
//                }
//            }
//        }
//        else
//        {
//            log.debug("No Active controllers found");
//        }
//        
//        return retList;
//    }

	@Override
	public List<DisplayableStatusBean> getMessageResponseBeansForRoom(Integer room) {
		List<DisplayableStatusBean> retList = new ArrayList<>();
        
        Set<RmsController> activeControllers = lookup.getActiveControllerList();
        log.debug("Active controllers : ");
        if(!CollectionUtils.isEmpty(activeControllers))
        {
            for(RmsController activeController : activeControllers)
            {
                log.debug(activeController.getName());
                Map<Integer, List<DisplayableStatusBean>> allDispalyStatus = activeController.getRoomWiseMessageResponseBeans();
                List<DisplayableStatusBean> responseList = allDispalyStatus.get(room);
                if(!CollectionUtils.isEmpty(responseList))
                {
                    log.debug("No of components found : {}",responseList.size());
                    for(DisplayableStatusBean responseBean : responseList)
                    {
                        responseBean.setName(getNameForId(responseBean.getId()));
                        retList.add(responseBean);
                    }
                }
                else
                {
                    log.debug("No component found");
                }
            }
        }
        else
        {
            log.debug("No Active controllers found");
        }
        
        return retList;
	}
    
    
}
