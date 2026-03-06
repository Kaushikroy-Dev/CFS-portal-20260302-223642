package com.msr.smartler.core;

/**
 * class TcpIpFeedbackListener.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Sep 9, 2016
 */


public interface TcpIpFeedbackListener
{
    public void feedbackReceived(String ipAddress, String result);
}
