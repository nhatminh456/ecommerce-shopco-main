package com.example.Admin.model;

import jakarta.persistence.*;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "hanghoa")
public class HangHoa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int mahh;
    private String tenhh;
    private float giamgia;
    private String hinh;
    private int maloai;
    private int dacbiet;
    private int soluotxem;
    // @Temporal thuộc về JPA, còn @DateTimeFormat thuộc về Spring để định dạng ngày tháng
    // dùng cả hai để đảm bảo tính tương thích
    // nếu không có @Temporal, JPA có thể không biết cách lưu trữ kiểu Date đúng cách trong DB
    @Temporal(TemporalType.DATE)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date ngaylap;
    private String mota;
    private int tinhtrang;

    @ManyToOne
    @JoinColumn(name = "maloai", insertable = false, updatable = false)
    private Loai loai;

    // Getters and Setters
    public int getMahh() {
        return mahh;
    }

    public void setMahh(int mahh) {
        this.mahh = mahh;
    }

    public String getTenhh() {
        return tenhh;
    }

    public void setTenhh(String tenhh) {
        this.tenhh = tenhh;
    }

    public float getGiamgia() {
        return giamgia;
    }

    public void setGiamgia(float giamgia) {
        this.giamgia = giamgia;
    }

    public String getHinh() {
        return hinh;
    }

    public void setHinh(String hinh) {
        this.hinh = hinh;
    }

    public int getMaloai() {
        return maloai;
    }

    public void setMaloai(int maloai) {
        this.maloai = maloai;
    }

    public int getDacbiet() {
        return dacbiet;
    }

    public void setDacbiet(int dacbiet) {
        this.dacbiet = dacbiet;
    }

    public int getSoluotxem() {
        return soluotxem;
    }

    public void setSoluotxem(int soluotxem) {
        this.soluotxem = soluotxem;
    }

    public Date getNgaylap() {
        return ngaylap;
    }

    public void setNgaylap(Date ngaylap) {
        this.ngaylap = ngaylap;
    }

    public String getMota() {
        return mota;
    }

    public void setMota(String mota) {
        this.mota = mota;
    }

    public int getTinhtrang() {
        return tinhtrang;
    }

    public void setTinhtrang(int tinhtrang) {
        this.tinhtrang = tinhtrang;
    }

    public Loai getLoai() {
        return loai;
    }

    public void setLoai(Loai loai) {
        this.loai = loai;
    }
}
