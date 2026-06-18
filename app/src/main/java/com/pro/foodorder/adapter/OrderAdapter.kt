package com.pro.foodorder.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.pro.foodorder.R
import com.pro.foodorder.constant.Constant
import com.pro.foodorder.databinding.ItemOrderBinding
import com.pro.foodorder.model.Order
import com.pro.foodorder.utils.DateTimeUtils.convertTimeStampToDate

class OrderAdapter(private var mContext: Context?,
                   private val mListOrder: List<Order>?) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val itemOrderBinding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context),
                parent, false)
        return OrderViewHolder(itemOrderBinding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = mListOrder!![position]
        val context = holder.itemView.context

        holder.mItemOrderBinding.tvId.text = "#${order.id}"
        holder.mItemOrderBinding.tvMenu.text = order.foods
        holder.mItemOrderBinding.tvDate.text = convertTimeStampToDate(order.id)
        holder.mItemOrderBinding.tvTotalAmount.text = "${order.amount}${Constant.CURRENCY}"
        
        // Hiển thị phương thức thanh toán
        holder.mItemOrderBinding.tvPayment.text = when(order.payment) {
            Order.PAYMENT_QR_SUCCESS -> "Đã thanh toán (QR)"
            Order.PAYMENT_QR_WAITING -> "Chờ duyệt (QR)"
            else -> "Tiền mặt (COD)"
        }

        // Cập nhật Trạng thái đơn hàng với màu sắc chuyên nghiệp
        setStatusBadge(holder, order)
    }

    private fun setStatusBadge(holder: OrderViewHolder, order: Order) {
        val context = holder.itemView.context
        val statusText: String
        val statusColor: Int

        when (order.status) {
            Order.STATUS_PROCESSING -> {
                statusText = "Đang chuẩn bị"
                statusColor = Color.parseColor("#3B82F6") // Blue
            }
            Order.STATUS_DELIVERING -> {
                statusText = "Đang giao hàng"
                statusColor = Color.parseColor("#F59E0B") // Orange
            }
            Order.STATUS_COMPLETE -> {
                statusText = "Hoàn thành"
                statusColor = Color.parseColor("#10B981") // Green
            }
            Order.STATUS_CANCEL -> {
                statusText = "Đã hủy"
                statusColor = Color.parseColor("#EF4444") // Red
            }
            else -> {
                statusText = "Chờ xác nhận"
                statusColor = Color.parseColor("#6B7280") // Gray
            }
        }

        holder.mItemOrderBinding.tvStatus.text = statusText
        holder.mItemOrderBinding.tvStatus.background.setTint(statusColor)
    }

    override fun getItemCount(): Int {
        return mListOrder?.size ?: 0
    }

    fun release() {
        mContext = null
    }

    class OrderViewHolder(val mItemOrderBinding: ItemOrderBinding) : RecyclerView.ViewHolder(mItemOrderBinding.root)
}