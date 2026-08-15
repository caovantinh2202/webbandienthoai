package dao;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

abstract class AdminBaseDAO {

    protected Map<String, Object> mapRow(ResultSet resultSet) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        ResultSetMetaData metaData = resultSet.getMetaData();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            String label = metaData.getColumnLabel(i);
            row.put(label, resultSet.getObject(i));
        }
        return row;
    }

    protected String like(String keyword) {
        return "%" + (keyword == null ? "" : keyword.trim()) + "%";
    }

    protected String safeDirection(String direction) {
        return "desc".equalsIgnoreCase(direction) ? "DESC" : "ASC";
    }

    protected int safePage(int page) {
        return Math.max(1, page);
    }

    protected int safePageSize(int pageSize) {
        if (pageSize < 5) {
            return 5;
        }
        if (pageSize > 50) {
            return 50;
        }
        return pageSize;
    }

    protected String resolveSort(String requestedSort, Map<String, String> allowedSorts, String defaultSort) {
        if (requestedSort == null) {
            return allowedSorts.get(defaultSort);
        }
        String key = requestedSort.toLowerCase(Locale.ROOT);
        return allowedSorts.getOrDefault(key, allowedSorts.get(defaultSort));
    }

    protected String sortKey(String requestedSort, Map<String, String> allowedSorts, String defaultSort) {
        if (requestedSort == null) {
            return defaultSort;
        }
        String key = requestedSort.toLowerCase(Locale.ROOT);
        return allowedSorts.containsKey(key) ? key : defaultSort;
    }
}
