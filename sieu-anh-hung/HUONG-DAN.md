# Hướng dẫn thêm nội dung vào Cẩm Nang

Bạn **chỉ cần sửa một file: `noi-dung.js`**. Các file khác không phải đụng tới.

## Cấu trúc thư mục
```
sieu-anh-hung/
├── noi-dung.js   ← SỬA FILE NÀY (tên web, chuyên mục, bài viết, kênh góp ý)
├── anh/          ← để ảnh chụp màn hình game vào đây
├── index.html, style.css, app.js, sw.js   ← không cần sửa
```

## 1. Cài kênh góp ý
Trong `noi-dung.js`, tìm `gopY` và điền vào chỗ cần dùng:
```js
gopY: {
  googleForm: 'https://forms.gle/abc123',   // khuyên dùng: tạo Google Form miễn phí
  email: 'camnang@gmail.com',               // hiện form gửi góp ý qua email
  facebook: 'https://facebook.com/groups/...',
  zalo: 'https://zalo.me/g/...',
  discord: ''
}
```

## 2. Thêm một bài viết
Sao chép nguyên một khối `{ ... },` có sẵn, dán xuống dưới rồi sửa:

```js
{
  id: 'build-tuong-a',            // tên ngắn, không dấu, nối bằng gạch ngang, KHÔNG trùng bài khác
  muc: 'build',                   // nguoi-moi | build | su-kien | tai-nguyen | tuong
  tieuDe: 'Build tướng A mạnh nhất',
  moTa: 'Một câu tóm tắt bài viết.',
  doiTuong: 'tat-ca',             // moi | cu | tat-ca
  thoiGian: '5 phút',
  capNhat: '2026-12-02',          // năm-tháng-ngày
  noiDung: [
    'Đoạn mở đầu.',
    { tieuDe: 'Trang bị' },
    { buoc: ['Mua món X', 'Mua món Y'] },
    { meo: 'Mẹo hay...' }
  ]
},
```
Nhớ **xóa dòng `mau: true,`** khi bài đã là nội dung thật (dòng này làm hiện ghi chú "bài mẫu").

## 3. Các loại khối trong `noiDung`

| Muốn hiện | Viết |
|---|---|
| Đoạn chữ | `'Nội dung...'` |
| Tiêu đề nhỏ | `{ tieuDe: 'Phần 1' }` |
| Các bước đánh số (người đọc tích được khi làm xong) | `{ buoc: ['Bước 1', 'Bước 2'] }` |
| Bước có ảnh | `{ buoc: [{ chu: 'Bấm nút này', anh: 'anh/nut.jpg' }] }` |
| Hộp mẹo (xanh) | `{ meo: '...' }` |
| Hộp lưu ý (cam) | `{ canhBao: '...' }` |
| Danh sách gạch đầu dòng | `{ danhSach: ['ý 1', 'ý 2'] }` |
| Bảng | `{ bang: { cot: ['A','B'], hang: [['1','2'], ['3','4']] } }` |
| Ảnh | `{ anh: 'anh/hinh.jpg', chuThich: '...' }` |
| Video YouTube | `{ video: 'https://www.youtube.com/watch?v=...' }` |
| Ghi nguồn | `{ nguon: 'Kênh ABC', link: 'https://...' }` |

Trong chữ: `**đậm**`, `[chữ](https://link)`.

## 4. Mẹo viết để ai cũng làm theo được
- **Mỗi bước một việc.** Viết "Bấm nút Tướng → chọn tướng A", đừng gộp 3 việc vào một câu.
- **Có ảnh cho bước khó.** Chụp màn hình, khoanh đỏ chỗ cần bấm.
- **Ghi rõ đối tượng.** Bài cho người mới thì giải thích cả thuật ngữ.
- **Ghi ngày cập nhật.** Game đổi thường xuyên, người đọc cần biết bài còn đúng không.
- **Ghi nguồn** nếu lấy từ video hoặc bài của người khác.

## 5. Kiểm tra lỗi
Mở `index.html` bằng trình duyệt. Nếu trang trắng, thường là do:
- thiếu dấu phẩy `,` giữa hai khối,
- trong chữ có dấu `'` mà chưa viết thành `\'`.

## 6. Đưa lên mạng (miễn phí)
Kho này đã dùng GitHub Pages. Sau khi bật Pages (Settings → Pages), cẩm nang ở địa chỉ:
`https://<tài-khoản>.github.io/<tên-kho>/sieu-anh-hung/`

Người chơi có thể:
- mở trên **điện thoại, máy tính bảng, máy tính** (mọi trình duyệt),
- **cài lên màn hình chính** như app (Safari: Chia sẻ → Thêm vào MH chính; Chrome: menu → Cài ứng dụng),
- đọc **khi không có mạng** những bài đã mở,
- **chia sẻ link** từng bài qua Zalo, Facebook, Messenger,
- **in hoặc lưu PDF** từng bài,
- chỉnh **chữ to** và **chế độ tối**.
