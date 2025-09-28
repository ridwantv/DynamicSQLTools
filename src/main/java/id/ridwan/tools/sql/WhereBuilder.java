package id.ridwan.tools.sql;

import java.util.List;

public class WhereBuilder {
    protected final AbstractQuery<?> parent;
    protected final String alias;
    protected final StringBuilder clause;
    protected final List<Object> params;
    protected String currentColumn;

    public WhereBuilder(AbstractQuery<?> parent, String alias, StringBuilder clause, List<Object> params) {
        this.parent = parent;
        this.alias = alias;
        this.clause = clause;
        this.params = params;
    }

    protected WhereBuilder column(String col) {
        currentColumn = col;
        if (!clause.isEmpty() && !clause.toString().endsWith("WHERE ")) clause.append(" AND ");
        clause.append(alias).append(".").append(col);
        return this;
    }

    public WhereBuilder eq(Object value) {
        clause.append(" = ?");
        params.add(value);
        return this;
    }

    public WhereBuilder like(String value) {
        clause.append(" LIKE ?");
        params.add(value);
        return this;
    }

    public WhereBuilder gt(Object value) {
        clause.append(" > ?");
        params.add(value);
        return this;
    }

    public WhereBuilder or() {
        clause.append(" OR ");
        return this;
    }

    public AbstractQuery<?> done() {
        return parent;
    }
}
