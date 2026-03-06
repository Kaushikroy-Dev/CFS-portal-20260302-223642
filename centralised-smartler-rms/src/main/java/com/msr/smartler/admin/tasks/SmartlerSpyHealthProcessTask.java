package com.msr.smartler.admin.tasks;

import static com.msr.smartler.core.utils.SmartlerPropertiesManager.isSmartlerSpyCareEnabled;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.msr.smartler.admin.process.beans.HealthBean;
import com.msr.smartler.admin.process.impl.SmartlerSpyHealthProcessMonitor;
import com.msr.smartler.core.exceptions.ProcessMonitorException;
import com.msr.smartler.hub.rest.SmartlerHubNotifier;

/**
 * class SmartlerSpyHealthProcessTask.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 27, 2017
 */

@Service("health-process-task")
public class SmartlerSpyHealthProcessTask
{
    private final static Logger             log                         = LogManager.getLogger(SmartlerSpyHealthProcessTask.class);

    @Autowired
    private SmartlerSpyHealthProcessMonitor healthMonitor;

    @Autowired
    private SmartlerSpyRebootTask           smartlerSpyRebootTask;

    @Autowired
    private SmartlerHubNotifier             hubNotifier;

    private final HealthBean                dummy                       = new HealthBean("DOWN");

    private final Integer                   SMARTLER_SPY_REBOOT_MAX_TRY = 2;

    private int                             smartlerSpyRebootTryCount   = 0;

    private boolean                         isSmartlerSpyDownNotified;

    private Long                            smartlerSpyDownTime;

    @Scheduled(initialDelayString = "${smartler.smartlerspy.health.process.schedule.initial.delay}", fixedDelayString = "${smartler.smartlerspy.health.process.schedule.delay}")
    public void checkProcess()
    {
        // if SmartlerSpy not available then no need to execute the stuff
        if (!isSmartlerSpyCareEnabled())
        {
            log.warn("Smartler Spy support is disabled.");
            return;
        }

        try
        {
            HealthBean healthBean = healthMonitor.monitor(HealthBean.class);
            processSmartlerUpInfo(healthBean);
        }
        catch (ProcessMonitorException e)
        {
            log.error(e.getMessage(),e);
            log.info("Smartler Spy service is down. Trying for restart");

            processSmartlerUpInfo(dummy);
        }
    }

    private void processSmartlerUpInfo(HealthBean healthBean)
    {
        if (!isSmartlerSpyDownNotified && !healthBean.getStatus().equals("UP"))
        {
            if (smartlerSpyRebootTryCount < SMARTLER_SPY_REBOOT_MAX_TRY)
            {
                // capturing the time when first time smartler down is identified
                if (smartlerSpyDownTime == null)
                {
                    smartlerSpyDownTime = System.currentTimeMillis();
                }
                smartlerSpyRebootTryCount++;
                smartlerSpyRebootTask.reboot();

                log.info("smartlerspy service is down. trying to reboot " + smartlerSpyRebootTryCount + " time(s)");
            }

            if (smartlerSpyRebootTryCount == SMARTLER_SPY_REBOOT_MAX_TRY)
            {
                // notifying to hub and if response ack by hub it will not send the request again
                if (hubNotifier.notifySmartlerSpyDown(smartlerSpyDownTime))
                {
                    isSmartlerSpyDownNotified = true;
                }
            }
        }
        else if (isSmartlerSpyDownNotified && healthBean.getStatus().equals("UP"))
        {
            isSmartlerSpyDownNotified = false;
            smartlerSpyRebootTryCount = 0;
            smartlerSpyDownTime = null;
        }
    }

}
