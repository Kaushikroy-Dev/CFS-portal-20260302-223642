package com.msr.smartler.hub.rest;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.MessageFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.msr.smartler.admin.process.beans.HealthBean;
import com.msr.smartler.admin.process.impl.SmartlerSpyHealthProcessMonitor;
import com.msr.smartler.core.exceptions.ProcessMonitorException;
import com.msr.smartler.core.utils.CommonUtils;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;
import com.msr.smartler.core.utils.date.DateUtil;

@Component
public class SmartlerHubCommunicator
{
    private ExecutorService                 executor          = Executors.newSingleThreadExecutor();

    private static final Logger             logger            = LogManager.getLogger(SmartlerHubCommunicator.class);

    @Autowired
    private SmartlerSpyHealthProcessMonitor smartlerSpyHealthProcessMonitor;

    @Value("${smartler.config.smarthub.hub.connectivity.xmlupload.url}")
    private String                          HUB_XML_UPLOAD_URL;

    @Value("${smartler.config.smarthub.hub.connectivity.fileupload.url}")
    private String                          HUB_FILE_UPLOAD_URL;

    @Value("${smartler.config.smarthub.hub.connectivity.fileimport.url}")
    private String                          HUB_FILE_IMPORT_URL;

    @Value("${smartler.config.hub.url.smartlerspy.smartler.reboot}")
    private String                          SELF_REBOOT_URL_VIA_SPY;

    @Value("${smartler.config.port.forward}")
    private String                          SMARTLER_PORT_FORWARD_COMMAND;

    @Value("${server.port}")
    private String                          SERVER_PORT;

    //private final String                    SMARTLER_DIR      = "/usr/local/smartler";

    private final String                    MENU_XML          = "config-menu.xml";

    private final String                    SOURCE_CONFIG_DIR = "config";

    private final String                    ZIP_DEST_PATH     = "logZipfiles";

    private final String                    TMP_EXTRACT_DIR   = "tmp";

    @Value("${smartler.log.dir}")
    private String                          SOURCE_LOG_DIR;
    
    @Value("${smartler.dir:/usr/local/smartler/}")
    private String                          SMARTLER_DIR;
    
    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String                          CONFIG_FILE_LOCATION;
    
    
    public void uploadXmlToHub()
    {
        executor.execute(new Runnable()
        {

            @Override
            public void run()
            {

//              TODO Need to implement in central smartler in future
                
//                logger.info("Executor called to send xml data to hub..............................");
//                RestTemplate restTemplate = new RestTemplate();
//                String hubUrl = MessageFormat.format(HUB_XML_UPLOAD_URL, SmartlerPropertiesManager.getHubRegistrationId());
//
//                try
//                {
//                    SmartlerDynamicMenu menuConfig = JaxbObjectFactory
//                            .unmarshal(SmartlerDynamicMenu.class, new File(CONFIG_FILE_LOCATION + MENU_XML));
//                    
//                    restTemplate.postForObject(hubUrl, menuConfig, String.class);
//                }
//                catch (MarshalUnmarshalException e)
//                {
//                    logger.error("Failed to unmarshal config-menu.xml", e);
//                }

            }
        });
    }

    public void uploadLogsToHub()
    {
        executor.execute(new Runnable()
        {

            @Override
            public void run()
            {
                String currentTimeStamp = DateUtil.getISODateTimeWithoutSpace(new Date());
                File sourceDirPath = new File(File.separator + SOURCE_LOG_DIR);
                if (!sourceDirPath.exists())
                {
                    logger.warn("Smartler log files " + sourceDirPath.getAbsolutePath() + " not exists");
                }

                StringBuilder destinationDirPathStr = new StringBuilder();
                destinationDirPathStr.append(SMARTLER_DIR + ZIP_DEST_PATH).append(File.separator).append(SmartlerPropertiesManager.getHubRegistrationId())
                        .append("_").append(currentTimeStamp);
                File destinationDirPath = new File(destinationDirPathStr.toString());

                copyLogFiles(sourceDirPath.toString(), destinationDirPath.toString());

                zipFiles(SmartlerPropertiesManager.getHubRegistrationId() + "_" + currentTimeStamp);

                uploadZipFile(SmartlerPropertiesManager.getHubRegistrationId() + "_" + currentTimeStamp + ".zip", "LOG_REQUEST");

                //Now cleaning both directory and zip file
                if (destinationDirPath.exists())
                {
                    try
                    {
                        FileUtils.deleteDirectory(destinationDirPath);
                    }
                    catch (IOException e)
                    {
                        logger.error("Error in deleting directory " + destinationDirPath.getAbsolutePath());
                    }
                }
                File zipFile = new File(
                        SMARTLER_DIR+ZIP_DEST_PATH + File.separator + SmartlerPropertiesManager.getHubRegistrationId() + "_" + currentTimeStamp + ".zip");
                if (zipFile.exists())
                {
                    zipFile.delete();
                }

            }
        });
    }

    private void copyLogFiles(String sourceDirPath, String destinationDirPath)
    {
        try
        {
            File serverLog = new File(sourceDirPath + File.separator + "server.log");
            File acivityLog = new File(sourceDirPath + File.separator + "activity.log");

            if (!serverLog.exists())
            {
                logger.warn("Smartler log files " + serverLog.getAbsolutePath() + " not exists");
            }

            if (!acivityLog.exists())
            {
                logger.warn("Smartler log files " + acivityLog.getAbsolutePath() + " not exists");
            }

            if (!serverLog.exists() && !acivityLog.exists())
                return;

            File destinationDir = new File(destinationDirPath);

            if (!destinationDir.exists())
            {
                destinationDir.mkdirs();
            }
            else
            {
                FileUtils.cleanDirectory(destinationDir);
            }

            if (serverLog.exists())
                FileUtils.copyFileToDirectory(serverLog, destinationDir);

            if (acivityLog.exists())
                FileUtils.copyFileToDirectory(acivityLog, destinationDir);
        }
        catch (IOException e)
        {
            logger.error("Error while copying log files");
        }
    }

    private void zipFiles(String zipFileDirName)
    {
        try
        {
            File folderToZip = new File(SMARTLER_DIR+ZIP_DEST_PATH + File.separator + zipFileDirName);

            if (folderToZip.exists())
            {
                File oldLogZipFile = new File(SMARTLER_DIR+ZIP_DEST_PATH + File.separator + zipFileDirName + ".zip");

                if (oldLogZipFile.exists())
                    oldLogZipFile.delete();

                FileOutputStream fout = new FileOutputStream(oldLogZipFile.getAbsolutePath());
                ZipOutputStream zout = new ZipOutputStream(fout);

                addDirectory(zout, folderToZip, folderToZip);

                zout.close();

                logger.info("Zip file has been created for smartler log!");
            }

        }

        catch (Exception e)
        {
            logger.error("Can not create smartler log zip file ", e);
        }
    }

    private void addDirectory(ZipOutputStream zout, File fileSource, File sourceDir)
    {

        File[] files = fileSource.listFiles();

        logger.debug("Adding directory " + fileSource.getName());

        for (int i = 0; i < files.length; i++)
        {
            try
            {
                String name = files[i].getAbsolutePath();
                name = name.substring((int) sourceDir.getAbsolutePath().length());
                if (files[i].isDirectory())
                {
                    addDirectory(zout, files[i], sourceDir);
                    continue;
                }
                logger.debug("Adding file " + files[i].getName());

                FileInputStream fin = new FileInputStream(files[i]);

                zout.putNextEntry(new ZipEntry(name));

                IOUtils.copy(fin, zout);

                zout.closeEntry();
                fin.close();

            }
            catch (IOException ioe)
            {
                logger.error(ioe.getMessage(), ioe);
            }
        }

    }

    public void uploadConfigToHub()
    {
        executor.execute(new Runnable()
        {

            @Override
            public void run()
            {
                String currentTimeStamp = DateUtil.getISODateTimeWithoutSpace(new Date());
                File sourceDirPath = new File(File.separator + SMARTLER_DIR + SOURCE_CONFIG_DIR);

                StringBuilder destinationDirPathStr = new StringBuilder();
                destinationDirPathStr.append(SMARTLER_DIR+ZIP_DEST_PATH).append(File.separator).append(SmartlerPropertiesManager.getHubRegistrationId())
                        .append("_").append(currentTimeStamp);
                File destinationDirPath = new File(destinationDirPathStr.toString());

                copyConfigFiles(sourceDirPath.toString(), destinationDirPath.toString());

                zipFiles(SmartlerPropertiesManager.getHubRegistrationId() + "_" + currentTimeStamp);

                uploadZipFile(SmartlerPropertiesManager.getHubRegistrationId() + "_" + currentTimeStamp + ".zip", "CONFIG_REQUEST");

                //Now cleaning both directory and zip file
                if (destinationDirPath.exists())
                {
                    try
                    {
                        FileUtils.deleteDirectory(destinationDirPath);
                    }
                    catch (IOException e)
                    {
                        logger.error("Error in deleting directory " + destinationDirPath.getAbsolutePath());
                    }
                }
                File zipFile = new File(
                        SMARTLER_DIR+ZIP_DEST_PATH + File.separator + SmartlerPropertiesManager.getHubRegistrationId() + "_" + currentTimeStamp + ".zip");
                if (zipFile.exists())
                {
                    zipFile.delete();
                }

            }
        });
    }

    private void copyConfigFiles(String sourceDirPath, String destinationDirPath)
    {

        try
        {
            File sourceDir = new File(sourceDirPath);

            if (!sourceDir.exists())
            {
                logger.warn("Smartler config files " + sourceDir.getAbsolutePath() + " not exists");
                return;
            }

            File destinationDir = new File(destinationDirPath);

            if (!destinationDir.exists())
            {
                destinationDir.mkdirs();
            }
            else
            {
                FileUtils.cleanDirectory(destinationDir);
            }
            FileUtils.copyDirectory(sourceDir, destinationDir);

        }
        catch (IOException e)
        {
            logger.error("Error while copying config file");
        }
    }

    private void uploadZipFile(String zipFileName, String fileType)
    {
        File zipFile = new File(SMARTLER_DIR+ZIP_DEST_PATH + File.separator + zipFileName);
        try
        {
            byte[] downloadedBytes = IOUtils.toByteArray(new FileInputStream(zipFile));
            logger.info("Executor called to upload config zip to hub..............................");
            RestTemplate restTemplate = new RestTemplate();
            String hubUrl = MessageFormat.format(HUB_FILE_UPLOAD_URL, SmartlerPropertiesManager.getHubRegistrationId());

            restTemplate.postForObject(hubUrl + "?fileType=" + fileType + "&fileName=" + zipFile.getName(),
                    downloadedBytes, byte[].class);
        }
        catch (IOException e)
        {
            logger.error("Failed to upload zip file : " + zipFile.getAbsolutePath() + " for file type : " + fileType);

        }

    }

    public void importConfigFromHub()
    {
        executor.execute(new Runnable()
        {

            @Override
            public void run()
            {
                String currentTimeStamp = DateUtil.getISODateTimeWithoutSpace(new Date());

                File configDir = new File(SOURCE_CONFIG_DIR);
                if (!configDir.exists())
                {
                    logger.error("Required files are not available for export !");
                    return;
                }

                File smartlerDir = new File(SMARTLER_DIR);

                RestTemplate restTemplate = new RestTemplate();
                String hubUrl = MessageFormat.format(HUB_FILE_IMPORT_URL, SmartlerPropertiesManager.getHubRegistrationId());
                byte[] downloadedBytes = restTemplate.getForObject(hubUrl, byte[].class);

                if (logger.isDebugEnabled())
                {
                    logger.debug(
                            "Downloaded zip byte size : " + downloadedBytes.length + "..............................");
                }

                if (downloadedBytes.length > 0)
                {
                    try
                    {
                        File zippedConfigDirDownloaded = new File(SMARTLER_DIR + File.separator + "config.zip");
                        FileOutputStream fos = new FileOutputStream(zippedConfigDirDownloaded);
                        fos.write(downloadedBytes);
                        fos.close();
                        logger.info("Executor downloaded config zip from hub ..............................");

                        File[] files = smartlerDir.listFiles();
                        for (File file : files)
                        {
                            if (file.isDirectory())
                            {
                                String dirName = file.getName();
                                if (file.getName().equals(configDir.getName()))
                                {
                                    String backupDirName = dirName + "_" + currentTimeStamp;
                                    File backupDir = new File(SMARTLER_DIR + File.separator + backupDirName);
                                    if (!backupDir.exists())
                                        backupDir.mkdir();
                                    FileUtils.copyDirectory(configDir, backupDir);
                                    break;
                                }
                            }
                        }
                        if (logger.isDebugEnabled())
                        {
                            logger.debug("Exisiting config directory renamed..............................");
                        }
                        File tmpDir = new File(SMARTLER_DIR+TMP_EXTRACT_DIR);
                        if (!tmpDir.exists())
                            tmpDir.mkdir();

                        CommonUtils.unzip(zippedConfigDirDownloaded, tmpDir.getAbsolutePath());

                        FileUtils.copyDirectory(tmpDir, smartlerDir);

                        zippedConfigDirDownloaded.delete();
                        FileUtils.deleteDirectory(tmpDir);

                        if (logger.isDebugEnabled())
                        {
                            logger.debug("Config zip file extracted ..............................");
                        }
                    }
                    catch (IOException e)
                    {
                        logger.error("Failed during saving downloaded zip file");
                    }

                }
            }
        });
    }

    public void rebootSmartler()
    {
        executor.execute(new Runnable()
        {

            @Override
            public void run()
            {
                try
                {
                    HealthBean healthBean = smartlerSpyHealthProcessMonitor.monitor(HealthBean.class);
                    if (healthBean.getStatus().equals("UP"))
                    {
                        RestTemplate restTemplate = new RestTemplate();
                        String rebootUrl = MessageFormat.format(
                                "http://" + SmartlerPropertiesManager.getSmartlerIp() + ":8004" + SELF_REBOOT_URL_VIA_SPY,
                                SmartlerPropertiesManager.getHubRegistrationId());
                        restTemplate.getForObject(rebootUrl, String.class);
                        logger.info("Reboot smartler request send from url" + rebootUrl);
                    }
                }
                catch (ProcessMonitorException e)
                {
                    logger.error(e.getMessage(), e);
                }
            }
        });
    }

    public void openReverseTunnelling(String port)
    {
        executor.execute(new ReverseTunnelling(port));
    }

    private class ReverseTunnelling implements Runnable
    {

        private String portNumber;

        public ReverseTunnelling(String port)
        {
            this.portNumber = port;
        }

        @Override
        public void run()
        {
            Process process;
            String s;
            String reverseTunnellingCommand = MessageFormat.format(SMARTLER_PORT_FORWARD_COMMAND, portNumber);
            try
            {
                logger.info("Smartler Command going to execute : " + reverseTunnellingCommand);
                process = Runtime.getRuntime().exec(new String[] { "/bin/bash", "-c", reverseTunnellingCommand });
                BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream()));
                while ((s = br.readLine()) != null)
                    logger.info("line: " + s);
                br.close();
                process.waitFor();
                // get the exit code
                logger.info("exit: " + process.exitValue());

                logger.info("Open Reverse Tunnelling  request by Port Number" + portNumber);
            }
            catch (Exception e)
            {
                logger.info("Can not open  Reverse Tunnelling" + e.getMessage());
            }

        }

    }
}