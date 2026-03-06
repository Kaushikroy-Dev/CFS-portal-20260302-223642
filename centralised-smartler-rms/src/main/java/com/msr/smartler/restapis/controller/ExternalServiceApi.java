package com.msr.smartler.restapis.controller;

import java.util.List;

import jakarta.websocket.server.PathParam;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.msr.smartler.core.beans.DisplayableStatusBean;
import com.msr.smartler.restapis.service.RestApiService;

@RestController
@RequestMapping("/smartler/api/")
public class ExternalServiceApi
{
    private Log          log                    = LogFactory.getLog(ExternalServiceApi.class);
    
    @Autowired
    private RestApiService restApiService;
    
//    @RequestMapping(value = "/component-status-list.json", method = RequestMethod.GET)
//    public List<DisplayableStatusBean> getActiveControllerComponentStatus()
//    {
//        log.debug("Call received to /component-status-list.json");
//        return restApiService.getMessageResponseBeans();
//    }
    
    @RequestMapping(value = "/{room}/component-status-list.json", method = RequestMethod.GET)
    public List<DisplayableStatusBean> getActiveControllerComponentStatus(@PathParam("room") Integer room)
    {
        log.debug("Call received to /component-status-list.json for room: " + room);
        return restApiService.getMessageResponseBeansForRoom(room);
    }

}
