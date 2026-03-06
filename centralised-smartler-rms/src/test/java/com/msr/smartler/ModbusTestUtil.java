package com.msr.smartler;

public class ModbusTestUtil 
{
	private static int XOR_CONSTANT = 40961;
	
	private static int SHIFT_XOR_COUNT = 8;
	
	public static void main(String[] args)
	{
		String inputString = "00030200F8"; //F70302640008 (10FD) | 1103006B0003 (7687) | 110306AE4156524340 (49AD) | 00030200F8 (8406) 
		String[] hexNibbles = inputString.split("(?<=\\G..)");
		
		int lastCrc = 65535; // starting with a 16 bit number with all bit =1
		
		for(String nibble : hexNibbles)
		{
			int nibbleAsInt = Integer.parseInt(nibble, 16);
			lastCrc = getCrcValue(nibbleAsInt,lastCrc);
		}
		
		// the byte position of the resultant number to be reversed as per Modbus Protocol
		String crcAsRevString = String.format("%04X", lastCrc);
		String[] crcAsRevStringComp = crcAsRevString.split("(?<=\\G..)");
		String crcAsString = crcAsRevStringComp[1] + crcAsRevStringComp[0];
		System.out.println("CRC : " + crcAsString + " numeric value : " + Integer.parseInt(crcAsString, 16));
	}
	
	private static int  getCrcValue(int nibbleAsInt, int lastCrc)
	{
		// at the begining xor with last crc
		int newCrc = lastCrc ^ nibbleAsInt;
		
		//now shift XOR operation
		for(int i = 0; i < SHIFT_XOR_COUNT; i++)
		{
			//check whether first bit (LSB) is 1 or 0 => whether the number is odd or even respectively
			boolean bXorRqd = newCrc % 2 == 0 ? false : true;
			
			newCrc >>= 1; // right shift by 1 bit
		
			//if last bit is 1 do a xor with xor constant
			if(bXorRqd)
				newCrc ^= XOR_CONSTANT;
		}
		
		return newCrc;
	}
}
