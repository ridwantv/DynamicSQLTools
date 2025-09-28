package id.ridwan.tools.sql;

public class ColumnProxy<T> {
    private final String alias;
    private StringBuilder conditionBuilder;

    public ColumnProxy(String alias) { this.alias = alias; }

    public void setConditionBuilder(StringBuilder builder) { this.conditionBuilder = builder; }

    public ColumnProxy<T> eq(ColumnProxy<?> other) {
        conditionBuilder.append(alias).append(".id = ").append(other.alias).append(".id");
        return this;
    }
}
