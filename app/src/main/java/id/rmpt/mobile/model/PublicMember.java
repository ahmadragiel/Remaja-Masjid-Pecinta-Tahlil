package id.rmpt.mobile.model;

/** Anggota aktif yang diizinkan tampil pada struktur publik. */
public class PublicMember {
    public final long id;
    public final String nama;
    public final String jabatan;

    public PublicMember(long id, String nama, String jabatan) {
        this.id = id;
        this.nama = nama == null ? "" : nama.trim();
        this.jabatan = jabatan == null ? "" : jabatan.trim();
    }
}
