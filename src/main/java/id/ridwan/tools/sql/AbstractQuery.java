package id.ridwan.tools.sql;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public abstract class AbstractQuery<T extends AbstractQuery<T>> {

    protected final String table;
    protected final String alias;
    protected final StringBuilder select = new StringBuilder();
    protected final StringBuilder joins = new StringBuilder();
    protected final StringBuilder where = new StringBuilder();
    protected final StringBuilder groupBy = new StringBuilder();
    protected final StringBuilder having = new StringBuilder();
    protected final StringBuilder orderBy = new StringBuilder();
    protected final List<Object> params = new ArrayList<>();
    protected boolean distinct = false;
    protected Integer limit;
    protected Integer offset;

    private static final AtomicInteger aliasCounter = new AtomicInteger(0);

    public AbstractQuery(Class<?> entityClass) {
        this.table = toSnakeCase(entityClass.getSimpleName());
        this.alias = "t" + aliasCounter.getAndIncrement();
    }

    public SelectBuilder<T> select() {
        return new SelectBuilder<>((T) this, alias, select);
    }

    public T distinct() {
        this.distinct = true;
        return (T) this;
    }

    public <R> JoinBuilder<?, ?> innerJoin(Class<R> rightEntityClass) {
        return new JoinBuilder<>(this, "INNER JOIN", rightEntityClass);
    }

    public <R> JoinBuilder<?, ?> leftJoin(Class<R> rightEntityClass) {
        return new JoinBuilder<>(this, "LEFT JOIN", rightEntityClass);
    }

    public <R> JoinBuilder<?, ?> rightJoin(Class<R> rightEntityClass) {
        return new JoinBuilder<>(this, "RIGHT JOIN", rightEntityClass);
    }

    public T groupBy(String... columns) {
        if (groupBy.isEmpty()) groupBy.append(" GROUP BY ");
        for (String col : columns) {
            groupBy.append(alias).append(".").append(toSnakeCase(col)).append(", ");
        }
        groupBy.setLength(groupBy.length() - 2);
        return (T) this;
    }

    public T limit(int limit) {
        this.limit = limit;
        return (T) this;
    }

    public T offset(int offset) {
        this.offset = offset;
        return (T) this;
    }

    public String toSql() {
        StringBuilder sql = new StringBuilder("SELECT ");
        if (distinct) sql.append("DISTINCT ");
        sql.append(!select.isEmpty() ? select : alias + ".*");
        sql.append(" FROM ").append(table).append(" ").append(alias);
        sql.append(joins);
        sql.append(where);
        sql.append(groupBy);
        sql.append(having);
        sql.append(orderBy);
        if (limit != null) sql.append(" LIMIT ").append(limit);
        if (offset != null) sql.append(" OFFSET ").append(offset);
        return sql.toString();
    }

    public List<Object> getParams() {
        return params;
    }

    protected String toSnakeCase(String name) {
        StringBuilder sb = new StringBuilder();
        for (char c : name.toCharArray()) {
            if (Character.isUpperCase(c)) sb.append('_').append(Character.toLowerCase(c));
            else sb.append(c);
        }
        return sb.toString();
    }
}
