package com.winchannel.traceability.commons.util;


import org.springframework.util.StringUtils;

import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * 日期工具类
 * @author mahongliang
 * @date  2018年8月18日 下午6:55:38
 * @Description 
 * @version
 */
public class DateUtil {

	private static final int ZERO = 0;

	/**
	 * 时间转字符串
	 * @author mahongliang
	 * @date  2018年8月18日 下午6:55:51
	 * @Description 
	 * @param date
	 * @param format
	 * @return
	 */
	public static String format(Date date, String format){
		if(date == null){
			date = new Date();
		}
		if(StringUtils.isEmpty(format)) {
			return null;
		}
		return new SimpleDateFormat(format).format(date);
	}
	
	/**
	 * 时间字符串转日期
	 * @author mahongliang
	 * @date  2018年8月18日 下午8:05:13
	 * @Description 
	 * @param strDate
	 * @param format
	 * @return
	 */
	public static Date toDate(String strDate, String format) {
		if(StringUtils.isEmpty(format)||strDate==null) {
			return null;
		}
		Date date=null;
		try {
			date=new SimpleDateFormat(format).parse(strDate);
		}catch (ParseException e){

		}

		return date;
	}

	public static Date getStartDate(Date startDate){
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(startDate);
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);

		return calendar.getTime();
	}

	public static Date getEndDate(Date endDate){
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(endDate);
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MILLISECOND, 59);

		return calendar.getTime();
	}

	public static Date getEndDate(Date endDate,Integer effectiveDays){
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(endDate);
		calendar.add(Calendar.DATE, effectiveDays);
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MILLISECOND, 59);

		return calendar.getTime();
	}


	//比较时间差
	public static final int daysBetween(Date early, Date late) {

		Calendar calst = Calendar.getInstance();
		Calendar caled = Calendar.getInstance();
		calst.setTime(early);
		caled.setTime(late);
		//设置时间为0时
		calst.set(Calendar.HOUR_OF_DAY, 0);
		calst.set(Calendar.MINUTE, 0);
		calst.set(Calendar.SECOND, 0);
		caled.set(Calendar.HOUR_OF_DAY, 0);
		caled.set(Calendar.MINUTE, 0);
		caled.set(Calendar.SECOND, 0);
		//得到两个日期相差的天数
		int days = ((int) (caled.getTime().getTime() / 1000) - (int) (calst
				.getTime().getTime() / 1000)) / 3600 / 24;

		return days;
	}

	//获取相差 days 天数的时间
	public static Date getNextDay(Date date,int days) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.add(Calendar.DAY_OF_MONTH, days);
		date = calendar.getTime();
		return date;
	}

	public static Date afterDays(final Date date, final int days) {
		Date daysAfter = date;
		if (days > ZERO && date != null) {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, days);
			daysAfter = calendar.getTime();
		}
		return strToDate(new SimpleDateFormat("yyyy-MM-dd").format(daysAfter));
	}

	public static int differentDaysByMillisecond(Date date1, Date date2) {
		Calendar cal1 = Calendar.getInstance();
		cal1.setTime(date1);

		Calendar cal2 = Calendar.getInstance();
		cal2.setTime(date2);
		int day1 = cal1.get(Calendar.DAY_OF_YEAR);
		int day2 = cal2.get(Calendar.DAY_OF_YEAR);

		int year1 = cal1.get(Calendar.YEAR);
		int year2 = cal2.get(Calendar.YEAR);
		//同一年
		if (year1 != year2) {
			int timeDistance = 0;
			for (int i = year1; i < year2; i++) {
				//闰年
				if (i % 4 == 0 && i % 100 != 0 || i % 400 == 0) {
					timeDistance += 366;
				} else    //不是闰年
				{
					timeDistance += 365;
				}
			}

			return timeDistance + (day2 - day1);
		} else    //不同年
		{
			return day2 - day1;
		}
	}

	/**
	 * 将短时间格式字符串转换为时间 yyyy-MM-dd
	 *
	 * @param strDate
	 * @return
	 */
	public static Date strToDate(String strDate) {
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		ParsePosition pos = new ParsePosition(0);
		Date strtodate = formatter.parse(strDate, pos);
		return strtodate;
	}


	public static boolean afterDayValidate(Date date1, Date date2) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String format1 = sdf.format(date1);
		String format2 = sdf.format(date2);
		Date date3 = strToDate(format1);
		Date date4 = strToDate(format2);
        return date3.after(date4);
    }


}
