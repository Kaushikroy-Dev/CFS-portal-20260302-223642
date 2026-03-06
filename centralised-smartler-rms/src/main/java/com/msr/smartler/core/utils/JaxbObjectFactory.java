package com.msr.smartler.core.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

import org.apache.commons.io.IOUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Component;

import com.msr.smartler.core.exceptions.MarshalUnmarshalException;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;

/**
 * class JaxbObjectFactory.java
 *
 * @author Debajyoti
 * @author  $Author: $
 * @version $Revision: $JaxbObjectFactory
 * @date May 06, 2016
 */
@Component
public class JaxbObjectFactory
{
	private static final Log log = LogFactory.getLog(JaxbObjectFactory.class);
    public static <T> T unmarshal(Class<T> clazz, String xml) throws MarshalUnmarshalException
    {
        try
        {
            JAXBContext context = JAXBContext.newInstance(clazz);
            Object obj = context.createUnmarshaller().unmarshal(new StringReader(xml));

            try
            {
                return clazz.cast(obj);
            }
            catch (ClassCastException exc)
            {
                throw new MarshalUnmarshalException("Expected class " + clazz + " but was " + obj.getClass(), exc);
            }
        }
        catch (JAXBException exc)
        {
        	log.error(exc.getMessage(),exc);
            throw new MarshalUnmarshalException("Error unmarshalling XML response", exc);
        }
    }

    public static <T> T unmarshal(Class<T> clazz, File file) throws MarshalUnmarshalException

    {
        try
        {
            String data = IOUtils.toString(new FileInputStream(file));
            return unmarshal(clazz, data);
        }
        catch (FileNotFoundException e)
        {
            throw new MarshalUnmarshalException("Error in finding file : " + file.getName(), e);
        }
        catch (IOException e)
        {
            throw new MarshalUnmarshalException("Can't read file : " + file.getName(), e);
        }

    }

    public static <T> String marshal(Class<T> clazz, T t) throws MarshalUnmarshalException
    {
        try
        {
            StringWriter sw = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(clazz);
            context.createMarshaller().marshal(t, sw);
            return sw.toString();
        }
        catch (JAXBException e)
        {
            throw new MarshalUnmarshalException("Error marshalling class : " + clazz, e);
        }
    }

    public static <T> String marshal(Class<T> clazz, T t, String configPath)
            throws MarshalUnmarshalException, IOException
    {
        try
        {
            StringWriter sw = new StringWriter();
            JAXBContext context = JAXBContext.newInstance(clazz);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            marshaller.marshal(t, sw);
            marshaller.marshal(t, new File(configPath));
            return sw.toString();
        }
        catch (JAXBException e)
        {
            throw new MarshalUnmarshalException("Error marshalling class : " + clazz, e);
        }
    }
}
