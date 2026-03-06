package com.msr.smartler;

import static com.msr.smartler.core.utils.SmartlerPropertiesManager.getAllConfiguredSerialPorts;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.embedded.undertow.UndertowServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

import com.msr.smartler.core.ApplicationContextFinder;
import com.msr.smartler.core.utils.SmartlerPropertiesManager;
import com.msr.smartler.core.ws.SmartlerConnectWsEndpoint;
import com.msr.smartler.core.ws.SmartlerWebSocketEndpoint;
import com.msr.smartler.core.ws.WebSocketServerEndpoint;
import com.msr.smartler.core.ws.cache.ConcurrentSessionHolder;
import com.msr.smartler.core.ws.cache.SessionHolder;

/**
 * class SmartlerApp.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Dec 14, 2016
 */

@SpringBootApplication
@EnableScheduling
public class SmartlerApp
//extends SpringBootServletInitializer

{

    private final static Logger logger = LogManager.getLogger(SmartlerApp.class);

    public static void main(String[] args)
    {

        if (StringUtils.isNotEmpty(getAllConfiguredSerialPorts()))
        {
            System.setProperty("gnu.io.rxtx.SerialPorts", getAllConfiguredSerialPorts());
        }
        SpringApplication.run(SmartlerApp.class, args);

        // hooking the ref. to clear required references [releasing ports  and stop updertow etc] 
        Runtime.getRuntime().addShutdownHook(new ShutdownHook());
    }

    //    @Override
    //    protected SpringApplicationBuilder configure(SpringApplicationBuilder application)
    //    {
    //        return application.sources(SmartlerApp.class);
    //    }

    @Bean
    public SmartlerConnectWsEndpoint smartlerConnectWsEndpoint()
    {
        return new SmartlerConnectWsEndpoint();
    }

    @Bean
    public WebSocketServerEndpoint webSocketServerEndpoint()
    {
        return new WebSocketServerEndpoint();
    }

    @Bean
    public SmartlerWebSocketEndpoint smartlerWebSocketEndpoint()
    {
        return new SmartlerWebSocketEndpoint();
    }

    @Bean
    public ServerEndpointExporter serverEndpointExporter()
    {
        return new ServerEndpointExporter();
    }

    @Bean
    public ServletWebServerFactory servletContainer()
    {
        UndertowServletWebServerFactory factory = new UndertowServletWebServerFactory();
        try
        {
            InetAddress smartlerIp = InetAddress.getByName(SmartlerPropertiesManager.getSmartlerIp());
            logger.info("Smartler is going to bind with IP: {}", smartlerIp);
            factory.setAddress(smartlerIp);
        }
        catch (UnknownHostException e)
        {
            logger.error("Smartler bind IP is invalid.", e);
        }
        return factory;
    }

    //    @Bean
    //    public EmbeddedServletContainerFactory servletContainer()
    //    {
    //        UndertowEmbeddedServletContainerFactory factory = new UndertowEmbeddedServletContainerFactory();
    //        try
    //        {
    //            InetAddress smartlerIp = InetAddress.getByName(getSmartlerIp());
    //
    //            logger.info("Smartler is goning to bind with ip  :" + smartlerIp);
    //            factory.setAddress(smartlerIp);
    //        }
    //        catch (UnknownHostException e)
    //        {
    //            logger.error("Smartler bind ip is wrong.", e);
    //        }
    //        return factory;
    //    }

    private static class ShutdownHook extends Thread
    {
        public void run()
        {

            ApplicationContext context = ApplicationContextFinder.getApplicationContext();
            logger.info("Rms Server is going to shutdown");

            RmsControllerLookup lookup = context.getBean(RmsControllerLookup.class);
            lookup.disposeActiveControllers();

            SessionHolder sessions = context.getBean(ConcurrentSessionHolder.class);
            sessions.closeConnections();

        }
    }

}
