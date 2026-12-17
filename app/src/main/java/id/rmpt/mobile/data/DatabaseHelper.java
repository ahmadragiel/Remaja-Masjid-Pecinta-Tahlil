package id.rmpt.mobile.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import id.rmpt.mobile.model.ChoiceItem;
import id.rmpt.mobile.model.DisplayRecord;
import id.rmpt.mobile.model.FieldSpec;
import id.rmpt.mobile.model.ModuleSpec;
import id.rmpt.mobile.model.PublicActivity;
import id.rmpt.mobile.model.PublicFinanceEntry;
import id.rmpt.mobile.model.PublicFinanceSummary;
import id.rmpt.mobile.model.PublicMember;
import id.rmpt.mobile.utils.DateFormats;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "rmpt.db";
    private static final int DB_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        setWriteAheadLoggingEnabled(true);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE, password TEXT NOT NULL, nama TEXT NOT NULL)");
        db.execSQL("INSERT INTO users(username,password,nama) VALUES ('admin','rmpt123','Administrator RMPT')");

        db.execSQL("CREATE TABLE anggota (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, nama TEXT NOT NULL, alamat TEXT NOT NULL, no_hp TEXT, " +
                "jabatan TEXT NOT NULL, status TEXT NOT NULL, is_public INTEGER NOT NULL DEFAULT 0, " +
                "created_at TEXT DEFAULT CURRENT_TIMESTAMP)");

        db.execSQL("CREATE TABLE jamaah (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, nama TEXT NOT NULL, alamat TEXT NOT NULL, no_hp TEXT, " +
                "keterangan TEXT, created_at TEXT DEFAULT CURRENT_TIMESTAMP)");

        db.execSQL("CREATE TABLE kegiatan (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, nama TEXT NOT NULL, jenis TEXT NOT NULL, tanggal TEXT NOT NULL, " +
                "waktu TEXT NOT NULL, lokasi TEXT NOT NULL, tuan_rumah_id INTEGER, keterangan TEXT, " +
                "hasil_kegiatan TEXT, is_public INTEGER NOT NULL DEFAULT 0, " +
                "is_report_public INTEGER NOT NULL DEFAULT 0, " +
                "created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(tuan_rumah_id) REFERENCES jamaah(id) ON DELETE SET NULL)");

        db.execSQL("CREATE TABLE panitia (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, kegiatan_id INTEGER NOT NULL, anggota_id INTEGER NOT NULL, " +
                "tugas TEXT NOT NULL, keterangan TEXT, created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "UNIQUE(kegiatan_id,anggota_id), " +
                "FOREIGN KEY(kegiatan_id) REFERENCES kegiatan(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(anggota_id) REFERENCES anggota(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE peserta (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, kegiatan_id INTEGER NOT NULL, jamaah_id INTEGER NOT NULL, " +
                "status_kehadiran TEXT NOT NULL DEFAULT 'Belum Dicatat', created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "UNIQUE(kegiatan_id,jamaah_id), " +
                "FOREIGN KEY(kegiatan_id) REFERENCES kegiatan(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(jamaah_id) REFERENCES jamaah(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE keuangan (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, kegiatan_id INTEGER, tanggal TEXT NOT NULL, jenis TEXT NOT NULL, " +
                "nominal REAL NOT NULL CHECK(nominal > 0), keterangan TEXT NOT NULL, " +
                "is_public INTEGER NOT NULL DEFAULT 0, created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(kegiatan_id) REFERENCES kegiatan(id) ON DELETE SET NULL)");

        db.execSQL("CREATE INDEX idx_kegiatan_tanggal ON kegiatan(tanggal)");
        db.execSQL("CREATE INDEX idx_peserta_kegiatan ON peserta(kegiatan_id)");
        db.execSQL("CREATE INDEX idx_keuangan_tanggal ON keuangan(tanggal)");
        createRelationIndexes(db);
    }

    private void createRelationIndexes(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_peserta_jamaah ON peserta(jamaah_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_panitia_anggota ON panitia(anggota_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_keuangan_kegiatan ON keuangan(kegiatan_id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Migrasi bertahap: setiap versi hanya menambah struktur baru dan tidak
        // menghapus tabel atau data pengguna.
        if (oldVersion < 2) {
            createRelationIndexes(db);
        }
        if (oldVersion < 3) {
            // Kolom publikasi selalu default 0 agar data lama tidak otomatis
            // terbuka ke halaman warga.
            addColumnIfMissing(db, "anggota", "is_public", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(db, "kegiatan", "hasil_kegiatan", "TEXT");
            addColumnIfMissing(db, "kegiatan", "is_public", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(db, "kegiatan", "is_report_public", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(db, "keuangan", "is_public", "INTEGER NOT NULL DEFAULT 0");
        }
    }

    private void addColumnIfMissing(SQLiteDatabase db, String table, String column, String definition) {
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            int nameIndex = cursor.getColumnIndex("name");
            while (cursor.moveToNext()) {
                if (column.equals(cursor.getString(nameIndex))) return;
            }
        }
        db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
    }

    public boolean checkLogin(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE username=? AND password=? LIMIT 1",
                new String[]{username.trim(), password})) {
            return cursor.moveToFirst();
        }
    }

    public boolean userExists(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT id FROM users WHERE username=? LIMIT 1",
                new String[]{username.trim()})) {
            return cursor.moveToFirst();
        }
    }

    public boolean resetPassword(String username, String newPassword) {
        if (username == null || username.trim().isEmpty() || newPassword == null) return false;
        ContentValues values = new ContentValues();
        values.put("password", newPassword);
        return getWritableDatabase().update("users", values,
                "username=?", new String[]{username.trim()}) > 0;
    }

    public String getUserName(String username) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT nama FROM users WHERE username=? LIMIT 1", new String[]{username})) {
            return cursor.moveToFirst() ? cursor.getString(0) : "Pengurus RMPT";
        }
    }

    public List<DisplayRecord> getRecords(String moduleKey) {
        List<DisplayRecord> records = new ArrayList<>();
        if ("anggota".equals(moduleKey)) {
            try (Cursor cursor = getReadableDatabase().rawQuery(
                    "SELECT id,nama,jabatan,COALESCE(no_hp,''),status FROM anggota ORDER BY nama COLLATE NOCASE", null)) {
                while (cursor.moveToNext()) {
                    String phone = cursor.getString(3);
                    String detail = cursor.getString(2) + (phone.isEmpty() ? "" : " · " + phone);
                    String status = cursor.getString(4);
                    int tone = "Aktif".equalsIgnoreCase(status) ? DisplayRecord.TONE_GREEN : DisplayRecord.TONE_NEUTRAL;
                    records.add(new DisplayRecord(cursor.getLong(0), cursor.getString(1), detail,
                            "", status, tone, "", DisplayRecord.TONE_NONE, ""));
                }
            }
        } else if ("jamaah".equals(moduleKey)) {
            try (Cursor cursor = getReadableDatabase().rawQuery(
                    "SELECT id,nama,alamat,COALESCE(no_hp,''),COALESCE(keterangan,'') FROM jamaah ORDER BY nama COLLATE NOCASE", null)) {
                while (cursor.moveToNext()) {
                    String phone = cursor.getString(3);
                    String detail = cursor.getString(2) + (phone.isEmpty() ? "" : " · " + phone);
                    records.add(new DisplayRecord(cursor.getLong(0), cursor.getString(1), detail,
                            cursor.getString(4), "", DisplayRecord.TONE_NONE, "", DisplayRecord.TONE_NONE, ""));
                }
            }
        } else if ("kegiatan".equals(moduleKey)) {
            String sql = "SELECT k.id,k.nama,k.jenis,k.tanggal,k.waktu,k.lokasi,COALESCE(j.nama,'') " +
                    "FROM kegiatan k LEFT JOIN jamaah j ON j.id=k.tuan_rumah_id " +
                    "ORDER BY CASE WHEN k.tanggal >= date('now','localtime') THEN 0 ELSE 1 END, " +
                    "CASE WHEN k.tanggal >= date('now','localtime') THEN k.tanggal END ASC, " +
                    "CASE WHEN k.tanggal < date('now','localtime') THEN k.tanggal END DESC, k.waktu ASC";
            try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
                while (cursor.moveToNext()) {
                    String date = cursor.getString(3);
                    String detail = cursor.getString(2) + " · " + DateFormats.shortDate(date)
                            + " · " + DateFormats.time(cursor.getString(4));
                    String host = cursor.getString(6);
                    String meta = cursor.getString(5) + (host.isEmpty() ? "" : " · Tuan rumah: " + host);
                    boolean past = DateFormats.isPastDate(date);
                    String badge = past ? "Selesai" : "Akan datang";
                    int tone = past ? DisplayRecord.TONE_NEUTRAL : DisplayRecord.TONE_GREEN;
                    records.add(new DisplayRecord(cursor.getLong(0), cursor.getString(1), detail,
                            meta, badge, tone, "", DisplayRecord.TONE_NONE, date));
                }
            }
        } else if ("panitia".equals(moduleKey)) {
            String sql = "SELECT p.id,a.nama,p.tugas,k.nama,COALESCE(p.keterangan,'') FROM panitia p " +
                    "JOIN anggota a ON a.id=p.anggota_id JOIN kegiatan k ON k.id=p.kegiatan_id " +
                    "ORDER BY k.tanggal DESC,a.nama COLLATE NOCASE";
            try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
                while (cursor.moveToNext()) {
                    records.add(new DisplayRecord(cursor.getLong(0), cursor.getString(1), cursor.getString(3),
                            cursor.getString(4), cursor.getString(2), DisplayRecord.TONE_NEUTRAL,
                            "", DisplayRecord.TONE_NONE, ""));
                }
            }
        } else if ("peserta".equals(moduleKey)) {
            String sql = "SELECT p.id,j.nama,k.nama,p.status_kehadiran,k.tanggal FROM peserta p " +
                    "JOIN jamaah j ON j.id=p.jamaah_id JOIN kegiatan k ON k.id=p.kegiatan_id " +
                    "ORDER BY k.tanggal DESC,j.nama COLLATE NOCASE";
            try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
                while (cursor.moveToNext()) {
                    String status = cursor.getString(3);
                    records.add(new DisplayRecord(cursor.getLong(0), cursor.getString(1),
                            cursor.getString(2) + " · " + DateFormats.shortDate(cursor.getString(4)),
                            "", status, attendanceTone(status), "", DisplayRecord.TONE_NONE, ""));
                }
            }
        } else if ("keuangan".equals(moduleKey)) {
            String sql = "SELECT f.id,f.keterangan,f.tanggal,f.jenis,f.nominal,COALESCE(k.nama,'') " +
                    "FROM keuangan f LEFT JOIN kegiatan k ON k.id=f.kegiatan_id " +
                    "ORDER BY f.tanggal DESC,f.id DESC";
            try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
                while (cursor.moveToNext()) {
                    String type = cursor.getString(3);
                    boolean income = "Pemasukan".equalsIgnoreCase(type);
                    String date = cursor.getString(2);
                    String activity = cursor.getString(5);
                    String detail = DateFormats.shortDate(date)
                            + (activity.isEmpty() ? " · Kas organisasi" : " · " + activity);
                    records.add(new DisplayRecord(cursor.getLong(0), cursor.getString(1), detail,
                            "", type, income ? DisplayRecord.TONE_GREEN : DisplayRecord.TONE_RED,
                            formatRupiah(cursor.getDouble(4)),
                            income ? DisplayRecord.TONE_GREEN : DisplayRecord.TONE_RED, ""));
                }
            }
        }
        return records;
    }

    private int attendanceTone(String status) {
        if ("Hadir".equalsIgnoreCase(status)) return DisplayRecord.TONE_GREEN;
        if ("Izin".equalsIgnoreCase(status)) return DisplayRecord.TONE_AMBER;
        if ("Tidak Hadir".equalsIgnoreCase(status)) return DisplayRecord.TONE_RED;
        return DisplayRecord.TONE_NEUTRAL;
    }

    public ContentValues getRecord(String moduleKey, long id) {
        ModuleSpec module = ModuleSpec.find(moduleKey);
        if (module == null) return null;
        ContentValues values = new ContentValues();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM " + moduleKey + " WHERE id=? LIMIT 1", new String[]{String.valueOf(id)})) {
            if (!cursor.moveToFirst()) return null;
            for (int i = 0; i < cursor.getColumnCount(); i++) {
                String name = cursor.getColumnName(i);
                if ("id".equals(name) || "created_at".equals(name)) continue;
                if (cursor.isNull(i)) values.putNull(name);
                else values.put(name, cursor.getString(i));
            }
        }
        return values;
    }

    public long saveRecord(String moduleKey, long id, Map<String, String> data) {
        ModuleSpec module = ModuleSpec.find(moduleKey);
        if (module == null) return -1;
        ContentValues values = new ContentValues();
        for (FieldSpec field : module.fields) {
            String value = data.get(field.key);
            if (field.type == FieldSpec.Type.BOOLEAN) {
                values.put(field.key, "1".equals(value) || "true".equalsIgnoreCase(value) ? 1 : 0);
            } else if (field.type == FieldSpec.Type.NUMBER && value != null && !value.trim().isEmpty()) {
                values.put(field.key, Double.parseDouble(value.trim()));
            } else if (isReferenceField(field) && (value == null || value.trim().isEmpty())) {
                values.putNull(field.key);
            } else {
                values.put(field.key, value == null ? "" : value.trim());
            }
        }

        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            long result;
            if (id > 0) {
                int rows = db.update(moduleKey, values, "id=?", new String[]{String.valueOf(id)});
                result = rows > 0 ? id : -1;
            } else {
                result = db.insertOrThrow(moduleKey, null, values);
            }
            db.setTransactionSuccessful();
            return result;
        } finally {
            db.endTransaction();
        }
    }

    private boolean isReferenceField(FieldSpec field) {
        return field.type == FieldSpec.Type.CHOICE && field.choiceSource != null;
    }

    public boolean deleteRecord(String moduleKey, long id) {
        ModuleSpec module = ModuleSpec.find(moduleKey);
        if (module == null) return false;
        return getWritableDatabase().delete(moduleKey, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public List<ChoiceItem> getChoices(String source, boolean optional) {
        return getChoices(source, optional, null);
    }

    /**
     * Pilihan referensi untuk form. Nilai {@code ensureValue} tetap disertakan
     * meskipun tidak lagi memenuhi filter, agar relasi lama pada data yang
     * sedang diedit tidak hilang. Form baru mengirim null sehingga hanya
     * anggota Aktif yang ditawarkan.
     */
    public List<ChoiceItem> getChoices(String source, boolean optional, String ensureValue) {
        List<ChoiceItem> choices = new ArrayList<>();
        if (optional) choices.add(new ChoiceItem("", "Tidak ditentukan"));
        String sql;
        String[] args = null;
        switch (source) {
            case "jamaah":
                sql = "SELECT id,nama || ' · ' || alamat FROM jamaah ORDER BY nama COLLATE NOCASE";
                break;
            case "anggota":
                String ensureId = ensureValue == null ? "" : ensureValue.trim();
                if (ensureId.isEmpty()) {
                    sql = "SELECT id,nama || ' · ' || jabatan FROM anggota " +
                            "WHERE status='Aktif' ORDER BY nama COLLATE NOCASE";
                } else {
                    sql = "SELECT id,nama || ' · ' || jabatan || " +
                            "CASE WHEN status='Aktif' THEN '' ELSE ' (Nonaktif)' END " +
                            "FROM anggota WHERE status='Aktif' OR id=? ORDER BY nama COLLATE NOCASE";
                    args = new String[]{ensureId};
                }
                break;
            case "kegiatan":
                sql = "SELECT id,nama || ' (' || tanggal || ')' FROM kegiatan ORDER BY tanggal DESC";
                break;
            default:
                return choices;
        }
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, args)) {
            while (cursor.moveToNext()) {
                choices.add(new ChoiceItem(String.valueOf(cursor.getLong(0)), cursor.getString(1)));
            }
        }
        return choices;
    }

    public String getChoiceLabel(String source, String rawValue) {
        if (rawValue == null || rawValue.trim().isEmpty()) return "";
        String table;
        switch (source) {
            case "jamaah":
                table = "jamaah";
                break;
            case "anggota":
                table = "anggota";
                break;
            case "kegiatan":
                table = "kegiatan";
                break;
            default:
                return rawValue;
        }
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT nama FROM " + table + " WHERE id=? LIMIT 1", new String[]{rawValue.trim()})) {
            return cursor.moveToFirst() ? cursor.getString(0) : "";
        }
    }

    public int count(String table) {
        String[] allowed = {"anggota", "jamaah", "kegiatan", "panitia", "peserta", "keuangan"};
        for (String item : allowed) {
            if (item.equals(table)) {
                try (Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + table, null)) {
                    return cursor.moveToFirst() ? cursor.getInt(0) : 0;
                }
            }
        }
        return 0;
    }

    public double getBalance() {
        String sql = "SELECT COALESCE(SUM(CASE WHEN jenis='Pemasukan' THEN nominal WHEN jenis='Pengeluaran' THEN -nominal ELSE 0 END),0) FROM keuangan";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
            return cursor.moveToFirst() ? cursor.getDouble(0) : 0;
        }
    }

    public double[] getFinanceTotals() {
        double[] totals = new double[]{0, 0};
        String sql = "SELECT " +
                "COALESCE(SUM(CASE WHEN jenis='Pemasukan' THEN nominal ELSE 0 END),0), " +
                "COALESCE(SUM(CASE WHEN jenis='Pengeluaran' THEN nominal ELSE 0 END),0) FROM keuangan";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
            if (cursor.moveToFirst()) {
                totals[0] = cursor.getDouble(0);
                totals[1] = cursor.getDouble(1);
            }
        }
        return totals;
    }

    public List<DisplayRecord> getUpcomingActivities(int limit) {
        List<DisplayRecord> result = new ArrayList<>();
        String sql = "SELECT k.id,k.nama,k.jenis,k.tanggal,k.waktu,k.lokasi,COALESCE(j.nama,'') " +
                "FROM kegiatan k LEFT JOIN jamaah j ON j.id=k.tuan_rumah_id " +
                "WHERE date(k.tanggal) >= date('now','localtime') " +
                "ORDER BY date(k.tanggal) ASC, k.waktu ASC LIMIT ?";
        try (Cursor cursor = getReadableDatabase().rawQuery(
                sql, new String[]{String.valueOf(Math.max(1, limit))})) {
            while (cursor.moveToNext()) {
                String date = cursor.getString(3);
                String host = cursor.getString(6);
                String detail = DateFormats.relativeDay(date) + ", " + DateFormats.time(cursor.getString(4))
                        + " · " + cursor.getString(5);
                String meta = cursor.getString(2) + (host.isEmpty() ? "" : " · Tuan rumah: " + host);
                result.add(new DisplayRecord(cursor.getLong(0), cursor.getString(1), detail,
                        meta, "", DisplayRecord.TONE_NONE, "", DisplayRecord.TONE_NONE, date));
            }
        }
        return result;
    }

    // ---------------------------------------------------------------------
    // Tampilan publik: hanya baris yang secara eksplisit ditandai publik
    // yang dibaca. Data pribadi seperti nomor HP dan alamat tidak diambil.
    // ---------------------------------------------------------------------

    private static final String PUBLIC_ACTIVITY_SELECT =
            "SELECT k.id,k.nama,k.jenis,k.tanggal,k.waktu,k.lokasi,COALESCE(j.nama,'')," +
            "COALESCE(k.keterangan,'')," +
            "CASE WHEN k.is_report_public=1 AND k.is_public=1 " +
            "THEN COALESCE(k.hasil_kegiatan,'') ELSE '' END," +
            "k.is_report_public " +
            "FROM kegiatan k LEFT JOIN jamaah j ON j.id=k.tuan_rumah_id " +
            "WHERE k.is_public=1";

    private static final String PUBLIC_ACTIVITY_ORDER =
            " ORDER BY CASE WHEN date(k.tanggal) >= date('now','localtime') THEN 0 ELSE 1 END, " +
            "CASE WHEN date(k.tanggal) >= date('now','localtime') THEN date(k.tanggal) END ASC, " +
            "CASE WHEN date(k.tanggal) < date('now','localtime') THEN date(k.tanggal) END DESC, " +
            "k.waktu ASC";

    public List<PublicActivity> getPublicActivities(String jenis) {
        String where = "";
        String[] args = null;
        if (jenis != null && !jenis.trim().isEmpty()) {
            where = " AND k.jenis=?";
            args = new String[]{jenis.trim()};
        }
        return queryPublicActivities(where, args, PUBLIC_ACTIVITY_ORDER, 0);
    }

    public List<PublicActivity> getPublicUpcomingActivities(int limit) {
        String where = " AND date(k.tanggal) >= date('now','localtime')";
        return queryPublicActivities(where, null, PUBLIC_ACTIVITY_ORDER, Math.max(1, limit));
    }

    public List<PublicActivity> getPublicReportActivities() {
        String where = " AND k.is_report_public=1";
        return queryPublicActivities(where, null,
                " ORDER BY date(k.tanggal) DESC, k.id DESC", 0);
    }

    public PublicActivity getLatestPublicReport() {
        List<PublicActivity> reports = queryPublicActivities(
                " AND k.is_report_public=1", null,
                " ORDER BY date(k.tanggal) DESC, k.id DESC", 1);
        return reports.isEmpty() ? null : reports.get(0);
    }

    public PublicActivity getLatestPublicAnnouncement() {
        List<PublicActivity> items = queryPublicActivities(
                " AND TRIM(COALESCE(k.keterangan,'')) <> ''", null,
                PUBLIC_ACTIVITY_ORDER, 1);
        return items.isEmpty() ? null : items.get(0);
    }

    public PublicActivity getPublicActivity(long id) {
        List<PublicActivity> items = queryPublicActivities(
                " AND k.id=?", new String[]{String.valueOf(id)}, PUBLIC_ACTIVITY_ORDER, 1);
        return items.isEmpty() ? null : items.get(0);
    }

    private List<PublicActivity> queryPublicActivities(String where, String[] args,
                                                       String orderBy, int limit) {
        List<PublicActivity> items = new ArrayList<>();
        String sql = PUBLIC_ACTIVITY_SELECT + where + orderBy
                + (limit > 0 ? " LIMIT " + limit : "");
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, args)) {
            while (cursor.moveToNext()) {
                items.add(new PublicActivity(
                        cursor.getLong(0), cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4), cursor.getString(5),
                        cursor.getString(6), cursor.getString(7), cursor.getString(8),
                        cursor.getInt(9) == 1));
            }
        }
        return items;
    }

    public List<String> getPublicActivityTypes() {
        List<String> types = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT DISTINCT jenis FROM kegiatan WHERE is_public=1 ORDER BY jenis COLLATE NOCASE",
                null)) {
            while (cursor.moveToNext()) types.add(cursor.getString(0));
        }
        return types;
    }

    public List<PublicMember> getPublicMembers() {
        List<PublicMember> members = new ArrayList<>();
        String sql = "SELECT id,nama,jabatan FROM anggota " +
                "WHERE status='Aktif' AND is_public=1 " +
                "ORDER BY CASE jabatan " +
                "WHEN 'Ketua' THEN 1 WHEN 'Wakil Ketua' THEN 2 WHEN 'Sekretaris' THEN 3 " +
                "WHEN 'Bendahara' THEN 4 WHEN 'Koordinator' THEN 5 ELSE 6 END, " +
                "nama COLLATE NOCASE";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                members.add(new PublicMember(cursor.getLong(0), cursor.getString(1), cursor.getString(2)));
            }
        }
        return members;
    }

    public PublicFinanceSummary getPublicFinanceSummary() {
        PublicFinanceSummary summary = new PublicFinanceSummary();
        String sql = "SELECT " +
                "COALESCE(SUM(CASE WHEN jenis='Pemasukan' THEN nominal ELSE 0 END),0), " +
                "COALESCE(SUM(CASE WHEN jenis='Pengeluaran' THEN nominal ELSE 0 END),0), " +
                "COUNT(*), COALESCE(MIN(tanggal),''), COALESCE(MAX(tanggal),'') " +
                "FROM keuangan WHERE is_public=1";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
            if (cursor.moveToFirst()) {
                summary = new PublicFinanceSummary(cursor.getDouble(0), cursor.getDouble(1),
                        cursor.getInt(2), cursor.getString(3), cursor.getString(4));
            }
        }
        return summary;
    }

    /**
     * Daftar transaksi publik untuk satu jenis. Filter {@code is_public=1}
     * selalu diterapkan di SQL, bukan di lapisan tampilan.
     */
    public List<PublicFinanceEntry> getPublicFinanceEntries(String jenis) {
        List<PublicFinanceEntry> entries = new ArrayList<>();
        if (!isFinanceType(jenis)) return entries;
        String sql = "SELECT f.id,f.tanggal,f.jenis,f.nominal," +
                "COALESCE(f.keterangan,''),COALESCE(k.nama,'') " +
                "FROM keuangan f LEFT JOIN kegiatan k " +
                "ON k.id=f.kegiatan_id AND k.is_public=1 " +
                "WHERE f.is_public=1 AND f.jenis=? " +
                "ORDER BY f.tanggal DESC,f.id DESC";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, new String[]{jenis})) {
            while (cursor.moveToNext()) {
                entries.add(new PublicFinanceEntry(cursor.getLong(0), cursor.getString(1),
                        cursor.getString(2), cursor.getDouble(3),
                        cursor.getString(4), cursor.getString(5)));
            }
        }
        return entries;
    }

    /** Total dan jumlah transaksi publik untuk satu jenis. */
    public double[] getPublicFinanceTotals(String jenis) {
        double[] totals = new double[]{0, 0};
        if (!isFinanceType(jenis)) return totals;
        String sql = "SELECT COALESCE(SUM(nominal),0),COUNT(*) FROM keuangan " +
                "WHERE is_public=1 AND jenis=?";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, new String[]{jenis})) {
            if (cursor.moveToFirst()) {
                totals[0] = cursor.getDouble(0);
                totals[1] = cursor.getInt(1);
            }
        }
        return totals;
    }

    /**
     * Detail satu transaksi publik. Verifikasi is_public dilakukan ulang di
     * sini agar ID internal tidak dapat dibuka dengan memanipulasi Intent.
     */
    public PublicFinanceEntry getPublicFinanceEntry(long id) {
        if (id <= 0) return null;
        String sql = "SELECT f.id,f.tanggal,f.jenis,f.nominal," +
                "COALESCE(f.keterangan,''),COALESCE(k.nama,'') " +
                "FROM keuangan f LEFT JOIN kegiatan k " +
                "ON k.id=f.kegiatan_id AND k.is_public=1 " +
                "WHERE f.is_public=1 AND f.id=? LIMIT 1";
        try (Cursor cursor = getReadableDatabase().rawQuery(
                sql, new String[]{String.valueOf(id)})) {
            if (!cursor.moveToFirst()) return null;
            return new PublicFinanceEntry(cursor.getLong(0), cursor.getString(1),
                    cursor.getString(2), cursor.getDouble(3),
                    cursor.getString(4), cursor.getString(5));
        }
    }

    private static boolean isFinanceType(String jenis) {
        return "Pemasukan".equals(jenis) || "Pengeluaran".equals(jenis);
    }

    public int countPublicActivities() {
        return countWhere("kegiatan", "is_public=1");
    }

    public int countPublicReports() {
        return countWhere("kegiatan", "is_public=1 AND is_report_public=1");
    }

    public int countPublicMembers() {
        return countWhere("anggota", "status='Aktif' AND is_public=1");
    }

    private int countWhere(String table, String where) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + table + " WHERE " + where, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    public static String formatRupiah(double amount) {
        String formatted = String.format(new Locale("id", "ID"), "%,.0f", Math.abs(amount));
        return (amount < 0 ? "-Rp" : "Rp") + formatted;
    }
}
