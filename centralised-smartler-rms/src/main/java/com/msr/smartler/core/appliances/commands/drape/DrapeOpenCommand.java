package com.msr.smartler.core.appliances.commands.drape;

import com.msr.smartler.core.appliances.Drape;
import com.msr.smartler.core.appliances.commands.Command;
import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class DrapeOpenCommand.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

public class DrapeOpenCommand implements Command
{
    Drape drape;

    public DrapeOpenCommand(Drape drape)
    {
        this.drape = drape;
    }

    @Override
    public void execute(Integer room) throws OperationFailedException
    {
        drape.open(room);

    }

}
