package com.msr.smartler.restapis.service;

import java.util.List;

import com.msr.smartler.core.beans.DisplayableStatusBean;
import com.msr.smartler.core.beans.SmartlerDynamicMenu;
import com.msr.smartler.core.beans.SmartlerDynamicMenu;

public interface RestApiService
{
	//@Deprecated
    //public SmartlerDynamicMenuConfiguration getSmartlerDynamicMenuConfiguration();
    
    SmartlerDynamicMenu getSmartlerDynamicMenuForRoom(Integer roomNumber);
    
    public String getNameForId(String compId);
    
    public String getVoiceCommandConfigString();
    
    //@Deprecated
    //public List<DisplayableStatusBean> getMessageResponseBeans();
    
    public List<DisplayableStatusBean> getMessageResponseBeansForRoom(Integer room);
}
