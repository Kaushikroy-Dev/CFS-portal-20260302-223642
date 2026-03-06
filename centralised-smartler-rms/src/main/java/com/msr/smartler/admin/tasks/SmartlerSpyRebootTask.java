package com.msr.smartler.admin.tasks;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.stereotype.Service;

/**
 * class SmartlerSpyRebootTask.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 27, 2017
 */

@Service("smartler-spy-reboot-task")
public class SmartlerSpyRebootTask
{
    private final static Logger log = LogManager.getLogger(SmartlerSpyRebootTask.class);

    public void reboot()
    {
        String s;
        Process p;

        //String command = "/etc/init.d/smartlerspy restart";
        String command = "service smartlerspy restart";

        try
        {
            log.info("smartlerspy service is rebooting by Smartler");
            // run the command
            //p = Runtime.getRuntime().exec(command);
            p = Runtime.getRuntime().exec(new String[] { "/bin/bash", "-c", command });
            
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            // get the result
            while ((s = br.readLine()) != null)
                log.info("line: " + s);
            p.waitFor();
            // get the exit code
            log.info("exit: " + p.exitValue());
            p.destroy();
        }
        catch (Exception e)
        {
            log.error(e);
        }
    }
}
