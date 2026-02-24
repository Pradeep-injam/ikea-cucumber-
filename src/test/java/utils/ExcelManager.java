package utils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.*;
import java.io.FileOutputStream;
import java.nio.file.*;
import java.util.Objects;
import java.util.Properties;
public class ExcelManager {
    private static XSSFWorkbook workbook;
    private static String outPath;
    public static void initialize(Properties props) {
        if (workbook != null) return;
        workbook = new XSSFWorkbook();
        outPath = props.getProperty("output.excel.path", "target/IkeaCombined.xlsx");
        System.out.println("[Excel] Output will be written to: " + outPath);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { saveAndClose(); } catch (Exception e) { System.err.println("[Excel] Failed to write workbook at shutdown: " + e.getMessage()); }
        }));
    }
    public static XSSFSheet safeCreateSheet(String baseName) {
        Objects.requireNonNull(workbook, "Excel workbook not initialized");
        String name = baseName;
        int attempt = 1;
        while (workbook.getSheet(name) != null) { name = baseName + " (" + (++attempt) + ")"; }
        return workbook.createSheet(name);
    }

    public static void writeCell(XSSFSheet sheet, int rowIndex, int colIndex, String value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) row = sheet.createRow(rowIndex);
        row.createCell(colIndex).setCellValue(value);
    }
    public static void autoSize(XSSFSheet sheet, int col) { sheet.autoSizeColumn(col); }
    public static void saveAndClose() throws Exception {
        if (workbook == null) return;
        Path path = Paths.get(outPath);
        if (path.getParent() != null) Files.createDirectories(path.getParent());
        try (FileOutputStream out = new FileOutputStream(path.toFile())) {
            workbook.write(out);
        } finally {
            workbook.close();
            workbook = null;
        }
        System.out.println("[Excel] Workbook written: " + outPath);
    }
}
