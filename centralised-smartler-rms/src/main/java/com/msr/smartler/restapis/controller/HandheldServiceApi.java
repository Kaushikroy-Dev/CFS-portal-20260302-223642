package com.msr.smartler.restapis.controller;



import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.msr.smartler.core.beans.SmartlerDynamicMenu;
import com.msr.smartler.restapis.service.RestApiService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * class HandheldServiceApi.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Aug 16, 2016
 * 
 */

@RestController
@RequestMapping("/smartler/rest")
public class HandheldServiceApi
{
    private Log    log = LogFactory.getLog(HandheldServiceApi.class);

    @Autowired
    RestApiService restApiService;

//    @RequestMapping(value = "/dynamic-menu.json", method = RequestMethod.GET)
//    public SmartlerDynamicMenuConfiguration getHandheldMenu(HttpServletRequest request, HttpServletResponse response)
//    {
//        log.debug("Called API /dynamic-menu.json");
//        return restApiService.getSmartlerDynamicMenuConfiguration();
//    }
    
//    @RequestMapping(value = "/{room}/dynamic-menu.json", method = RequestMethod.GET)
//    public SmartlerDynamicMenu getHandheldMenuForRoom(HttpServletRequest request, HttpServletResponse response,
//    		@PathParam("room") Integer room)
//    {
//        log.debug("Called API /dynamic-menu-room.json called for room: " + room);
//        return restApiService.getSmartlerDynamicMenuForRoom(room);
//    }
    
    @RequestMapping(value = "/dynamic-menu-room.json", method = RequestMethod.GET)
    public SmartlerDynamicMenu getHandheldMenuForRoom(HttpServletRequest request, HttpServletResponse response,
    		@RequestParam( name = "room", required = true) Integer room)
    {
        log.debug("Called API /dynamic-menu-room.json called for room: " + room);
        return restApiService.getSmartlerDynamicMenuForRoom(room);
    }

    @RequestMapping(value = "/voice-command.json", method = RequestMethod.GET)
    public String getVoiceCommand(HttpServletRequest request, HttpServletResponse response)
    {
        log.debug("Called API /voice-command.json");
        return restApiService.getVoiceCommandConfigString();
    }

}
