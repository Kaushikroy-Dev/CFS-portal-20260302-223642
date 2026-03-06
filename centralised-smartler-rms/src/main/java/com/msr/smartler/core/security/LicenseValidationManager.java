package com.msr.smartler.core.security;

import java.util.Date;

import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.msr.smartler.core.utils.SmartlerPropertiesManager;
import com.msr.smartler.core.utils.date.DateUtil;

@Component(value = "license-validator")
public class LicenseValidationManager
{
    private static final Logger     logger = LogManager.getLogger(LicenseValidationManager.class);
    
    @Autowired
    EncryptorFactory encrypterFactory;
    
    @PostConstruct
    public void init()
    {
        validateSoftwareLicense();
    }
    
    @Scheduled(cron = "0 0 7 * * *")
    public void validateSoftwareLicense()
    {
        String encryptedToken = SmartlerPropertiesManager.getExpiryTimeStamp();
        if(StringUtils.isEmpty(encryptedToken))
        {
            logger.fatal("No license expiry token found. Quiting application...");
            System.exit(1);
        }
        
        StringEncryptor encryptor = encrypterFactory.getStringEncryptor();
        
        try
        {
            String strTimeStamp = encryptor.decrypt(encryptedToken);
            long timestampInMillisec = Long.parseLong(strTimeStamp);
            Date expiryDate = new Date(timestampInMillisec);
            Date currDate = new Date();
            if(expiryDate.before(currDate))
            {
                logger.fatal("Software license expired on " + DateUtil.formatISODateTimeWithSecond(expiryDate) + ". Please contact MSR Office. Quiting application...");
                System.exit(1);
            }
            else
            {
                logger.info("Software license valid till : " + DateUtil.formatISODateTimeWithSecond(expiryDate));
            }
        }
        catch(Exception e)
        {
            logger.fatal("Error in processing license token. Quiting application...");
            System.exit(1);
        }
    }
}
