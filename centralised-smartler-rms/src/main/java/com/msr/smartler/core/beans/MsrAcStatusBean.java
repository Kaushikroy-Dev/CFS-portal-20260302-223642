package com.msr.smartler.core.beans;

public class MsrAcStatusBean extends PreservableAcStatusBean
{

    private MsrAcTempMode tempMode;

    public MsrAcStatusBean()
    {

    }

    public MsrAcStatusBean(MsrAcTempMode tempMode)
    {
        this.tempMode = tempMode;
    }

    public MsrAcTempMode getTempMode()
    {
        return tempMode;
    }

    public void setTempMode(MsrAcTempMode tempMode)
    {
        this.tempMode = tempMode;
    }

}
