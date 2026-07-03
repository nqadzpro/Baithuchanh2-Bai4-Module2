import java.util.ArrayList;
import java.util.List;
interface VanChuyenHang {
    void diChuyenHang();
}
class NhanVien implements VanChuyenHang {
    private String hoTen;
    private String maSoBHXH;
    public NhanVien(String hoTen, String maSoBHXH) {
        this.hoTen = hoTen;
        this.maSoBHXH = maSoBHXH;
    }
    @Override
    public void diChuyenHang() {
        System.out.println(hoTen + " đang bê hàng ...");
    }
}
class RobotXepDo implements VanChuyenHang {
    private int dungLuongPin;
    public RobotXepDo(int dungLuongPin) {
        this.dungLuongPin = dungLuongPin;
    }
    @Override
    public void diChuyenHang() {
        System.out.println("Robot đang nâng hàng...");
    }
}
class DonHang {
    private String maDon;
    public DonHang(String maDon) { 
        this.maDon = maDon; 
    }
    public String getMaDon() {
        return maDon;
    }
}
// LỖI 2: Quan hệ Composition sai nghiệp vụ
class KhoHang {
    private String tenKho;
    private List<DonHang> danhSachDonHang;
    // Khởi tạo cứng Đơn Hàng bên trong Kho (Thắt chặt vòng đời - Composition)
    // Nếu Kho bị hủy (Garbage collected), Đơn hàng cũng mất.
    public KhoHang(String tenKho) {
        this.tenKho = tenKho;
        this.danhSachDonHang = new ArrayList<>();
    }
    public void themDonHang(DonHang donhang) {
        danhSachDonHang.add(donhang);
    }
    public void hienThiDonHang() {
        System.out.println("Kho: " + tenKho);
        for (DonHang dh: danhSachDonHang) {
            System.out.println("- " + dh.getMaDon());
        }
    }
}
public class SmartLogis {
    public static void main(String[] args) {
        DonHang dh1 = new DonHang("DH001");
        KhoHang kho = new KhoHang("Kho Hà Nội");
        kho.themDonHang(dh1);
        System.out.println("Trước khi hủy kho");
        kho.hienThiDonHang();
        kho = null;
        System.out.println("Sau khi hủy kho");
        System.out.println("Đơn hàng vẫn tồn tại: " + dh1.getMaDon());
    }
}