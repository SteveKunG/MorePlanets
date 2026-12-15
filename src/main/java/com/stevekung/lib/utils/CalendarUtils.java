package com.stevekung.lib.utils;

import java.time.LocalDate;
import java.time.ZoneId;

public class CalendarUtils
{
    public static boolean isHalloweenDay()
    {
        return CalendarUtils.getMonth(10) && CalendarUtils.getDay(31, 0);
    }

    public static boolean isChristmasDay()
    {
        return CalendarUtils.getMonth(12) && CalendarUtils.getDay(24, 1);
    }

    public static boolean isMorePlanetsBirthDay()
    {
        return CalendarUtils.getMonth(3) && CalendarUtils.getDay(31, 1);
    }

    public static boolean isSteveKunGBirthDay()
    {
        return CalendarUtils.getMonth(2) && CalendarUtils.getDay(1, 1);
    }

    private static boolean getMonth(int month)
    {
        LocalDate localDate = LocalDate.now(ZoneId.systemDefault());
        return localDate.getMonth().getValue() == month;
    }

    private static boolean getDay(int day, int flag)
    {
        LocalDate localDate = LocalDate.now(ZoneId.systemDefault());

        if (flag == 0)
        {
            return localDate.getDayOfMonth() == day;
        }
        else if (flag == 1)
        {
            return localDate.getDayOfMonth() >= day && localDate.getDayOfMonth() <= day + 2;
        }
        return false;
    }
}