package com.msr.smartler.admin.tasks;

import static com.msr.smartler.core.utils.SmartlerPropertiesManager.isHubConnectivityEnabled;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;

import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.msr.smartler.hub.rest.SmartlerHubNotifier;

/**
 * class SmartlerStartupNotifyTask.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Mar 9, 2017
 * 
 */

@Component("smartler-startup-notify-task")
public class SmartlerStartupNotifyTask
{
    private static final Logger log      = LogManager.getLogger(SmartlerStartupNotifyTask.class);

    private ExecutorService     executor = null;

    @Autowired
    private SmartlerHubNotifier smartlerHubNotifier;

    @PostConstruct
    public void init()
    {
        if (isHubConnectivityEnabled())
        {
            executor = Executors.newFixedThreadPool(1);
            executor.execute(new SmartlerStartupHubNotifierRunner(smartlerHubNotifier, executor));
        }

    }

    private static class SmartlerStartupHubNotifierRunner implements Runnable
    {
        private long                smartlerStartupTime = System.currentTimeMillis();

        private ExecutorService     executor;

        private SmartlerHubNotifier smartlerHubNotifier;

        private boolean             isRunning           = true;

        public SmartlerStartupHubNotifierRunner(SmartlerHubNotifier smartlerHubNotifier, ExecutorService executor)
        {
            this.smartlerHubNotifier = smartlerHubNotifier;
            this.executor = executor;
        }

        @Override
        public void run()
        {
            // initial delay 30 sec
            try
            {
                Thread.sleep(30000);
            }
            catch (InterruptedException ignore)
            {
            }

            while (isRunning)
            {

                if (smartlerHubNotifier.notifySmartlerStartup(smartlerStartupTime))
                {
                    log.info("Smartler start info successfully send to Hub.");
                    isRunning = false;
                    executor.shutdown();
                }
                else
                {
                    log.info("Smartler start info successfully send to Hub with wrong registration key.");
                    log.info("Will retry to register after 5 minutes.......");
                }

                try
                {
                    Thread.sleep(300000); // retry delay 5 mins                    
                }
                catch (InterruptedException ignore)
                {
                }
            }

        }
    }

}
