package com.msr.smartler.core.serial.reader.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import com.msr.smartler.core.MultiSerialCommFeedbackListener;
import com.msr.smartler.core.SerialCommFeedbackListener;
import com.msr.smartler.core.serial.SerialDisconnect;
import com.msr.smartler.core.serial.reader.SerialReader;

public class InterelSerialReader extends SerialReader
{

    public static final String NAME                      = "INTEREL";

    private static final int   PRI_FEED_BACK_START_BYTE  = 0;

    private static final int   PRI_FEED_BACK_SECOND_BYTE = 3;

    private static final int   SEC_FEED_BACK_START_BYTE  = 1;

    private static final int   SEC_FEED_BACK_SECOND_BYTE = 6;

    private static final int   SEC_FEED_BACK_BYTE_LENGTH = 8;

    public InterelSerialReader(String portName, List<MultiSerialCommFeedbackListener> listeners, InputStream in,
            SerialDisconnect serialDisconnect)
    {
        super(portName, listeners, in, serialDisconnect);
    }

    public InterelSerialReader(String portName, InputStream in, SerialDisconnect serialDisconnect,
            List<SerialCommFeedbackListener> listeners)
    {
        super(portName, in, serialDisconnect, listeners);
    }

    @Override
    protected boolean processedData() throws IOException
    {
        List<Integer> intFeedbackList = new ArrayList<>();
        boolean bGotFirstPrimaryByte = false;
        boolean bGotSecondPrimaryByte = false;
        boolean bGotFirstSecondaryByte = false;
        boolean bGotSecondSecondaryByte = false;
        int feedbackByteLength = 0;

        // for reading the first 2 bytes starting with valid start byte
        while (true)
        {
            int c = in.read();
            //log.debug("read data : " + c);
            if (bGotSecondPrimaryByte)
            {
                //log.debug("breaking loop after receiving second primary byte");
                intFeedbackList.add(c);
                feedbackByteLength = c;
                break;
            }
            else if (bGotSecondSecondaryByte)
            {
                //log.debug("breaking loop after receiving second secondary byte");
                intFeedbackList.add(c);
                feedbackByteLength = SEC_FEED_BACK_BYTE_LENGTH;
                break;
            }
            //log.debug("bGotFirstPrimaryByte : "+ bGotFirstPrimaryByte + " bGotSecondPrimaryByte : " + bGotSecondPrimaryByte + " bGotFirstSecondaryByte : "
            //+ bGotFirstSecondaryByte+ " bGotSecondSecondaryByte : "+ bGotSecondSecondaryByte);
            if ((bGotFirstPrimaryByte || c == PRI_FEED_BACK_START_BYTE) && !bGotFirstSecondaryByte) // if reading of secondary bytes not yet started
            {
                //log.debug("Processing for primary port by " + this.hashCode());
                intFeedbackList.add(c);
                if (bGotFirstPrimaryByte)
                {
                    if (c == PRI_FEED_BACK_SECOND_BYTE)
                    {
                        //log.debug("Primary port second byte received");
                        bGotSecondPrimaryByte = true;
                    }
                    else
                    {
                        //log.debug("Primary port second byte not received. resetting first byte");
                        bGotFirstPrimaryByte = false;
                        intFeedbackList.clear();
                        if (c == PRI_FEED_BACK_START_BYTE)
                        {
                            //log.debug("Primary port first byte received (2)");
                            intFeedbackList.add(c);
                            bGotFirstPrimaryByte = true;
                        }
                    }
                }
                else if (c == PRI_FEED_BACK_START_BYTE)
                {
                    //log.debug("Primary port first byte received (1)");
                    bGotFirstPrimaryByte = true;
                }
            }
            else if (bGotFirstSecondaryByte || c == SEC_FEED_BACK_START_BYTE)
            {
                //log.debug("Processing for secondary port by " + this.hashCode());
                intFeedbackList.add(c);
                if (bGotFirstSecondaryByte)
                {
                    if (c == SEC_FEED_BACK_SECOND_BYTE)
                    {
                        //log.debug("Seconday port second byte received");
                        bGotSecondSecondaryByte = true;
                    }
                    else
                    {
                        //log.debug("Secondary port second byte not received. resetting first byte");
                        bGotFirstSecondaryByte = false;
                        intFeedbackList.clear();
                        if (c == SEC_FEED_BACK_START_BYTE)
                        {
                            //log.debug("Secondary port first byte received (2)");
                            intFeedbackList.add(c);
                            bGotFirstSecondaryByte = true;
                        }
                    }
                }
                else if (c == SEC_FEED_BACK_START_BYTE)
                {
                    //log.debug("Secondary port first byte received (1)");
                    bGotFirstSecondaryByte = true;
                }
            }
        }

        //log.debug("Total feedback byte length : " + feedbackByteLength);

        if (bGotSecondPrimaryByte)
        {
            // we have to to read no of bytes specified plus 2 CRC bytes
            for (int i = 0; i < (feedbackByteLength + 2);)
            {
                int c = in.read();
                intFeedbackList.add(c);
                i++;
            }
        }
        if (bGotSecondSecondaryByte)
        {
            // we have already read the first 3 bytes in the above loop, so let's start from the 4th ones
            for (int i = 3; i < feedbackByteLength;)
            {
                int c = in.read();
                intFeedbackList.add(c);
                i++;
            }
        }
        sb = new StringBuilder();
        for (int val : intFeedbackList)
        {
            sb.append(String.format("%02X", val));
        }
        return true;
    }

    @Override
    public String getName()
    {
        return NAME;
    }
}
