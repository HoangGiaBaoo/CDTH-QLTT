package org.example.cdthqltt.service;

import org.example.cdthqltt.entity.ChangDanhGia;
import org.example.cdthqltt.entity.NguoiDung;
import org.example.cdthqltt.entity.PhieuDanhGia;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phiếu nào còn được tính khi tính điểm (UC10). Chặn lỗi: giáo vụ mở lại phiếu chặng 1 của GVHD cũ rồi đổi GVHD —
 * GVHD cũ không còn quyền nộp lại nên phiếu nằm ở "Mở lại" mãi; trước đây phiếu đó chặn tính điểm vĩnh viễn.
 * Không Spring context, không MySQL.
 */
class KetQuaPhieuConDuocTinhTest {

    private static final int CHANG_TO = 2;
    private static final long GV_CU = 1, GV_MOI = 2, CAN_BO = 3, GV_UY_VIEN = 4, CAN_BO_VANG = 5;

    // Chặng giữa kỳ: GVHD mới + cán bộ của SV. Chặng cuối: người chấm không vắng của Tổ (GV cũ vẫn ngồi trong Tổ).
    private final Predicate<PhieuDanhGia> conDuocTinh = KetQuaService.phieuConDuocTinh(CHANG_TO,
            Set.of(GV_CU, GV_UY_VIEN, CAN_BO), Set.of(GV_MOI, CAN_BO));

    @Test
    void phieuChang1CuaGvhdCuKhongConDuocTinh() {
        assertThat(conDuocTinh.test(phieu(1, GV_CU))).isFalse();
    }

    @Test
    void phieuChang1CuaGvhdMoiVaCanBoDuocTinh() {
        assertThat(conDuocTinh.test(phieu(1, GV_MOI))).isTrue();
        assertThat(conDuocTinh.test(phieu(1, CAN_BO))).isTrue();
    }

    @Test
    void gvhdCuConTrongToThiPhieuChangCuoiVanDuocTinh() {
        // Đổi GVHD không làm mất tư cách thành viên Tổ của giảng viên cũ (Đ10 k3).
        assertThat(conDuocTinh.test(phieu(CHANG_TO, GV_CU))).isTrue();
        assertThat(conDuocTinh.test(phieu(CHANG_TO, GV_UY_VIEN))).isTrue();
    }

    @Test
    void phieuChangCuoiCuaNguoiVangHoacKhongThuocToBiLoai() {
        assertThat(conDuocTinh.test(phieu(CHANG_TO, CAN_BO_VANG))).isFalse();
        assertThat(conDuocTinh.test(phieu(CHANG_TO, GV_MOI))).isFalse();
    }

    private static PhieuDanhGia phieu(int thuTuChang, long nguoiChamId) {
        ChangDanhGia c = new ChangDanhGia();
        c.setThuTu(thuTuChang);
        NguoiDung nd = new NguoiDung();
        nd.setId(nguoiChamId);
        PhieuDanhGia p = new PhieuDanhGia();
        p.setChang(c);
        p.setNguoiCham(nd);
        return p;
    }
}
