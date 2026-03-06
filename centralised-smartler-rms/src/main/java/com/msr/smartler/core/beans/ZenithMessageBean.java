package com.msr.smartler.core.beans;

public class ZenithMessageBean
{
    String operation;
    
    Integer room;

    public String getOperation()
    {
        return operation;
    }

    public void setOperation(String operation)
    {
        this.operation = operation;
    }

	public Integer getRoom() {
		return room;
	}

	public void setRoom(Integer room) {
		this.room = room;
	}

	@Override
	public String toString() {
		return "ZenithMessageBean [operation=" + operation + ", room=" + room + "]";
	}
}
