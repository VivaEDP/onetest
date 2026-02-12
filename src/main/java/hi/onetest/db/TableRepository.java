package hi.onetest.db;

import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import lombok.var;
import org.springframework.stereotype.Repository;
import org.springframework.util.MultiValueMap;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.IntStream;

import static java.util.Collections.unmodifiableSet;
import static lombok.AccessLevel.PACKAGE;
import static lombok.AccessLevel.PRIVATE;

@Slf4j
@Repository
@AllArgsConstructor(access = PACKAGE)
@FieldDefaults(level = PRIVATE, makeFinal = true)
public /*final*/ class TableRepository {
    static Set<String> OPERATORS = unmodifiableSet(new HashSet<>(Arrays.asList(">", "<", "=", ">=", "<=", "<>", "!=", "like", "ilike")));
    static String RESERVED_KEY_PREFIX = "_";
    static String RESERVED_KEY_SELECT = "_select";
    static String RESERVED_KEY_ORDER_BY = "_order";
    static String RESERVED_KEY_GROUP_BY = "_group";
    static String RESERVED_KEY_LIMIT = "_limit";
    static String RESERVED_KEY_OFFSET = "_offset";

    DataSource dataSource;
    DatabaseProperties dbProperties;
    DatabaseRepository databaseRepository;

    private ArrayList<String[]> executeStatementToStringRows(final PreparedStatement preparedStatement) throws SQLException {
        val rows = new ArrayList<String[]>();
        preparedStatement.setMaxRows(dbProperties.getMaxRow());
        try (val resultSet = preparedStatement.executeQuery()) {
            val metaData = resultSet.getMetaData();
            val columnCount = metaData.getColumnCount();

            // add csv header
            val metaRow = new String[columnCount];
            val headerRowCount = 1;
            for (int i = 0; i < columnCount; i++) {
                metaRow[i] = metaData.getColumnName(i + 1);
            }
            rows.add(metaRow);

            while (resultSet.next()) {
                val row = new String[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    row[i] = resultSet.getString(i + 1);
                }
                rows.add(row);
            }

            if (rows.size() - headerRowCount == dbProperties.getMaxRow()) {
                log.warn("SQL result set max row reached. maxRow={}, {}", dbProperties.getMaxRow(), preparedStatement);
            }

        }

        return rows;
    }

    List<String[]> table(final String table, final MultiValueMap<String, String> parameters) throws SQLException {
        try (val connection = dataSource.getConnection()) {
            try (val preparedStatement = prepareStatement(connection, table, parameters)) {
                return executeStatementToStringRows(preparedStatement);
            }
        }
    }

    public List<String[]> query(final String rawSql, final MultiValueMap<String, String> parameters) throws SQLException {
        // intended for LIMIT and OFFSET (cross DB if not submit together in rawSql)
        val builder = new StringBuilder();
        builder.append(prepareAdditionStatement("!AKar!", parameters));
        val sql = builder.length() > 0 ? rawSql + builder : rawSql;
        log.debug("Query SQL: {}", sql);

        try (val connection = dataSource.getConnection()) {
            try (val preparedStatement = connection.prepareStatement(sql)) {
                fillAdditionStatement(preparedStatement, 0, parameters);
                return executeStatementToStringRows(preparedStatement);
            }
        }
    }

    PreparedStatement prepareStatement(final Connection connection, final String table, final MultiValueMap<String, String> parameters) throws SQLException {
        val builder = new StringBuilder();
        var sql = "select "; // where ?=? {1: 'id', 2: '1'}
        if (parameters.containsKey(RESERVED_KEY_SELECT)) {
            sql += parameters.getFirst(RESERVED_KEY_SELECT);
        } else {
            sql += '*';
        }
        sql += " from " + table;

        for (val key : parameters.keySet()) {
            if (key.startsWith(RESERVED_KEY_PREFIX)) {
                continue;
            }

            val values = parameters.get(key);
            if (!values.isEmpty() && isIn(values)) {
                builder.append(key);
                builder.append(" in (");
                IntStream.range(0, values.size()).mapToObj(i -> "?,").forEach(builder::append);
                builder.setLength(builder.length() - 1);
                builder.append(")").append(" and\t");
            } else {
                for (int i = 0; i < values.size(); i++) {
                    val opAndValue = values.get(i);
                    builder.append(key).append(' ');
                    val operator = extractOperator(opAndValue);
                    if (operator.isPresent()) {
                        val op = operator.get();
                        values.set(i, opAndValue.substring(op.length()));
                        builder.append(op);
                    } else {
                        builder.append("=");
                    }
                    builder.append(" ?").append(" and\t");
                }
            }
        }

        if (builder.length() > 0) {
            builder.setLength(builder.length() - 5);
            sql += " where ";
        }

        // ORDER BY | LIMIT | OFFSET
        // PG:  OFFSET ? LIMIT ?";
        // DB2: OFFSET ? ROWS FETCH FIRST ? ROWS ONLY
        builder.append(prepareAdditionStatement(table, parameters));

        if (builder.length() > 0) {
            sql += builder;
        }
        log.debug("Prepared SQL: {}", sql);

        val statement = connection.prepareStatement(sql);
        var count = 0;
        for (val key : parameters.keySet()) {
            if (key.startsWith(RESERVED_KEY_PREFIX)) {
                continue;
            }
            val values = parameters.get(key);
            for (val value : values) {
                statement.setString(++count, value);
            }
        }
        fillAdditionStatement(statement, count, parameters);

        return statement;
    }

    void fillAdditionStatement(final PreparedStatement statement, final int count, final MultiValueMap<String, String> parameters) throws SQLException {
        var counting = count;
        if (parameters.containsKey(RESERVED_KEY_LIMIT)) {
            val limit = parameters.getFirst(RESERVED_KEY_LIMIT);
            statement.setString(++counting, limit);
        }

        if (parameters.containsKey(RESERVED_KEY_OFFSET)) {
            val offset = parameters.getFirst(RESERVED_KEY_OFFSET);
            statement.setString(++counting, offset);
        }

    }

    StringBuilder prepareAdditionStatement(final String table, final MultiValueMap<String, String> parameters) throws SQLException {
        val builder = new StringBuilder();

        if (parameters.containsKey(RESERVED_KEY_ORDER_BY)) {
            builder.append(" order by ");
            val values = parameters.getFirst(RESERVED_KEY_ORDER_BY);
            assert values != null;
            for (var columnName : values.split(",\\s?")) {
                if (columnName.startsWith("-")) {
                    columnName = columnName.substring(1);
                    builder.append(columnName);
                    builder.append(" desc");
                } else {
                    builder.append(columnName);
                }

                if (!databaseRepository.hasColumn(table, columnName)) {
                    throw new IllegalArgumentException("Invalid order by column name: " + columnName);
                }

                builder.append(',');
            }

            builder.setLength(builder.length() - 1);
        }

        if (parameters.containsKey(RESERVED_KEY_LIMIT)) {
            switch (dbProperties.getType()) {
                case DB2:
                    builder.append(" fetch first ? rows only");
                    break;
                case H2:
                    builder.append(" limit ?");
                    break;
            }
        }

        if (parameters.containsKey(RESERVED_KEY_OFFSET)) {
            switch (dbProperties.getType()) {
                case DB2:
                    builder.append(" offset ? rows");
                    break;
                case H2:
                    builder.append(" offset ?");
                    break;
                default:
                    throw new RuntimeException("not support db type: " + dbProperties.getType());
            }

        }

        if (parameters.containsKey(RESERVED_KEY_GROUP_BY)) {
            throw new RuntimeException("no `GROUP BY` support yet");
        }

        return builder;
    }

    boolean isIn(final List<String> values) {
        return values.stream().parallel().noneMatch(s -> extractOperator(s).isPresent());
    }

    Optional<String> extractOperator(final String string) {
        if (string.length() < 2) {
            return Optional.empty();
        }

        var operator = string.substring(0, 2);
        if (OPERATORS.contains(operator)) {
            return Optional.of(operator);
        }

        operator = operator.substring(0, 1);
        if (OPERATORS.contains(operator)) {
            return Optional.of(operator);
        }

        return Optional.empty();
    }

    public ArrayList<String[]> select(String sql, String... values) throws SQLException {
        log.debug("Query SELECT SQL: {}", sql);
        try (val connection = dataSource.getConnection()) {
            try (val preparedStatement = connection.prepareStatement(sql)) {
                for (int i = 0; i < values.length; i++) {
                    var value = values[i];
                    preparedStatement.setString(i + 1, value);
                }

                return executeStatementToStringRows(preparedStatement);
            }
        }
    }
}
