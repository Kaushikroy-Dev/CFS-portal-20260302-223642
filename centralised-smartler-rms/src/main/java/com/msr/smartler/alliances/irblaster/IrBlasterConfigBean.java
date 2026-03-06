package com.msr.smartler.alliances.irblaster;

/**
* class IrBlasterConfigBean.java
* 
* @author debajyoti
* @author $Author: $
* @version $Revision: $
* @date Sep 22, 2016
*/

public class IrBlasterConfigBean
{
    private String id;

    private String ip;

    private String port;

    public IrBlasterConfigBean(String id, String ip, String port)
    {
        this.id = id;
        this.ip = ip;
        this.port = port;
    }

    public String getId()
    {
        return id;
    }

    public String getIp()
    {
        return ip;
    }

    public String getPort()
    {
        return port;
    }

    @Override
    public String toString()
    {
        return "IrBlasterConfigBean [id=" + id + ", ip=" + ip + ", port=" + port + "]";
    }

    
}
