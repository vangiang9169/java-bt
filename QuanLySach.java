import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

enum LoaiTaiLieu {
    SACH("Sách"), TAP_CHI("Tạp chí"), BAO("Báo");

    final String ten;

    LoaiTaiLieu(String ten) {
        this.ten = ten;
    }
}

abstract class TaiLieu {
    private final String ma;
    private final String nhaXuatBan;
    private final int soBanPhatHanh;

    TaiLieu(String ma, String nhaXuatBan, int soBanPhatHanh) {
        this.ma = ma;
        this.nhaXuatBan = nhaXuatBan;
        this.soBanPhatHanh = soBanPhatHanh;
    }

    public abstract LoaiTaiLieu getLoai();
    protected abstract String thongTinRieng();

    public void hienThi() {
        System.out.printf("%s | %s | NXB: %s | Số bản: %d | %s%n",
                ma, getLoai().ten, nhaXuatBan, soBanPhatHanh, thongTinRieng());
    }
}

class Sach extends TaiLieu {
    private final String tenTacGia;
    private final int soTrang;

    Sach(String ma, String nhaXuatBan, int soBan, String tenTacGia, int soTrang) {
        super(ma, nhaXuatBan, soBan);
        this.tenTacGia = tenTacGia;
        this.soTrang = soTrang;
    }

    @Override public LoaiTaiLieu getLoai() {
        return LoaiTaiLieu.SACH;
    }

    @Override protected String thongTinRieng() {
        return "Tác giả: " + tenTacGia + " | Số trang: " + soTrang;
    }
}

class TapChi extends TaiLieu {
    private final int soPhatHanh;
    private final int thangPhatHanh;

    TapChi(String ma, String nhaXuatBan, int soBan, int soPhatHanh, int thangPhatHanh) {
        super(ma, nhaXuatBan, soBan);
        this.soPhatHanh = soPhatHanh;
        this.thangPhatHanh = thangPhatHanh;
    }

    @Override public LoaiTaiLieu getLoai() {
        return LoaiTaiLieu.TAP_CHI;
    }

    @Override protected String thongTinRieng() {
        return "Số phát hành: " + soPhatHanh + " | Tháng phát hành: " + thangPhatHanh;
    }
}

class Bao extends TaiLieu {
    static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter
            .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final LocalDate ngayPhatHanh;

    Bao(String ma, String nhaXuatBan, int soBan, LocalDate ngayPhatHanh) {
        super(ma, nhaXuatBan, soBan);
        this.ngayPhatHanh = ngayPhatHanh;
    }

    @Override public LoaiTaiLieu getLoai() {
        return LoaiTaiLieu.BAO;
    }

    @Override protected String thongTinRieng() {
        return "Ngày phát hành: " + ngayPhatHanh.format(DINH_DANG_NGAY);
    }
}

public class QuanLySach {
    private final Map<String, TaiLieu> danhSach = new LinkedHashMap<>();
    private final Scanner banPhim = new Scanner(System.in);

    private String docChuoi(String loiNhac) {
        while (true) {
            System.out.print(loiNhac);
            String giaTri = banPhim.nextLine().trim();
            if (!giaTri.isEmpty()) return giaTri;
            System.out.println("Không được để trống.");
        }
    }

    private int docSo(String loiNhac, int min, int max) {
        while (true) {
            try {
                int so = Integer.parseInt(docChuoi(loiNhac));
                if (so >= min && so <= max) return so;
            } catch (NumberFormatException e) {
                // Cả lỗi định dạng và lỗi ngoài khoảng đều yêu cầu nhập lại.
            }
            System.out.println(max == Integer.MAX_VALUE
                    ? "Hãy nhập số nguyên dương."
                    : "Hãy nhập số nguyên từ " + min + " đến " + max + ".");
        }
    }

    private LocalDate docNgay() {
        while (true) {
            try {
                return LocalDate.parse(docChuoi("Ngày phát hành (dd/MM/yyyy): "), Bao.DINH_DANG_NGAY);
            } catch (DateTimeParseException e) {
                System.out.println("Ngày không hợp lệ. Ví dụ 25/12/2026.");
            }
        }
    }

    private LoaiTaiLieu chonLoai() {
        int luaChon = docSo("Loại (1. Sách, 2. Tạp chí, 3. Báo): ", 1, 3);
        return LoaiTaiLieu.values()[luaChon - 1];
    }

    public void nhapTaiLieu() {
        LoaiTaiLieu loai = chonLoai();
        String ma = docChuoi("Mã tài liệu: ").toUpperCase(Locale.ROOT);
        while (danhSach.containsKey(ma)) {
            ma = docChuoi("Mã đã tồn tại. Nhập mã khác: ").toUpperCase(Locale.ROOT);
        }
        String nxb = docChuoi("Tên nhà xuất bản: ");
        int soBan = docSo("Số bản phát hành: ", 1, Integer.MAX_VALUE);
        TaiLieu taiLieu;
        switch (loai) {
            case SACH:
                String tacGia = docChuoi("Tên tác giả: ");
                int soTrang = docSo("Số trang: ", 1, Integer.MAX_VALUE);
                taiLieu = new Sach(ma, nxb, soBan, tacGia, soTrang);
                break;
            case TAP_CHI:
                int so = docSo("Số phát hành: ", 1, Integer.MAX_VALUE);
                int thang = docSo("Tháng phát hành: ", 1, 12);
                taiLieu = new TapChi(ma, nxb, soBan, so, thang);
                break;
            case BAO:
                taiLieu = new Bao(ma, nxb, soBan, docNgay());
                break;
            default:
                throw new IllegalArgumentException("Loại tài liệu không hợp lệ.");
        }
        danhSach.put(ma, taiLieu);
        System.out.println("Đã thêm " + ma + ".");
    }

    public void timTheoMa(String ma) {
        TaiLieu ketQua = danhSach.get(ma.trim().toUpperCase(Locale.ROOT));
        if (ketQua == null) System.out.println("Không tìm thấy mã " + ma + ".");
        else ketQua.hienThi();
    }

    public void timTheoLoai(LoaiTaiLieu loai) {
        int soKetQua = 0;
        for (TaiLieu taiLieu : danhSach.values()) {
            if (taiLieu.getLoai() == loai) {
                taiLieu.hienThi();
                soKetQua++;
            }
        }
        System.out.println("Tìm thấy " + soKetQua + " tài liệu thuộc loại " + loai.ten + ".");
    }

    public void hienThiTatCa() {
        System.out.println("Tổng số tài liệu: " + danhSach.size());
        for (TaiLieu taiLieu : danhSach.values()) taiLieu.hienThi();
    }

    public void chay() {
        while (true) {
            System.out.println("\n=== QUẢN LÝ THƯ VIỆN ===");
            System.out.println("1. Nhập tài liệu");
            System.out.println("2. Tìm theo loại");
            System.out.println("3. Tìm theo mã");
            System.out.println("4. Hiển thị tất cả");
            System.out.println("0. Thoát");
            switch (docSo("Chọn chức năng: ", 0, 4)) {
                case 1: nhapTaiLieu(); break;
                case 2: timTheoLoai(chonLoai()); break;
                case 3: timTheoMa(docChuoi("Nhập mã cần tìm: ")); break;
                case 4: hienThiTatCa(); break;
                case 0: return;
            }
        }
    }

    public static void main(String[] args) {
        try {
            new QuanLySach().chay();
        } catch (java.util.NoSuchElementException e) {
            System.out.println("\nĐã hết dữ liệu nhập.");
        }
    }
}
