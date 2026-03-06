package com.msr.smartler.core.utils;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

import com.google.gson.Gson;
import com.msr.smartler.core.exceptions.MarshalUnmarshalException;

/**
 * class JsonObjectFactory.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 06, 2016
 */

public class JsonObjectFactory
{
    private static final Gson gson = new Gson();

    public static <T> T unmarshal(Class<T> clazz, String json) throws MarshalUnmarshalException
    {
        try
        {
            return gson.fromJson(json, clazz);
        }
        catch (Exception e)
        {
            throw new MarshalUnmarshalException("Error unmarshalling Json response", e);
        }
    }

    public static <T> String marshal(T t, boolean dummy) throws MarshalUnmarshalException
    {
        try
        {
            return gson.toJson(t);
        }
        catch (Exception e)
        {
            throw new MarshalUnmarshalException("Error marshalling class : " + t, e);
        }
    }

    public static <T> String marshal(List<T> list) throws MarshalUnmarshalException
    {
        try
        {
            return gson.toJson(list);
        }
        catch (Exception e)
        {
            throw new MarshalUnmarshalException("Error in marshalling.", e);
        }
    }

    public static String parseXML(String filePath) throws FileNotFoundException, IOException
    {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath)))
        {
            String xmlNodesAsString = "";
            while ((xmlNodesAsString = br.readLine()) != null)
            {
                sb.append(xmlNodesAsString);
            }

        }
        catch (FileNotFoundException e)
        {
            throw new FileNotFoundException();
        }
        catch (IOException e)
        {
            throw new IOException();
        }

        return sb.toString();
    }

}
