package com.tamzhakopi.kasir.util;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Export keuangan ke file. Menghasilkan file <b>.xlsx asli</b> (format Office Open XML)
 * yang langsung terbaca rapi di Excel / Google Sheets, atau .csv sebagai cadangan.
 * Lihat PRD §10.
 *
 * <p>Catatan: .xlsx ditulis manual sebagai paket ZIP berisi XML (tanpa library berat
 * seperti Apache POI) — ringan, cepat, dan tidak pernah crash di perangkat Android.
 * File ditulis ke {@code cacheDir/shared/} agar bisa dibagikan via FileProvider.
 */
public final class ExcelExporter {

    private ExcelExporter() { }

    /** Kolom laporan sesuai PRD §10. */
    public static final String[] HEADER_LAPORAN =
            { "Tanggal", "Jenis", "Keterangan", "Masuk", "Keluar" };

    // =====================================================================
    // CSV (cadangan ringan)
    // =====================================================================

    /**
     * Tulis baris ke file CSV. {@code rows} = daftar baris, tiap baris array kolom.
     *
     * @return File CSV yang sudah dibuat di {@code cacheDir/shared/}.
     */
    public static File exportCsv(Context context, String fileName,
                                 String[] header, List<String[]> rows) throws IOException {
        File file = siapkanFile(context, fileName);
        try (OutputStreamWriter writer =
                     new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            tulisBaris(writer, header);
            for (String[] row : rows) {
                tulisBaris(writer, row);
            }
        }
        return file;
    }

    // =====================================================================
    // XLSX asli (Office Open XML, dibangun manual)
    // =====================================================================

    /**
     * Tulis data ke file .xlsx asli dengan header tebal berwarna, angka rata kanan
     * berformat ribuan, lebar kolom rapi, dan baris header dibekukan (freeze pane).
     *
     * @return File XLSX yang sudah dibuat di {@code cacheDir/shared/}.
     */
    public static File exportXlsx(Context context, String fileName,
                                  String[] header, List<String[]> rows) throws IOException {
        File file = siapkanFile(context, fileName);
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            tulisEntri(zip, "[Content_Types].xml", CONTENT_TYPES);
            tulisEntri(zip, "_rels/.rels", RELS);
            tulisEntri(zip, "xl/workbook.xml", WORKBOOK);
            tulisEntri(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS);
            tulisEntri(zip, "xl/styles.xml", STYLES);
            tulisEntri(zip, "xl/worksheets/sheet1.xml", bangunSheet(header, rows));
        }
        return file;
    }

    // =====================================================================
    // Helper umum
    // =====================================================================

    private static File siapkanFile(Context context, String fileName) throws IOException {
        File dir = new File(context.getCacheDir(), "shared");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Gagal membuat folder export: " + dir);
        }
        return new File(dir, fileName);
    }

    private static void tulisEntri(ZipOutputStream zip, String name, String content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    /** Bangun XML worksheet: judul, header, data (angka jadi sel numerik). */
    private static String bangunSheet(String[] header, List<String[]> rows) {
        int nCols = header.length;
        int[] widths = { 14, 12, 32, 14, 14 };

        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");

        // Bekukan 2 baris teratas (judul + header).
        sb.append("<sheetViews><sheetView workbookViewId=\"0\">");
        sb.append("<pane ySplit=\"2\" topLeftCell=\"A3\" activePane=\"bottomLeft\" state=\"frozen\"/>");
        sb.append("</sheetView></sheetViews>");

        // Lebar kolom.
        sb.append("<cols>");
        for (int i = 0; i < nCols; i++) {
            int w = i < widths.length ? widths[i] : 14;
            sb.append("<col min=\"").append(i + 1).append("\" max=\"").append(i + 1)
              .append("\" width=\"").append(w).append("\" customWidth=\"1\"/>");
        }
        sb.append("</cols>");

        sb.append("<sheetData>");
        // Baris 1: judul (di-merge A1:..1, style 1).
        sb.append("<row r=\"1\" ht=\"24\" customHeight=\"1\">");
        sb.append(selTeks("A1", 1, "Laporan Keuangan Tamzha Kopi"));
        sb.append("</row>");
        // Baris 2: header (style 2).
        sb.append("<row r=\"2\" ht=\"18\" customHeight=\"1\">");
        for (int i = 0; i < nCols; i++) {
            sb.append(selTeks(kolom(i) + "2", 2, header[i]));
        }
        sb.append("</row>");
        // Baris data mulai baris 3.
        int r = 3;
        for (String[] row : rows) {
            sb.append("<row r=\"").append(r).append("\">");
            for (int i = 0; i < nCols; i++) {
                String val = i < row.length ? row[i] : "";
                String ref = kolom(i) + r;
                if (val != null && val.matches("\\d+")) {
                    // Sel numerik (rata kanan, format ribuan) — style 3.
                    sb.append("<c r=\"").append(ref).append("\" s=\"3\"><v>").append(val).append("</v></c>");
                } else {
                    sb.append(selTeks(ref, 4, val));
                }
            }
            sb.append("</row>");
            r++;
        }
        sb.append("</sheetData>");

        // Merge judul di seluruh lebar kolom.
        sb.append("<mergeCells count=\"1\"><mergeCell ref=\"A1:")
          .append(kolom(nCols - 1)).append("1\"/></mergeCells>");

        sb.append("</worksheet>");
        return sb.toString();
    }

    private static String selTeks(String ref, int style, String text) {
        return "<c r=\"" + ref + "\" s=\"" + style + "\" t=\"inlineStr\">"
                + "<is><t xml:space=\"preserve\">" + xml(text) + "</t></is></c>";
    }

    /** Indeks kolom 0 → "A", 1 → "B", dst. */
    private static String kolom(int i) {
        StringBuilder s = new StringBuilder();
        int n = i + 1;
        while (n > 0) {
            int m = (n - 1) % 26;
            s.insert(0, (char) ('A' + m));
            n = (n - 1) / 26;
        }
        return s.toString();
    }

    private static String xml(String v) {
        if (v == null) return "";
        return v.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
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

    // =====================================================================
    // Bagian-bagian statik paket .xlsx
    // =====================================================================

    private static final String CONTENT_TYPES =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
            + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
            + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
            + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
            + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
            + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
            + "</Types>";

    private static final String RELS =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
            + "</Relationships>";

    private static final String WORKBOOK =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\""
            + " xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
            + "<sheets><sheet name=\"Laporan Keuangan\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
            + "</workbook>";

    private static final String WORKBOOK_RELS =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
            + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
            + "</Relationships>";

    private static final String STYLES =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
            + "<numFmts count=\"1\"><numFmt numFmtId=\"164\" formatCode=\"#,##0\"/></numFmts>"
            + "<fonts count=\"3\">"
            + "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"14\"/><color rgb=\"FFD81E26\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font>"
            + "</fonts>"
            + "<fills count=\"3\">"
            + "<fill><patternFill patternType=\"none\"/></fill>"
            + "<fill><patternFill patternType=\"gray125\"/></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFD81E26\"/><bgColor indexed=\"64\"/></patternFill></fill>"
            + "</fills>"
            + "<borders count=\"2\">"
            + "<border><left/><right/><top/><bottom/><diagonal/></border>"
            + "<border>"
            + "<left style=\"thin\"><color rgb=\"FFD9D9D9\"/></left>"
            + "<right style=\"thin\"><color rgb=\"FFD9D9D9\"/></right>"
            + "<top style=\"thin\"><color rgb=\"FFD9D9D9\"/></top>"
            + "<bottom style=\"thin\"><color rgb=\"FFD9D9D9\"/></bottom>"
            + "<diagonal/></border>"
            + "</borders>"
            + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
            + "<cellXfs count=\"5\">"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
            + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>"
            + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\"><alignment horizontal=\"right\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\"/>"
            + "</cellXfs>"
            + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
            + "</styleSheet>";
}
