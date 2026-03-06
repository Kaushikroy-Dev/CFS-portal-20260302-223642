package com.msr.smartler.hub.ws;

import com.msr.smartler.core.beans.ZenithMessageBean;

public interface ZenithMessageListener
{
    public void processZenithMessageForRoom(ZenithMessageBean msgBean, Integer room);
}
