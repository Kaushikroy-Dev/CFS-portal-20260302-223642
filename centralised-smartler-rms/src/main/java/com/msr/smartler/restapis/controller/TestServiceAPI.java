package com.msr.smartler.restapis.controller;



import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.msr.smartler.alliances.smartswitch.services.SmartSwitchController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/smartler/rest")
public class TestServiceAPI
{
    private Log          log                    = LogFactory.getLog(TestServiceAPI.class);
    
    //  @Autowired
    //  RingerController ringerController;
    //  
    //  @RequestMapping(value = "/ringer-test", method = RequestMethod.GET)
    //  public void testRinger(HttpServletRequest request, HttpServletResponse response)
    //  {
    //      ringerController.feedbackReceived("[01:TV_UNMUTE]");
    //  }

//    @Autowired
//    LutronSerailController controller;
//
//    @RequestMapping(value = "/lutron-test", method = RequestMethod.GET)
//    public String testRinger(HttpServletRequest request, HttpServletResponse response,
//            @RequestParam(value = "command", required = true) String command)
//    {
//        controller.feedbackReceived(command);
//
//        return "success";
//    }
//
//    @Autowired
//    MsrVallayServiceController msrVallayServiceController;
//
//    @RequestMapping(value = "/msr-valet-service-test", method = RequestMethod.GET)
//    public String testMsrValetService(HttpServletRequest request, HttpServletResponse response,
//            @RequestParam(value = "command", required = true) String command)
//    {
//        msrVallayServiceController.feedbackReceived(command);
//
//        return "success";
//    }
//
//    @Autowired
//    PambaRmsController pambaController;
//
//    @RequestMapping(value = "/pamba-test", method = RequestMethod.GET)
//    public String testPamba(HttpServletRequest request, HttpServletResponse response,
//            @RequestParam(value = "command", required = true) String command)
//    {
//        String[] hexNibbles = command.split("(?<=\\G..)");
//        StringBuilder actualCommand = new StringBuilder();
//        for (int i = 0; i < hexNibbles.length; i++)
//        {
//            actualCommand.append(hexNibbles[i]);
//            if ((i + 1) < hexNibbles.length)
//                actualCommand.append(" ");
//        }
//        pambaController.feedbackReceived(actualCommand.toString());
//
//        return "success";
//    }
//
//    @Autowired
//    RmsControllerLookup rmsControllerLookup;
//
//    @RequestMapping(value = "/smartler-hang-test", method = RequestMethod.GET)
//    public String testRmsController(HttpServletRequest request, HttpServletResponse response,
//            @RequestParam(value = "command", required = true) String command)
//    {
//        rmsControllerLookup.processRequest(command, CommandSource.LOCAL);
//
//        return "success";
//    }

//  @Autowired
//HoneywellInncomRmsController honeywellInncomRmsController; 
//@RequestMapping(value = "/incomm-test", method = RequestMethod.GET)
//public String testPamba(HttpServletRequest request, HttpServletResponse response,
//        @RequestParam(value = "command", required = true) String command)
//{
//   
//    honeywellInncomRmsController.feedbackReceived("/dev/ttyACM0",command);
//
//    return "success";
//}
    
//@Autowired
//MsrPanicAlarmTcpIpController msrPanicAlarmTcpIpController; 
//@RequestMapping(value = "/panic-alarm-test", method = RequestMethod.GET)
//public String testMarPanicAlarm(HttpServletRequest request, HttpServletResponse response,
//        @RequestParam(value = "command", required = true) String command,
//        @RequestParam(value = "ip", required = true) String ip)
//{
//  msrPanicAlarmTcpIpController.testMarPanicAlarm(ip , command);
//
//    return "success";
//}
    
  @Autowired
  SmartSwitchController smartSwitchController;
    
  @RequestMapping(value = "/smartswitch-feedback-test", method = RequestMethod.GET)
  public String testSmartSwichFB(HttpServletRequest request, HttpServletResponse response,
          @RequestParam(value = "ipAddress", required = true) String boardIp,
          @RequestParam(value = "command", required = true) String command)
  {
     smartSwitchController.getFirstListener().feedbackReceived(boardIp, command);

      return "success";
  }
  
  /*@Autowired
  MsrSecurityServiceTcpipController msrSecurityServiceTcpipController;
  
  @RequestMapping(value = "/securityTcpip-feedback-test", method = RequestMethod.GET)
  public String testSecurityTcpip(HttpServletRequest request, HttpServletResponse response,
        @RequestParam(value = "ipAddress", required = true) String boardIp,
        @RequestParam(value = "command", required = true) String command)
  {
    msrSecurityServiceTcpipController.getFirstListener().feedbackReceived(boardIp, command);
  
    return "success";
  }
  
  @RequestMapping(value = "/panicbutton-feedback-test", method = RequestMethod.GET)
  public String testSecurityTcpipPanicButton(HttpServletRequest request, HttpServletResponse response,
        @RequestParam(value = "ipAddress", required = true) String boardIp)
  {
    msrSecurityServiceTcpipController.resetAllPanicButtons(boardIp);
  
    return "success";
  }*/
  
//  @Autowired
//  MsrVallayServiceController msrVallayServiceController;
//    
//  @RequestMapping(value = "/valet-feedback-test", method = RequestMethod.GET)
//  public String testValetFeedBack(HttpServletRequest request, HttpServletResponse response,
//          @RequestParam(value = "command", required = true) String command)
//  {
//      msrVallayServiceController.feedbackReceived(command);
//
//      return "success";
//  }
//    @Autowired
//    LutronTcpIpController lutronTcpIpController;
//
//    @RequestMapping(value = "/lutron-fan-feedback-test", method = RequestMethod.GET)
//    public String testLutronFacFeedback(HttpServletRequest request, HttpServletResponse response,
//    @RequestParam(value = "message", required = true) String message)
//    {
//    String ipaddress = "192.168.1.2";
//    lutronTcpIpController.processFeedback(ipaddress,message);
//
//    return "success";
//    }
    
//   @Autowired
//    MsrThermostatTcpIpController msrThermostatTcpIpController;
//
//    @RequestMapping(value = "/msr-thermostat-tcpip-feedback-test", method = RequestMethod.GET)
//    public String testLutronFacFeedback(HttpServletRequest request, HttpServletResponse response,
//            @RequestParam(value = "message", required = true)
//            String message)
//    {
//        String ipaddress = "172.16.0.201";
//        msrThermostatTcpIpController.getFirstListener().feedbackReceived(ipaddress, message);
//
//        return "success";
//    }
  
//  @Autowired
//  InterelController interelController;
//
//    @RequestMapping(value = "/interel-feedback-test", method = RequestMethod.GET)
//    public String testLutronFacFeedback(HttpServletRequest request, HttpServletResponse response,
//            @RequestParam(value = "message", required = true) String message)
//    {
//        String portname = "/dev/ttyUSB0";
//        interelController.processPrimaryPortResponse(portname, message);
//
//        return "success";
//    }
}
