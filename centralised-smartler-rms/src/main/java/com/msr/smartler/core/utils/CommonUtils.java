package com.msr.smartler.core.utils;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * class CommonUtils.java
 *
 * @author Debajyoti
 * @author  $Author: $
 * @version $Revision: $
 * @date May 19, 2016
 */


public class CommonUtils
{
    private static final int BUFFER_SIZE = 4096;
    
    public static String hexToBinary(String hex)
    {
        String toReturn = new BigInteger(hex, 16).toString(2);
        return String.format("%" + (hex.length() * 4) + "s", toReturn).replace(' ', '0');
    }
    
    public static void unzip(String zipFilePath, String destDirectory)
    {
        unzip(new File(zipFilePath),destDirectory);
    }
    
    public static void unzip(File zipFile, String destDirectory)
    {
        try
        {

            ZipInputStream zipIn = new ZipInputStream(new FileInputStream(zipFile));
            ZipEntry entry = zipIn.getNextEntry();

            // iterates over entries in the zip file
            while (entry != null)
            {
                String filePath = destDirectory + File.separator + entry.getName();
                if (!entry.isDirectory())
                {
                    // if the entry is a file, extracts it
                    extractFile(zipIn, filePath);
                }
                else
                {
                    // if the entry is a directory, make the directory
                    File dir = new File(filePath);
                    dir.mkdir();
                }
                zipIn.closeEntry();
                entry = zipIn.getNextEntry();
            }
            zipIn.close();
        }
        catch (IOException e)
        {

        }
    }

    public static void extractFile(ZipInputStream zipIn, String filePath) throws IOException
    {
        File theFile = new File(filePath);
        createParentDirectory(theFile);
//        File parentDir = theFile.getParentFile(); 
//        if(!parentDir.exists())
//            parentDir.mkdirs();            
        
        BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath));
        byte[] bytesIn = new byte[BUFFER_SIZE];
        int read = 0;
        while ((read = zipIn.read(bytesIn)) != -1)
        {
            bos.write(bytesIn, 0, read);
        }
        bos.close();
    }

    private static void createParentDirectory(File startFile)
    {
        File parentDir = startFile.getParentFile();
        if(!parentDir.exists())
        {
            File grandParentDir = parentDir.getParentFile();
            
            if(grandParentDir.exists())
                parentDir.mkdir();
            else
                createParentDirectory(parentDir);                
        } 
        return;
    }
    
    public static Integer extractRoomNumberForPath(Path path, String rootDirectory, String fileName)
    {
    	Pattern ROOM_NUMBER_PATTERN = Pattern.compile(rootDirectory+ "(\\d+)/" + fileName);

        Matcher matcher = ROOM_NUMBER_PATTERN.matcher(path.toString());
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        } else {
            throw new IllegalArgumentException("Invalid file path: " + path);
        }
    }
}
