package com.msr.smartler.core;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.core.beans.ComponentType;
import com.msr.smartler.core.beans.RequestMessageBean;
import com.msr.smartler.core.beans.ScheduleRequestMessageBean;
import com.msr.smartler.core.beans.SmartlerDynamicMenu;
import com.msr.smartler.core.utils.JsonObjectFactory;
import com.msr.smartler.menu.MenuService;

@Component
public class MoodSchedularInitaitor {
//    private static final String      CONFIG_FILE_NAME= "config-menu.xml";

	private static Logger logger = LogManager.getLogger(MoodSchedularInitaitor.class);

	private ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);

	@Autowired
	private RmsControllerLookup controllerLookup;

	@Autowired
	MenuService menuService;

	@Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
	private String CONFIG_FILE_LOCATION;

	public void initiateSchedular(Integer room) {
		try {
//            SmartlerDynamicMenu configuration = getMenuConfiguration();

//            if (configuration != null)
//            {
			List<ScheduleRequestMessageBean> beanSchedularWrappers = getRequestMessageBeansForRoom(room);
			Calendar now = Calendar.getInstance();
			long nowInMilSec = now.getTimeInMillis();

			if (!beanSchedularWrappers.isEmpty()) {
				for (ScheduleRequestMessageBean requestMessageBeanSchedularWrapper : beanSchedularWrappers) {
					if (StringUtils.isBlank(requestMessageBeanSchedularWrapper.getTimeOfDay())) {
						logger.info("Null Time of Day found");

					} else {
						Calendar aCalendar = Calendar.getInstance();
						String[] timeSlice = requestMessageBeanSchedularWrapper.getTimeOfDay().split(":");
						aCalendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeSlice[0]));
						aCalendar.set(Calendar.MINUTE, Integer.parseInt(timeSlice[1]));

						if (aCalendar.before(now)) {
							logger.info(requestMessageBeanSchedularWrapper.getTimeOfDay() + " is tomorrows time");
							aCalendar.add(Calendar.DATE, 1);
						} else {
							logger.info(requestMessageBeanSchedularWrapper.getTimeOfDay() + " is todays time");
						}
						long calTimeInMiliSec = aCalendar.getTimeInMillis();
						long delayInSecToFireSchedule = (long) (calTimeInMiliSec - nowInMilSec) / 1000;
						RequestMessageBean requestMessageBean = new RequestMessageBean();
						requestMessageBean.setId(requestMessageBeanSchedularWrapper.getId());
						requestMessageBean.setComp(requestMessageBeanSchedularWrapper.getComp());
						requestMessageBean.setOpt(requestMessageBeanSchedularWrapper.getOpt());
						requestMessageBean.setVal(requestMessageBeanSchedularWrapper.getVal());
						executorService.scheduleAtFixedRate(new SchedularRunnable(requestMessageBean, room),
								delayInSecToFireSchedule, 24 * 60 * 60, TimeUnit.SECONDS);

					}
				}
			} else {
				logger.info("No Schedular found !");
			}

//            }
		} catch (Exception pfe) {
			logger.error("Schedular failed to be initiated ", pfe);
		}
	}

	/**
	 * @deprecated This method is deprecated. Use {@link initiateSchedular(Integer
	 *             room)} instead.
	 */
	@Deprecated
	public static void initiateSchedular() {
		try {
//            SmartlerDynamicMenuConfiguration configuration = getMenuConfiguration();
//
//            if (configuration != null)
//            {
//            	List<ScheduleRequestMessageBean> beanSchedularWrappers = getRequestMessageBeans(configuration);
//            	
//                Calendar now = Calendar.getInstance();
//                long nowInMilSec = now.getTimeInMillis();
//
//                if (!beanSchedularWrappers.isEmpty())
//                {
//                    for (ScheduleRequestMessageBean requestMessageBeanSchedularWrapper : beanSchedularWrappers)
//                    {
//                        if (StringUtils.isBlank(requestMessageBeanSchedularWrapper.getTimeOfDay()))
//                        {
//                            logger.info("Null Time of Day found");
//
//                        }
//                        else
//                        {
//                            Calendar aCalendar = Calendar.getInstance();
//                            String[] timeSlice = requestMessageBeanSchedularWrapper.getTimeOfDay().split(":");
//                            aCalendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeSlice[0]));
//                            aCalendar.set(Calendar.MINUTE, Integer.parseInt(timeSlice[1]));
//
//                            if (aCalendar.before(now))
//                            {
//                                logger.info(requestMessageBeanSchedularWrapper.getTimeOfDay() + " is tomorrows time");
//                                aCalendar.add(Calendar.DATE, 1);
//                            }
//                            else
//                            {
//                                logger.info(requestMessageBeanSchedularWrapper.getTimeOfDay() + " is todays time");
//                            }
//                            long calTimeInMiliSec = aCalendar.getTimeInMillis();
//                            long delayInSecToFireSchedule = (long) (calTimeInMiliSec - nowInMilSec) / 1000;
//                            RequestMessageBean requestMessageBean = new RequestMessageBean();
//                            requestMessageBean.setId(requestMessageBeanSchedularWrapper.getId());
//                            requestMessageBean.setComp(requestMessageBeanSchedularWrapper.getComp());
//                            requestMessageBean.setOpt(requestMessageBeanSchedularWrapper.getOpt());
//                            requestMessageBean.setVal(requestMessageBeanSchedularWrapper.getVal());
//                            executorService.scheduleAtFixedRate(new SchedularRunnable(requestMessageBean,smartlerRoom),
//                                    delayInSecToFireSchedule, 24 * 60 * 60, TimeUnit.SECONDS);
//
//                        }
//                    }
//                }
//                else
//                {
//                    logger.info("No Schedular found !");
//                }
//            }
		} catch (Exception pfe) {
			logger.error("Schedular failed to be initiated ", pfe);
		}
	}

	List<ScheduleRequestMessageBean> getRequestMessageBeansForRoom(Integer hotelRoom) {
		SmartlerDynamicMenu dynamicMenu = menuService.getMenuForRoom(hotelRoom);
		List<ScheduleRequestMessageBean> requestMessageBeanSchedularWrappers = new ArrayList<ScheduleRequestMessageBean>();
		if (dynamicMenu != null) {
			for (SmartlerDynamicMenu.Menu menu : dynamicMenu.getMenus().getMenuList()) {

				if (menu.getRoomMenus().size() > 0) {
					for (SmartlerDynamicMenu.Menu room : menu.getRoomMenus()) {
						for (SmartlerDynamicMenu.Component component : room.getComponents()) {

							if ((StringUtils.equals(component.getType(), ComponentType.SCENE.getComponentType())
									|| StringUtils.equals(component.getType(),
											ComponentType.MULTI_OPT.getComponentType()))
									&& !StringUtils.isBlank(component.getTimeOfDay())) {
								ScheduleRequestMessageBean requestMessageBeanSchedularWrapper = new ScheduleRequestMessageBean();
								requestMessageBeanSchedularWrapper.setId(component.getId());
								requestMessageBeanSchedularWrapper.setComp(component.getType());
								requestMessageBeanSchedularWrapper.setOpt(component.getType());
								requestMessageBeanSchedularWrapper.setTimeOfDay(component.getTimeOfDay());
								requestMessageBeanSchedularWrappers.add(requestMessageBeanSchedularWrapper);
							}
						}
					}
				} else if (menu.getRoomMenus().size() == 0 && menu.getComponents().size() > 0) {
					for (SmartlerDynamicMenu.Component component : menu.getComponents()) {
						if ((StringUtils.equals(component.getType(), ComponentType.SCENE.getComponentType())
								|| StringUtils.equals(component.getType(), ComponentType.MULTI_OPT.getComponentType()))
								&& !StringUtils.isBlank(component.getTimeOfDay())) {

							ScheduleRequestMessageBean requestMessageBeanSchedularWrapper = new ScheduleRequestMessageBean();
							requestMessageBeanSchedularWrapper.setId(component.getId());
							requestMessageBeanSchedularWrapper.setComp(component.getType());
							requestMessageBeanSchedularWrapper.setOpt(component.getType());
							requestMessageBeanSchedularWrapper.setTimeOfDay(component.getTimeOfDay());
							requestMessageBeanSchedularWrappers.add(requestMessageBeanSchedularWrapper);
						}
					}
				}
			}
		}

		return requestMessageBeanSchedularWrappers;

	}

	/**
	 * @deprecated This method is deprecated. Use
	 *             {@link getRequestMessageBeansForRoom} instead.
	 */
	@Deprecated
	private List<ScheduleRequestMessageBean> getRequestMessageBeans(SmartlerDynamicMenu configuration) {

		List<ScheduleRequestMessageBean> requestMessageBeanSchedularWrappers = new ArrayList<ScheduleRequestMessageBean>();
//		if (configuration != null)
//        {
//            for (SmartlerDynamicMenuConfiguration.Menu menu : configuration.getSmartlerDynamicMenu().getMenus().getMenuList())
//            {
//
//                if (menu.getRoomMenus().size() > 0)
//                {
//                    for (SmartlerDynamicMenuConfiguration.Menu room : menu.getRoomMenus())
//                    {
//                        for (SmartlerDynamicMenuConfiguration.Component component : room.getComponents())
//                        {
//
//                            if ((StringUtils.equals(component.getType(), ComponentType.SCENE.getComponentType())
//                                    || StringUtils.equals(component.getType(),
//                                            ComponentType.MULTI_OPT.getComponentType()))
//                                    && !StringUtils.isBlank(component.getTimeOfDay()))
//                            {
//                                ScheduleRequestMessageBean requestMessageBeanSchedularWrapper = new ScheduleRequestMessageBean();
//                                requestMessageBeanSchedularWrapper.setId(component.getId());
//                                requestMessageBeanSchedularWrapper.setComp(component.getType());
//                                requestMessageBeanSchedularWrapper.setOpt(component.getType());
//                                requestMessageBeanSchedularWrapper.setTimeOfDay(component.getTimeOfDay());
//                                requestMessageBeanSchedularWrappers.add(requestMessageBeanSchedularWrapper);
//                            }
//                        }
//                    }
//                }
//                else if (menu.getRoomMenus().size() == 0 && menu.getComponents().size() > 0)
//                {
//                    for (SmartlerDynamicMenuConfiguration.Component component : menu.getComponents())
//                    {
//                        if ((StringUtils.equals(component.getType(), ComponentType.SCENE.getComponentType())
//                                || StringUtils.equals(component.getType(), ComponentType.MULTI_OPT.getComponentType()))
//                                && !StringUtils.isBlank(component.getTimeOfDay()))
//                        {
//
//                            ScheduleRequestMessageBean requestMessageBeanSchedularWrapper = new ScheduleRequestMessageBean();
//                            requestMessageBeanSchedularWrapper.setId(component.getId());
//                            requestMessageBeanSchedularWrapper.setComp(component.getType());
//                            requestMessageBeanSchedularWrapper.setOpt(component.getType());
//                            requestMessageBeanSchedularWrapper.setTimeOfDay(component.getTimeOfDay());
//                            requestMessageBeanSchedularWrappers.add(requestMessageBeanSchedularWrapper);
//                        }
//                    }
//                }
//            }
//        }

		return requestMessageBeanSchedularWrappers;
	}

//    private SmartlerDynamicMenu getMenuConfiguration()
//    {
//        SmartlerDynamicMenu configuration = menuService.getMeuConfiguration();

//        try
//        {
//            File config = new File(CONFIG_FILE_LOCATION + CONFIG_FILE_NAME);
//            if (config != null && config.exists())
//            {
//                configuration = JaxbObjectFactory.unmarshal(SmartlerDynamicMenu.class, config);
//            }
//        }
//        catch (MarshalUnmarshalException e)
//        {
//            logger.error("Failed to load the menu configuration  object", e);
//        }
//        return configuration;
//
//    }

	private class SchedularRunnable implements Runnable {
		private RequestMessageBean requestMessageBean;

		private Integer room;

		public SchedularRunnable(RequestMessageBean bean, Integer room) {
			this.requestMessageBean = bean;
			this.room = room;
		}

		@Override
		public void run() {
			try {
				// String message = new Gson().toJson(requestMessageBean);
				String message = JsonObjectFactory.marshal(requestMessageBean, true);
				controllerLookup.processRequest(message, CommandSource.SCHEDULED, room);
				logger.info("Schedular Command Executed With Id = " + requestMessageBean.getId());
			} catch (Exception e) {
				logger.error("Error in SceneMultiOptSchedular  ", e);
				// e.printStackTrace();
			}

		}
	}

	public void setMoodSchedular(ScheduleRequestMessageBean requestMessageBean, Integer room) {
		SmartlerDynamicMenu configuration = menuService.getMeuConfiguration();
		SmartlerDynamicMenu dynamicMenu = menuService.getMenuForRoom(room);
		if (dynamicMenu == null)
			return;

		boolean isFound = false;

		OuterLoop: for (SmartlerDynamicMenu.Menu menu : dynamicMenu.getMenus().getMenuList()) {
			if (menu.getRoomMenus().size() > 0) {
				for (SmartlerDynamicMenu.Menu roomMenu : menu.getRoomMenus()) {
					for (SmartlerDynamicMenu.Component component : roomMenu.getComponents()) {
						if (StringUtils.equals(requestMessageBean.getId(), component.getId())) {
							component.setTimeOfDay(requestMessageBean.getTimeOfDay());
							isFound = true;
							break OuterLoop;
						}
					}
				}
			} else {
				for (SmartlerDynamicMenu.Component component : menu.getComponents()) {
					if (StringUtils.equals(requestMessageBean.getId(), component.getId())) {
						component.setTimeOfDay(requestMessageBean.getTimeOfDay());
						isFound = true;
						break OuterLoop;
					}
				}
			}
		}

		if (isFound = true) {
			try {
//                JaxbObjectFactory.marshal(SmartlerDynamicMenu.class, configuration, CONFIG_FILE_LOCATION + CONFIG_FILE_NAME);
//                logger.info("Schedular set");
				// initiateSchedular();
				initiateSchedular(room);
			} catch (Exception e) {
				logger.error("Failed to set mood schedular for id  caused by ", e);
			}
		}
	}
}
