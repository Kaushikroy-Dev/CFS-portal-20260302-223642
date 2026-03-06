package com.msr.smartler.alliances.irblaster;

/**
* class MsrIPIRConfigBean.java
* 
* @author Manoranjan
* @author $Author: $
* @version $Revision: $
* @date June 28, 2017
*/
public class MsrIPIRConfigBean extends IrBlasterConfigBean
{
    String connector;

    public MsrIPIRConfigBean(String id, String ip, String port, String connector)
    {
        super(id, ip, port);
        this.connector = connector;
    }

    public String getConnector()
    {
        return connector;
    }

    @Override
    public String toString()
    {
        return "MsrIPIRConfigBean [connector=" + connector + "]";
    }
    
    
}
