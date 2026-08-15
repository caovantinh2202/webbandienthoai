package model;

import java.util.Collections;
import java.util.List;

public class AdminPage<T> {

    private final List<T> items;
    private final int page;
    private final int pageSize;
    private final int totalItems;
    private final String keyword;
    private final String sort;
    private final String direction;
    private final String queryString;

    public AdminPage(List<T> items, int page, int pageSize, int totalItems,
            String keyword, String sort, String direction, String queryString) {
        this.items = items == null ? Collections.emptyList() : items;
        this.page = Math.max(1, page);
        this.pageSize = Math.max(1, pageSize);
        this.totalItems = Math.max(0, totalItems);
        this.keyword = keyword == null ? "" : keyword;
        this.sort = sort == null ? "" : sort;
        this.direction = direction == null ? "asc" : direction;
        this.queryString = queryString == null ? "" : queryString;
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public int getTotalPages() {
        return Math.max(1, (int) Math.ceil(totalItems * 1.0 / pageSize));
    }

    public int getOffset() {
        return (page - 1) * pageSize;
    }

    public boolean isHasPrevious() {
        return page > 1;
    }

    public boolean isHasNext() {
        return page < getTotalPages();
    }

    public String getKeyword() {
        return keyword;
    }

    public String getSort() {
        return sort;
    }

    public String getDirection() {
        return direction;
    }

    public String getReverseDirection() {
        return "asc".equalsIgnoreCase(direction) ? "desc" : "asc";
    }

    public String getQueryString() {
        return queryString;
    }
}
