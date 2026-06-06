package com.live.common.core.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderNoUtil {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofyyyyMMddHHmmss;

    public static String generate() {
        String datePart = LocalDateTime.now().format(FMT);
        String snowflakePart = String.valueOf(SnowflakeIdUtil.nextId());
        return datePart + snowflakePart.substring(snowflakePart.length() - 6);
    }
}
