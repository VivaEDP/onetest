package hi.onetest.db;

import hi.onetest.Constants.DbMetaType;
import hi.onetest.helpers.ServiceHelper;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

import static lombok.AccessLevel.PACKAGE;

@Service
@AllArgsConstructor
@FieldDefaults(level = PACKAGE, makeFinal = true)
        /*final*/ class DatabaseService {
    DatabaseRepository databaseRepository;
    ServiceHelper serviceHelper;

    @Cacheable(value = "db-meta", key = "{#type,#name}")
    public String meta(final String type, final String name) throws IOException, SQLException {
        val rows = databaseRepository.meta(DbMetaType.valueOf(type.toUpperCase(Locale.ROOT)), name);
        return serviceHelper.writeCsv(rows);
    }
}
