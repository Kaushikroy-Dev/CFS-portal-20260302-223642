package com.msr.smartler.core.utils.date;

public interface TimeConstants
{
    int    SECONDS_IN_DAY             = (24 * 60 * 60);

    int    MILLIS_IN_DAY              = SECONDS_IN_DAY * 1000;

    String ISO_DATE                   = "yyyy-MM-dd";

    String ISO_TIME                   = "HH:mm:ss";

    String ISO_DATETIME               = "yyyy-MM-dd HH:mm:ss";

    String ISO_DATE_TIME              = "yyyy-MM-dd'T'HH:mm:ss";

    String ISO_DATETIME_NO_SECOND     = "yyyy-MM-dd HH:mm";

    String ISO_DATETIME_PATTERN       = "dd MMM yyyy HH:mm a";

    String ISO_DATETIME_WITH_SECOND   = "dd-MM-yyyy HH:mm:ss";

    String ISO_DD_MM_YYYY_DATE        = "dd MMM yyyy";
    
    String ISO_DD_MM_YYYY_DATE1        = "dd/MM/yyyy";

    String ISO_DATE_PATTERN1          = "MM/dd/yyyy";

    String ISO_DATE_PATTERN2          = "yyMMdd";
    
    String ISO_DATE_PATTERN3          = "ddMMyyyyhhmmss";

    String ISO_TIME_PATTERN1          = "h:mma";

    String ISO_TIME_PATTERN2          = "m";

    String ISO_TIME_PATTERN3          = "h:mm a";

    String ISO_TIME_PATTERN4          = "hhmmss";
    
    String ISO_TIME_24_HOUR_PATTERN   = "HH:mm";

    String ISO_YEAR_MONTH_DAY_PATTERN = "yyyy/MM/dd";
}