package id.rmpt.mobile.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import id.rmpt.mobile.R;

public class ModuleSpec {
    public final String key;
    public final String title;
    public final String shortTitle;
    public final String menuHint;
    public final int iconRes;
    public final String description;
    public final List<FieldSpec> fields;

    private ModuleSpec(String key, String title, String shortTitle, String menuHint, int iconRes,
                       String description, FieldSpec... fields) {
        this.key = key;
        this.title = title;
        this.shortTitle = shortTitle;
        this.menuHint = menuHint;
        this.iconRes = iconRes;
        this.description = description;
        this.fields = new ArrayList<>(Arrays.asList(fields));
    }

    public static List<ModuleSpec> all() {
        List<ModuleSpec> modules = new ArrayList<>();

        modules.add(new ModuleSpec("anggota", "Data Anggota Remaja Masjid", "Anggota",
                "Identitas dan status",
                R.drawable.ic_anggota,
                "Kelola identitas, jabatan, dan status anggota.",
                FieldSpec.text("nama", "Nama Lengkap", true),
                FieldSpec.text("alamat", "Alamat", true),
                FieldSpec.phone("no_hp", "Nomor HP", false),
                FieldSpec.choice("jabatan", "Jabatan", true,
                        "Ketua", "Wakil Ketua", "Sekretaris", "Bendahara",
                        "Koordinator", "Anggota"),
                FieldSpec.choice("status", "Status Anggota", true, "Aktif", "Nonaktif"),
                FieldSpec.toggle("is_public", "Tampilkan pada Struktur Publik",
                        "Hanya anggota Aktif yang ditandai di sini yang tampil pada halaman Struktur warga.")));

        modules.add(new ModuleSpec("jamaah", "Data Jamaah dan Tuan Rumah", "Jamaah",
                "Warga dan tuan rumah",
                R.drawable.ic_jamaah,
                "Kelola jamaah, warga, dan calon tuan rumah.",
                FieldSpec.text("nama", "Nama Lengkap", true),
                FieldSpec.text("alamat", "Alamat", true),
                FieldSpec.phone("no_hp", "Nomor HP", false),
                FieldSpec.multiline("keterangan", "Keterangan", false)));

        modules.add(new ModuleSpec("kegiatan", "Kegiatan dan Jadwal", "Kegiatan",
                "Agenda dan jadwal",
                R.drawable.ic_kegiatan,
                "Atur agenda Tahlil dan kegiatan Remaja Masjid.",
                FieldSpec.text("nama", "Nama Kegiatan", true),
                FieldSpec.choice("jenis", "Jenis Kegiatan", true,
                        "Tahlil Rutin", "Yasinan", "Kajian Islam",
                        "Santunan Anak Yatim", "Kegiatan Ramadan", "Lainnya"),
                FieldSpec.date("tanggal", "Tanggal Kegiatan", true),
                FieldSpec.time("waktu", "Waktu Kegiatan", true),
                FieldSpec.text("lokasi", "Lokasi", true),
                FieldSpec.reference("tuan_rumah_id", "Tuan Rumah (Jamaah)", false, "jamaah", true),
                FieldSpec.multiline("keterangan", "Keterangan", false),
                FieldSpec.multiline("hasil_kegiatan", "Ringkasan Hasil Kegiatan", false,
                        "Tampil di Laporan publik hanya bila laporan kegiatan diaktifkan."),
                FieldSpec.toggle("is_public", "Tampilkan jadwal kepada warga",
                        "Kegiatan muncul di halaman Kegiatan dan Jadwal publik."),
                FieldSpec.toggle("is_report_public", "Tampilkan laporan kegiatan kepada warga",
                        "Jadwal kegiatan harus dipublikasikan lebih dulu. Isi ringkasan hasil sebelum mengaktifkan.")));

        modules.add(new ModuleSpec("panitia", "Panitia dan Petugas Kegiatan", "Panitia",
                "Petugas kegiatan",
                R.drawable.ic_panitia,
                "Tentukan anggota yang bertugas pada setiap kegiatan.",
                FieldSpec.reference("kegiatan_id", "Kegiatan", true, "kegiatan", false),
                FieldSpec.reference("anggota_id", "Anggota", true, "anggota", false),
                FieldSpec.choice("tugas", "Tugas / Jabatan Panitia", true,
                        "Ketua Pelaksana", "Sekretaris", "Bendahara", "Acara",
                        "Petugas Tahlil", "Konsumsi", "Dokumentasi", "Perlengkapan", "Lainnya"),
                FieldSpec.multiline("keterangan", "Keterangan", false)));

        modules.add(new ModuleSpec("peserta", "Peserta dan Kehadiran", "Kehadiran",
                "Peserta kegiatan",
                R.drawable.ic_peserta,
                "Daftarkan jamaah dan catat kehadiran kegiatan.",
                FieldSpec.reference("kegiatan_id", "Kegiatan", true, "kegiatan", false),
                FieldSpec.reference("jamaah_id", "Jamaah / Peserta", true, "jamaah", false),
                FieldSpec.choice("status_kehadiran", "Status Kehadiran", true,
                        "Belum Dicatat", "Hadir", "Izin", "Tidak Hadir")));

        modules.add(new ModuleSpec("keuangan", "Kas dan Keuangan Kegiatan", "Keuangan",
                "Kas dan transaksi",
                R.drawable.ic_keuangan,
                "Catat pemasukan, pengeluaran, dan saldo kas.",
                FieldSpec.reference("kegiatan_id", "Kegiatan Terkait (Opsional)", false, "kegiatan", true),
                FieldSpec.date("tanggal", "Tanggal Transaksi", true),
                FieldSpec.choice("jenis", "Jenis Transaksi", true, "Pemasukan", "Pengeluaran"),
                FieldSpec.number("nominal", "Nominal (Rupiah)", true),
                FieldSpec.multiline("keterangan", "Keterangan Transaksi", true),
                FieldSpec.toggle("is_public", "Sertakan dalam laporan keuangan publik",
                        "Warga dapat melihat tanggal, nominal, dan keterangan transaksi ini pada laporan publik. Transaksi tanpa tanda ini tetap internal.")));
        return modules;
    }

    public static ModuleSpec find(String key) {
        for (ModuleSpec spec : all()) if (spec.key.equals(key)) return spec;
        return null;
    }
}
