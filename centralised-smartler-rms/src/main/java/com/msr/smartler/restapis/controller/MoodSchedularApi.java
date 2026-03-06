package com.msr.smartler.restapis.controller;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.msr.smartler.core.MoodSchedularInitaitor;
import com.msr.smartler.core.beans.ScheduleRequestMessageBean;
import com.msr.smartler.core.beans.SmartlerDynamicMenu;
import com.msr.smartler.core.beans.SmartlerDynamicMenu;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.utils.JaxbObjectFactory;
import com.msr.smartler.core.utils.JsonObjectFactory;
import com.msr.smartler.menu.MenuService;

@RestController
@RequestMapping("/smartler/rest")
public class MoodSchedularApi
{
    private Log                    log           = LogFactory.getLog(MoodSchedularApi.class);

    private final String           MENU_XML      = "config-menu.xml";

    private final static String    DUMMY         = "dummy";

    @Autowired
    private MoodSchedularInitaitor moodSchedular;
    
    @Autowired
    MenuService menuService;
    
    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String                 CONFIG_FILE_LOCATION;

    @RequestMapping(value = "/setMoodSchedular/{room}/{message}", method = RequestMethod.GET)
    public String setMoodSchedular(@PathVariable("room") Integer room, @PathVariable("message") String message)
    {
        log.info("schedular message : " + message);
        try
        {
            if (!StringUtils.isBlank(message))
            {
                ScheduleRequestMessageBean requestMessageBeanSchedularWrapper = JsonObjectFactory
                        .unmarshal(ScheduleRequestMessageBean.class, message);
                log.info("Objected Created:" + requestMessageBeanSchedularWrapper.getId());
                moodSchedular.setMoodSchedular(requestMessageBeanSchedularWrapper,room);
            }
        }
        catch (MarshalUnmarshalException e)
        {
            log.error("Unable to translate the json to object, caused by :", e);
        }
        return getFilteredMoods(room);
    }
    
    @RequestMapping(value = "{room}/moodStatus.json", method = RequestMethod.GET)
    public String getMoodStatus(@PathVariable("room") Integer room)
    {
        return getFilteredMoods(room);
    }

    private String getFilteredMoods(Integer smartlerRoom)
    {
        List<SmartlerDynamicMenu.Component> components = new ArrayList<SmartlerDynamicMenu.Component>();
        try
        {
            SmartlerDynamicMenu smartlerDynamicMenu = menuService.getMenuForRoom(smartlerRoom);
            
            for (SmartlerDynamicMenu.Menu area : smartlerDynamicMenu.getMenus().getMenuList())
            {
                if (area.getType() == 1)
                {
                    for (SmartlerDynamicMenu.Component component : area.getComponents())
                    {
                        if (StringUtils.isNotBlank(component.getTimeOfDay()))
                        {
                            SmartlerDynamicMenu.Component comp = new SmartlerDynamicMenu.Component();
                            comp.setId(component.getId());
                            comp.setTimeOfDay(component.getTimeOfDay());
                            components.add(comp);
                        }
                    }
                }
                else if (area.getType() == 0)
                {
                    for (SmartlerDynamicMenu.Menu room : area.getRoomMenus())
                    {
                        for (SmartlerDynamicMenu.Component component : room.getComponents())
                        {
                            if (StringUtils.isNotBlank(component.getTimeOfDay()))
                            {
                                SmartlerDynamicMenu.Component comp = new SmartlerDynamicMenu.Component();
                                comp.setId(component.getId());
                                comp.setTimeOfDay(component.getTimeOfDay());
                                components.add(comp);
                            }
                        }
                    }
                }
            }
            if (components.size() == 1)
            {
                SmartlerDynamicMenu.Component comp = new SmartlerDynamicMenu.Component();
                comp.setId(DUMMY);
                components.add(comp);
            }
            Gson gson = new Gson();
            return gson.toJson(components);
        }
        catch (Exception e)
        {
            log.error("Error in getFilteredMoods: " + e.getMessage());
            return null;
        }
    }
}
