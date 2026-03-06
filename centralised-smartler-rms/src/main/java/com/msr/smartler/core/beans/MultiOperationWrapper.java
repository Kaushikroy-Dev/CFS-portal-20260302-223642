package com.msr.smartler.core.beans;

/**
 * class MultiOperationWrapper.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 9, 2016
 */

public class MultiOperationWrapper
{
    private RequestMessageBean msgBean;

    private String             controllerId;

    private Integer            initialDelay = 0;

    private boolean            async;

    public MultiOperationWrapper(RequestMessageBean msgBean, String controllerId, Integer initialDelay, boolean async)
    {
        this.msgBean = msgBean;
        this.controllerId = controllerId;
        this.initialDelay = initialDelay;
        this.async = async;
    }

    public RequestMessageBean getMsgBean()
    {
        return msgBean;
    }

    public String getControllerId()
    {
        return controllerId;
    }

    public Integer getInitialDelay()
    {
        return initialDelay;
    }

    public boolean isAsync()
    {
        return async;
    }

}
