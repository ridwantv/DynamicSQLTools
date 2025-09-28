package id.ridwan.tools.sql;

public class OrderByBuilder {
    protected final AbstractQuery<?> parent;
    protected final String alias;
    protected final StringBuilder orderBy;
    protected String currentColumn;

    public OrderByBuilder(AbstractQuery<?> parent, String alias, StringBuilder orderBy) {
        this.parent = parent;
        this.alias = alias;
        this.orderBy = orderBy;
    }

    public OrderByBuilder column(String col) {
        currentColumn = col;
        return this;
    }

    public OrderByBuilder asc() {
        orderBy.append(alias).append(".").append(currentColumn).append(" ASC, ");
        return this;
    }

    public OrderByBuilder desc() {
        orderBy.append(alias).append(".").append(currentColumn).append(" DESC, ");
        return this;
    }

    public AbstractQuery<?> done() {
        if (orderBy.length() > 2 && orderBy.toString().endsWith(", ")) {
            orderBy.setLength(orderBy.length() - 2);
        }
        return parent;
    }
}

