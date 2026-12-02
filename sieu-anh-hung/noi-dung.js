/* =====================================================================
   NỘI DUNG CỦA WEB — BẠN CHỈ CẦN SỬA FILE NÀY
   Xem hướng dẫn chi tiết trong file HUONG-DAN.md (cùng thư mục).

   Quy tắc nhỏ để không bị lỗi:
   - Chữ luôn nằm trong dấu nháy đơn '...'. Nếu trong chữ có dấu ' thì viết \'
   - Giữa các mục có dấu phẩy ,
   - Muốn in đậm: **chữ đậm**     Muốn chèn link: [chữ hiện ra](https://...)
   ===================================================================== */

/* ---------- 1. THÔNG TIN CHUNG ---------- */
window.CAI_DAT = {
  tenWeb: 'Cẩm Nang Siêu Anh Hùng Hội Tụ',
  khauHieu: 'Hướng dẫn dễ hiểu cho người mới và người chơi lâu năm',

  // Kênh nhận góp ý. Để trống '' nếu không dùng.
  gopY: {
    googleForm: '',          // ví dụ: 'https://forms.gle/xxxx'
    email: '',               // ví dụ: 'camnang@gmail.com'
    facebook: '',            // link fanpage hoặc nhóm
    zalo: '',                // link nhóm Zalo
    discord: ''
  }
};

/* ---------- 2. CÁC MỤC (chuyên mục) ---------- */
window.CAC_MUC = [
  { id: 'nguoi-moi',  ten: 'Người mới bắt đầu',   bieuTuong: '🌱', moTa: 'Làm quen game từ con số 0, từng bước một.' },
  { id: 'build',      ten: 'Cách build tướng',     bieuTuong: '⚔️', moTa: 'Trang bị, kỹ năng, đội hình cho từng tướng.' },
  { id: 'su-kien',    ten: 'Sự kiện',              bieuTuong: '🎉', moTa: 'Cách chơi sự kiện và nhận thưởng tối đa.' },
  { id: 'tai-nguyen', ten: 'Kiếm tài nguyên',      bieuTuong: '💎', moTa: 'Vàng, kim cương, nguyên liệu: lấy ở đâu, dùng sao cho đúng.' },
  { id: 'tuong',      ten: 'Kiếm tướng',           bieuTuong: '🦸', moTa: 'Cách mở khóa, thu thập mảnh và nâng sao tướng.' }
];

/* ---------- 3. BÀI VIẾT ----------
   Mỗi bài là một khối { ... }. Sao chép một bài mẫu rồi sửa lại.

   muc:       id của mục ở trên (nguoi-moi, build, su-kien, tai-nguyen, tuong)
   doiTuong:  'moi' (người mới) | 'cu' (người chơi lâu) | 'tat-ca'
   noiDung:   danh sách các khối, viết theo thứ tự hiện ra:
     'Một đoạn chữ bình thường',
     { tieuDe: 'Tiêu đề nhỏ' },
     { buoc: ['Bước 1 ...', 'Bước 2 ...', { chu: 'Bước có ảnh', anh: 'anh/ten-anh.jpg' }] },
     { meo: 'Mẹo hay' },
     { canhBao: 'Điều cần tránh' },
     { danhSach: ['ý 1', 'ý 2'] },
     { bang: { cot: ['Cột 1', 'Cột 2'], hang: [['a', 'b'], ['c', 'd']] } },
     { anh: 'anh/ten-anh.jpg', chuThich: 'Chú thích ảnh' },
     { video: 'https://www.youtube.com/watch?v=xxxx' },
     { nguon: 'Tên nguồn', link: 'https://...' }
   ------------------------------------------------------------------ */
window.BAI_VIET = [

  /* ===== NGƯỜI MỚI ===== */
  {
    id: 'bat-dau-tu-con-so-0',
    muc: 'nguoi-moi',
    tieuDe: 'Bắt đầu từ con số 0: 7 ngày đầu nên làm gì?',
    moTa: 'Lộ trình từng ngày giúp bạn không bỏ lỡ phần thưởng và không tiêu sai tài nguyên.',
    doiTuong: 'moi',
    thoiGian: '5 phút',
    capNhat: '2026-12-02',
    mau: true,
    noiDung: [
      'Đây là **bài mẫu** để bạn thấy cách trình bày. Hãy thay bằng nội dung thật từ nguồn của bạn.',
      { tieuDe: 'Ngày 1: Làm quen' },
      { buoc: [
        'Hoàn thành phần hướng dẫn trong game, **đừng bỏ qua** vì có thưởng.',
        'Nhận quà đăng nhập ngày đầu ở biểu tượng hộp quà.',
        'Nhập code tân thủ (nếu có) trong mục Cài đặt → Quà tặng.'
      ]},
      { meo: 'Chụp màn hình mỗi lần nhận được tướng hiếm để nhớ đội hình mình đang có.' },
      { tieuDe: 'Ngày 2 – 7: Xây nền' },
      { buoc: [
        'Mỗi ngày làm hết nhiệm vụ hằng ngày trước, rồi mới đi phó bản.',
        'Tập trung nâng **một đội chính**, không rải tài nguyên cho quá nhiều tướng.',
        'Tham gia một bang hội càng sớm càng tốt.'
      ]},
      { canhBao: 'Đừng tiêu kim cương vào gói mở rương thường. Hãy để dành cho sự kiện.' }
    ]
  },
  {
    id: 'giai-thich-giao-dien',
    muc: 'nguoi-moi',
    tieuDe: 'Giải thích màn hình chính: nút nào để làm gì?',
    moTa: 'Đi qua từng nút trên màn hình chính, kèm ảnh minh họa.',
    doiTuong: 'moi',
    thoiGian: '3 phút',
    capNhat: '2026-12-02',
    mau: true,
    noiDung: [
      'Bài mẫu. Bạn chụp màn hình game, cho vào thư mục **anh/** rồi chèn theo cách dưới đây.',
      { bang: {
        cot: ['Vị trí', 'Nút', 'Dùng để'],
        hang: [
          ['Góc trên trái', 'Ảnh đại diện', 'Xem thông tin tài khoản, đổi tên'],
          ['Góc trên phải', 'Thư', 'Nhận quà bồi thường, quà sự kiện'],
          ['Dưới cùng', 'Tướng', 'Nâng cấp, trang bị cho tướng'],
          ['Dưới cùng', 'Chiến đấu', 'Vào phó bản, đấu trường']
        ]
      }},
      { meo: 'Có chấm đỏ trên nút nghĩa là đang có thứ chưa nhận.' }
    ]
  },

  /* ===== BUILD TƯỚNG ===== */
  {
    id: 'nguyen-tac-build',
    muc: 'build',
    tieuDe: 'Nguyên tắc build tướng ai cũng áp dụng được',
    moTa: 'Hiểu vai trò tướng để chọn trang bị đúng, không cần học thuộc.',
    doiTuong: 'tat-ca',
    thoiGian: '6 phút',
    capNhat: '2026-12-02',
    mau: true,
    noiDung: [
      'Bài mẫu. Thay bằng chỉ số và trang bị thật trong game.',
      { tieuDe: 'Bước 1: Xác định vai trò' },
      { bang: {
        cot: ['Vai trò', 'Nhiệm vụ', 'Ưu tiên chỉ số'],
        hang: [
          ['Đỡ đòn', 'Đứng trước, chịu sát thương', 'Máu → Giáp → Kháng'],
          ['Sát thương', 'Gây nhiều sát thương nhất', 'Tấn công → Chí mạng → Tốc đánh'],
          ['Hỗ trợ', 'Hồi máu, tăng sức mạnh đồng đội', 'Hồi chiêu → Máu']
        ]
      }},
      { tieuDe: 'Bước 2: Lên trang bị theo thứ tự' },
      { buoc: [
        'Món đầu tiên: món tăng chỉ số ưu tiên số 1.',
        'Món thứ hai: món giúp tướng sống sót.',
        'Các món sau: tùy đối thủ.'
      ]},
      { meo: 'Người chơi lâu: thử đổi món cuối theo đội hình đối thủ thay vì build cố định.' }
    ]
  },
  {
    id: 'build-mau-mot-tuong',
    muc: 'build',
    tieuDe: 'Mẫu trang build cho một tướng',
    moTa: 'Khung có sẵn để bạn điền build cho từng tướng.',
    doiTuong: 'cu',
    thoiGian: '4 phút',
    capNhat: '2026-12-02',
    mau: true,
    noiDung: [
      'Sao chép bài này cho mỗi tướng, đổi tên tướng và điền thông tin.',
      { bang: {
        cot: ['Mục', 'Gợi ý'],
        hang: [
          ['Vai trò', '(điền)'],
          ['Độ khó', '⭐⭐☆☆☆'],
          ['Trang bị', '(món 1) → (món 2) → (món 3)'],
          ['Nâng kỹ năng', '(thứ tự)'],
          ['Đi cùng tốt với', '(tên tướng)'],
          ['Khắc chế bởi', '(tên tướng)']
        ]
      }},
      { video: '' },
      { nguon: 'Tên nguồn của bạn', link: '' }
    ]
  },

  /* ===== SỰ KIỆN ===== */
  {
    id: 'cach-choi-su-kien',
    muc: 'su-kien',
    tieuDe: 'Cách chơi sự kiện để lấy hết phần thưởng',
    moTa: 'Quy trình chung áp dụng cho hầu hết sự kiện.',
    doiTuong: 'tat-ca',
    thoiGian: '4 phút',
    capNhat: '2026-12-02',
    mau: true,
    noiDung: [
      'Bài mẫu. Với từng sự kiện cụ thể, hãy tạo bài riêng và ghi rõ ngày bắt đầu, kết thúc.',
      { buoc: [
        'Đọc thể lệ sự kiện, xem **ngày kết thúc**.',
        'Xem phần thưởng mốc cuối cần bao nhiêu điểm.',
        'Chia đều số điểm cần cho số ngày còn lại → biết mỗi ngày cần làm bao nhiêu.',
        'Nhận thưởng ngay khi đạt mốc, đừng để hết hạn.'
      ]},
      { canhBao: 'Phần thưởng chưa nhận thường biến mất khi sự kiện kết thúc.' }
    ]
  },

  /* ===== TÀI NGUYÊN ===== */
  {
    id: 'nguon-tai-nguyen',
    muc: 'tai-nguyen',
    tieuDe: 'Bảng tổng hợp: tài nguyên nào lấy ở đâu?',
    moTa: 'Tra nhanh nguồn lấy và cách dùng của từng loại tài nguyên.',
    doiTuong: 'tat-ca',
    thoiGian: '3 phút',
    capNhat: '2026-12-02',
    mau: true,
    noiDung: [
      'Bài mẫu. Điền đúng tên tài nguyên và nơi lấy trong game.',
      { bang: {
        cot: ['Tài nguyên', 'Lấy ở đâu', 'Nên dùng vào'],
        hang: [
          ['Vàng', 'Phó bản, nhiệm vụ ngày', 'Nâng cấp tướng chính'],
          ['Kim cương', 'Thành tích, sự kiện', 'Để dành cho sự kiện'],
          ['Mảnh tướng', 'Cửa hàng, phó bản tinh anh', 'Nâng sao tướng chủ lực']
        ]
      }},
      { meo: 'Người mới: ưu tiên nhiệm vụ hằng ngày vì cho nhiều tài nguyên nhất so với thời gian bỏ ra.' }
    ]
  },

  /* ===== TƯỚNG ===== */
  {
    id: 'cach-kiem-tuong',
    muc: 'tuong',
    tieuDe: 'Các cách kiếm tướng mới',
    moTa: 'Tổng hợp mọi cách mở khóa tướng, từ miễn phí đến tốn phí.',
    doiTuong: 'moi',
    thoiGian: '4 phút',
    capNhat: '2026-12-02',
    mau: true,
    noiDung: [
      'Bài mẫu. Thay bằng các cách thật trong game.',
      { danhSach: [
        '**Miễn phí:** đăng nhập 7 ngày, nhiệm vụ cốt truyện.',
        '**Gom mảnh:** đủ số mảnh thì ghép thành tướng.',
        '**Sự kiện:** một số tướng chỉ có trong sự kiện giới hạn.',
        '**Cửa hàng:** đổi bằng xu bang hội hoặc xu đấu trường.'
      ]},
      { meo: 'Kiểm tra cửa hàng bang hội mỗi tuần. Tướng ở đó thường xoay vòng.' }
    ]
  }
];
