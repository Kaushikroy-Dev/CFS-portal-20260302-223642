package com.msr.smartler.admin.process.impl;

import static com.msr.smartler.core.utils.SmartlerPropertiesManager.getSmartlerIp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.msr.smartler.admin.process.ProcessMonitor;
import com.msr.smartler.core.exceptions.ProcessMonitorException;

/**
 * class SmartlerSpyHealthProcessMonitor.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 27, 2017
 */

@Component("smartler-spy-health-process-monitor")
public class SmartlerSpyHealthProcessMonitor implements ProcessMonitor
{
    private final static Logger log = LogManager.getLogger(SmartlerSpyHealthProcessMonitor.class);

    public <T> T monitor(Class<T> t) throws ProcessMonitorException
    {
        final String uri = "http://" + getSmartlerIp() + ":8004/spyadmin/health";

        try
        {
            RestTemplate restTemplate = new RestTemplate();
            T health = restTemplate.getForObject(uri, t);

            if (log.isDebugEnabled())
            {
                log.debug(health.toString());
            }

            return health;
        }
        catch (Exception e)
        {
            throw new ProcessMonitorException("Unable to retrieve Health process data.", e);
        }
    }

}
