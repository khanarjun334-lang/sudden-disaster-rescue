package com.niit.qgj.common;

import java.util.List;

public class PageUtil {
    public static <T> PageResponse<T> of(List<T> list, long total, int page, int size) {
        return new PageResponse<>(page, size, total, list);
    }
}