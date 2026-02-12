package hi.onetest.db;

import lombok.Data;
import lombok.ToString;

import static hi.onetest.Constants.DbType;

@Data
@ToString
public /*final*/ class DatabaseProperties {
    DbType type;
    String catalog;
    String schema;
    String tablePrefix;
    int maxRow = 5000;
}
