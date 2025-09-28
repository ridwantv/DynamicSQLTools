package id.ridwan.tools.sql;

import java.util.*;

public class DeleteBuilder<T extends DeleteBuilder<T>> {
    protected final StringBuilder sql = new StringBuilder();
    protected final List<Object> params = new ArrayList<>();
    protected final String tableName;
    protected final StringBuilder where = new StringBuilder();
    protected WhereBuilder whereBuilder;

    public DeleteBuilder(String tableName) {
        this.tableName = tableName;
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

    public String toSql() {
        sql.setLength(0);
        sql.append("DELETE FROM ").append(tableName);
        if (!where.isEmpty()) sql.append(where);
        return sql.toString();
    }

    public List<Object> getParams() {
        return params;
    }
}
