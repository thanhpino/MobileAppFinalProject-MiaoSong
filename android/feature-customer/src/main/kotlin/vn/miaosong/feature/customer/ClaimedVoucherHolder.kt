package vn.miaosong.feature.customer

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Lưu mã Voucher khách đã bấm "Lưu mã" trên trang chi tiết quán để tự động áp khi mở Giỏ hàng.
 */
object ClaimedVoucherHolder {
    private val _claimedCodeByStore = MutableStateFlow<Map<String, String>>(emptyMap())
    val claimedCodeByStore: StateFlow<Map<String, String>> = _claimedCodeByStore.asStateFlow()

    fun toggle(storeId: String, code: String): Boolean {
        if (storeId.isBlank() || code.isBlank()) return false
        var claimed = false
        _claimedCodeByStore.update { current ->
            val existing = current[storeId]
            if (existing.equals(code, ignoreCase = true)) {
                claimed = false
                current - storeId
            } else {
                claimed = true
                current + (storeId to code)
            }
        }
        return claimed
    }

    fun set(storeId: String, code: String?) {
        if (storeId.isBlank()) return
        _claimedCodeByStore.update { current ->
            if (code.isNullOrBlank()) current - storeId else current + (storeId to code)
        }
    }

    fun clearForStore(storeId: String) {
        if (storeId.isBlank()) return
        _claimedCodeByStore.update { it - storeId }
    }
}
