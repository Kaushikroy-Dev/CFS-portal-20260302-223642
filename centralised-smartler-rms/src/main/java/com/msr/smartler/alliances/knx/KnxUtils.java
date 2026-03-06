package com.msr.smartler.alliances.knx;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import tuwien.auto.calimero.GroupAddress;
import tuwien.auto.calimero.dptxlator.DPTXlator2ByteFloat;
import tuwien.auto.calimero.dptxlator.DPTXlator3BitControlled;
import tuwien.auto.calimero.dptxlator.DPTXlator4ByteFloat;
import tuwien.auto.calimero.dptxlator.DPTXlator8BitUnsigned;
import tuwien.auto.calimero.dptxlator.DPTXlatorBoolean;
import tuwien.auto.calimero.exception.KNXException;
import tuwien.auto.calimero.exception.KNXFormatException;
import tuwien.auto.calimero.exception.KNXTimeoutException;
import tuwien.auto.calimero.link.KNXLinkClosedException;
import tuwien.auto.calimero.process.ProcessCommunicator;
import tuwien.auto.calimero.process.ProcessEvent;

import com.msr.smartler.core.exceptions.OperationFailedException;

/**
 * class KnxUtils.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date June 7, 2016
 */

public class KnxUtils
{
    private static final Log log = LogFactory.getLog(KnxUtils.class);

    public static boolean sendCommand(final ProcessCommunicator pc, String deviceAddress, boolean value, Integer room)
            throws OperationFailedException, KNXLinkClosedException
    {

        try
        {
            GroupAddress gp = new GroupAddress(deviceAddress);
            pc.write(gp, value);
            log.info("Sent message to device with address " + deviceAddress + " successfully " + " room=" + room);

            return true;
        }
        catch (KNXFormatException e)
        {
            throw new OperationFailedException(
                    "Could not obtain KNX GroupAddress from string provided. Aborting send " + " room=" + room, e);

        }
        catch (KNXTimeoutException e)
        {
            throw new OperationFailedException(
                    "Timeout ocurred while trying to send a write to the KNX network. Aborting send. " + " room="
                            + room,
                    e);

        }

    }

    public static boolean sendCommand(final ProcessCommunicator pc, String deviceAddress, int value, String scaling,
            Integer room) throws OperationFailedException, KNXException
    {

        try
        {
            GroupAddress gp = new GroupAddress(deviceAddress);
            pc.write(gp, value, scaling);
            log.info("Sent message to device with address " + deviceAddress + " successfully with value " + value
                    + " room=" + room);

            return true;
        }
        catch (KNXFormatException e)
        {
            throw new OperationFailedException(
                    "Could not obtain KNX GroupAddress from string provided. Aborting send " + " room=" + room, e);
        }

    }

    public static boolean sendAcSetTempCommand(final ProcessCommunicator pc, String deviceAddress, double value,
            Integer room) throws OperationFailedException, KNXException
    {

        try
        {
            GroupAddress gp = new GroupAddress(deviceAddress);
            pc.write(gp, (float) value, false);

            log.info("Sent message to device with address " + deviceAddress + " successfully");

            return true;
        }
        catch (KNXFormatException e)
        {
            throw new OperationFailedException("Could not obtain KNX GroupAddress from string provided. Aborting send",
                    e);
        }

    }

    public static boolean asBool(final ProcessEvent e) throws KNXFormatException
    {
        final DPTXlatorBoolean t = new DPTXlatorBoolean(DPTXlatorBoolean.DPT_BOOL);
        t.setData(e.getASDU());
        return t.getValueBoolean();
    }

    public static int asUnsigned(final ProcessEvent e, final String scale) throws KNXFormatException
    {
        final DPTXlator8BitUnsigned t = new DPTXlator8BitUnsigned(scale);
        t.setData(e.getASDU());
        return t.getValueUnsigned();
    }

    public static int asControl(final ProcessEvent e) throws KNXFormatException
    {
        final DPTXlator3BitControlled t = new DPTXlator3BitControlled(DPTXlator3BitControlled.DPT_CONTROL_DIMMING);
        t.setData(e.getASDU());
        return t.getValueSigned();
    }

    public static double asFloat(final ProcessEvent e, final boolean from4ByteFloat) throws KNXFormatException
    {
        if (from4ByteFloat)
        {
            final DPTXlator4ByteFloat t = new DPTXlator4ByteFloat(DPTXlator4ByteFloat.DPT_TEMPERATURE_DIFFERENCE);
            t.setData(e.getASDU());
            return t.getValueFloat();
        }
        else
        {
            final DPTXlator2ByteFloat t = new DPTXlator2ByteFloat(DPTXlator2ByteFloat.DPT_TEMPERATURE_DIFFERENCE);
            t.setData(e.getASDU());
            return t.getValueFloat();
        }
    }

    //    public static int getPercentageToDecimal(int percentageValue)
    //    {
    //        int dec = ((percentageValue * 255) / 100);
    //        return dec;
    //    }

}