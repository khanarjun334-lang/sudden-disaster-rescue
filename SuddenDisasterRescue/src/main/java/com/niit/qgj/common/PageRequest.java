package com.niit.qgj.common;

public class PageRequest {
    private int page = 0; // 从0开始
    private int size = 10;

    public PageRequest() {}
    public PageRequest(int page, int size) {
        this.page = Math.max(page, 0);
        this.size = Math.max(size, 1);
    }

    public int getPage() { return page; }
    public int getSize() { return size; }
    public void setPage(int page) { this.page = Math.max(page, 0); }
    public void setSize(int size) { this.size = Math.max(size, 1); }

    public int getOffset() { return page * size; }
}