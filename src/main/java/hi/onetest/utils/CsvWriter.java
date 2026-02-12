package hi.onetest.utils;

import lombok.val;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;

public final class CsvWriter implements AutoCloseable {
    public static final String UTF8_BOM_UNICODE = "\uFEFF";
    public static final String COMMA = ",";
    public static final String DOUBLE_QUOTE = "\"";
    public static final String DOUBLE_QUOTE_X2 = "\"\"";
    public static final String LF = "\n";
    private final StringWriter writer;
    private final CsvMode csvMode;
    private final boolean isAddUtf8Bom;

    public CsvWriter(final StringWriter writer, final CsvMode csvMode, final boolean isAddUtf8Bom) {
        this.writer = writer;
        this.csvMode = csvMode;
        this.isAddUtf8Bom = isAddUtf8Bom;
    }

    public CsvWriter(final StringWriter writer) {
        this(writer, CsvMode.EXCEL, true);
    }

    public void writeAll(final List<String[]> rows) throws IOException {
        if (csvMode == CsvMode.EXCEL) {
            if (isAddUtf8Bom) {
                writer.write(UTF8_BOM_UNICODE);
            }

            for (val row : rows) {
                for (int i = 0, rowLength = row.length; i < rowLength; i++) {
                    if (i > 0) {
                        writer.write(COMMA);
                    }
                    val e = row[i] == null ? "" : row[i];
                    if (e.contains(COMMA) || e.contains(DOUBLE_QUOTE)) {
                        writer.write(DOUBLE_QUOTE);
                        // REWRITE: writer.write(e.replaceAll(DOUBLE_QUOTE, DOUBLE_QUOTE_X2));
                        for (int j = 0; j < e.length(); j++) {
                            char nextChar = e.charAt(j);
                            if (nextChar == DOUBLE_QUOTE.charAt(0)) {
                                writer.write(DOUBLE_QUOTE);
                            }
                            writer.write(nextChar);
                        }
                        writer.write(DOUBLE_QUOTE);
                    } else {
                        writer.write(e);
                    }
                }
                writer.write(LF);
            }

            return;
        }

        // TODO: implement this later!
        throw new UnsupportedOperationException("Error: This CsvMode" + CsvMode.RCF4180 + " has not been implemented yet.");
    }

    public void flush() {
        writer.flush();
    }

    @Override
    public void close() throws IOException {
        flush();
        writer.close();
    }

    public enum CsvMode {EXCEL, RCF4180}

}
