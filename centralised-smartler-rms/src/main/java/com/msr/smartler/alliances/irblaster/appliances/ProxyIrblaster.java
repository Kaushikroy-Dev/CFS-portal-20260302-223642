package com.msr.smartler.alliances.irblaster.appliances;

import java.text.MessageFormat;
import java.time.Duration;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import com.msr.smartler.alliances.irblaster.ProxyIrblasterConfigBean;
import com.msr.smartler.core.exceptions.OperationFailedException;

/*
    Proxy ip2ir defines as a ir command sender proxy through zenith.
    
    attributes:
    i.   id       - mandatory  
    ii.  name     - mandatory
    iii. stb-ip   - optional - only required for multiple tv available in a room
    iv.  stb-guid - optional - only required for dhcpd enabled site n multiple tvs available in a room
    
    configurations example:
    
    1. for single tv in a room
       <proxy-ipir id="112" name="ProxyIP2IR"/>
       <proxy-ipir id="112" name="IR Set" ip="1.1.1.1" port="1234"/>   @ deprecated version
    
    2. for multiple tvs in a room ( if dhcp is disabled )  
       <proxy-ipir id="111" name="ProxyIP2IRI"  stb-ip="10.172.24.34"/>
       <proxy-ipir id="112" name="ProxyIP2IRII" stb-ip="10.172.24.35"/>
       
    3. for multiple tvs in a room ( if dhcp is enabled )
       <proxy-ipir id="111" name="ProxyIP2IRI"  stb-guid="987654321"/>
       <proxy-ipir id="112" name="ProxyIP2IRII" stb-guid="123456789"/>
                    
*/
public class ProxyIrblaster implements IrBlaster
{
    public static final String       NAME         = "PROXY_IRBLASTER";

    private static final Log         log          = LogFactory.getLog(ProxyIrblaster.class);

    private List<String>             commandsList;

    private ProxyIrblasterConfigBean config;

    private RestTemplate             restTemplate = new RestTemplate();

    private Integer                  roomNumber;

    private String                   zenithTvOperationApi;

    public ProxyIrblaster(ProxyIrblasterConfigBean config, List<String> commandsList, Integer roomNumber,
            String zenithTvOperationApi)
    {
        this.config = config;
        this.commandsList = commandsList;
        this.roomNumber = roomNumber;
        this.zenithTvOperationApi = zenithTvOperationApi;
    }

    @Override
    public String getName()
    {
        return NAME;
    }

    @Override
    public void sendCommand(Integer room) throws OperationFailedException
    {
        String url = ""; //TODO port :8089 latter

        //        String url = MessageFormat.format(zenithTvOperationApi, String.valueOf(roomNumber), stbIp);

        if (StringUtils.isNotEmpty(config.getStbGuid()))
        {
            //            url = "http://192.168.82.1:8080/smartler/" + roomNumber + "/" + config.getStbGuid()
            //                    + "/tv-operations-central.json";
            url = MessageFormat.format(zenithTvOperationApi, String.valueOf(roomNumber), config.getStbGuid());
        }
        else if (StringUtils.isNotEmpty(config.getIp()))
        {
            //            url = "http://192.168.82.1:8080/smartler/" + roomNumber + "/" + config.getIp()
            //                    + "/tv-operations-central.json";
            url = MessageFormat.format(zenithTvOperationApi, String.valueOf(roomNumber), config.getIp());
        }
        else
        {
            url = "http://192.168.82.1:8080/smartler/tvs-operations.json";
        }

        log.info("Sending IR Commands to Proxy Irblaster : " + commandsList + " and URL is : " + url + " room=" + room);

        try
        {
            //            String responseData = restTemplate.postForObject(url, commandsList, String.class);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            WebClient webClient = WebClient.create();

            String responseData = webClient.post().uri(url).headers(httpHeaders -> httpHeaders.addAll(headers))
                    .body(BodyInserters.fromValue(commandsList)).retrieve().bodyToMono(String.class)
                    .doOnSuccess(response -> log.info("Response received from Zenith: " + response + " room=" + room))
                    .timeout(Duration.ofSeconds(10)).block();

            log.info("Response received from Zenith : " + responseData + " room=" + room);

        }
        catch (Exception e)
        {
            log.error("Error posting data to zenith " + " room=" + room, e);
        }

    }

}
