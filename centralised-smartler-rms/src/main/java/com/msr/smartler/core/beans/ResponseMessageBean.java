package com.msr.smartler.core.beans;

/**
 * class RequestMessageBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

public class ResponseMessageBean
{

    private String comp;

    private String id;

    private String status;

    private String val;
    
    private Integer room;

    public ResponseMessageBean(String comp, String id, String status)
    {
        this.comp = comp;
        this.id = id;
        this.status = status;
    }

    public ResponseMessageBean(String comp, String id, String status, String value)
    {
        this(comp, id, status);
        this.val = value;
    }
    
    public ResponseMessageBean(String comp, String id, String status, Integer room)
    {
        this(comp, id, status);
        this.room = room;
    }
    
    public ResponseMessageBean(String comp, String id, String status, String value, Integer room)
    {
        this(comp, id, status);
        this.val = value;
        this.room = room;
    }

    public String getComp()
    {
        return comp;
    }

    public String getId()
    {
        return id;
    }

    public String getStatus()
    {
        return status;

    }

    public String getVal()
    {
        return val;
    }

	public void setStatus(String status) 
	{
		this.status = status;
	}

	public void setVal(String val) 
	{
		this.val = val;
	}

	public Integer getRoom() 
	{
		return room;
	}

	public void setRoom(Integer room) 
	{
		this.room = room;
	}
    
}
