package com.msr.smartler.core.beans;

public class MultiOperationBean
{
    private String multiOptId;

    private String startTime;

    private String endTime;

    private boolean async;
    
    public MultiOperationBean(String multiOptId, String startTime, String endTime)
    {
        this.multiOptId = multiOptId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getMultiOptId()
    {
        return multiOptId;
    }

    public void setMultiOptId(String multiOptId)
    {
        this.multiOptId = multiOptId;
    }

    public String getStartTime()
    {
        return startTime;
    }

    public void setStartTime(String startTime)
    {
        this.startTime = startTime;
    }

    public String getEndTime()
    {
        return endTime;
    }

    public void setEndTime(String endTime)
    {
        this.endTime = endTime;
    }

    public boolean isAsync()
    {
        return async;
    }

    public void setAsync(boolean async)
    {
        this.async = async;
    }
}
