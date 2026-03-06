package com.msr.smartler.core.utils;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.util.StringUtils;

public class SmartlerPropertiesManager {
    private static final Logger logger = LogManager.getLogger(SmartlerPropertiesManager.class);

    private static final Properties prop = new Properties();

    static {
        String configPath = System.getProperty("smartler.config.prop.path",
                "/usr/local/smartler/config/config-smartler.properties");
        try (InputStream in = new FileInputStream(configPath)) {
            prop.load(in);
        } catch (Exception e) {
            logger.error("config-smartler.properties file loading error at " + configPath, e);
        }
    }

    public static boolean isDebugInPriority() {
        return Boolean.parseBoolean(prop.get("config.smartler.max.debug.priority").toString());

    }

    public static String getHubRegistrationId() {
        return String.valueOf(prop.get("config.smartler.hub.registration.id"));
    }

    public static String getSmartlerIp() {
        return String.valueOf(prop.get("config.smartler.server.ip"));
    }

    public static boolean isHubConnectivityEnabled() {
        return Boolean.parseBoolean(String.valueOf(prop.get("config.smartler.hub.connectivity.enabled")));
    }

    public static boolean isSmartlerSpyCareEnabled() {
        return Boolean.parseBoolean(String.valueOf(prop.get("config.smartler.spy.care.enabled")));
    }

    public static boolean isUserActivityTracerEnabled() {
        return Boolean.parseBoolean(String.valueOf(prop.get("config.smartler.user.activity.tracer.enabled")));
    }

    public static boolean isZenithConnectivityEnabled() {
        return Boolean.parseBoolean(String.valueOf(prop.get("config.smartler.zenith.connectivity.enabled")));
    }

    public static String getZenithConnectivityInterval() {
        return String.valueOf(prop.get("config.smartler.zenith.connectivity.interval.sec"));
    }

    public static String getBlinkingCounter() {
        return String.valueOf(prop.get("config.smartler.ignorebell.blinking.counter"));
    }

    public static String getBlinkingmillisec() {
        return String.valueOf(prop.get("config.smartler.ignorebell.blinking.time.millisec"));
    }

    public static String getAllConfiguredSerialPorts() {
        Object ports = prop.get("config.smartler.all.configured.serial.ports");
        return ports == null ? null : String.valueOf(ports);
    }

    public static String getExpiryTimeStamp() {
        Object encodedTimeStamp = prop.get("config.smartler.license.validity.token");
        return StringUtils.isEmpty(encodedTimeStamp) ? null : String.valueOf(encodedTimeStamp);
    }
}
