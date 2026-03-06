package com.msr.smartler.alliances.knx;


public class KnxDoorConfigBean
{
    private String     id;
    
    private String switchAddress;
    
    private int lockIntervalSec;
    
    public KnxDoorConfigBean(String id ,String switchAddress, int lockIntervalSec)
    {
        this.id = id;
        this.switchAddress = switchAddress;
        this.lockIntervalSec = lockIntervalSec;
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getSwitchAddress()
    {
        return switchAddress;
    }

    public void setSwitchAddress(String switchAddress)
    {
        this.switchAddress = switchAddress;
    }

    public int getLockIntervalSec()
    {
        return lockIntervalSec;
    }

    public void setLockIntervalSec(int lockIntervalSec)
    {
        this.lockIntervalSec = lockIntervalSec;
    }

}
