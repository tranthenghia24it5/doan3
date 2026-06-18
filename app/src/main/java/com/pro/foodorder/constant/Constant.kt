package com.pro.foodorder.constant

interface Constant {
    companion object {
        const val GENERIC_ERROR = "General error, please try again later"
        const val CURRENCY = " 000 VNĐ"

        // =============================================================
        // MODIFIED: ĐỒNG BỘ LẠI ĐỊNH DANH PHƯƠNG THỨC THANH TOÁN
        // =============================================================
        const val TYPE_PAYMENT_CASH = 0       // Đổi từ 1 thành 0 (Khớp với Order.PAYMENT_CASH)
        const val TYPE_PAYMENT_QR_WAITING = 1  // Thêm số 1: Chờ duyệt tiền QR
        const val TYPE_PAYMENT_QR_SUCCESS = 2  // Thêm số 2: Đã nhận tiền QR

        const val PAYMENT_METHOD_CASH = "Tiền mặt"
        const val ADMIN_EMAIL_FORMAT = "@admin.com"

        // Key Intent
        const val KEY_INTENT_FOOD_OBJECT = "food_object"
    }
}