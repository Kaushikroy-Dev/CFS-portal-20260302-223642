package com.msr.smartler.core.appliances.commands.ac;

import com.msr.smartler.core.appliances.AcWithSwing;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class AcSwingOnCommand.java
 * 
 * @author Manoranjan
 * @author $Author: $
 * @version $Revision: $
 * @date Mar 27, 2019
 */
public class AcSwingOnCommand implements Command
{

    private AcWithSwing ac;

    public AcSwingOnCommand(AcWithSwing ac)
    {
        this.ac = ac;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        ac.swingOn(room);
    }


}
