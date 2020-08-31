package com.bjy.study.common;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtil implements Serializable {

    /**
     * @param format
     * @param str
     * @return
     */
    public static Date getStrToDate(String format, String str) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat();
        simpleDateFormat.applyPattern(format);
        try {
            return simpleDateFormat.parse(str);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 比较startDate和endDate哪个大，
     * startDate大返回true，否则返回false
     * @param startDate
     * @param endDate
     * @return
     */
    public static boolean compareDate(Date startDate,Date endDate){


        return startDate.getTime()>endDate.getTime();
    }
}
