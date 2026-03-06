package com.msr.smartler.hub.rest;

import static com.msr.smartler.core.utils.SmartlerPropertiesManager.getHubRegistrationId;
import static com.msr.smartler.core.utils.SmartlerPropertiesManager.isHubConnectivityEnabled;

import java.text.MessageFormat;

import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.apache.logging.log4j.LogManager;

/**
 * class SmartlerHubNotifier.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Mar 10, 2017
 */

@Service("smartler-hub-notifier")
public class SmartlerHubNotifier
{
    private final static Logger log          = LogManager.getLogger(SmartlerHubNotifier.class);

    public static final String  HUB_RESPONSE = "HUB_NOTIFICATION_ACCEPTED";
    
    public static final String  INVALID_REG_KEY_HUB_RESPONSE="INVALID_REG_KEY_HUB_NOTIFICATION";

    @Value("${smartler.config.hub.url.smartler.startup}")
    private String              HUB_URL_SMARTLER_STARTUP;

    @Value("${smartler.config.hub.url.smartlerspy.down}")
    private String              HUB_URL_SMARTLER_SPY_DOWN;
    
    private RestTemplate        restTemplate = new RestTemplate();

    public boolean notifySmartlerSpyDown(Long smartlerDownTime)
    {
        if (!isHubConnectivityEnabled())
        {
            log.warn("Hub Connectivity is disabled. So smartler spy down info can't send to hub ");
            return true;
        }
        try
        {
            String notifyUrl = MessageFormat.format(HUB_URL_SMARTLER_SPY_DOWN, getHubRegistrationId(),
                    Long.toString(smartlerDownTime));
            if (log.isDebugEnabled())
            {
                log.debug("calling " + notifyUrl);
            }

            ResponseEntity<String> response = restTemplate.getForEntity(notifyUrl, String.class);

            if (log.isDebugEnabled())
            {
                log.debug("smartler spy down response status from hub : " + response.getStatusCode());
                log.debug("smartler spy down response from hub : " + response.getBody());
            }

            if (response.getStatusCode() == HttpStatus.OK && response.getBody().equals(HUB_RESPONSE))
            {
                log.info("smartler spy down notified to hub");
                return true;
            }
        }
        catch (Exception e)
        {
            if (log.isDebugEnabled())
            {
                log.debug("Unable to send smartler spy down info to Hub.", e);
            }
        }

        log.warn("Unable to send smartler spy down info to Hub.");
        return false;

    }

    public boolean notifySmartlerStartup(Long smartlerStartupTime)
    {
        try
        {
            String notifyUrl = MessageFormat.format(HUB_URL_SMARTLER_STARTUP, getHubRegistrationId(),
                    Long.toString(smartlerStartupTime));

            if (log.isDebugEnabled())
            {
                log.debug("calling " + notifyUrl);
            }

            ResponseEntity<String> response = restTemplate.getForEntity(notifyUrl, String.class);

            if (log.isDebugEnabled())
            {
                log.debug("smartler startup response status from hub : " + response.getStatusCode());
                log.debug("smartler startup response from hub : " + response.getBody());
            }

            if (response.getStatusCode() == HttpStatus.OK)
            {
                if(response.getBody().equals(HUB_RESPONSE))
                {
                    log.info("smartler startup notified to hub");
                    return true;
                }
                else if(response.getBody().equals(INVALID_REG_KEY_HUB_RESPONSE))
                {
                    log.info("Smartler notified to hub with invalid registration key...");
                    
                }
                
            }
            return false;
        }
        catch (Exception e)
        {
            if (log.isDebugEnabled())
            {
                log.debug("Unable to send smartler startup info to Hub.", e);
            }
        }

        log.warn("Unable to send smartler startup info to Hub.");
        return false;
    }
}
