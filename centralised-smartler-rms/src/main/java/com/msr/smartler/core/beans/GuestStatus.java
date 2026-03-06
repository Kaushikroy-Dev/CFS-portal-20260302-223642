package com.msr.smartler.core.beans;

public enum GuestStatus
{
     CHECKED_OUT(1), CHECKED_IN(2), FIRST_ENTRY_DUE(4);

    private GuestStatus(int status)
    {
        this.status = status;
    }

    int status;

    public int getStatus()
    {
        return status;
    }
}
