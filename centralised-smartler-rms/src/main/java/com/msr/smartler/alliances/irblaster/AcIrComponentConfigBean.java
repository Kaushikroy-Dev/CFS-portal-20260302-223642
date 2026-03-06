package com.msr.smartler.alliances.irblaster;

import java.util.Map;
import java.util.Properties;

public class AcIrComponentConfigBean extends IrComponentConfigBean
{
    private AC_TEMP_COMMAND_TYPE commandType;

    public AcIrComponentConfigBean(String id, Map<String, String> commands, Properties resource,
            IrBlasterConfigBean irBlaster, String cmdType,Integer roomNumber)
    {
        super(id, commands, resource, irBlaster,roomNumber);
        commandType = AC_TEMP_COMMAND_TYPE.getType(cmdType);

    }

    public AC_TEMP_COMMAND_TYPE getCommandType()
    {
        return commandType;
    }

    public enum AC_TEMP_COMMAND_TYPE
    {
        TEMP_CMD_SEPARATE, TEMP_COM_COMMON;

        public static AC_TEMP_COMMAND_TYPE getType(String type)
        {
            switch (type)
            {
                case "AC_RELATIVE":
                    return TEMP_CMD_SEPARATE;

                case "AC_ABSOLUTE":
                    return TEMP_COM_COMMON;

                default:
                    return TEMP_CMD_SEPARATE;

            }
        }
    }

    @Override
    public String toString()
    {
        return "AcIrComponentConfigBean [commandType=" + commandType + "]";
    }

}
