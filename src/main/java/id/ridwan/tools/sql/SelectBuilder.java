package id.ridwan.tools.sql;

public class SelectBuilder<T extends AbstractQuery<T>> {
    protected final T parent;
    protected final String alias;
    protected final StringBuilder select;

    public SelectBuilder(T parent, String alias, StringBuilder select) {
        this.parent = parent;
        this.alias = alias;
        this.select = select;
    }

    public SelectBuilder<T> column(String col) {
        if (!select.isEmpty()) select.append(", ");
        select.append(alias).append(".").append(col);
        return this;
    }

    public T done() {
        return parent;
    }
}
