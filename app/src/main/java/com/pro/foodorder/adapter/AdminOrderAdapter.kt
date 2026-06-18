package com.pro.foodorder.adapter

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.pro.foodorder.ControllerApplication
import com.pro.foodorder.R
import com.pro.foodorder.constant.Constant
import com.pro.foodorder.databinding.ItemAdminOrderBinding
import com.pro.foodorder.model.Order
import com.pro.foodorder.utils.DateTimeUtils.convertTimeStampToDate

class AdminOrderAdapter(private var mContext: Context?, 
                        private val mListOrder: List<Order>?,
                        private val mIUpdateStatusListener: IUpdateStatusListener) : RecyclerView.Adapter<AdminOrderAdapter.AdminOrderViewHolder>() {

    interface IUpdateStatusListener {
        fun updateStatus(order: Order)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminOrderViewHolder {
        val itemAdminOrderBinding = ItemAdminOrderBinding.inflate(LayoutInflater.from(parent.context),
            parent, false)
        return AdminOrderViewHolder(itemAdminOrderBinding)
    }

    override fun onBindViewHolder(holder: AdminOrderViewHolder, position: Int) {
        val order = mListOrder!![position]
        val context = holder.itemView.context

        holder.mItemAdminOrderBinding.tvId.text = "#${order.id}"
        holder.mItemAdminOrderBinding.tvName.text = order.name
        holder.mItemAdminOrderBinding.tvPhone.text = "SĐT: ${order.phone}"
        holder.mItemAdminOrderBinding.tvAddress.text = "Địa chỉ: ${order.address}"
        holder.mItemAdminOrderBinding.tvMenu.text = order.foods
        holder.mItemAdminOrderBinding.tvTotalAmount.text = "${order.amount}${Constant.CURRENCY}"
        
        // Hiển thị ngày giờ
        holder.mItemAdminOrderBinding.tvDate.text = convertTimeStampToDate(order.id)

        // Xử lý phương thức thanh toán
        when (order.payment) {
            Order.PAYMENT_QR_WAITING -> {
                holder.mItemAdminOrderBinding.tvPayment.text = "Chờ duyệt (QR) ⚠️"
                holder.mItemAdminOrderBinding.tvPayment.setTextColor(Color.parseColor("#EA580C"))
                holder.mItemAdminOrderBinding.tvPayment.setOnClickListener {
                    showConfirmPaymentDialog(context, order)
                }
            }
            Order.PAYMENT_QR_SUCCESS -> {
                holder.mItemAdminOrderBinding.tvPayment.text = "Đã nhận tiền (QR) ✅"
                holder.mItemAdminOrderBinding.tvPayment.setTextColor(Color.parseColor("#10B981"))
                holder.mItemAdminOrderBinding.tvPayment.setOnClickListener(null)
            }
            else -> {
                holder.mItemAdminOrderBinding.tvPayment.text = "Tiền mặt (COD)"
                holder.mItemAdminOrderBinding.tvPayment.setTextColor(Color.parseColor("#6B7280"))
                holder.mItemAdminOrderBinding.tvPayment.setOnClickListener(null)
            }
        }

        // Cập nhật trạng thái hiển thị
        setStatusBadge(holder, order)

        // Xử lý gọi điện nhanh
        holder.mItemAdminOrderBinding.imgCall.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:${order.phone}")
            context.startActivity(intent)
        }

        // Click nút cập nhật trạng thái
        holder.mItemAdminOrderBinding.tvUpdateStatus.setOnClickListener {
            showUpdateStatusDialog(context, order)
        }
    }

    private fun setStatusBadge(holder: AdminOrderViewHolder, order: Order) {
        val statusText: String
        val statusColor: Int

        when (order.status) {
            Order.STATUS_PROCESSING -> {
                statusText = "Đang chuẩn bị"
                statusColor = Color.parseColor("#3B82F6")
            }
            Order.STATUS_DELIVERING -> {
                statusText = "Đang giao hàng"
                statusColor = Color.parseColor("#F59E0B")
            }
            Order.STATUS_COMPLETE -> {
                statusText = "Hoàn thành"
                statusColor = Color.parseColor("#10B981")
            }
            Order.STATUS_CANCEL -> {
                statusText = "Đã hủy"
                statusColor = Color.parseColor("#EF4444")
            }
            else -> {
                statusText = "Mới"
                statusColor = Color.parseColor("#6B7280")
            }
        }

        holder.mItemAdminOrderBinding.tvStatus.text = statusText
        holder.mItemAdminOrderBinding.tvStatus.background.setTint(statusColor)
    }

    private fun showConfirmPaymentDialog(context: Context, order: Order) {
        AlertDialog.Builder(context)
            .setTitle("Xác nhận thanh toán")
            .setMessage("Bạn đã nhận được tiền cho đơn hàng #${order.id} chưa?")
            .setPositiveButton("Đã nhận") { _, _ ->
                ControllerApplication[context].bookingDatabaseReference
                    .child(order.id.toString()).child("payment").setValue(Order.PAYMENT_QR_SUCCESS)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showUpdateStatusDialog(context: Context, order: Order) {
        val listStatus = arrayOf("Chờ xác nhận", "Đang chuẩn bị", "Đang giao hàng", "Hoàn thành", "Hủy đơn hàng")
        AlertDialog.Builder(context)
            .setTitle("Cập nhật trạng thái đơn hàng")
            .setItems(listStatus) { _, which ->
                ControllerApplication[context].bookingDatabaseReference
                    .child(order.id.toString()).child("status").setValue(which)
                Toast.makeText(context, "Đã cập nhật trạng thái", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    override fun getItemCount(): Int {
        return mListOrder?.size ?: 0
    }

    fun release() {
        mContext = null
    }

    class AdminOrderViewHolder(val mItemAdminOrderBinding: ItemAdminOrderBinding) : RecyclerView.ViewHolder(mItemAdminOrderBinding.root)
}