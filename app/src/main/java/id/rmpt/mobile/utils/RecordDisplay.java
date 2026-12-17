package id.rmpt.mobile.utils;

import android.content.ContentValues;
import android.content.Context;

import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.DisplayRecord;
import id.rmpt.mobile.model.FieldSpec;
import id.rmpt.mobile.model.ModuleSpec;

/** Format tampilan data yang dipakai bersama oleh detail dan dialog. */
public final class RecordDisplay {
    private RecordDisplay() {}

    public static String title(ModuleSpec module, ContentValues values, DatabaseHelper database) {
        if (values == null) return module.shortTitle;
        switch (module.key) {
            case "panitia":
                return firstNonEmpty(
                        database.getChoiceLabel("anggota", values.getAsString("anggota_id")),
                        values.getAsString("tugas"),
                        module.shortTitle);
            case "peserta":
                return firstNonEmpty(
                        database.getChoiceLabel("jamaah", values.getAsString("jamaah_id")),
                        module.shortTitle);
            case "keuangan":
                return firstNonEmpty(values.getAsString("keterangan"), module.shortTitle);
            default:
                return firstNonEmpty(values.getAsString("nama"), module.shortTitle);
        }
    }

    public static String value(Context context, DatabaseHelper database, FieldSpec field, String raw) {
        String value = raw == null ? "" : raw.trim();
        if (field.choiceSource != null) {
            if (value.isEmpty()) {
                return context.getString(field.optionalChoice
                        ? R.string.not_determined : R.string.not_filled);
            }
            String label = database.getChoiceLabel(field.choiceSource, value);
            return label.isEmpty() ? context.getString(R.string.not_determined) : label;
        }
        if (value.isEmpty()) return context.getString(R.string.not_filled);
        if (field.type == FieldSpec.Type.BOOLEAN) {
            return context.getString("1".equals(value) || "true".equalsIgnoreCase(value)
                    ? R.string.public_yes : R.string.public_no);
        }
        if (field.type == FieldSpec.Type.DATE) return DateFormats.longDate(value);
        if (field.type == FieldSpec.Type.TIME) return DateFormats.time(value);
        if (field.type == FieldSpec.Type.NUMBER) {
            return DatabaseHelper.formatRupiah(parseAmount(value));
        }
        return value;
    }

    public static int badgeTone(ModuleSpec module, FieldSpec field, String raw) {
        if (raw == null || raw.trim().isEmpty()) return -1;
        if (field.type == FieldSpec.Type.BOOLEAN) {
            return "1".equals(raw.trim()) || "true".equalsIgnoreCase(raw.trim())
                    ? DisplayRecord.TONE_GREEN : DisplayRecord.TONE_NEUTRAL;
        }
        if ("status".equals(field.key)) {
            return "Aktif".equalsIgnoreCase(raw.trim())
                    ? DisplayRecord.TONE_GREEN : DisplayRecord.TONE_NEUTRAL;
        }
        if ("status_kehadiran".equals(field.key)) {
            if ("Hadir".equalsIgnoreCase(raw)) return DisplayRecord.TONE_GREEN;
            if ("Izin".equalsIgnoreCase(raw)) return DisplayRecord.TONE_AMBER;
            if ("Tidak Hadir".equalsIgnoreCase(raw)) return DisplayRecord.TONE_RED;
            return DisplayRecord.TONE_NEUTRAL;
        }
        if ("keuangan".equals(module.key) && "jenis".equals(field.key)) {
            return "Pemasukan".equalsIgnoreCase(raw)
                    ? DisplayRecord.TONE_GREEN : DisplayRecord.TONE_RED;
        }
        return -1;
    }

    public static String relationNote(String moduleKey) {
        switch (moduleKey) {
            case "kegiatan":
                return "Data panitia dan peserta yang terkait juga akan dihapus. "
                        + "Transaksi keuangan tetap tersimpan tanpa kegiatan.";
            case "anggota":
                return "Penugasan panitia anggota ini juga akan dihapus.";
            case "jamaah":
                return "Pendaftaran peserta dan referensi tuan rumah yang terkait akan disesuaikan.";
            case "keuangan":
                return "Saldo kas akan dihitung ulang setelah transaksi ini dihapus.";
            default:
                return "";
        }
    }

    public static String shareText(Context context, DatabaseHelper database,
                                   ModuleSpec module, ContentValues values, long recordId) {
        StringBuilder text = new StringBuilder();
        text.append(module.title).append(": RMPT\n");
        text.append(title(module, values, database)).append("\n\n");
        for (FieldSpec field : module.fields) {
            text.append(field.label).append(": ")
                    .append(value(context, database, field, values.getAsString(field.key)))
                    .append('\n');
        }
        text.append("\nID data: #").append(recordId).append('\n');
        text.append(context.getString(R.string.detail_share_footer));
        return text.toString();
    }

    private static double parseAmount(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception ignored) {
            return 0;
        }
    }

    private static String firstNonEmpty(String first, String second, String fallback) {
        if (first != null && !first.trim().isEmpty()) return first.trim();
        if (second != null && !second.trim().isEmpty()) return second.trim();
        return fallback;
    }

    private static String firstNonEmpty(String first, String fallback) {
        if (first != null && !first.trim().isEmpty()) return first.trim();
        return fallback;
    }
}
