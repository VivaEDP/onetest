package hi.onetest.db;

import hi.onetest.Constants.DbMetaType;
import lombok.RequiredArgsConstructor;
import lombok.Synchronized;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.IntStream;

import static lombok.AccessLevel.PACKAGE;
import static lombok.AccessLevel.PRIVATE;

@Slf4j
@Repository
@RequiredArgsConstructor(access = PACKAGE)
@FieldDefaults(level = PRIVATE, makeFinal = true)
        /*final*/ class DatabaseRepository {
    DataSource dataSource;
    DatabaseProperties dbProperties;

    @NonFinal
    volatile HashMap<String, List<String>> tableColumnMap;

    private static void fillRows(final ResultSet resultSet, final ArrayList<String[]> rows) throws SQLException {
        val metaData = resultSet.getMetaData();
        val columnCount = metaData.getColumnCount();

        // add csv header
        val metaRow = new String[columnCount];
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
    }

    public List<String[]> meta(final DbMetaType metaType) throws SQLException {
        return meta(metaType, null);
    }

    public List<String[]> meta(final DbMetaType metaType, final String name) throws SQLException {
        val nameUpperCase = name == null ? null : name.toUpperCase(Locale.ROOT);
        val rows = new ArrayList<String[]>();
        try (val connection = dataSource.getConnection()) {
            val databaseMetaData = connection.getMetaData();
            val dbCatalog = dbProperties.getCatalog();
            val dbSchema = dbProperties.getSchema();
            val dbTablePrefix = dbProperties.getTablePrefix();
            switch (metaType) {
                case COLUMN:
                    try (val resultSet = databaseMetaData.getColumns(dbCatalog, dbSchema, nameUpperCase, null)) {
                        fillRows(resultSet, rows);
                    }
                    break;
                case PRIMARY_KEY:
                    try (val resultSet = databaseMetaData.getPrimaryKeys(dbCatalog, dbSchema, nameUpperCase)) {
                        fillRows(resultSet, rows);
                    }
                    break;
                case FOREIGN_KEY:
                    try (val resultSet = databaseMetaData.getImportedKeys(dbCatalog, dbSchema, nameUpperCase)) {
                        fillRows(resultSet, rows);
                    }
                    break;
                case TABLE:
                default:
                    val types = new String[]{String.valueOf(metaType)};
                    try (val resultSet = databaseMetaData.getTables(dbCatalog, dbSchema, dbTablePrefix, types)) {
                        fillRows(resultSet, rows);
                    }
                    break;

            }
        }

        return rows;
    }

    public Optional<String> autoPrefixTable(final String table) throws SQLException {
        if (tableColumnMap == null) {
            initDatabaseTableMetaData();
        }

        String autoPrefixTable = null;

        val tableUpper = table.toUpperCase(Locale.ROOT);
        val dbTablePrefix = dbProperties.getTablePrefix();
        if (tableColumnMap.containsKey(tableUpper)) {
            autoPrefixTable = tableUpper;
        } else if (dbTablePrefix != null && tableColumnMap.containsKey(dbTablePrefix + tableUpper)) {
            // given table name `ccy` to access `TA_CCY`
            //  where `TA_` is the application property `dbTablePrefix`
            autoPrefixTable = dbTablePrefix + tableUpper;
            log.trace("auto prefix table name: {}", autoPrefixTable);
        }

        return Optional.ofNullable(autoPrefixTable);
    }

    public boolean hasColumn(final String table, final String column) throws SQLException {
        if (tableColumnMap == null) {
            initDatabaseTableMetaData();
        }

        val tableUpper = table.toUpperCase(Locale.ROOT);
        val columnUpper = column.toUpperCase(Locale.ROOT);
        if (!tableColumnMap.containsKey(tableUpper)) {
            return false;
        }

        val columns = tableColumnMap.get(tableUpper);
        return columns.contains(columnUpper);
    }

    @Synchronized
    private void initDatabaseTableMetaData() throws SQLException {
        tableColumnMap = new HashMap<>();
        // fetch the columns of all tables
        val tableColumns = this.meta(DbMetaType.COLUMN);
        val columnNames = Arrays.asList(tableColumns.get(0));
        val idxTableName = columnNames.indexOf("TABLE_NAME");
        val idxColumnName = columnNames.indexOf("COLUMN_NAME");
        IntStream.range(1, tableColumns.size()).mapToObj(tableColumns::get).forEachOrdered(row -> {
            val tableName = row[idxTableName].toUpperCase(Locale.ROOT);
            if (!tableColumnMap.containsKey(tableName)) {
                tableColumnMap.put(tableName, new ArrayList<>());
            }
            val columns = tableColumnMap.get(tableName);
            columns.add(row[idxColumnName].toUpperCase(Locale.ROOT));
        });

        log.trace("found table: {}", tableColumnMap.keySet());
    }

}
