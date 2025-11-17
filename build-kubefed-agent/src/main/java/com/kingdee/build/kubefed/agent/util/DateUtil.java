package com.kingdee.build.kubefed.agent.util;

import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * @Author: chris_min
 * @Date: 2021/1/19 10:57
 * 常用工具
 */
public class DateUtil {
    /**
     * 日期格式yyyy-MM-dd
     */
    public static String DATE_PATTERN = "yyyy-MM-dd";

    public static String TIME_PATTERN = "HH:mm:ss";
    /**
     * 日期时间格式yyyy-MM-dd HH:mm:ss
     */
    public static String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";


    public static String DATETIMEPATTERN = "yyyyMMddHHmmssS";
    /**
     * @Description //获取随机数
     * @param: seed 指定值做计算
     * @param: bound 随机数范围0-bound
     * @Return int
     **/
    public static int getRandom(Long seed, Integer bound) {
        SecureRandom random = new SecureRandom();
        random.setSeed(seed);
        return random.nextInt(bound);
    }

    /**
     * @Description //获取随机数，默认当前时间做计算
     * @param: bound 随机数范围0-bound
     * @Return int
     **/
    public static int getRandom(Integer bound) {
        SecureRandom random = new SecureRandom();
        return random.nextInt(bound);
    }

    /**
     * 获得当前的日期毫秒
     */
    public static long nowTimeMillis() {
        return System.currentTimeMillis();
    }

    /**
     * 获得当前的时间戳
     */
    public static Timestamp nowTimeStamp() {
        return new Timestamp(nowTimeMillis());
    }

    /**
     * 把String 日期转换成long型日期(秒)；
     *
     * @param date   String 型日期；
     * @param format 日期格式；
     * @return long
     */
    public static long stringToLong(String date, String format) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        Date d = sdf.parse(date);
        return d.getTime() / 1000;

    }

    /**
     * 传入时间字符串及时间格式，返回对应的Date对象
     *
     * @param date   时间字符串
     * @param format 时间格式
     * @return Date
     */
    public static Date stringToDate(String date, String format) throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
        return simpleDateFormat.parse(date);
    }


    /**
     * date转指定格式string
     *
     * @param date
     * @param format
     * @return String
     */
    public static String dateToString(Date date, String format) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
        if (date == null) {
            return null;
        }
        return simpleDateFormat.format(date);
    }

    /**
     * 时间戳数型日期转转指定格式String
     *
     * @param date
     * @param format
     * @return String
     */
    public static String longToString(long date, String format) {
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        Date d = new Date(date);
        return sdf.format(d);
    }

    public static long getAppointTimes(int hours) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hours);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return (long) (cal.getTimeInMillis() / 1000);
    }

    public static boolean currentDate(String date, String pattern) {
        boolean flag = false;
        long zero = getAppointTimes(0);
        long twentyFour = getAppointTimes(24);
        long now = 0;
        try {
            now = stringToLong(date, pattern);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        if (now >= zero && now < twentyFour) {
            flag = true;
        }
        return flag;

    }

    /**
     * Date转LocalDateTime
     *
     * @param date Date对象
     * @return
     */
    public static LocalDateTime dateToLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    /**
     * LocalDateTime转换为Date
     *
     * @param dateTime LocalDateTime对象
     * @return
     */
    public static Date localDateTimeToDate(LocalDateTime dateTime) {
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 格式化时间-默认yyyy-MM-dd HH:mm:ss格式
     *
     * @param dateTime LocalDateTime对象
     * @return
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        return formatDateTime(dateTime, DATE_TIME_PATTERN);
    }

    /**
     * 按pattern格式化时间-默认yyyy-MM-dd HH:mm:ss格式
     *
     * @param dateTime LocalDateTime对象
     * @param pattern  要格式化的字符串
     * @return
     */
    public static String formatDateTime(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) {
            return null;
        }
        if (pattern == null || pattern.isEmpty()) {
            pattern = DATE_TIME_PATTERN;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return dateTime.format(formatter);
    }


    /**
     * long转 LocalDateTime
     *
     * @param timestamp
     * @return
     */
    public static LocalDateTime getDateTimeOfTimestamp(long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        ZoneId zone = ZoneId.systemDefault();
        return LocalDateTime.ofInstant(instant, zone);
    }

    /**
     * String 转 LocalDateTime
     *
     * @param time
     * @return
     */

    public static LocalDateTime parseStringToDateTime(String time) {
        return parseStringToDateTime(time, DateUtil.DATE_TIME_PATTERN);
    }


    /**
     * 获取字符串的现在时间
     * @param format
     * @return
     */
    public static String formatNow(String format) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(format));
    }

    /**
     * String 转 LocalDateTime
     *
     * @param time
     * @return
     */

    public static LocalDateTime parseStringToDateTime(String time, String pattern) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern(pattern);
        return LocalDateTime.parse(time, df);
    }



    public static long getEndOfDay(Date date) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());;
        LocalDateTime endOfDay = localDateTime.with(LocalTime.MAX);
        Date date1=Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
        return date1.getTime();
    }


    public static long getStartOfDay(Date date) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);
        Date date1=Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
        return date1.getTime();
    }


    public static String getCorrectGitlabTime(Date date){
        long correctLong=date.getTime();
        return longToString(correctLong,DATE_TIME_PATTERN);
    }

    /**
     * 获取当年的第一天
     * @param
     * @return
     */
    public static Date getCurrYearFirst(){
        Calendar currCal=Calendar.getInstance();
        int currentYear = currCal.get(Calendar.YEAR);
        return getYearFirst(currentYear);
    }

    /**
     * 获取某年第一天日期
     * @param year 年份
     * @return Date
     */
    public static Date getYearFirst(int year){
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(Calendar.YEAR, year);
        Date currYearFirst = calendar.getTime();
        return currYearFirst;
    }

    public static String getYesterDay(){
        Date date=new Date();
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
//把日期往前减少一天，若想把日期向后推一天则将负数改为正数
        calendar.add(Calendar.DATE,-1);
        date=calendar.getTime();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        return formatter.format(date);
    }

    /**
     * 获取一年前的今天的初始时间
     * @return
     */
    public static long getPreYearNowTime(){
        LocalDate now = LocalDate.now();
        LocalDate localDate = now.plusYears(-1);
        return localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public static String getTimePattern(){
        LocalDateTime localDateTime=LocalDateTime.now();
        return formatDateTime(localDateTime,DATE_TIME_PATTERN);
    }




    public static void main(String[] args) throws Exception{
        LocalDateTime localDateTime=LocalDateTime.now();
        System.out.println(formatDateTime(localDateTime,DATETIMEPATTERN));
    }

}
