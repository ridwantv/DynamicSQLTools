package id.ridwan.tools.sql;

import java.util.UUID;
import java.util.function.BiConsumer;

public class JoinBuilder<L, R> {
    private final AbstractQuery<?> parent;
    private final String joinType;
    private final String rightTable;
    private final String rightAlias;
    private String onClause;

    public JoinBuilder(AbstractQuery<?> parent, String joinType, Class<R> rightEntityClass) {
        this.parent = parent;
        this.joinType = joinType;
        this.rightTable = parent.toSnakeCase(rightEntityClass.getSimpleName());
        this.rightAlias = "t" + UUID.randomUUID().toString().substring(0, 4);
    }

    public JoinBuilder<L, R> on(BiConsumer<ColumnProxy<L>, ColumnProxy<R>> joinLogic) {
        ColumnProxy<L> leftProxy = new ColumnProxy<>(parent.alias);
        ColumnProxy<R> rightProxy = new ColumnProxy<>(rightAlias);
        StringBuilder condition = new StringBuilder();
        leftProxy.setConditionBuilder(condition);
        rightProxy.setConditionBuilder(condition);
        joinLogic.accept(leftProxy, rightProxy);
        this.onClause = condition.toString();
        return this;
    }

    public AbstractQuery<?> done() {
        parent.joins.append(" ")
                .append(joinType)
                .append(" ").append(rightTable).append(" ").append(rightAlias)
                .append(" ON ").append(onClause);
        return parent;
    }
}
