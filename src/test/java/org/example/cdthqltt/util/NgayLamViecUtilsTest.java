package org.example.cdthqltt.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/** Hạn nộp kế hoạch 5 ngày làm việc (Đ6 k3a) — các ngày bắt đầu dễ sai. 2026-11-09 là thứ 2. */
class NgayLamViecUtilsTest {

    @Test
    @DisplayName("TC-NL-01 Bắt đầu thứ Hai 09/11/2026 ⇒ hạn thứ Sáu 13/11")
    void batDauThuHaiHetHanThuSauCungTuan() {
        assertThat(NgayLamViecUtils.ngayLamViecThu(LocalDate.of(2026, 11, 9), 5)).isEqualTo(LocalDate.of(2026, 11, 13));
    }

    @Test
    @DisplayName("TC-NL-02 Bắt đầu thứ Năm 12/11/2026 ⇒ hạn thứ Tư 18/11")
    void batDauThuNamHetHanThuTuTuanSau() {
        // T5 12/11, T6 13/11, T2 16/11, T3 17/11, T4 18/11
        assertThat(NgayLamViecUtils.ngayLamViecThu(LocalDate.of(2026, 11, 12), 5)).isEqualTo(LocalDate.of(2026, 11, 18));
    }

    @Test
    @DisplayName("TC-NL-03 Bắt đầu thứ Sáu 13/11/2026 ⇒ hạn thứ Năm 19/11")
    void batDauThuSauHetHanThuNamTuanSau() {
        assertThat(NgayLamViecUtils.ngayLamViecThu(LocalDate.of(2026, 11, 13), 5)).isEqualTo(LocalDate.of(2026, 11, 19));
    }

    @Test
    @DisplayName("TC-NL-04 Bắt đầu thứ Bảy 14/11/2026 ⇒ bỏ qua cuối tuần, hạn thứ Sáu 20/11")
    void batDauThuBayBoQuaCuoiTuan() {
        // Thứ 7 14/11 không tính ⇒ T2 16/11 … T6 20/11
        assertThat(NgayLamViecUtils.ngayLamViecThu(LocalDate.of(2026, 11, 14), 5)).isEqualTo(LocalDate.of(2026, 11, 20));
    }
}
