package com.msr.smartler.core.utils.date;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class ModbusCrcChecksumGnenrator
{
    private static int       XOR_CONSTANT    = 40961;

    private static final Log log             = LogFactory.getLog(ModbusCrcChecksumGnenrator.class);

    private static int       SHIFT_XOR_COUNT = 8;

    private static int       DEFAULT_SRC     = 65535; //16 bit number with all bit =1

    public static String getChecksum(String orgHexString)
    {
        //check for null or empty string
        if(StringUtils.isBlank(orgHexString))
        {
            log.error("Empty or null hex string. Aborting...");
            return null;
        }
        //String inputString = "FF 10 00 09 00 01 02 00 05".replaceAll(" ", ""); 
        String inputString = orgHexString.replaceAll(" ", ""); 
        
        //Check for string has even number of hexadecimal characters
        if(inputString.length() % 2 != 0 || !inputString.matches("[0-9A-F]+")) 
        {
            log.error("Invalid hex string. Aborting...");
            return null;
        }
        
        String[] hexNibbles = inputString.split("(?<=\\G..)");
        
        int lastCrc = DEFAULT_SRC; // starting with a 16 bit number with all bit =1
        
        for(String nibble : hexNibbles)
        {
            int nibbleAsInt = Integer.parseInt(nibble, 16);
            lastCrc = getCrcValue(nibbleAsInt,lastCrc);
        }
        
        // the byte position of the resultant number to be reversed as per Modbus Protocol
        String crcAsRevString = String.format("%04X", lastCrc);
        log.debug("crcAsRevString : " + crcAsRevString);
        
        String[] crcAsRevStringComp = crcAsRevString.split("(?<=\\G..)");
        String crcAsString = crcAsRevStringComp[1] + crcAsRevStringComp[0];
        log.debug("CRC : " + crcAsString + " numeric value : " + Integer.parseInt(crcAsString, 16));
        
        return crcAsString;
    }

    private static int getCrcValue(int nibbleAsInt, int lastCrc)
    {
        // at the begining xor with last crc
        int newCrc = lastCrc ^ nibbleAsInt;

        //now shift XOR operation
        for (int i = 0; i < SHIFT_XOR_COUNT; i++)
        {
            //check whether first bit (LSB) is 1 or 0 => whether the number is odd or even respectively
            boolean bXorRqd = newCrc % 2 == 0 ? false : true;

            newCrc >>= 1; // right shift by 1 bit

            //if last bit is 1 do a xor with xor constant
            if (bXorRqd)
                newCrc ^= XOR_CONSTANT;
        }

        return newCrc;
    }
}
