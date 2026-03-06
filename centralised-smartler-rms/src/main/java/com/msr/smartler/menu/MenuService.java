package com.msr.smartler.menu;

import java.util.List;

import com.msr.smartler.core.beans.SmartlerDynamicMenu;
//import com.msr.smartler.core.beans.SmartlerDynamicMenu.SmartlerDynamicMenu;

public interface MenuService {

	SmartlerDynamicMenu getMenuForRoom(Integer room);
	
	SmartlerDynamicMenu getMeuConfiguration();
	
	List<Integer> getAllRooms();
}
