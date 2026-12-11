package vn.hoitu.bansuc.core

import kotlin.math.abs

/** Cài đặt người chơi. */
data class CaiDat(
    var he: He = He.LANHCHUA,
    var mucTieu: Char = 'A', // 'A' hoặc 'S'
    var soLuong: MutableMap<ChiSo, Int> = mutableMapOf(ChiSo.HP to 3, ChiSo.PHONG to 1), // số viên LV6 cần cho mỗi chỉ số
    var nhaMayLv6: Boolean = false, // hết đá A-SSS thì tự làm bằng 1 viên LV6 (lên A rồi Thác Ấn bằng Đá In SSS)
    var nghiMs: Int = 600, // chờ sau mỗi lần bấm Điểm Hóa / Thác Ấn
    // ---- làm đá LV7 (bỏ qua LV6) ----
    var capDich: Int = 6, // cấp đá cần làm: 6 hoặc 7
    var daLv7A: Int = 4, // bậc đá điểm hóa LV7 khi mục tiêu A (2 B-SS, 3 A-SSS, 4 B-SSS)
    var daLv7S: Int = 4, // bậc đá điểm hóa LV7 khi mục tiêu S
    var inKhiB: Int = 3, // LV7 rơi đúng B: Thác Ấn bằng Đá In bậc này (3 SSS → B-SSS, 2 SS → B-SS, 0 = không, điểm hóa tiếp)
    var daNhaMay: Int = 1, // nhà máy LV5 (khi làm LV7): điểm hóa bằng đá bậc này tới phẩm B (1 B-S, 2 B-SS)
    var inNhaMay: Int = 3, // nhà máy LV5 (khi làm LV7): ra B thì Thác Ấn bằng Đá In bậc này (3 → B-SSS, 2 → B-SS)
)

/** Đá điểm hóa nhận được khi Thác Ấn đá phẩm [pham] bằng Đá In bậc [bacIn]. */
fun daThacRa(pham: Char?, bacIn: Int): Int = if (bacIn == 3 && pham == 'B') 4 else bacIn

/** Màu thẻ của bậc đá (B-SSS cùng màu vàng với A-SSS). */
fun mauCuaBac(bac: Int) = if (bac == 4) 3 else bac

fun tenBac(bac: Int) = when (bac) { 1 -> "B-S"; 2 -> "B-SS"; 3 -> "A-SSS"; 4 -> "B-SSS"; else -> "?" }

/** Những gì bộ điều khiển cần từ điện thoại (nhìn màn hình đã đọc chữ, chạm, vuốt...). */
interface ThietBi {
    fun nhin(): ManHinh?
    /** Bậc theo màu của 8 ô thẻ ở bảng chọn đá đang hiện (chỉ chụp ảnh, không đọc chữ – nhanh). null: không xem được. */
    fun bacCacO(): List<Int?>? = null
    /** Ảnh màn hình (chỉ chụp, không đọc chữ). */
    fun anh(): Anh? = null
    /** Ô đá của bảng Điểm Hóa / Thác Ấn đang mở có đá chưa (chỉ xem hình – nhanh). null: không rõ. */
    fun oCoDa(diemHoa: Boolean): Boolean? = null
    /** Màn đang hiện, nhận nhanh bằng ảnh; null nếu không xem được. */
    fun manNhanh(): ManNhanh? = null
    /** Chạm giữ lâu hơn một chút (thử lại khi chạm thường không ăn). */
    fun chamLau(x: Float, y: Float) = cham(x, y)
    /** Vuốt nhanh (lật trang bảng chọn đá). */
    fun vuotNhanh(x0: Float, y0: Float, x1: Float, y1: Float) = vuot(x0, y0, x1, y1)
    /** Trang đang xem của bảng chọn đá (trang, số trang) đọc từ chấm trang; null nếu không biết. */
    fun trang(): Pair<Int, Int>? = null
    /** Đọc riêng con số trong vùng nhỏ (vd số chồng "x3" ở góc biểu tượng đá) – phóng to rồi đọc chữ. null: không đọc được. */
    fun docSo(x0: Float, y0: Float, x1: Float, y1: Float): Int? = null
    /** Nút Quay lại của máy (dự phòng khi nút quay lại trong game bị che). */
    fun quayLai() {}
    fun cham(x: Float, y: Float)
    fun vuot(x0: Float, y0: Float, x1: Float, y1: Float)
    fun ngu(ms: Long)
    fun log(s: String)
}

private class DungLai(msg: String) : Exception(msg)

/**
 * Ban sức đá vận mệnh tự động:
 * - Đá LV6 (đá trong bộ): Điểm Hóa bằng B-SS (mục tiêu A) hoặc A-SSS (mục tiêu S) tới khi đạt phẩm;
 *   rơi đúng phẩm B thì Thác Ấn bằng Đá In SS lấy 1 viên B-SS rồi làm tiếp.
 * - Hết B-SS: dùng đá LV5 "nhà máy": Điểm Hóa bằng B-S tới phẩm B, Thác Ấn bằng Đá In SS → 1 viên B-SS (từng viên một).
 * - Hết A-SSS (mục tiêu S, nếu bật nhà máy LV6): đưa 1 viên LV6 lên A rồi Thác Ấn bằng Đá In SSS → 1 viên A-SSS.
 * Chỉ đụng tới đá chưa ban sức hoặc đá đúng hệ đã chọn; đá hệ khác để yên. Dừng khi đủ số lượng.
 */
class BanSuc(private val tb: ThietBi, private val cd: CaiDat) {
    @Volatile var dung = false
    var soLanDiemHoa = 0; private set
    var soLanThacAn = 0; private set

    private val he get() = cd.he
    private var nhaMayLv5: Da? = null

    // ---------- tiện ích ----------
    private fun ngu(ms: Long) { if (dung) throw DungLai("đã dừng"); tb.ngu(ms) }

    private fun nhin(): ManHinh {
        repeat(20) {
            if (dung) throw DungLai("đã dừng")
            tb.nhin()?.let { return it }
            ngu(200)
        }
        throw DungLai("Không chụp được màn hình")
    }

    private fun cham(m: ManHinh, p: Pair<Float, Float>) { val (x, y) = m.ra(p.first, p.second); tb.cham(x, y) }

    private fun cho(han: Long = 6000, dk: (ManHinh) -> Boolean): ManHinh? {
        var t = 0L
        while (t <= han) {
            val m = nhin()
            if (dk(m)) return m
            ngu(250); t += 250
        }
        return null
    }

    private fun veManChinh(): ManHinh {
        var khac = 0
        var chonDaLan = 0
        repeat(12) {
            val m = nhin()
            when (m.loai) {
                LoaiMan.CHINH -> return m
                LoaiMan.DIEM_HOA, LoaiMan.THAC_AN -> cham(m, DocMan.DONG_BANG)
                LoaiMan.CHON_DA -> if (++chonDaLan % 2 == 1) cham(m, DocMan.QUAY_LAI) else tb.quayLai() // nút quay lại của game, không ăn thì Quay lại của máy
                LoaiMan.KHAC -> if (++khac >= 6) throw DungLai("Không thấy màn Ban Sức Đá Quý Vận Mệnh – hãy mở màn đó rồi bấm ▶")
            }
            ngu(500)
        }
        throw DungLai("Không về được màn Ban Sức Đá Quý Vận Mệnh")
    }

    private fun vuotLen(m: ManHinh) { // kéo nội dung lên (xem đá phía dưới)
        val (x0, y0) = m.ra(DocMan.VUOT_DS_DUOI.first, DocMan.VUOT_DS_DUOI.second)
        val (x1, y1) = m.ra(DocMan.VUOT_DS_TREN.first, DocMan.VUOT_DS_TREN.second)
        tb.vuot(x0, y0, x1, y1)
    }

    private fun vuotXuong(m: ManHinh) { // kéo nội dung xuống (về đầu danh sách)
        val (x0, y0) = m.ra(DocMan.VUOT_DS_TREN.first, DocMan.VUOT_DS_TREN.second)
        val (x1, y1) = m.ra(DocMan.VUOT_DS_DUOI.first, DocMan.VUOT_DS_DUOI.second)
        tb.vuot(x0, y0, x1, y1)
    }

    private fun lenDau(): ManHinh {
        var m = veManChinh()
        var khongDoi = 0
        repeat(25) {
            val truoc = m.hang.map { it.da }
            vuotXuong(m); ngu(500)
            m = veManChinh()
            if (m.hang.isNotEmpty() && m.hang.map { it.da } == truoc) { if (++khongDoi >= 2) return m } else khongDoi = 0
        }
        return m
    }

    private fun vuotNguocNgan(m: ManHinh) { // kéo nội dung xuống một đoạn ngắn (~1 hàng)
        val (x0, y0) = m.ra(DocMan.VUOT_DS_TREN.first, DocMan.VUOT_DS_TREN.second)
        val (x1, y1) = m.ra(DocMan.VUOT_DS_TREN.first, DocMan.VUOT_DS_TREN.second + 200f)
        tb.vuot(x0, y0, x1, y1)
    }

    /** Gộp trang mới vào cuối danh sách (bỏ phần trùng). Trả về số hàng trùng. */
    private fun gop(tatCa: MutableList<Hang>, trang: List<Hang>): Int {
        val a = tatCa.map { it.da }; val b = trang.map { it.da }
        var trung = 0
        for (t in minOf(a.size, b.size) downTo 1) if (a.takeLast(t) == b.take(t)) { trung = t; break }
        tatCa += trang.drop(trung)
        return trung
    }

    /**
     * Duyệt danh sách đá từ đầu tới cuối, gọi [xem] với từng trang (dừng khi [xem] trả true).
     * Vuốt trôi quá xa (trang mới không nối được với phần đã xem) thì kéo ngược từng chút để không sót hàng.
     */
    private fun duyetDanhSach(xem: (ManHinh) -> Boolean): Boolean {
        var m = lenDau()
        if (xem(m)) return true
        val daXem = ArrayList<Da>(m.hang.map { it.da })
        var khongDoi = 0
        repeat(60) {
            vuotLen(m); ngu(500)
            var moi = veManChinh()
            if (moi.hang.map { it.da } == m.hang.map { it.da }) {
                if (++khongDoi >= 2) return false // 2 lần vuốt mà trang không đổi: hết danh sách
                return@repeat
            }
            khongDoi = 0
            fun noi(b: List<Da>) = (1..minOf(daXem.size, b.size)).any { t -> daXem.takeLast(t) == b.take(t) }
            if (!noi(moi.hang.map { it.da })) {
                for (lan in 0 until 6) {
                    vuotNguocNgan(moi); ngu(500)
                    moi = veManChinh()
                    if (noi(moi.hang.map { it.da })) break
                }
            }
            if (xem(moi)) return true
            val b = moi.hang.map { it.da }
            var trung = 0
            for (t in minOf(daXem.size, b.size) downTo 1) if (daXem.takeLast(t) == b.take(t)) { trung = t; break }
            daXem += b.drop(trung)
            m = moi
        }
        return false
    }

    /** Hàng đá đã xong thường chồng nhiều viên ("x3" nhỏ, đọc chữ cả màn hay sót): đọc riêng góc biểu tượng. */
    private fun docChong(m: ManHinh, h: Hang): Hang {
        val ry = (h.y - m.gy) / m.k
        val (x0, y0) = m.ra(300f, ry + 20f); val (x1, y1) = m.ra(560f, ry + 140f)
        val n = tb.docSo(x0, y0, x1, y1) ?: return h
        return if (n in 2..99) h.copy(soLuong = n) else h
    }

    /** Đọc cả danh sách đá (gộp các trang, bỏ phần trùng do vuốt chồng lên nhau). */
    private fun quetDanhSach(): List<Hang> {
        val tatCa = ArrayList<Hang>()
        duyetDanhSach { m -> gop(tatCa, m.hang.map { if (it.soLuong == 1 && daXong(it.da)) docChong(m, it) else it }); false }
        return tatCa
    }

    /** Hai viên giống nhau (chỉ số có thể không đọc được ở một bên). */
    private fun giong(a: Da?, b: Da) = a != null && a.lv == b.lv && a.pham == b.pham && a.he == b.he &&
        (a.chiSo == null || b.chiSo == null || a.chiSo == b.chiSo)

    private var docDuocLanCuoi = ""

    private fun chonDa(da: Da): Boolean {
        fun daChonDung(m: ManHinh) = m.loai == LoaiMan.CHINH &&
            (giong(m.daChon, da) || m.hang.any { it.daChon && giong(it.da, da) })
        fun thu(m: ManHinh): Boolean {
            if (giong(m.daChon, da)) return true
            val h = m.hang.firstOrNull { giong(it.da, da) } ?: return false
            tb.cham(h.x, h.y)
            val ok = cho(3000) { daChonDung(it) }
            if (ok == null) docDuocLanCuoi = nhin().let { "bảng phải đọc được \"${it.tenDaChonTho}\"" }
            return ok != null
        }
        if (thu(veManChinh())) return true
        return duyetDanhSach { thu(it) }
    }

    private fun moBang(loai: LoaiMan, daThay: ManHinh? = null): ManHinh {
        val m = if (daThay?.loai == LoaiMan.CHINH) daThay else veManChinh()
        cham(m, if (loai == LoaiMan.DIEM_HOA) DocMan.NUT_DIEM_HOA else DocMan.NUT_THAC_AN)
        return cho(5000) { it.loai == loai && it.hien != null } ?: throw DungLai("Không mở được bảng ${if (loai == LoaiMan.DIEM_HOA) "Điểm Hóa" else "Thác Ấn"}")
    }

    private fun tenDa(bac: Int, daIn: Boolean) =
        if (daIn) "Đá In " + "S".repeat(bac) else tenBac(bac) + " ${he.ten}"

    // nhớ tồn kho (đọc từ số "xN" trên thẻ, trừ mỗi lần dùng, cộng khi Thác Ấn ra) và vị trí thẻ (trang, ô)
    private val tonKho = HashMap<String, Int>()
    private val chacHet = HashSet<String>() // đã biết chắc là hết (không tìm thấy thẻ, hoặc dùng hết từ số nhỏ đọc được)
    private val viTri = hashMapOf("IN1" to Pair(0, 1), "IN2" to Pair(0, 4), "IN3" to Pair(0, 5)) // Đá In: vị trí cố định, kiểm màu trước khi bấm

    private val hinhMau = HashMap<String, FloatArray>() // hình thẻ đá điểm hóa đã chọn đúng (để lần sau so hình, khỏi đọc chữ)

    private fun khoa(bac: Int, daIn: Boolean) = if (daIn) "IN$bac" else "DH$bac${he.name}"

    private fun daDung(key: String) {
        val c = tonKho[key] ?: return
        tonKho[key] = maxOf(0, c - 1)
        if (c - 1 <= 0) {
            if (c <= 9) chacHet += key // số nhỏ đọc được: tin là hết, khỏi mở bảng chọn
            if (key.startsWith("DH")) run { viTri.keys.removeAll { it.startsWith("DH") }; hinhMau.clear() } // thẻ biến mất → vị trí các thẻ khác dịch đi
        }
    }

    private fun duocThem(key: String) {
        if (key in chacHet || tonKho[key] == 0) run { viTri.keys.removeAll { it.startsWith("DH") }; hinhMau.clear() } // thẻ mới hiện ra
        chacHet -= key
        tonKho[key]?.let { tonKho[key] = it + 1 }
    }

    /** "Dấu vân" vùng thẻ của bảng chọn đá (để biết trang đã đổi chưa) – chỉ chụp ảnh. */
    private fun vanTrang(): FloatArray? = tb.anh()?.let { a ->
        val v = DocMan.vungGame(a); val k = v[2] / DocMan.REF_W
        a.cat((v[0] + 260 * k).toInt(), (v[1] + 230 * k).toInt(), (v[0] + 1800 * k).toInt(), (v[1] + 1050 * k).toInt()).doiCo(64, 32).xam()
    }

    private fun khacTrang(a: FloatArray?, b: FloatArray?): Boolean {
        if (a == null || b == null || a.size != b.size) return true
        var d = 0f; for (i in a.indices) d += abs(a[i] - b[i])
        return d / a.size > 6f
    }

    /**
     * Sang trang sau / trước của bảng chọn đá: vuốt ngang trên vùng thẻ; trang không đổi thì chạm mũi tên,
     * rồi chạm chấm trang. false nếu trang không đổi (đã hết trang theo hướng đó).
     */
    private fun latTrang(m: ManHinh, sau: Boolean): Boolean {
        val tr = trangChac()
        if (tr != null && ((sau && tr.first >= tr.second - 1) || (!sau && tr.first == 0))) return false // đã ở trang cuối / đầu
        val truoc = vanTrang()
        fun doi(): Boolean {
            if (tr != null) trangChac()?.let { return it.first != tr.first }
            return khacTrang(truoc, vanTrang())
        }
        val cach = listOf<() -> Unit>(
            {
                // trang sau: kéo từ phải sang trái; trang trước: từ trái sang phải
                val (x0, y0) = m.ra(if (sau) 1500f else 500f, 600f); val (x1, y1) = m.ra(if (sau) 500f else 1500f, 600f)
                tb.vuotNhanh(x0, y0, x1, y1)
            },
            { cham(m, if (sau) DocMan.TRANG_SAU else DocMan.TRANG_TRUOC) },
        )
        for (c in cach) {
            c()
            repeat(5) {
                ngu(150)
                if (doi()) {
                    // chờ trang trượt xong (2 ảnh liền nhau giống nhau)
                    var cu = vanTrang()
                    repeat(5) { ngu(120); val moi = vanTrang(); if (!khacTrang(cu, moi)) return true; cu = moi }
                    return true
                }
            }
        }
        return false
    }

    /** Lật tới trang [dich] (đọc chấm trang); không đọc được chấm thì thôi (coi như đang đúng trang). */
    private fun toiTrang(m: ManHinh, dich: Int): Boolean {
        repeat(6) {
            val tr = trangChac() ?: return dich == 0
            if (tr.first == dich) return true
            if (!latTrang(m, sau = tr.first < dich)) return false
        }
        return false
    }

    private enum class Them { DUOC, HET, LOI }

    /**
     * Bấm ô "+ Thêm Đá ..." rồi chọn thẻ đúng loại. false: chắc chắn không có thẻ đó (đã xem hết các trang).
     * Không mở được bảng chọn / chọn hỏng thì thử lại (không coi là hết đá).
     */
    private fun themDa(loai: LoaiMan, bac: Int, daIn: Boolean): Boolean {
        repeat(3) { lan ->
            when (themDaMotLan(loai, bac, daIn)) {
                Them.DUOC -> return true
                Them.HET -> return false
                Them.LOI -> {
                    if (cho(1500) { it.loai == loai } != null && oDungDa(khoa(bac, daIn), daIn)) return true // thật ra đã vào ô
                    tb.log("  Chọn ${tenDa(bac, daIn)} chưa được (lần ${lan + 1}) → thử lại")
                    // về đúng bảng Điểm Hóa / Thác Ấn rồi thử lại
                    val m = nhin()
                    if (m.loai == LoaiMan.CHON_DA) { cham(m, DocMan.QUAY_LAI); ngu(600) }
                    if (cho(2500) { it.loai == loai } == null) {
                        val c = veManChinh()
                        cham(c, if (loai == LoaiMan.DIEM_HOA) DocMan.NUT_DIEM_HOA else DocMan.NUT_THAC_AN)
                        cho(5000) { it.loai == loai }
                    }
                }
            }
        }
        throw DungLai("Chọn ${tenDa(bac, daIn)} không được sau 3 lần → dừng (xem màn hình)")
    }

    // hình viên đá trong ô sau khi chọn đúng (game giữ đá trong ô giữa các lần: có đúng viên rồi thì khỏi chọn lại,
    // chọn lại đúng thẻ đang nằm trong ô có thể gỡ nó ra)
    private val hinhOMau = HashMap<String, FloatArray>()

    // ---------- phép xem nhanh bằng ảnh: chỉ tin khi đúng màn ----------
    private fun dungMan(m: ManNhanh) = tb.manNhanh().let { it == null || it == m }
    private fun oCoDaChac(diemHoa: Boolean): Boolean? = if (dungMan(ManNhanh.BANG)) tb.oCoDa(diemHoa) else null
    private fun bacCacOChac(): List<Int?>? = if (dungMan(ManNhanh.CHON)) tb.bacCacO() else null
    private fun trangChac(): Pair<Int, Int>? = if (dungMan(ManNhanh.CHON)) tb.trang() else null

    /** Còn bảng chọn đá đang mở (chọn hỏng / chưa đóng) thì đóng nó, trước khi bấm nút của bảng Điểm Hóa / Thác Ấn. */
    private fun dongBangChonNeuCo(m: ManHinh) {
        repeat(3) { lan ->
            if (tb.manNhanh() != ManNhanh.CHON) return
            if (lan < 2) cham(m, DocMan.QUAY_LAI) else tb.quayLai()
            for (i in 0 until 15) { ngu(120); if (tb.manNhanh() != ManNhanh.CHON) return }
        }
    }

    private fun oDungDa(key: String, daIn: Boolean): Boolean {
        if (oCoDaChac(!daIn) != true) return false
        val mau = hinhOMau[key] ?: return false
        val a = tb.anh() ?: return false
        return Anh.tuongQuan(DocMan.hinhO(a, DocMan.vungGame(a), !daIn), mau) >= 0.97f
    }

    private fun luuHinhO(key: String, daIn: Boolean) {
        ngu(150)
        if (oCoDaChac(!daIn) != true) return
        val a = tb.anh() ?: return
        hinhOMau[key] = DocMan.hinhO(a, DocMan.vungGame(a), !daIn)
    }

    private fun themDaMotLan(loai: LoaiMan, bac: Int, daIn: Boolean): Them {
        val key = khoa(bac, daIn)
        if (key in chacHet) return Them.HET
        val bang = cho(3000) { it.loai == loai } ?: return Them.LOI
        if (oDungDa(key, daIn)) return Them.DUOC // ô đã có đúng viên đá này
        fun ve(b: ManHinh?) = b != null && (daIn || b.sau?.he == null || b.sau.he == he)
        fun ra(vi: Int) = bang.ra(DocMan.COT[vi % 4], DocMan.HANG_CHAM[vi / 4])
        /** Bấm ô thêm đá và chờ bảng chọn hiện (xem màu thẻ – nhanh; không rõ thì đọc chữ). */
        fun moChon(): Boolean {
            cham(bang, DocMan.NUT_O)
            for (lan in 0 until 8) {
                ngu(200)
                val mau = bacCacOChac() ?: break
                if (mau.count { it != null } >= 2) return true
            }
            return cho(2500) { it.loai == LoaiMan.CHON_DA } != null
        }
        fun dongChon() {
            val m = nhin()
            if (m.loai == LoaiMan.CHON_DA) { cham(m, DocMan.QUAY_LAI); cho(3000) { it.loai == loai } }
        }
        /** Chạm thẻ ở ô vi; true nếu đá đã vào ô (và đúng hệ với đá điểm hóa). */
        fun chonO(vi: Int, x: Float, y: Float, daKiemHinh: Boolean): Boolean {
            ngu(200) // bảng chọn vừa hiện / vừa lật trang: chờ đứng yên rồi mới chạm
            tb.cham(x, y)
            // chờ bảng chọn đóng hẳn (trên bảng chọn, chỗ ô đá là nhãn thẻ sáng màu – xem lúc này sẽ tưởng nhầm "đã có đá")
            fun choDong(lan: Int): Boolean {
                for (i in 0 until lan) { if (tb.manNhanh().let { it == null || it != ManNhanh.CHON }) return true; ngu(100) }
                return false
            }
            if (!choDong(15)) {
                // chạm không ăn (bảng chọn vẫn đứng yên): chạm lại vào nhãn chữ của thẻ (dưới hình viên đá), giữ lâu hơn
                tb.log("  Chạm thẻ ô ${vi + 1} không ăn → chạm lại vào nhãn thẻ")
                tb.chamLau(x, y + 200f * bang.k)
                choDong(25)
            }
            if (daIn || daKiemHinh) {
                for (lan in 0 until 15) {
                    if (oCoDaChac(!daIn) == true) { luuHinhO(key, daIn); return true }
                    ngu(150)
                }
            }
            val b = cho(4000) { it.loai == loai && it.daThem != false }
            if (ve(b)) { luuHinhO(key, daIn); return true }
            val m = nhin()
            tb.log("  (chạm thẻ ô ${vi + 1} xong thấy: ${m.loai}" + (if (m.loai == loai) ", ô đá ${m.daThem}, sau ${m.sau}" else "") + ")")
            return false
        }

        if (!moChon()) return Them.LOI
        // 1) vị trí đã nhớ: kiểm màu (và hình với đá điểm hóa) rồi bấm thẳng
        viTri[key]?.let { (trang, vi) ->
            val dungTrang = if (trangChac() != null) toiTrang(bang, trang) else (0 until trang).all { latTrang(bang, sau = true) }
            var dungMau = false
            if (dungTrang) for (lan in 0 until 6) {
                if (bacCacOChac()?.getOrNull(vi) == mauCuaBac(bac)) { dungMau = true; break }
                ngu(150)
            }
            val mauHinh = hinhMau[key]
            val dungHinh = dungMau && !daIn && mauHinh != null && (0 until 4).any { lan ->
                if (lan > 0) ngu(150)
                tb.anh()?.let { DocMan.giongThe(it, vi, mauHinh) >= 0.97f } ?: false
            }
            // thẻ vàng đá điểm hóa (A-SSS / B-SSS cùng màu, hình gần giống): đọc chữ xác nhận trước khi chạm
            val dungChu = daIn || mauCuaBac(bac) != 3 || (dungHinh && cho(2000) { it.loai == LoaiMan.CHON_DA }?.the?.any { it.vi == vi && it.bac == bac } == true)
            if (dungMau && (daIn || dungHinh) && dungChu) {
                val (x, y) = ra(vi)
                if (chonO(vi, x, y, true)) return Them.DUOC
            }
            // chỗ nhớ không còn đúng: dò lại từ đầu
            viTri.remove(key); hinhMau.remove(key)
            dongChon()
            if (!moChon()) return Them.LOI
        }
        // 2) xem lần lượt từng trang từ trang 1 (kéo phải → trái để sang trang sau).
        //    Lượt nhanh: trang mà màu thẻ (đã đứng yên) không có màu cần tìm thì lật qua không đọc chữ.
        //    Không thấy thì lượt chắc: về trang 1, đọc chữ mọi trang. Chỉ cả 2 lượt không thấy mới là hết.
        var thayThe = false
        fun mauYen(): List<Int?>? {
            var cu = bacCacOChac() ?: return null
            repeat(4) { ngu(150); val moi = bacCacOChac() ?: return null; if (moi == cu) return moi; cu = moi }
            return null // trang chưa đứng yên: đừng tin màu
        }
        fun veTrangDau() {
            if (trangChac() != null) { toiTrang(bang, 0); return }
            repeat(5) { if (!latTrang(bang, sau = false)) return }
        }
        for (luot in 0..1) {
            if (luot == 0) toiTrang(bang, 0) else veTrangDau()
            for (trang in 0 until 5) {
                val mau = if (luot == 0) mauYen() else null
                if (mau != null && mau.any { it != null }) thayThe = true
                if (mau == null || mau.all { it == null } || mauCuaBac(bac) in mau) {
                    val m = cho(3000) { it.loai == LoaiMan.CHON_DA } ?: return Them.LOI
                    if (m.the.isNotEmpty()) thayThe = true
                    val t = m.the.firstOrNull { it.bac == bac && it.daIn == daIn && (daIn || it.he == he) && (it.soLuong ?: 1) > 0 }
                    if (t != null) {
                        val hinh = if (!daIn && t.vi >= 0) tb.anh()?.let { DocMan.hinhThe(it, DocMan.vungGame(it), t.vi) } else null
                        if (chonO(t.vi, t.x, t.y, false)) {
                            val trangThat = trangChac()?.first ?: trang
                            if (t.vi >= 0) viTri[key] = Pair(trangThat, t.vi)
                            if (hinh != null) hinhMau[key] = hinh
                            t.soLuong?.let { tonKho[key] = it }
                            chacHet -= key
                            return Them.DUOC
                        }
                        return Them.LOI // chạm thẻ mà không vào ô / sai hệ: thử lại từ đầu
                    }
                }
                if (trang == 4 || !latTrang(bang, sau = true)) break // hết trang
            }
            if (luot == 0) tb.log("  Lượt nhanh chưa thấy ${tenDa(bac, daIn)} → xem lại kỹ từng trang")
        }
        if (!thayThe) { dongChon(); return Them.LOI } // không thấy thẻ nào: bảng chọn chưa hiện đúng
        tb.log("  Đã xem kỹ hết các trang, không có thẻ ${tenDa(bac, daIn)} → hết")
        tonKho[key] = 0; chacHet += key
        dongChon()
        return Them.HET
    }

    private sealed class KetQua {
        data class Dat(val hq: HieuQua) : KetQua()
        /** Hết đá điểm hóa; [hq] là hiệu quả hiện tại của đá (có thể đã đổi trong lúc điểm hóa). */
        data class HetDa(val hq: HieuQua?) : KetQua()
    }

    /** Mở bảng Điểm Hóa của đá đang chọn, thêm đá điểm hóa bậc [bac] hệ đã chọn, bấm tới khi [xong]. */
    private fun diemHoaToiKhi(bac: Int, xong: (HieuQua) -> Boolean): KetQua {
        if (khoa(bac, false) in chacHet) return KetQua.HetDa(null) // biết là hết: khỏi mở bảng
        var m = moBang(LoaiMan.DIEM_HOA)
        m.hien?.let { if (xong(it)) return KetQua.Dat(it) }
        if (!themDa(LoaiMan.DIEM_HOA, bac, false)) return KetQua.HetDa(m.hien)
        m = cho(3000) { it.loai == LoaiMan.DIEM_HOA } ?: throw DungLai("Mất bảng Điểm Hóa")
        val sau = m.sau
        if (sau?.he != null && sau.he != he) throw DungLai("Đá điểm hóa đã thêm không phải hệ ${he.ten} (thấy ${sau.he.ten}) → dừng cho an toàn")
        var lan = 0
        var lac = 0
        while (true) {
            if (khoa(bac, false) in chacHet && m.daThem != true) return KetQua.HetDa(m.hien)
            if (m.daThem == false && !themDa(LoaiMan.DIEM_HOA, bac, false)) return KetQua.HetDa(m.hien)
            val truoc = m.hien
            dongBangChonNeuCo(m)
            cham(m, DocMan.NUT_LAM)
            lan++; soLanDiemHoa++
            daDung(khoa(bac, false))
            ngu(cd.nghiMs.toLong())
            // game có thể giữ bảng Điểm Hóa, hoặc tự đóng bảng và về màn chính sau mỗi lần bấm
            val kq = cho(5000) { (it.loai == LoaiMan.DIEM_HOA && it.hien != null) || (it.loai == LoaiMan.CHINH && it.daChon != null) }
                ?: run {
                    // lạc màn (vd còn bảng chọn đá đang mở): đóng bảng thừa, mở lại bảng Điểm Hóa rồi làm tiếp
                    lac++
                    val dang = tb.manNhanh() ?: nhin().loai
                    if (lac >= 3) throw DungLai("Bấm Điểm Hóa 3 lần không thấy kết quả (đang ở màn: $dang) → dừng")
                    tb.log("  Bấm Điểm Hóa không thấy kết quả (đang ở: $dang) → đóng bảng thừa, mở lại bảng Điểm Hóa")
                    dongBangChonNeuCo(m)
                    m = moBang(LoaiMan.DIEM_HOA)
                    lan--; soLanDiemHoa--
                    khoa(bac, false).let { k -> tonKho[k]?.let { tonKho[k] = it + 1 }; chacHet -= k } // lần bấm không ăn: trả lại tồn kho
                    null
                } ?: continue
            val hq = if (kq.loai == LoaiMan.CHINH) HieuQua(kq.daChon!!.pham, kq.daChon.he) else kq.hien!!
            if (kq.loai == LoaiMan.DIEM_HOA) m = kq
            if (hq != truoc) tb.log("  Điểm hóa ${tenDa(bac, false)} lần $lan: ${chu(truoc)} → ${chu(hq)}")
            else if (lan % 10 == 0) tb.log("  Điểm hóa ${tenDa(bac, false)} lần $lan: vẫn ${chu(hq)}")
            if (xong(hq)) return KetQua.Dat(hq)
            if (khoa(bac, false) in chacHet) { veManChinh(); return KetQua.HetDa(hq) } // vừa dùng viên cuối: đi nhà máy luôn
            if (kq.loai == LoaiMan.CHINH) {
                m = moBang(LoaiMan.DIEM_HOA, kq) // mở lại bảng để bấm tiếp (đá điểm hóa thường vẫn còn trong ô)
                if (m.daThem == true && m.sau?.he != null && m.sau.he != he) {
                    if (!themDa(LoaiMan.DIEM_HOA, bac, false)) return KetQua.HetDa(hq)
                    m = cho(3000) { it.loai == LoaiMan.DIEM_HOA } ?: throw DungLai("Mất bảng Điểm Hóa")
                }
            }
        }
    }

    private fun tomTat(ds: List<Hang>) = "${ds.size} hàng: " +
        ds.groupBy { it.da.lv }.entries.sortedByDescending { it.key }.joinToString { "LV${it.key}: ${it.value.size}" }

    private fun capNhat(d: Da, hq: HieuQua?) = if (hq == null) d else d.copy(pham = hq.pham, he = hq.he)

    private fun chu(h: HieuQua?) = if (h?.pham == null) "trống" else "${h.pham}·${h.he?.ten}"

    /** Thác Ấn đá đang chọn bằng Đá In bậc [bacIn]. */
    private fun thacAn(bacIn: Int) {
        val m = moBang(LoaiMan.THAC_AN)
        val truoc = m.hien
        if (truoc?.pham == null) { veManChinh(); return }
        if (!themDa(LoaiMan.THAC_AN, bacIn, true)) throw DungLai("Hết ${tenDa(bacIn, true)} → dừng")
        val b = cho(3000) { it.loai == LoaiMan.THAC_AN } ?: throw DungLai("Mất bảng Thác Ấn")
        dongBangChonNeuCo(b)
        cham(b, DocMan.NUT_LAM)
        soLanThacAn++
        daDung(khoa(bacIn, true))
        ngu(cd.nghiMs.toLong())
        cho(5000) { (it.loai == LoaiMan.THAC_AN && it.hien?.pham == null) || (it.loai == LoaiMan.CHINH && it.daChon != null && it.daChon.pham == null) }
            ?: throw DungLai("Thác Ấn không ăn (đá vẫn còn ${chu(truoc)})")
        val ra = daThacRa(truoc.pham, bacIn)
        if (truoc.he == he) duocThem(khoa(ra, false))
        tb.log("  Thác Ấn ${chu(truoc)} bằng ${tenDa(bacIn, true)} → +1 ${tenBac(ra)} ${he.ten}")
        veManChinh()
    }

    // ---------- nhà máy ----------
    /** Làm 1 viên B-SS bằng đá LV5 nhà máy (làm LV7: theo cài đặt nhà máy, vd B-S → B → In SSS = B-SSS). */
    private fun lamBSS(): Boolean {
        val daDH = if (cd.capDich == 7) cd.daNhaMay else 1
        val inBac = if (cd.capDich == 7) cd.inNhaMay else 2
        var f: Da? = nhaMayLv5
        if (f == null || !chonDa(f)) {
            var tatCa = quetDanhSach()
            if (tatCa.none { it.da.lv == 5 }) {
                tb.log("  Chưa thấy đá LV5 (đọc được ${tomTat(tatCa)}) → quét lại")
                tatCa = quetDanhSach()
            }
            val ds = tatCa.map { it.da }.filter { it.lv == 5 }
            f = ds.sortedBy {
                when {
                    it.he == he && it.pham == 'B' -> 0
                    it.he == he -> 1
                    it.pham == null -> 2
                    else -> 3
                }
            }.firstOrNull() ?: throw DungLai("Không có đá LV5 làm nhà máy (danh sách đọc được ${tomTat(tatCa)})")
            if (!chonDa(f)) throw DungLai("Không chọn được đá LV5 nhà máy $f ($docDuocLanCuoi)")
        }
        f!!
        tb.log("🏭 Nhà máy LV5 ($f): làm 1 viên ${tenBac(daThacRa('B', inBac))} ${he.ten}")
        var hien: Da = f
        while (true) {
            if (hien.he == he && hien.pham == 'B') {
                thacAn(inBac)
                nhaMayLv5 = hien.copy(pham = null, he = null)
                return true
            }
            when (val kq = diemHoaToiKhi(daDH) { it.he == he && it.pham == 'B' }) {
                is KetQua.HetDa -> { tb.log("⛔ Hết đá điểm hóa ${tenDa(daDH, false)}"); nhaMayLv5 = capNhat(hien, kq.hq); return false }
                is KetQua.Dat -> { hien = hien.copy(pham = kq.hq.pham, he = kq.hq.he); veManChinh() }
            }
        }
    }


    // ---------- đá trong bộ ----------
    private fun daXong(d: Da) = d.lv == cd.capDich && d.he == he && Pham.datToi(d.pham, cd.mucTieu)

    // số viên đã xong đọc lúc bắt đầu + số viên app làm xong trong lượt này (phòng đọc sót số chồng)
    private val goc = HashMap<ChiSo, Int>()
    private val daLam = HashMap<ChiSo, Int>()
    private var vuaXong = false

    private fun coDu(ds: List<Hang>, cs: ChiSo) = maxOf(ds.filter { it.da.chiSo == cs && daXong(it.da) }.sumOf { it.soLuong }, (goc[cs] ?: 0) + (daLam[cs] ?: 0))

    private fun thieu(ds: List<Hang>): ChiSo? = cd.soLuong.entries.firstOrNull { (cs, can) -> can > 0 && coDu(ds, cs) < can }?.key

    /**
     * Làm một viên LV6 tới phẩm mục tiêu.
     * - Rơi đúng B → Thác Ấn bằng Đá In SS (lấy B-SS) rồi làm tiếp.
     * - Mục tiêu S, viên đang ở A (bật Nhà máy LV6) → Thác Ấn NGAY viên này bằng Đá In SSS (lấy A-SSS) rồi điểm hóa lại
     *   chính nó; hết A-SSS thì điểm hóa chính viên này bằng B-SS lên A. Không đụng viên LV6 khác.
     */
    private fun lamDaLv6(batDau: Da): Boolean {
        var hien = batDau
        if (!chonDa(hien)) throw DungLai("Không chọn được đá $hien ($docDuocLanCuoi)")
        tb.log("💎 Làm đá $hien → ${cd.mucTieu}·${he.ten}")
        val mucS = cd.mucTieu == 'S'
        while (true) {
            if (daXong(hien)) { tb.log("✔ Xong 1 viên: $hien"); vuaXong = true; return true }
            if (hien.he == he && hien.pham == 'B') { thacAn(2); hien = hien.copy(pham = null, he = null); continue }
            if (mucS && cd.nhaMayLv6 && hien.he == he && hien.pham == 'A') {
                tb.log("  Viên đang ở A → Thác Ấn bằng Đá In SSS lấy A-SSS, rồi điểm hóa lại chính viên này")
                thacAn(3); hien = hien.copy(pham = null, he = null); continue
            }
            // mục tiêu S: dùng A-SSS; hết A-SSS (và bật nhà máy LV6) thì đưa chính viên này lên A bằng B-SS
            val bac = if (!mucS) 2 else if (cd.nhaMayLv6 && khoa(3, false) in chacHet) 2 else 3
            val xong: (HieuQua) -> Boolean = if (bac == 3) { hq -> hq.he == he && (Pham.datToi(hq.pham, 'S') || hq.pham == 'B') }
                else { hq -> hq.he == he && (Pham.datToi(hq.pham, if (mucS) 'A' else cd.mucTieu) || hq.pham == 'B') }
            when (val kq = diemHoaToiKhi(bac, xong)) {
                is KetQua.HetDa -> {
                    hien = capNhat(hien, kq.hq)
                    veManChinh()
                    if (bac == 3) {
                        if (!cd.nhaMayLv6) { tb.log("⛔ Hết đá điểm hóa A-SSS ${he.ten} (bật \"Nhà máy LV6\" để app tự làm)"); return false }
                        tb.log("  Hết A-SSS → điểm hóa chính viên này bằng B-SS lên A rồi Thác Ấn SSS")
                        continue // vòng sau dùng B-SS (A-SSS đã đánh dấu hết)
                    }
                    if (!lamBSS()) return false
                    if (!chonDa(hien)) { tb.log("  Không thấy lại đá $hien → đọc lại danh sách"); return true }
                }
                is KetQua.Dat -> { hien = hien.copy(pham = kq.hq.pham, he = kq.hq.he); veManChinh() }
            }
        }
    }

    /**
     * Làm một viên LV7 tới phẩm mục tiêu (bỏ qua LV6):
     * điểm hóa bằng đá đã chọn cho mục tiêu A / S; rơi đúng B thì Thác Ấn (mặc định In SSS → +1 B-SSS) rồi làm lại;
     * hết đá thì về nhà máy LV5 làm thêm (B-S → B → In SSS = B-SSS) rồi làm tiếp.
     */
    private fun lamDaLv7(batDau: Da): Boolean {
        var hien = batDau
        if (!chonDa(hien)) throw DungLai("Không chọn được đá $hien ($docDuocLanCuoi)")
        val bac = if (cd.mucTieu == 'S') cd.daLv7S else cd.daLv7A
        tb.log("💎 Làm đá $hien → ${cd.mucTieu}·${he.ten} (điểm hóa bằng ${tenBac(bac)})")
        val nhaMayRa = daThacRa('B', cd.inNhaMay)
        while (true) {
            if (daXong(hien)) { tb.log("✔ Xong 1 viên: $hien"); vuaXong = true; return true }
            if (cd.inKhiB > 0 && hien.he == he && hien.pham == 'B') { thacAn(cd.inKhiB); hien = hien.copy(pham = null, he = null); continue }
            val xong: (HieuQua) -> Boolean = { hq -> hq.he == he && (Pham.datToi(hq.pham, cd.mucTieu) || (cd.inKhiB > 0 && hq.pham == 'B')) }
            when (val kq = diemHoaToiKhi(bac, xong)) {
                is KetQua.HetDa -> {
                    hien = capNhat(hien, kq.hq)
                    veManChinh()
                    if (nhaMayRa != bac) { tb.log("⛔ Hết đá ${tenDa(bac, false)} (nhà máy LV5 đang làm ${tenBac(nhaMayRa)}, không làm được loại này) → dừng"); return false }
                    if (!lamBSS()) return false
                    if (!chonDa(hien)) { tb.log("  Không thấy lại đá $hien → đọc lại danh sách"); return true }
                }
                is KetQua.Dat -> { hien = hien.copy(pham = kq.hq.pham, he = kq.hq.he); veManChinh() }
            }
        }
    }

    /** true: đã đủ số đá. */
    fun chay(): Boolean {
        try {
            tb.log("▶ Bắt đầu: LV${cd.capDich}, hệ ${he.ten}, mục tiêu ${cd.mucTieu}, " + cd.soLuong.filter { it.value > 0 }.entries.joinToString { "${it.key.ten} ${it.value}" })
            while (!dung) {
                val ds = quetDanhSach()
                tb.log("  Đọc hết danh sách: ${tomTat(ds)}")
                if (goc.isEmpty()) for (c in ChiSo.values()) goc[c] = ds.filter { it.da.chiSo == c && daXong(it.da) }.sumOf { it.soLuong }
                tb.log("  Đã có: " + cd.soLuong.filter { it.value > 0 }.entries.joinToString { "${it.key.ten} ${coDu(ds, it.key)}/${it.value}" })
                val cs = thieu(ds)
                if (cs == null) { tb.log("🎉 Đã đủ số đá LV${cd.capDich} ${cd.mucTieu}·${he.ten}"); return true }
                val ung = ds.map { it.da }.filter { it.lv == cd.capDich && it.chiSo == cs && !daXong(it) && (it.pham == null || it.he == he) }
                val da = ung.sortedBy { if (it.he == he) 0 else 1 }.firstOrNull()
                    ?: run { tb.log("⛔ Thiếu đá LV${cd.capDich}-${cs.ten} chưa ban sức (hoặc đúng hệ) để làm → dừng"); return false }
                vuaXong = false
                if (!(if (cd.capDich == 7) lamDaLv7(da) else lamDaLv6(da))) return false
                if (vuaXong) daLam[cs] = (daLam[cs] ?: 0) + 1
            }
        } catch (e: DungLai) {
            tb.log(if (dung) "■ Đã dừng" else "⛔ ${e.message}")
        }
        return false
    }
}
