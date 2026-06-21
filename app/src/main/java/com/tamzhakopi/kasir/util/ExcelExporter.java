package com.tamzhakopi.kasir.util;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Export keuangan ke file. Default CSV (langsung terbaca Excel), lihat PRD §10.
 * File ditulis ke {@code cacheDir/shared/} agar bisa dibagikan via FileProvider.
 *
 * TODO (M7): tambahkan export .xlsx via Apache POI (poi-ooxml) bila ingin
 * format Excel asli.
 */
public final class ExcelExporter {

    private ExcelExporter() { }

    /** Kolom CSV laporan sesuai PRD §10. */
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
