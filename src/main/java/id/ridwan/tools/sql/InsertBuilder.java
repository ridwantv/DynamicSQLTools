package id.ridwan.tools.sql;

import java.util.*;

public class InsertBuilder<T extends InsertBuilder<T>> {
    protected final StringBuilder sql = new StringBuilder();
    protected final List<Object> params = new ArrayList<>();
    protected final Map<String, Object> values = new LinkedHashMap<>();

    public InsertBuilder() {}

    @SuppressWarnings("unchecked")
    protected T addValue(String column, Object value) {
        values.put(column, value);
        return (T) this;
    }

    public String toSql(String tableName) {
        sql.setLength(0);
        sql.append("INSERT INTO ").append(tableName).append(" (");
        sql.append(String.join(", ", values.keySet()));
        sql.append(") VALUES (");
        sql.append("?,".repeat(values.size()));
        sql.setLength(sql.length() - 1); // remove last comma
        sql.append(")");
        params.clear();
        params.addAll(values.values());
        return sql.toString();
    }

    public List<Object> getParams() {
        return params;
    }
}