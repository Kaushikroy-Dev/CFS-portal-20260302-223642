package com.msr.smartler.core.appliances.commands.ac;

import com.msr.smartler.core.appliances.AcWithOperationalMode;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class AcSetModeCommand.java
 * 
 * @author Manoranjan
 * @author $Author: $
 * @version $Revision: $
 * @date Mar 27, 2019
 */
public class AcSetModeCommand implements Command
{

    private AcWithOperationalMode ac;

    public AcSetModeCommand(AcWithOperationalMode ac)
    {
        this.ac = ac;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        ac.setMode(room);
    }
}
