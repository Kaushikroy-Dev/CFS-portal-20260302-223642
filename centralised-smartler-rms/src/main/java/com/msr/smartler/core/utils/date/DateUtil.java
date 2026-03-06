package com.msr.smartler.core.utils.date;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtil implements TimeConstants
{
    public static Date parseISODate(String date)
    {
        return parse(ISO_DATE, date);
    }

    public static String formatISODate(Date date)
    {
        return format(ISO_DATE, date);
    }

    public static Date parseISODateTimeWithSecond(String date)
    {
        return parse(ISO_DATETIME_WITH_SECOND, date);
    }

    public static String formatISODateTimeWithSecond(Date date)
    {
        return format(ISO_DATETIME_WITH_SECOND, date);
    }

    public static Date parseISOTime(String time)
    {
        return parse(ISO_TIME, time);
    }

    public static Date parseISOTimestamp(String dateTime)
    {
        return parse(ISO_DATETIME, dateTime);
    }

    public static String formatISOTimestamp(Date dateTime)
    {
        return format(ISO_DATETIME, dateTime);
    }

    public static Date parseISODateNoSecond(String dateTime)
    {
        return parse(ISO_DATETIME_NO_SECOND, dateTime);
    }

    public static String formatISODateNoSecond(Date date)
    {
        return format(ISO_DATETIME_NO_SECOND, date);
    }

    public static Date getISODateTimeNoSecond(Date date)
    {
        return parse(ISO_DATETIME_NO_SECOND, format(ISO_DATETIME_NO_SECOND, date));
    }

    public static String getISODateTimeStrNoSecond(String dateTime)
    {
        return format(ISO_DATETIME_NO_SECOND, parse(ISO_DATETIME_NO_SECOND, dateTime));
    }

    public static String getISODateTimeWithoutSpace(Date date)
    {
        return format(ISO_DATE_PATTERN3, date);
    }
    
    private static Date parse(String pattern, String txt)
    {
        try
        {
            SimpleDateFormat df = new SimpleDateFormat(pattern);
            Date d = df.parse(txt);

            return d;
        }
        catch (ParseException e)
        {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    public static String getCurrentISODateTime()
    {
        return format(ISO_DATETIME, new Date());
    }

    public static String getFormattedISODateTime(Date date)
    {
        return format(ISO_DATE_TIME, date);
    }

    public static Date getFormattedISODateTime(String normalDate)
    {
        Date date = parse("yyyy-MM-dd HH:mm:ss", normalDate);
        return date;
    }

    public static Date getFormattedISODateTimeNoSecond(String normalDate)
    {
        Date date = parse("yyyy-MM-dd HH:mm", normalDate);
        return date;
    }

    public static String getFormattedISODateTimePattern(Date date)
    {
        return format(ISO_DATETIME_PATTERN, date);
    }

    public static Date getParsedISODateTimePattern(String date)
    {
        return parse(ISO_DATETIME_PATTERN, date);
    }

    public static String getFormattedISODayMonthYearPattern(Date date)
    {
        return format(ISO_DD_MM_YYYY_DATE, date);
    }

    public static Date getParsedISODayMonthYearPattern(String date)
    {
        return parse(ISO_DD_MM_YYYY_DATE, date);
    }
    
    
    public static String getFormattedISODayMonthYearPattern_ddMMyyyy(Date date)
    {
        return format(ISO_DD_MM_YYYY_DATE1, date);
    }

    public static Date getParsedISODayMonthYearPattern__ddMMyyyy(String date)
    {
        return parse(ISO_DD_MM_YYYY_DATE1, date);
    }
    

    public static String format(String pattern, Date date)
    {
        SimpleDateFormat df = new SimpleDateFormat(pattern);
        String d = df.format(date);
        return d;
    }

    public static long parseISODateTime(String dateTime)
    {
        return parse(ISO_DATETIME, dateTime).getTime();
    }

    public static Date parseAvailabilityStartAndEndDate(String date)
    {
        return parse(ISO_DATE_PATTERN1, date);
    }

    public static Date parseAvailabilityStartAndEndTime(String date)
    {
        return parse(ISO_TIME_PATTERN1, date);
    }

    public static String formatAvailabilityStartAndEndDate(Date date)
    {
        return format(ISO_DATE_PATTERN1, date);
    }

    public static String formatAvailabilityStartAndEndTime(Date date)
    {
        return format(ISO_TIME_PATTERN1, date);
    }

    public static Date parsePreparationTime(String date)
    {
        return parse(ISO_TIME_PATTERN2, date);
    }

    public static String formatPreparationTime(Date date)
    {
        return format(ISO_TIME_PATTERN2, date);
    }

    public static String formatYearMonthAndDayPattern(Date date)
    {
        return format(ISO_YEAR_MONTH_DAY_PATTERN, date);
    }

    @SuppressWarnings("deprecation")
    public static String getPreparationTime(Date date)
    {
        int hours = date.getHours();
        int minutes = date.getMinutes();
        minutes = hours * 60 + minutes;
        return String.valueOf(minutes);
    }

    public static Date parseTimePattern3(String date)
    {
        return parse(ISO_TIME_PATTERN3, date);
    }

    public static String formatTimePattern3(Date date)
    {
        return format(ISO_TIME_PATTERN3, date);
    }

    public static Date parseTimeIn24HourFormat(String date)
    {
        return parse(ISO_TIME_24_HOUR_PATTERN, date);
    }

    public static String formatTimeIn24HourFormat(Date date)
    {
        return format(ISO_TIME_24_HOUR_PATTERN, date);
    }

    public static Date parseDatePatter2(String date)
    {
        return parse(ISO_DATE_PATTERN2, date);
    }

    public static Date parseTimePatter4(String date)
    {
        return parse(ISO_TIME_PATTERN4, date);
    }

    public static String formatSecToHHMMSS(int sec)
    {
        int hours = sec / 3600;
        int minutes = (sec % 3600) / 60;
        int seconds = sec % 60;
        String timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        return timeString;
    }
}