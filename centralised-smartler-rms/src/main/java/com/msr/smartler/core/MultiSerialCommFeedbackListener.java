package com.msr.smartler.core;

/**
 * class MultiSerialCommFeedbackListener.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 28, 2019
 */

public interface MultiSerialCommFeedbackListener
{
    public void feedbackReceived(String portName, String data);
}
