package com.smu.league.feign.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class LOGCREATED {

    private LOGCREATED() {}

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MM");
    private static final DateTimeFormatter YEAR_FMT = DateTimeFormatter.ofPattern("yyyy");
    public static String ATasCODE() {return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss"));}
    public static String AT() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    public static String DATE()  { return LocalDateTime.now().format(DATE_FMT);  }
    public static String MONTH() { return LocalDateTime.now().format(MONTH_FMT); }
    public static String YEAR()  { return LocalDateTime.now().format(YEAR_FMT);  }
}
