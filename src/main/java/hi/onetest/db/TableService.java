package hi.onetest.db;

import hi.onetest.exception.ResourceNotFoundException;
import hi.onetest.helpers.ServiceHelper;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;

import java.io.IOException;
import java.sql.SQLException;

import static lombok.AccessLevel.PACKAGE;
import static lombok.AccessLevel.PRIVATE;

@Service
@AllArgsConstructor(access = PACKAGE)
@FieldDefaults(level = PRIVATE, makeFinal = true)
        /*final*/  class TableService {
    TableRepository tableRepository;
    DatabaseRepository databaseRepository;
    ServiceHelper serviceHelper;

    public String table(final String table, final MultiValueMap<String, String> parameters) throws IOException, SQLException {
        val autoPrefixTable = databaseRepository.autoPrefixTable(table)
                .orElseThrow(() -> new ResourceNotFoundException("table", table));
        val rows = tableRepository.table(autoPrefixTable, parameters);

        return serviceHelper.writeCsv(rows);
    }


    public String query(final String sql, final MultiValueMap<String, String> parameters) throws IOException, SQLException {
        val rows = tableRepository.query(sql, parameters);

        return serviceHelper.writeCsv(rows);
    }
}
