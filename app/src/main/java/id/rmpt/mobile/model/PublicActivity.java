package id.rmpt.mobile.model;

/** Satu kegiatan yang sudah ditandai publik oleh pengurus. */
public class PublicActivity {
    public final long id;
    public final String nama;
    public final String jenis;
    public final String tanggal;
    public final String waktu;
    public final String lokasi;
    public final String tuanRumah;
    public final String keterangan;
    public final String hasilKegiatan;
    public final boolean reportPublic;

    public PublicActivity(long id, String nama, String jenis, String tanggal, String waktu,
                          String lokasi, String tuanRumah, String keterangan,
                          String hasilKegiatan, boolean reportPublic) {
        this.id = id;
        this.nama = safe(nama);
        this.jenis = safe(jenis);
        this.tanggal = safe(tanggal);
        this.waktu = safe(waktu);
        this.lokasi = safe(lokasi);
        this.tuanRumah = safe(tuanRumah);
        this.keterangan = safe(keterangan);
        this.hasilKegiatan = safe(hasilKegiatan);
        this.reportPublic = reportPublic;
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
