package com.msr.smartler.alliances.irblaster;

public class ProxyIrblasterConfigBean extends IrBlasterConfigBean
{

    private String stbGuid;
    
    public ProxyIrblasterConfigBean(String id, String ip, String port)
    {
        super(id, ip, port);
    }

    public String getStbGuid()
    {
        return stbGuid;
    }

    public void setStbGuid(String stbGuid)
    {
        this.stbGuid = stbGuid;
    }

    @Override
    public String toString()
    {
        return "ProxyIrblasterConfigBean [stbGuid=" + stbGuid + "]";
    }
    
    
}
