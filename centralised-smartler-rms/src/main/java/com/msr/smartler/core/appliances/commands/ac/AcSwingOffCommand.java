package com.msr.smartler.core.appliances.commands.ac;

import com.msr.smartler.core.appliances.AcWithSwing;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class AcSwingOffCommand.java
 * 
 * @author Manoranjan
 * @author $Author: $
 * @version $Revision: $
 * @date Mar 27, 2019
 */
public class AcSwingOffCommand implements Command
{
    private AcWithSwing ac;

    public AcSwingOffCommand(AcWithSwing ac)
    {
        this.ac = ac;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        ac.swingOff(room);
    }
}
