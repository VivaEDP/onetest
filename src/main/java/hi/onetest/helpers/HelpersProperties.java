package hi.onetest.helpers;

import hi.onetest.utils.CsvWriter.CsvMode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import static lombok.AccessLevel.PUBLIC;

@Data
@ToString
public /*final*/ class HelpersProperties {
    CsvWriter csvWriter = new CsvWriter(CsvMode.EXCEL, false);

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = PUBLIC)
    public final static class CsvWriter {
        CsvMode mode;
        boolean utf8bom;
    }
}
