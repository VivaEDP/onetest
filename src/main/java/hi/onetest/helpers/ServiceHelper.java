package hi.onetest.helpers;

import hi.onetest.utils.CsvWriter;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;

import static lombok.AccessLevel.PRIVATE;

@Component
@AllArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public final class ServiceHelper {
    HelpersProperties helpersProperties;

    public String writeCsv(List<String[]> rows) throws IOException {
        val writer = new StringWriter();
        try (val csvWriter = new CsvWriter(writer, helpersProperties.csvWriter.mode, helpersProperties.csvWriter.utf8bom)) {
            csvWriter.writeAll(rows);
        }

        return writer.toString();
    }
}
