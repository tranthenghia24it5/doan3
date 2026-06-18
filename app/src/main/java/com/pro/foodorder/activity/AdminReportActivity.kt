package com.pro.foodorder.activity

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.pro.foodorder.ControllerApplication
import com.pro.foodorder.R
import com.pro.foodorder.adapter.RevenueAdapter
import com.pro.foodorder.constant.Constant
import com.pro.foodorder.constant.GlobalFunction.showDatePicker
import com.pro.foodorder.databinding.ActivityAdminReportBinding
import com.pro.foodorder.listener.IGetDateListener
import com.pro.foodorder.listener.IOnSingleClickListener
import com.pro.foodorder.model.Order
import com.pro.foodorder.utils.DateTimeUtils.convertDate2ToTimeStamp
import com.pro.foodorder.utils.DateTimeUtils.convertTimeStampToDate_2
import com.pro.foodorder.utils.StringUtil.isEmpty
import java.util.*

class AdminReportActivity : AppCompatActivity() {

    private var mActivityAdminReportBinding: ActivityAdminReportBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mActivityAdminReportBinding = ActivityAdminReportBinding.inflate(layoutInflater)
        setContentView(mActivityAdminReportBinding!!.root)
        
        initToolbar()
        initDate()
        initListener()
        getListRevenue()
    }

    private fun initToolbar() {
        mActivityAdminReportBinding!!.toolbar.imgBack.visibility = View.VISIBLE
        mActivityAdminReportBinding!!.toolbar.imgCart.visibility = View.GONE
        mActivityAdminReportBinding!!.toolbar.tvTitle.text = getString(R.string.revenue)
        mActivityAdminReportBinding!!.toolbar.imgBack.setOnClickListener { onBackPressed() }
    }

    private fun initDate() {
        val calendar = Calendar.getInstance()
        // Mặc định ngày bắt đầu là ngày 1 của tháng hiện tại
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val strDateFrom = convertTimeStampToDate_2(calendar.timeInMillis)
        mActivityAdminReportBinding!!.tvDateFrom.text = strDateFrom

        // Mặc định ngày kết thúc là ngày hiện tại
        val strDateTo = convertTimeStampToDate_2(System.currentTimeMillis())
        mActivityAdminReportBinding!!.tvDateTo.text = strDateTo
    }

    private fun initListener() {
        mActivityAdminReportBinding!!.tvDateFrom.setOnClickListener(object : IOnSingleClickListener() {
            override fun onSingleClick(v: View?) {
                showDatePicker(this@AdminReportActivity,
                        mActivityAdminReportBinding!!.tvDateFrom.text.toString(), object : IGetDateListener {
                    override fun getDate(date: String?) {
                        mActivityAdminReportBinding!!.tvDateFrom.text = date
                        getListRevenue()
                    }
                })
            }
        })
        mActivityAdminReportBinding!!.tvDateTo.setOnClickListener(object : IOnSingleClickListener() {
            override fun onSingleClick(v: View?) {
                showDatePicker(this@AdminReportActivity,
                        mActivityAdminReportBinding!!.tvDateTo.text.toString(), object : IGetDateListener {
                    override fun getDate(date: String?) {
                        mActivityAdminReportBinding!!.tvDateTo.text = date
                        getListRevenue()
                    }
                })
            }
        })
    }

    private fun getListRevenue() {
        ControllerApplication[this].bookingDatabaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list: MutableList<Order> = ArrayList()
                for (dataSnapshot in snapshot.children) {
                    val order = dataSnapshot.getValue(Order::class.java)
                    if (order != null && canAddOrder(order)) {
                        list.add(0, order)
                    }
                }
                handleDataHistories(list)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun canAddOrder(order: Order): Boolean {
        if (!order.isCompleted) {
            return false
        }
        val strDateFrom = mActivityAdminReportBinding!!.tvDateFrom.text.toString()
        val strDateTo = mActivityAdminReportBinding!!.tvDateTo.text.toString()

        // Lấy thời gian đơn hàng (ưu tiên dùng trường date, fallback dùng id)
        val orderTime = if (order.date != 0L) order.date else order.id

        if (!isEmpty(strDateFrom)) {
            // convertDate2ToTimeStamp trả về seconds nên cần nhân 1000 để ra milliseconds
            val fromTime = convertDate2ToTimeStamp(strDateFrom).toLong() * 1000
            if (orderTime < fromTime) return false
        }

        if (!isEmpty(strDateTo)) {
            // Cộng thêm 23h 59m 59s để bao gồm cả dữ liệu của ngày kết thúc
            val toTime = (convertDate2ToTimeStamp(strDateTo).toLong() * 1000) + 86399999
            if (orderTime > toTime) return false
        }

        return true
    }

    private fun handleDataHistories(list: List<Order>?) {
        if (list == null) {
            return
        }
        val linearLayoutManager = LinearLayoutManager(this)
        mActivityAdminReportBinding!!.rcvOrderHistory.layoutManager = linearLayoutManager
        val revenueAdapter = RevenueAdapter(list)
        mActivityAdminReportBinding!!.rcvOrderHistory.adapter = revenueAdapter

        // Hiển thị tổng số đơn hàng
        mActivityAdminReportBinding!!.tvTotalOrders.text = list.size.toString()

        // Hiển thị tổng doanh thu
        val strTotalValue = "" + getTotalValues(list) + Constant.CURRENCY
        mActivityAdminReportBinding!!.tvTotalValue.text = strTotalValue
    }

    private fun getTotalValues(list: List<Order>?): Int {
        if (list.isNullOrEmpty()) {
            return 0
        }
        var total = 0
        for (order in list) {
            total += order.amount
        }
        return total
    }
}