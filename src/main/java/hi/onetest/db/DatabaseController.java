package hi.onetest.db;

import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.sql.SQLException;

import static lombok.AccessLevel.PACKAGE;
import static lombok.AccessLevel.PRIVATE;

@RestController
@RequestMapping("/api/db")
@AllArgsConstructor(access = PACKAGE)
@FieldDefaults(level = PRIVATE, makeFinal = true)
final class DatabaseController {
    static final String TEXT_CSV_VALUE = "text/csv; charset=utf-8";

    TableService tableService;
    DatabaseService databaseService;

    @GetMapping(value = "/table/{table}", produces = TEXT_CSV_VALUE)
    String table(@PathVariable final String table, @RequestParam final MultiValueMap<String, String> parameters) throws SQLException, IOException {
        return tableService.table(table, parameters);
    }

    @GetMapping(value = "/query", produces = TEXT_CSV_VALUE)
    String query(@RequestParam final String sql, @RequestParam final MultiValueMap<String, String> parameters) throws SQLException, IOException {
        return tableService.query(sql, parameters);
    }

    @GetMapping(value = {"/meta/{type}", "/meta/{type}/{name}"}, produces = TEXT_CSV_VALUE)
    String meta(@PathVariable final String type, @PathVariable(required = false) final String name) throws IOException, SQLException {
        return databaseService.meta(type, name);
    }
}
