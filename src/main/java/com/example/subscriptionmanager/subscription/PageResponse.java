package com.example.subscriptionmanager.subscription;

import java.util.List;

public class PageResponse<T> {
    private final List<T> content;
    private final int pageNo;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    public PageResponse(List<T> content, int pageNo, int size, long totalElements, int totalPages) {
        this.content = content;
        this.pageNo = pageNo;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
    }

    public List<T> getContent() {
        return content;
    }

    public int getPageNo() {
        return pageNo;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }
}
