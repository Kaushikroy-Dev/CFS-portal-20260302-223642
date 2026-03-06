package com.msr.smartler.menu.impl;

import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.msr.smartler.core.beans.ComponentType;
import com.msr.smartler.core.beans.SmartlerDynamicMenu;
import com.msr.smartler.core.beans.SmartlerDynamicMenu.Button;
import com.msr.smartler.core.beans.SmartlerDynamicMenu.Component;
import com.msr.smartler.core.beans.SmartlerDynamicMenu.Menu;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;
import com.msr.smartler.core.utils.CommonUtils;
import com.msr.smartler.core.utils.JaxbObjectFactory;
import com.msr.smartler.menu.MenuService;

@Service
public class MenuServiceImpl implements MenuService {

    private static final Logger log = LoggerFactory.getLogger(MenuServiceImpl.class);

    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String CONFIG_FILE_LOCATION;

    @Value("${smartler.location.menu.dir:/usr/local/smartler/config/menu/}")
    private String MENU_FILE_LOCATION;

    @Value("${smartler.location.config.room.dir:/usr/local/smartler/config/rooms/}")
    private String CONFIG_ROOM_LOCATION;

    private String ROOM_MENU_FILE_NAME = "config-menu.xml";

    private SmartlerDynamicMenu dynamicMenuConfig;

    Map<Integer, SmartlerDynamicMenu> roomMenus = new HashMap<>();

    @PostConstruct
    private void init() {
        cacheDynamicMenu();
    }

    @Override
    public SmartlerDynamicMenu getMenuForRoom(Integer room) {

        if (roomMenus == null || roomMenus.isEmpty()) {
            cacheDynamicMenu();
        }
        return roomMenus.get(room);
    }

    @Override
    public SmartlerDynamicMenu getMeuConfiguration() {

        if (dynamicMenuConfig == null) {
            cacheDynamicMenu();

        }

        return dynamicMenuConfig;
    }

    public void cacheDynamicMenu() {
        try {

            List<Path> roomMenuPaths = getRoomNumberPaths();

            if (!CollectionUtils.isEmpty(roomMenuPaths)) {

                for (Path path : roomMenuPaths) {

                    Integer roomNo = CommonUtils.extractRoomNumberForPath(path, CONFIG_ROOM_LOCATION,
                            ROOM_MENU_FILE_NAME);

                    SmartlerDynamicMenu roomConfig = JaxbObjectFactory.unmarshal(SmartlerDynamicMenu.class,
                            path.toFile());

                    roomMenus.put(roomNo, roomConfig);
                    for (Menu areaMenu : roomConfig.getMenus().getMenuList()) {
                        for (Menu roomMenu : areaMenu.getRoomMenus()) {
                            Component addComp = null;
                            List<Component> removeComponents = new ArrayList<Component>();
                            for (Component comp : roomMenu.getComponents()) {
                                if (StringUtils.equals(comp.getType(), ComponentType.IRBLASTER.getComponentType())) {
                                    String tempComponent = comp.getType();
                                    comp.setType(comp.getSubType());
                                    comp.setSubType(tempComponent);
                                }

                                if (StringUtils.equals(comp.getType(), ComponentType.CAMERA.getComponentType())) {
                                    String tempComponent = comp.getType();

                                    comp.setType(tempComponent);
                                    comp.setSubType(comp.getSubType());

                                    String cameraIp = comp.getCameraIp();
                                    if (cameraIp != null) {
                                        comp.setCameraIp(cameraIp);
                                    }
                                    String userName = comp.getUserName();
                                    String password = comp.getPassword();
                                    comp.setUserName(userName);
                                    comp.setPassword(password);
                                }

                                if (comp.getMasterType() != null && !("none".equals(comp.getMasterType()))) {

                                    if (comp.getMasterType().equals("combined")) {
                                        Button onButton = new Button();
                                        Button offButton = new Button();
                                        onButton.setOpt("ON");
                                        onButton.setId(comp.getId());

                                        offButton.setOpt("OFF");
                                        offButton.setId(comp.getId());

                                        comp.setId("master");
                                        comp.setName("Master");
                                        comp.setMasterType(null);
                                        comp.setOnButton(onButton);
                                        comp.setOffButton(offButton);
                                    } else {
                                        if (addComp == null) {
                                            addComp = new Component();
                                            addComp.setMasterType(null);
                                            addComp.setId("master");
                                            addComp.setName("Master");
                                            addComp.setType("LIGHT");
                                        }
                                        if (comp.getMasterType().equals("master-on")) {
                                            Button onButton = new Button();
                                            onButton.setId(comp.getId());
                                            onButton.setOpt(comp.getType());
                                            addComp.setOnButton(onButton);
                                        } else {
                                            Button offButton = new Button();
                                            offButton.setId(comp.getId());
                                            offButton.setOpt(comp.getType());
                                            addComp.setOffButton(offButton);
                                        }

                                        removeComponents.add(comp);
                                    }

                                } else {
                                    if (StringUtils.equals(comp.getType(), ComponentType.MULTI_OPT.name())
                                            || StringUtils.equals(comp.getType(), ComponentType.SCENE.name())) {
                                        comp.setOpt(comp.getType());
                                        comp.setType("MOOD");

                                    }
                                }

                                if (!comp.isVisible() && !removeComponents.contains(comp))
                                    removeComponents.add(comp);

                            }
                            List<Component> allComponents = roomMenu.getComponents();
                            for (Component removeComp : removeComponents) {
                                if (allComponents.contains(removeComp))
                                    allComponents.remove(removeComp);
                            }

                            if (addComp != null)
                                allComponents.add(addComp);

                            roomMenu.setComponents(allComponents);

                        }

                        if (areaMenu.getComponents() != null) {
                            // Need to change for common functionality under room menu
                            // and area menu
                            Component addAreaComp = null;
                            List<Component> removeAreaComponents = new ArrayList<Component>();
                            for (Component areaComp : areaMenu.getComponents()) {
                                if (StringUtils.equals(areaComp.getType(),
                                        ComponentType.IRBLASTER.getComponentType())) {
                                    String tempComponent = areaComp.getType();
                                    areaComp.setType(areaComp.getSubType());
                                    areaComp.setSubType(tempComponent);
                                }

                                if (StringUtils.equals(areaComp.getType(), ComponentType.CAMERA.getComponentType())) {
                                    String tempComponent = areaComp.getType();
                                    areaComp.setType(tempComponent);
                                    areaComp.setSubType(areaComp.getSubType());
                                }
                                if (areaComp.getMasterType() != null && !("none".equals(areaComp.getMasterType()))) {

                                    if (areaComp.getMasterType().equals("combined")) {
                                        Button onButton = new Button();
                                        Button offButton = new Button();
                                        onButton.setOpt("ON");
                                        onButton.setId(areaComp.getId());

                                        offButton.setOpt("OFF");
                                        offButton.setId(areaComp.getId());

                                        areaComp.setId("master");
                                        areaComp.setName("Master");
                                        areaComp.setMasterType(null);
                                        areaComp.setOnButton(onButton);
                                        areaComp.setOffButton(offButton);
                                    } else {
                                        if (addAreaComp == null) {
                                            addAreaComp = new Component();
                                            addAreaComp.setMasterType(null);
                                            if (areaMenu.getType() == 2) {
                                                addAreaComp.setId("GLOBAL-MASTER");
                                                addAreaComp.setType("GLOBAL-MASTER");
                                                addAreaComp.setFeedbackDisabled(areaComp.getFeedbackDisabled());

                                            } else {
                                                addAreaComp.setId("master");
                                                addAreaComp.setType("LIGHT");
                                            }
                                            addAreaComp.setName("Master");

                                        }
                                        if (areaComp.getMasterType().equals("master-on")) {
                                            Button onButton = new Button();
                                            onButton.setId(areaComp.getId());
                                            onButton.setOpt(areaComp.getType());
                                            addAreaComp.setOnButton(onButton);
                                        } else {
                                            Button offButton = new Button();
                                            offButton.setId(areaComp.getId());
                                            offButton.setOpt(areaComp.getType());
                                            addAreaComp.setOffButton(offButton);
                                        }

                                        removeAreaComponents.add(areaComp);
                                    }

                                } else {
                                    if (StringUtils.equals(areaComp.getType(), ComponentType.MULTI_OPT.name())
                                            || StringUtils.equals(areaComp.getType(), ComponentType.SCENE.name())) {
                                        areaComp.setOpt(areaComp.getType());
                                        areaComp.setType("MOOD");
                                    }
                                }

                                if (!areaComp.isVisible() && !removeAreaComponents.contains(areaComp))
                                    removeAreaComponents.add(areaComp);

                            }
                            List<Component> allAreaComponents = areaMenu.getComponents();
                            for (Component removeComp : removeAreaComponents) {
                                if (allAreaComponents.contains(removeComp))
                                    allAreaComponents.remove(removeComp);
                            }

                            if (addAreaComp != null)
                                allAreaComponents.add(addAreaComp);

                            areaMenu.setComponents(allAreaComponents);
                        }

                        int areaMenuCount = areaMenu.getRoomMenus().size();
                        if (areaMenuCount == 1) {
                            if (log.isDebugEnabled())
                                log.debug("AreaMenuCount = " + areaMenuCount + " for areaMenu = " + areaMenu.getName());
                            Menu dummyMenu = new Menu();
                            areaMenu.getRoomMenus().add(dummyMenu);
                        }

                    }

                }
            }

        } catch (JSONException e) {
            log.error("cannot translate xml to json.........", e);
        } catch (MarshalUnmarshalException e) {
            log.error("Can't parse the xml file to json...", e);
        } catch (IOException e) {
            log.error("Can't find location", e);
        }
    }

    public Map<Integer, SmartlerDynamicMenu> getRoomMenus() {
        return roomMenus;
    }

    private List<Path> getRoomNumberPaths() throws IOException {
        List<Path> roomMenuPath = Files.walk(Paths.get(CONFIG_ROOM_LOCATION), 2, FileVisitOption.FOLLOW_LINKS)
                .filter(path -> Files.isRegularFile(path) && path.toString().endsWith(ROOM_MENU_FILE_NAME))
                .filter(path -> {
                    String parentName = path.getParent().getFileName().toString();
                    return parentName.matches("\\d+");
                })
                .collect(Collectors.toList());
        return roomMenuPath;
    }

    @Override
    public List<Integer> getAllRooms() {

        return roomMenus.keySet().stream().collect(Collectors.toList());
    }
}
