# Báo cáo Lab A11 – Dialog, Toast & Menu

**Môn:** INT4211 – Lập trình trên các thiết bị di động
**Họ tên:** Nguyễn Thị Thanh Triều · **MSSV:** 231A310126 · **Lớp:** [VHU-261] LTDD
**Repo:** https://github.com/thanhtrieu231a310126/A11_231A310126

## 1. Sản phẩm

App thực đơn nâng cấp từ Lab A9 (`MonAn` + `MonAnAdapter` ListView ViewHolder, 4 món mẫu, ảnh vector drawable). Options menu `menu_main.xml`: nút + Thêm món `showAsAction="always"`, Sắp xếp theo tên/giá và Xóa tất cả nằm trong menu ba chấm (`never`), xử lý if–else trong `onOptionsItemSelected` và giữ `return super...` ở cuối. Context menu `menu_context.xml` Sửa/Xóa đăng ký bằng `registerForContextMenu`, tiêu đề là tên món, vị trí lấy từ `AdapterContextMenuInfo.position`. Xóa một món và xóa tất cả đều hỏi xác nhận bằng hộp thoại nêu rõ tên/số món, xóa xong hiện Snackbar HOÀN TÁC trả về đúng vị trí cũ. Dialog Thêm/Sửa tự thiết kế `dialog_mon_an.xml` qua `setView`, kiểm tra tên không trống, giá là số và lớn hơn 0, listener nút Lưu gán lại sau `show()` nên dữ liệu sai thì báo lỗi tại ô và hộp thoại không đóng. Nâng cao: NC1 SearchView lọc theo tên khi gõ, NC3 `MaterialAlertDialogBuilder` cho mọi hộp thoại.

Kiểm tra tĩnh: mọi XML hợp lệ, mọi tham chiếu R.id/R.string/R.layout/R.drawable/R.menu đều có tài nguyên tương ứng, theme có ActionBar để options menu hiện. Chưa chạy app thật trên máy ảo/điện thoại nên chưa có ảnh chụp thật; bản Word nộp kèm có hình minh họa giao diện dự kiến vẽ theo đúng code, cột quan sát là kết quả kỳ vọng theo phân tích code.

## 2. Bảng 8 kịch bản kiểm thử

| # | Thao tác | Kết quả đúng phải thấy | Quan sát |
|---|---|---|---|
| 1 | Mở app, nhìn thanh tiêu đề | Thấy biểu tượng + và nút ba chấm | Kỳ vọng: đúng, action_them always, theme DarkActionBar; kèm biểu tượng tìm kiếm NC1 |
| 2 | Mở menu ba chấm | Có đủ Sắp xếp theo tên / theo giá / Xóa tất cả | Kỳ vọng: đúng, ba mục never trong menu_main.xml |
| 3 | Chọn Sắp xếp theo giá | Danh sách xếp lại tăng dần, Toast báo đã sắp xếp | Kỳ vọng: đúng, Collections.sort theo gia rồi Toast da_sap_xep_gia |
| 4 | Giữ lâu một dòng | Context menu hiện, tiêu đề là tên đúng món đó | Kỳ vọng: đúng, setHeaderTitle theo AdapterContextMenuInfo.position |
| 5 | Chọn Xóa trong context menu | Hộp thoại hỏi lại, nêu đúng tên món | Kỳ vọng: đúng, hoi_xoa chứa tên món, nút Xóa/Hủy |
| 6 | Bấm Hủy trong hộp thoại | Không xóa gì cả, danh sách giữ nguyên | Kỳ vọng: đúng, nút Hủy listener null chỉ đóng hộp thoại |
| 7 | Bấm Xóa rồi bấm HOÀN TÁC | Món trở lại đúng vị trí cũ, không phải cuối danh sách | Kỳ vọng: đúng, giữ đối tượng + vị trí, add(viTri, daXoa) |
| 8 | Mở dialog Sửa, xóa trắng ô tên rồi bấm Lưu | Báo lỗi tại ô tên, hộp thoại không đóng | Kỳ vọng: đúng, setError err_ten và return trước dismiss |

## 3. Câu hỏi phân tích

**1. Giữ lâu dòng thứ 3 rồi chọn Sửa. Nếu lấy vị trí bằng cách khác (ví dụ biến lưu lần bấm gần nhất) thì có gì rủi ro?**
Biến lưu lần bấm gần nhất chỉ đúng khi người dùng vừa chạm đúng dòng đó trước khi giữ lâu; nếu họ giữ lâu ngay một dòng chưa từng chạm, biến vẫn giữ vị trí cũ hoặc giá trị khởi tạo nên sẽ sửa nhầm món. Sau khi sắp xếp hoặc lọc tìm kiếm, vị trí cũ càng sai. `AdapterContextMenuInfo.position` do Android gắn sẵn tại thời điểm giữ lâu nên luôn là dòng đang bị giữ. Bài này còn đổi vị trí hiển thị về vị trí trong danh sách gốc bằng `indexOf` để khi đang lọc NC1 vẫn sửa/xóa đúng món.

**2. Nếu dùng danhSach.add(daXoa) thay vì danhSach.add(viTri, daXoa) thì chuyện gì xảy ra?**
Món được hoàn tác sẽ nhảy xuống cuối danh sách thay vì trở về chỗ cũ. Người dùng vừa xóa món ở giữa, bấm Hoàn tác mà món biến mất khỏi vị trí quen thuộc thì tưởng hoàn tác hỏng, phải cuộn xuống cuối mới thấy. Giữ cả đối tượng lẫn vị trí rồi chèn lại đúng chỉ số mới là hoàn tác đúng nghĩa.

**3. Vì sao phải gán lại listener sau show()?**
Listener gán qua `setPositiveButton` luôn bị hộp thoại tự đóng ngay sau khi chạy, bất kể dữ liệu hợp lệ hay không; người dùng quên một ô là mất hết nội dung vừa gõ. Gán `null` lúc tạo rồi sau `show()` lấy nút thật bằng `getButton(BUTTON_POSITIVE)` và gán `OnClickListener` thường: listener này không bị cơ chế tự đóng, code tự quyết định chỉ gọi `dialog.dismiss()` khi kiểm tra hợp lệ đã qua, còn sai thì `setError` và `return` để hộp thoại ở lại.

## 4. Bài nâng cao

- NC1 SearchView: mục menu `action_tim` với `actionViewClass` SearchView, `always|collapseActionView`; `onQueryTextChange` lọc món theo tên không phân biệt hoa thường vào danh sách hiển thị riêng. Điểm cần cẩn thận là vị trí context menu thuộc danh sách đã lọc, nên code đổi về vị trí gốc trước khi sửa/xóa.
- NC3 MaterialAlertDialogBuilder: thay toàn bộ `AlertDialog.Builder` bằng builder Material, API giữ nguyên (setTitle/setMessage/setView/nút) nhưng giao diện theo Material 3: bo góc lớn hơn, màu nút và chữ theo theme, khoảng đệm chuẩn Material. Dialog tự thiết kế vẫn lấy được nút bằng `getButton` sau `show()` như cũ.

## 5. Câu hỏi ôn tập

**Khi nào dùng Toast, Snackbar, AlertDialog?** Toast báo việc nhỏ đã xong, không cần hành động. Snackbar báo việc đã xong và cho một cơ hội sửa như Hoàn tác. AlertDialog hỏi trước khi làm việc nguy hiểm/không hoàn tác được, chặn thao tác cho tới khi trả lời.

**Làm sao biết người dùng vừa giữ lâu dòng nào?** Lấy `AdapterView.AdapterContextMenuInfo` từ `item.getMenuInfo()` (hoặc tham số info của `onCreateContextMenu`), trường `position` là vị trí dòng được giữ lâu.

**Vì sao gán lại listener sau show()?** Vì listener của setPositiveButton luôn tự đóng hộp thoại; gán lại sau show() thì tự kiểm soát được thời điểm dismiss, dữ liệu sai không làm mất nội dung đang nhập.

**Hoàn tác đúng cách cần giữ lại những gì?** Cả đối tượng đã xóa lẫn vị trí cũ của nó, để chèn lại đúng chỗ bằng add(viTri, daXoa).

**Vì sao return super.onOptionsItemSelected(item) ở cuối quan trọng?** Nó để các mục mình không xử lý, ví dụ nút Back trên thanh tiêu đề, vẫn được hệ thống xử lý bình thường; bỏ đi là lỗi tinh vi khó tìm.
