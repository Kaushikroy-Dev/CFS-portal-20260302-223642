package com.msr.smartler.hub.rest;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.msr.smartler.RmsControllerLookup;
import com.msr.smartler.core.ReportableComponentTypeWrapper;
import com.msr.smartler.core.beans.ConnectionStatus;
import com.msr.smartler.core.beans.ConnectionStatus.Connection;
import com.msr.smartler.core.beans.SmartlerStartInfoBean;
import com.msr.smartler.core.beans.SmartlerStartInfoResponseBean;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;
import com.msr.smartler.log.ActivityLogger;

@Component
public class ZenithCommunicator
{
    private static final Logger        log               = LogManager.getLogger(ZenithCommunicator.class);

    @Autowired
    private RmsControllerLookup        lookup;

    @Autowired
    private ReportableComponentManager reportableComponentManager;

    @Autowired
    private BuildProperties            buildProperties;

    @Autowired
    private ActivityLogger             activityLogger;

    private ScheduledExecutorService   scheduleExecutor  = null;

    private Integer                    zenithCommunicationIntervalInSec;

    @Value("${smartler.config.zenith.connectivity.status.url}")
    private String                     STATUS_REPORT_URL;

    @Value("${smartler.config.zenith.connectivity.reportable.component.list.url}")
    private String                     REPORTABLE_COMPONENT_LIST_URL;

    @Value("${smartler.config.zenith.connectivity.start.url}")
    private String                     STARTING_REPORT_URL;

    private boolean                    isFirstReportSend = false;

    //    @PostConstruct
    //    public void init()
    //    {
    //        
    //        boolean  isZenithCommunicatorActive = SmartlerPropertiesManager.isZenithConnectivityEnabled();
    //        
    //        if (isZenithCommunicatorActive)
    //        {
    //            zenithCommunicationIntervalInSec = Integer.parseInt(SmartlerPropertiesManager.getZenithConnectivityInterval());
    //            initiateConnectionProcess();
    //        }
    //        else
    //        {
    //        	
    //        }
    //        
    //    }

    @Scheduled(fixedDelayString = "60000", initialDelay = 10000)
    private void zenithNotifier()
    {
        log.info("zenithNotifier called");

        boolean isZenithCommunicatorActive = SmartlerPropertiesManager.isZenithConnectivityEnabled();
        if (isZenithCommunicatorActive)
        {
            if (isFirstReportSend)
            {
                notifyStatus();
            }
            else
            {
                notifyStart();
            }
        }
        else
        {
            log.info("isZenithCommunicatorActive is not active");
        }
    }

    //    protected final void initiateConnectionProcess()
    //    {
    ////        log.info("initiateConnectionProcess() is being called for ZenithCommunicator");
    ////        
    ////        if (isFirstReportSend)
    ////        {
    ////            notifyStatus();
    ////        }
    ////        else
    ////        {
    ////            notifyStart();
    ////        }
    //
    //        // sanity check if schedule executor is already initiated
    ////        if (scheduleExecutor != null)
    ////        {
    ////            scheduleExecutor.shutdown();
    ////            while (!scheduleExecutor.isTerminated())
    ////            {
    ////                //wait for all tasks to finish
    ////            }
    ////        }
    ////
    ////        scheduleExecutor = Executors.newSingleThreadScheduledExecutor();
    ////        scheduleExecutor.scheduleAtFixedRate(new Runnable()
    ////        {
    ////
    ////            @Override
    ////            public void run()
    ////            {
    ////                log.debug("Before notifying zenith......");
    ////                if (isFirstReportSend)
    ////                {
    ////                    notifyStatus();
    ////                }
    ////                else
    ////                {
    ////                    notifyStart();
    ////                }
    ////            }
    ////
    ////        }, 5, zenithCommunicationIntervalInSec, TimeUnit.SECONDS);
    //
    //    }

    private void notifyStart()
    {
        log.info("notifyStart called");
        try
        {
            ExecutorService executor = Executors.newSingleThreadExecutor();

            executor.submit(() -> {

                try
                {

                    RestTemplate restTemplate = new RestTemplate();

                    SmartlerStartInfoBean bean = new SmartlerStartInfoBean();
                    bean.setStartupTimeInMilis(System.currentTimeMillis());
                    bean.setBuildVersion(buildProperties.getArtifact() + "-" + buildProperties.getVersion());
                    bean.setBuildTimestampInMilis(buildProperties.getTime().toEpochMilli());

                    ArrayList<ConnectionStatus> statusList = lookup.retrieveConnectionStatus();
                    bean.setConnectionStatus(statusList);

                    bean.setCentralSmartler(true);

                    if (CollectionUtils.isEmpty(statusList))
                    {
                        log.info("notifyStart ConnectionStatus List size: " + 0);
                    }
                    else
                    {
                        log.info("notifyStart ConnectionStatus List size: " + statusList.size());
                    }

                    if (log.isDebugEnabled())
                    {
                        log.debug("Connection status list for Controllers.........");
                        for (ConnectionStatus stat : statusList)
                        {
                            log.debug("stat. name :" + stat.getControllerName());
                            for (Connection con : stat.getConnections())
                            {
                                log.debug("con ip ::" + con.getId() + ", status ::" + con.getStatus() + ", room="
                                        + con.getRoom());
                            }
                        }
                    }

                    log.info("Going to post starting report to zenith. URL: " + STARTING_REPORT_URL );

                    log.debug("Going to post starting report to zenith. URL: " + STARTING_REPORT_URL + ", Report: "
                            + bean.getConnectionStatus());
                    SmartlerStartInfoResponseBean res = restTemplate.postForObject(STARTING_REPORT_URL, bean,
                            SmartlerStartInfoResponseBean.class);
                    // activityLogger.setRoom(String.valueOf(res.getRoomNumber()));

                    log.info("Reaponse Recieved: " + res);
                    isFirstReportSend = true;
                    log.info("Smartler first starting report has been sent to zenith.");

                }
                catch (RestClientException e)
                {
                    log.error("Error RestClientException in sending report to Zenith. Target URL : "
                            + STARTING_REPORT_URL, e);
                }
                catch (Exception e2)
                {
                    log.error("Error Exception in sending report to Zenith. Target URL : " + STARTING_REPORT_URL, e2);
                }

            });

        }
        catch (HttpMessageNotReadableException e)
        {
            isFirstReportSend = true;
            log.error("Response parse error from target URL : " + STARTING_REPORT_URL, e);
        }
        catch (Exception e)
        {
            log.error("Error in sending report to Zenith. Target URL : " + STARTING_REPORT_URL, e);
        }

    }

    public void notifyStatus()
    {
        log.info("notifyStatus called");
        ArrayList<ConnectionStatus> statusList = lookup.retrieveConnectionStatus();

        if (CollectionUtils.isEmpty(statusList))
        {
            log.info("notifyStatus ConnectionStatus List size: " + 0);
        }
        else
        {
            log.info("notifyStatus ConnectionStatus List size: " + statusList.size());
        }

        if (log.isDebugEnabled())
        {
            log.debug("Connection status list for Controllers.........");
            for (ConnectionStatus stat : statusList)
            {
                log.debug("stat. name :" + stat.getControllerName());
                for (Connection con : stat.getConnections())
                {
                    log.debug("con ip ::" + con.getId() + ", status ::" + con.getStatus() + ", room=" + con.getRoom());
                }
            }
        }

        try
        {
            ExecutorService executor = Executors.newSingleThreadExecutor();

            executor.submit(() -> {

                try
                {

                    log.info("Going to post status report to zenith. URL: " + STATUS_REPORT_URL);
                    RestTemplate restTemplate = new RestTemplate();

                    restTemplate.postForObject(STATUS_REPORT_URL, statusList, String.class);
                    log.info("Smartler status report has been sent  to zenith.");

                }
                catch (RestClientException e)
                {
                    log.error("Error in sending report to Zenith. Target URL : " + STATUS_REPORT_URL, e);
                }
            });

        }
        catch (Exception e)
        {
            log.error("Error in sending report to Zenith. Target URL : " + STATUS_REPORT_URL, e);
        }
    }

    public void sendReportableConfigurationToZenith()
    {
        new Thread()
        {
            @Override
            public void run()
            {
                ReportableComponentTypeWrapper reportableComponentSet = reportableComponentManager
                        .getReportableComponentSet();
                if (reportableComponentSet != null)
                {
                    // rest call to zenith
                    try
                    {
                        RestTemplate restTemplate = new RestTemplate();

                        restTemplate.postForObject(REPORTABLE_COMPONENT_LIST_URL, reportableComponentSet, String.class);
                        log.info("Reportable component set sent to Zenith sever");
                    }
                    catch (RestClientException e)
                    {
                        log.error("Error in sending reportable component list to Zenith. Target URL : "
                                + REPORTABLE_COMPONENT_LIST_URL, e);
                    }
                }
            }
        }.start();
    }
}