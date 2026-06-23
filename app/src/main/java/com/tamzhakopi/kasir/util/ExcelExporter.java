package com.tamzhakopi.kasir.util;

import android.content.Context;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Export keuangan ke file. Default CSV atau XLSX (langsung terbaca Excel), lihat PRD §10.
 * File ditulis ke {@code cacheDir/shared/} agar bisa dibagikan via FileProvider.
 */
public final class ExcelExporter {

    private ExcelExporter() { }

    /** Kolom laporan sesuai PRD §10. */
    public static final String[] HEADER_LAPORAN =
            { "Tanggal", "Jenis", "Keterangan", "Masuk", "Keluar" };

    /**
     * Tulis baris ke file CSV. {@code rows} = daftar baris, tiap baris array kolom.
     *
     * @return File CSV yang sudah dibuat di {@code cacheDir/shared/}.
     */
    public static File exportCsv(Context context, String fileName,
                                 String[] header, List<String[]> rows) throws IOException {
        File dir = new File(context.getCacheDir(), "shared");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Gagal membuat folder export: " + dir);
        }
        File file = new File(dir, fileName);

        try (OutputStreamWriter writer =
                     new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            tulisBaris(writer, header);
            for (String[] row : rows) {
                tulisBaris(writer, row);
            }
        }
        return file;
    }

    /**
     * Tulis data ke file XLSX menggunakan Apache POI.
     *
     * @return File XLSX yang sudah dibuat di {@code cacheDir/shared/}.
     */
    public static File exportXlsx(Context context, String fileName,
                                  String[] header, List<String[]> rows) throws IOException {
        File dir = new File(context.getCacheDir(), "shared");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Gagal membuat folder export: " + dir);
        }
        File file = new File(dir, fileName);

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream out = new FileOutputStream(file)) {
            Sheet sheet = workbook.createSheet("Laporan Keuangan");

            // Buat Header
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < header.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(header[i]);
            }

            // Tulis Baris Data
            for (int r = 0; r < rows.size(); r++) {
                Row row = sheet.createRow(r + 1);
                String[] values = rows.get(r);
                for (int c = 0; c < values.length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(values[c]);
                }
            }

            // Auto-size kolom secara manual/dinamis berdasarkan panjang karakter
            int[] maxLengths = new int[header.length];
            for (int i = 0; i < header.length; i++) {
                maxLengths[i] = header[i] != null ? header[i].length() : 0;
            }
            for (String[] row : rows) {
                for (int i = 0; i < Math.min(row.length, maxLengths.length); i++) {
                    if (row[i] != null && row[i].length() > maxLengths[i]) {
                        maxLengths[i] = row[i].length();
                    }
                }
            }
            for (int i = 0; i < header.length; i++) {
                int finalLength = Math.min(255, maxLengths[i] + 3);
                sheet.setColumnWidth(i, finalLength * 256);
            }

            workbook.write(out);
        }
        return file;
    }

    private static void tulisBaris(OutputStreamWriter writer, String[] kolom) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(kolom[i]));
        }
        sb.append('\n');
        writer.write(sb.toString());
    }

    /** Bungkus dengan tanda kutip bila mengandung koma/kutip/baris baru. */
    private static String escape(String nilai) {
        if (nilai == null) return "";
        if (nilai.contains(",") || nilai.contains("\"") || nilai.contains("\n")) {
            return "\"" + nilai.replace("\"", "\"\"") + "\"";
        }
        return nilai;
    }
}
