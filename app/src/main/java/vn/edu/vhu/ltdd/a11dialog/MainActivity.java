package vn.edu.vhu.ltdd.a11dialog;

import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Lab A11 — nâng cấp app A9 bằng Menu, Context menu, Dialog, Toast và Snackbar.
 * NC1: SearchView lọc danh sách khi đang gõ.
 * NC3: dùng MaterialAlertDialogBuilder thay cho AlertDialog.Builder.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "A11_231A310126";

    /** Danh sách gốc; hienThi là phần đang hiện sau khi lọc tìm kiếm (NC1). */
    private final List<MonAn> danhSach = new ArrayList<>();
    private final List<MonAn> hienThi = new ArrayList<>();
    private String truyVan = "";
    private MonAnAdapter adapter;
    private ListView lvMonAn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        lvMonAn = findViewById(R.id.lvMonAn);
        TextView tvTrong = findViewById(R.id.tvTrong);

        taoDuLieuMau();
        locDanhSach();
        adapter = new MonAnAdapter(this, hienThi);
        lvMonAn.setAdapter(adapter);
        lvMonAn.setEmptyView(tvTrong);

        // Đăng ký context menu: từ đây, giữ lâu một dòng sẽ mở menu ngữ cảnh.
        // Lưu ý: không gắn setOnItemLongClickListener, nó sẽ nuốt sự kiện giữ lâu.
        registerForContextMenu(lvMonAn);

        lvMonAn.setOnItemClickListener((parent, view, position, id) ->
                hienChiTiet(hienThi.get(position)));
    }

    private void taoDuLieuMau() {
        danhSach.add(new MonAn("Phở bò tái", "Nước dùng ninh xương 8 giờ", 45000, R.drawable.mon1));
        danhSach.add(new MonAn("Bún chả Hà Nội", "Chả nướng than hoa", 50000, R.drawable.mon2));
        danhSach.add(new MonAn("Cơm tấm sườn", "Sườn nướng mật ong", 40000, R.drawable.mon3));
        danhSach.add(new MonAn("Bánh mì thịt nguội", "Pate nhà làm", 25000, R.drawable.mon4));
    }

    /** NC1: lọc theo tên món, không phân biệt hoa thường. */
    private void locDanhSach() {
        hienThi.clear();
        String q = truyVan.trim().toLowerCase();
        for (MonAn mon : danhSach) {
            if (q.isEmpty() || mon.getTen().toLowerCase().contains(q)) hienThi.add(mon);
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    // ===================================================================
    // 1. OPTIONS MENU — menu của cả màn hình, nằm trên thanh tiêu đề
    // ===================================================================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        // NC1: gắn SearchView
        MenuItem tim = menu.findItem(R.id.action_tim);
        SearchView searchView = (SearchView) tim.getActionView();
        searchView.setQueryHint(getString(R.string.tim_mon));
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                truyVan = newText;
                locDanhSach();
                return true;
            }
        });
        return true;    // true = hiện menu; trả false thì menu không xuất hiện
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        // Dùng if–else, KHÔNG dùng switch: từ AGP 8, R.id không còn là hằng số
        if (id == R.id.action_them) {
            hienDialogThemSua(-1);
            return true;
        } else if (id == R.id.action_sap_xep_ten) {
            Collections.sort(danhSach, Comparator.comparing(MonAn::getTen));
            locDanhSach();
            Toast.makeText(this, R.string.da_sap_xep_ten, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sap_xep_gia) {
            Collections.sort(danhSach, (a, b) -> Integer.compare(a.getGia(), b.getGia()));
            locDanhSach();
            Toast.makeText(this, R.string.da_sap_xep_gia, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_xoa_het) {
            xacNhanXoaHet();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ===================================================================
    // 2. CONTEXT MENU — menu của MỘT dòng, mở bằng cách giữ lâu
    // ===================================================================

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, v, info);
        if (v.getId() == R.id.lvMonAn) {
            AdapterView.AdapterContextMenuInfo i = (AdapterView.AdapterContextMenuInfo) info;
            menu.setHeaderTitle(hienThi.get(i.position).getTen());
            getMenuInflater().inflate(R.menu.menu_context, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        // Vị trí dòng được giữ lâu nằm trong ContextMenuInfo, không phải trong item
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null) return super.onContextItemSelected(item);

        // Đổi vị trí trên danh sách đang hiển thị (có thể đã lọc) về danh sách gốc
        int viTri = danhSach.indexOf(hienThi.get(info.position));
        int id = item.getItemId();
        if (id == R.id.ctx_sua) {
            hienDialogThemSua(viTri);
            return true;
        } else if (id == R.id.ctx_xoa) {
            xacNhanXoaMot(viTri);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // ===================================================================
    // 3. DIALOG (NC3: MaterialAlertDialogBuilder)
    // ===================================================================

    /** Hộp thoại thông báo đơn giản: chỉ có nội dung và một nút Đóng. */
    private void hienChiTiet(MonAn mon) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(mon.getTen())
                .setMessage(getString(R.string.chi_tiet_format,
                        mon.getMoTa(), MonAn.dinhDangGia(mon.getGia())))
                .setPositiveButton(R.string.dong, null)   // null = chỉ đóng hộp thoại
                .show();
    }

    /** Hộp thoại xác nhận: việc xóa chỉ xảy ra khi người dùng bấm Xóa. */
    private void xacNhanXoaMot(int viTri) {
        MonAn mon = danhSach.get(viTri);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.xac_nhan_xoa)
                .setMessage(getString(R.string.hoi_xoa, mon.getTen()))
                .setPositiveButton(R.string.xoa, (d, w) -> xoaCoHoanTac(viTri))
                .setNegativeButton(R.string.huy, null)
                .show();
    }

    private void xacNhanXoaHet() {
        if (danhSach.isEmpty()) {
            Toast.makeText(this, R.string.danh_sach_trong, Toast.LENGTH_SHORT).show();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.xac_nhan_xoa)
                .setMessage(getString(R.string.hoi_xoa_het, danhSach.size()))
                .setPositiveButton(R.string.xoa_het, (d, w) -> {
                    List<MonAn> banSaoLuu = new ArrayList<>(danhSach);
                    danhSach.clear();
                    locDanhSach();
                    Snackbar.make(lvMonAn, R.string.da_xoa_het, Snackbar.LENGTH_LONG)
                            .setAction(R.string.hoan_tac, v -> {
                                danhSach.addAll(banSaoLuu);
                                locDanhSach();
                            })
                            .show();
                })
                .setNegativeButton(R.string.huy, null)
                .show();
    }

    /** Xóa một món nhưng cho phép hoàn tác trong vài giây. */
    private void xoaCoHoanTac(int viTri) {
        MonAn daXoa = danhSach.remove(viTri);
        locDanhSach();
        Log.d(TAG, "Đã xóa " + daXoa.getTen() + " tại vị trí " + viTri);

        Snackbar.make(lvMonAn, getString(R.string.da_xoa, daXoa.getTen()), Snackbar.LENGTH_LONG)
                .setAction(R.string.hoan_tac, v -> {
                    danhSach.add(viTri, daXoa);      // trả về đúng vị trí cũ
                    locDanhSach();
                    lvMonAn.smoothScrollToPosition(viTri);
                })
                .show();
    }

    /**
     * Hộp thoại tự thiết kế: dùng setView để nhét một layout riêng vào.
     * viTri == -1 nghĩa là thêm mới, ngược lại là sửa món tại vị trí đó.
     */
    private void hienDialogThemSua(int viTri) {
        boolean themMoi = (viTri < 0);
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_mon_an, null, false);
        EditText edtTen = v.findViewById(R.id.edtTen);
        EditText edtMoTa = v.findViewById(R.id.edtMoTa);
        EditText edtGia = v.findViewById(R.id.edtGia);

        if (!themMoi) {
            MonAn mon = danhSach.get(viTri);
            edtTen.setText(mon.getTen());
            edtMoTa.setText(mon.getMoTa());
            edtGia.setText(String.valueOf(mon.getGia()));
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(themMoi ? R.string.them_mon : R.string.sua_mon)
                .setView(v)
                .setPositiveButton(R.string.luu, null)   // gán null rồi ghi đè ở dưới
                .setNegativeButton(R.string.huy, null)
                .create();

        dialog.show();

        // Mẹo quan trọng: gán lại OnClickListener SAU khi show() thì hộp thoại
        // sẽ KHÔNG tự đóng khi dữ liệu nhập chưa hợp lệ.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(btn -> {
            String ten = edtTen.getText().toString().trim();
            String moTa = edtMoTa.getText().toString().trim();
            String giaStr = edtGia.getText().toString().trim();

            if (ten.isEmpty()) {
                edtTen.setError(getString(R.string.err_ten));
                return;      // không đóng hộp thoại
            }
            int gia;
            try {
                gia = Integer.parseInt(giaStr);
            } catch (NumberFormatException e) {
                edtGia.setError(getString(R.string.err_gia));
                return;
            }
            if (gia <= 0) {
                edtGia.setError(getString(R.string.err_gia_duong));
                return;
            }

            if (themMoi) {
                danhSach.add(0, new MonAn(ten, moTa, gia, R.drawable.mon1));
                lvMonAn.smoothScrollToPosition(0);
            } else {
                MonAn mon = danhSach.get(viTri);
                mon.setTen(ten);
                mon.setMoTa(moTa);
                mon.setGia(gia);
            }
            locDanhSach();
            dialog.dismiss();   // tự tay đóng khi mọi thứ đã hợp lệ
            Toast.makeText(this, themMoi ? R.string.da_them : R.string.da_sua,
                    Toast.LENGTH_SHORT).show();
        });
    }
}
