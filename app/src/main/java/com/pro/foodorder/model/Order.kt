package com.pro.foodorder.model

import java.io.Serializable

class Order : Serializable {

    var id: Long = 0
    var name: String? = null
    var email: String? = null
    var phone: String? = null
    var address: String? = null
    var amount = 0
    var foods: String? = null
    var payment = 0 // 0: Tiền mặt, 1: QR Chờ duyệt, 2: QR Đã nhận tiền
    var status = 0  // 0: Chờ xác nhận, 1: Đang chuẩn bị, 2: Đang giao, 3: Đã hoàn thành, 4: Đã hủy
    var date: Long = 0 // Thời gian đặt hàng

    val isCompleted: Boolean
        get() = status == STATUS_COMPLETE

    // Định nghĩa các hằng số trạng thái
    companion object {
        const val PAYMENT_CASH = 0
        const val PAYMENT_QR_WAITING = 1
        const val PAYMENT_QR_SUCCESS = 2

        const val STATUS_NEW = 0
        const val STATUS_PROCESSING = 1
        const val STATUS_DELIVERING = 2
        const val STATUS_COMPLETE = 3
        const val STATUS_CANCEL = 4
    }

    constructor() {}

    constructor(id: Long, name: String?, email: String?, phone: String?,
                address: String?, amount: Int, foods: String?, payment: Int, status: Int) {
        this.id = id
        this.name = name
        this.email = email
        this.phone = phone
        this.address = address
        this.amount = amount
        this.foods = foods
        this.payment = payment
        this.status = status
        this.date = System.currentTimeMillis()
    }
}