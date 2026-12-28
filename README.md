# Lab A11 – Dialog, Toast & Menu (Thực đơn)

**Môn:** INT4211 – Lập trình trên các thiết bị di động
**Họ tên:** Nguyễn Thị Thanh Triều · **MSSV:** 231A310126 · **Lớp:** [VHU-261] LTDD
**Package:** `vn.edu.vhu.ltdd.a11dialog` · minSdk 24 · Java + XML

Nâng cấp app thực đơn Lab A9: options menu trên thanh tiêu đề (nút + Thêm luôn hiện, menu ba chấm có Sắp xếp theo tên/giá và Xóa tất cả), context menu Sửa/Xóa khi giữ lâu một dòng lấy đúng vị trí qua `AdapterContextMenuInfo`, hộp thoại xác nhận nêu rõ tên món trước khi xóa, dialog Thêm/Sửa tự thiết kế bằng `setView` với listener gán lại sau `show()` nên không đóng khi dữ liệu sai, Snackbar HOÀN TÁC trả món về đúng vị trí cũ, Toast báo việc nhỏ.

Bài nâng cao: NC1 SearchView trên menu lọc món theo tên khi đang gõ (vị trí context menu được đổi về danh sách gốc nên sửa/xóa đúng món kể cả khi đang lọc); NC3 dùng `MaterialAlertDialogBuilder` thay `AlertDialog.Builder` cho mọi hộp thoại.

Báo cáo chi tiết: xem `BAO_CAO_A11.md`.
