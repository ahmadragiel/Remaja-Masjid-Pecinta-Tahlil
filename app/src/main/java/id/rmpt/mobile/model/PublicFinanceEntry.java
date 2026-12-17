package id.rmpt.mobile.model;

/**
 * Satu transaksi keuangan yang sudah ditandai publik. Objek ini hanya dibuat
 * oleh query publik di DatabaseHelper yang selalu memakai is_public=1.
 */
public class PublicFinanceEntry {
    public final long id;
    public final String tanggal;
    public final String jenis;
    public final double nominal;
    public final String keterangan;
    public final String kegiatan;

    public PublicFinanceEntry(long id, String tanggal, String jenis, double nominal,
                              String keterangan, String kegiatan) {
        this.id = id;
        this.tanggal = tanggal == null ? "" : tanggal;
        this.jenis = jenis == null ? "" : jenis;
        this.nominal = nominal;
        this.keterangan = keterangan == null ? "" : keterangan;
        this.kegiatan = kegiatan == null ? "" : kegiatan;
    }

    public boolean isIncome() {
        return "Pemasukan".equalsIgnoreCase(jenis);
    }
}
