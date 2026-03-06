package com.msr.smartler.log;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.msr.smartler.core.CommandSource;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.beans.SmartlerDynamicMenu;
import com.msr.smartler.core.beans.SmartlerDynamicMenu.Menu;
import com.msr.smartler.menu.impl.MenuServiceImpl;

import jakarta.annotation.PostConstruct;

@Component
public class ActivityLogger
{
    private static Log                              log                = LogFactory.getLog(ActivityLogger.class);

    Map<String, String>                             menuIdWiseName     = new HashMap<>();

    private final Map<Integer, Map<String, String>> roomMenuIdWiseName = new HashMap<>();

    @Autowired
    private MenuServiceImpl                         menuServiceImpl;

    @PostConstruct
    public void init()
    {
        new Thread()
        {

            @Override
            public void run()
            {
                while (!cacheMenuNames());
            }

            private boolean cacheMenuNames()
            {
                try
                {
                    try
                    {
                        Thread.sleep(10000L);
                    }
                    catch (InterruptedException ignore)
                    {
                    }

                    //  String url = "http://" + getSmartlerIp() + ":8002/smartler/rest/dynamic-menu.json";
                    //  SmartlerDynamicMenu smartlerMenu = new RestTemplate().getForObject(url, SmartlerDynamicMenu.class);

                    Map<Integer, SmartlerDynamicMenu> roomMenus = menuServiceImpl.getRoomMenus();

                    roomMenus.entrySet().stream().forEach(entry -> {
                        Integer roomNumber = entry.getKey();
                        SmartlerDynamicMenu smartlerDynamicMenu = entry.getValue();
                        for (Menu menu : smartlerDynamicMenu.getMenus().getMenuList())
                        {
                            for (com.msr.smartler.core.beans.SmartlerDynamicMenu.Component comp : menu.getComponents())
                            {
                                menuIdWiseName.put(comp.getId(), comp.getName());
                            }

                            for (Menu roomMenu : menu.getRoomMenus())
                            {
                                for (com.msr.smartler.core.beans.SmartlerDynamicMenu.Component comp : roomMenu
                                        .getComponents())
                                {
                                    menuIdWiseName.put(comp.getId(), comp.getName());
                                }
                            }
                        }

                        roomMenuIdWiseName.put(roomNumber, menuIdWiseName);
                    });

                    //TODO BELOW Line Commented. Need to make it room specfic
                    //                    for (Menu menu : smartlerMenu.getMenus().getMenuList())
                    //                    {
                    //                        for (com.msr.smartler.core.beans.SmartlerDynamicMenuConfiguration.Component comp : menu.getComponents())
                    //                        {
                    //                            menuIdWiseName.put(comp.getId(), comp.getName());
                    //                        }
                    //
                    //                        for (Menu roomMenu : menu.getRoomMenus())
                    //                        {
                    //                            for (com.msr.smartler.core.beans.SmartlerDynamicMenuConfiguration.Component comp : roomMenu.getComponents())
                    //                            {
                    //                                menuIdWiseName.put(comp.getId(), comp.getName());
                    //                            }
                    //                        }
                    //                    }
                    return true;
                }
                catch (Exception e)
                {
                    log.error(e.getMessage());
                    return false;
                }
            }

        }.start();

    }

    public void printLog(RequestMessageBean bean, CommandSource src, Integer roomNumber)
    {
        // 2019-03-20 05:40:37,863 INFO room:1101, src:LOCAL, comp:LIGHT, opt:ON, id:11, name:Shower
        try
        {
            if ("SERVICE".equals(bean.getComp()) || "VALLAY-SERVICE".equals(bean.getComp()))
            {
                log.info("room:" + getVal(String.valueOf(roomNumber)) + ", src:" + src.getName() + ", comp:" + getVal(bean.getId()) + ", opt:" + bean.getOpt() + ", id:" + getVal(bean.getId()) + ", name:"+ getName(roomNumber, bean.getId()));
            }
            else if ("SCENE".equals(bean.getComp()) || "MULTI_OPT".equals(bean.getComp()))
            {
                log.info("room:" + getVal(String.valueOf(roomNumber)) + ", src:" + src.getName() + ", comp:" + "MOOD" + ", opt:" + bean.getOpt() + ", id:" + getVal(bean.getId()) + ", name:" + getName(roomNumber, bean.getId()));
            }
            else if ("IR_BLASTER".equals(bean.getComp()) && ("TV_RINGER_VOL_MUTE".equals(bean.getOpt()) || "TV_RINGER_VOL_UNMUTE".equals(bean.getOpt())))
            {
                log.info("room:" + getVal(String.valueOf(roomNumber)) + ", src:" + src.getName() + ", comp:" + "RINGER" + ", opt:" + bean.getOpt() + ", id:" + getVal(bean.getId()) + ", name:" + getName(roomNumber, bean.getId()));
            }
            else
            {
                log.info("room:" + getVal(String.valueOf(roomNumber)) + ", src:" + src.getName() + ", comp:"+ bean.getComp() + ", opt:" + bean.getOpt() + ", id:" + getVal(bean.getId()) + ", name:"+ getName(roomNumber, bean.getId()));
            }
        }
        catch (Exception ignore)
        {
        }
    }

    private String getName(Integer roomNumber, String id) //param --roomN
    {
        if (StringUtils.isEmpty(id))
        {
            return StringUtils.EMPTY;
        }
        //first extract the menuid wise name based on the room number from
        Map<String, String> nameMap = roomMenuIdWiseName.get(roomNumber);

        String name = nameMap.get(id);

        return getVal(name);

    }

    public static String getVal(String value)
    {
        return StringUtils.isEmpty(value) ? StringUtils.EMPTY : value;
    }

}
