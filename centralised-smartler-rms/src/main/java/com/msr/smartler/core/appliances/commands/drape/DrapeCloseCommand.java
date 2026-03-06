package com.msr.smartler.core.appliances.commands.drape;

import com.msr.smartler.core.appliances.Drape;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class DrapeCloseCommand.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

public class DrapeCloseCommand implements Command
{
    Drape drape;

    public DrapeCloseCommand(Drape drape)
    {
        this.drape = drape;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        drape.close(room);

    }

}
