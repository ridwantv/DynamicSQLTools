package id.ridwan.tools.sql;

import java.util.*;

public class UpdateBuilder<T extends UpdateBuilder<T>> {
    protected final StringBuilder sql = new StringBuilder();
    protected final List<Object> params = new ArrayList<>();
    protected final Map<String, Object> sets = new LinkedHashMap<>();
    protected final StringBuilder where = new StringBuilder();
    protected WhereBuilder whereBuilder;

    public UpdateBuilder() {}

    @SuppressWarnings("unchecked")
    protected T set(String column, Object value) {
        sets.put(column, value);
        return (T) this;
    }

    public <W extends WhereBuilder> W whereBuilder(W builder) {
        this.whereBuilder = builder;
        return builder;
    }

    public void setWhereClause(String clause, List<Object> params) {
        this.where.setLength(0);
        if (clause != null && !clause.isBlank()) this.where.append(clause);
        this.params.addAll(params);
    }

    /** Build the final SQL string */
    public String toSql(String tableName) {
        sql.setLength(0);
        sql.append("UPDATE ").append(tableName).append(" SET ");
        for (String col : sets.keySet()) {
            sql.append(col).append(" = ?, ");
        }
        sql.setLength(sql.length() - 2); // remove trailing comma

        params.clear();
        params.addAll(sets.values());

        if (!where.isEmpty()) sql.append(where);

        return sql.toString();
    }

    public List<Object> getParams() {
        return params;
    }
}
