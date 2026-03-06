package com.msr.smartler.core;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * class ApplicationComponentFinder.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date May 12, 2016
 */

@Component("application-component-finder")
public class ApplicationComponentFinder implements ApplicationContextAware
{
    private static ApplicationContext ctx = null;

    public static ApplicationContext getApplicationContext()
    {
        return ctx;
    }

    public void setApplicationContext(ApplicationContext _ctx) throws BeansException
    {
        ctx = _ctx;
    }
}