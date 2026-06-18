package com.pro.foodorder.fragment.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.pro.foodorder.ControllerApplication
import com.pro.foodorder.R
import com.pro.foodorder.adapter.AdminOrderAdapter
import com.pro.foodorder.databinding.FragmentAdminOrderBinding
import com.pro.foodorder.fragment.BaseFragment
import com.pro.foodorder.model.Order
import java.util.*

class AdminOrderFragment : BaseFragment() {

    private var mFragmentAdminOrderBinding: FragmentAdminOrderBinding? = null
    private var mListOrder: MutableList<Order>? = null
    private var mAdminOrderAdapter: AdminOrderAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        mFragmentAdminOrderBinding = FragmentAdminOrderBinding.inflate(inflater, container, false)
        initView()
        getListOrders()
        return mFragmentAdminOrderBinding!!.root
    }

    override fun initToolbar() {
        val activity = activity
        if (activity is com.pro.foodorder.activity.AdminMainActivity) {
            activity.setToolBar(getString(R.string.order))
        }
    }

    private fun initView() {
        val context = activity ?: return
        val linearLayoutManager = LinearLayoutManager(context)
        mFragmentAdminOrderBinding!!.rcvOrder.layoutManager = linearLayoutManager
        mListOrder = ArrayList()
        
        mAdminOrderAdapter = AdminOrderAdapter(context, mListOrder, object : AdminOrderAdapter.IUpdateStatusListener {
            override fun updateStatus(order: Order) {
                // Logic cập nhật trạng thái đã được xử lý thông qua Dialog trong Adapter
                // Bạn có thể bổ sung thêm logic xử lý chung tại đây nếu cần
            }
        })
        mFragmentAdminOrderBinding!!.rcvOrder.adapter = mAdminOrderAdapter
    }

    private fun getListOrders() {
        val context = activity ?: return
        ControllerApplication[context].bookingDatabaseReference
                .addChildEventListener(object : ChildEventListener {
                    override fun onChildAdded(dataSnapshot: DataSnapshot, s: String?) {
                        val order = dataSnapshot.getValue(Order::class.java)
                        if (order == null) return
                        mListOrder?.add(0, order)
                        mAdminOrderAdapter?.notifyDataSetChanged()
                    }

                    override fun onChildChanged(dataSnapshot: DataSnapshot, s: String?) {
                        val order = dataSnapshot.getValue(Order::class.java) ?: return
                        val list = mListOrder ?: return
                        for (i in list.indices) {
                            if (order.id == list[i].id) {
                                list[i] = order
                                break
                            }
                        }
                        mAdminOrderAdapter?.notifyDataSetChanged()
                    }

                    override fun onChildRemoved(dataSnapshot: DataSnapshot) {
                        val order = dataSnapshot.getValue(Order::class.java) ?: return
                        val list = mListOrder ?: return
                        val iterator = list.iterator()
                        while (iterator.hasNext()) {
                            if (iterator.next().id == order.id) {
                                iterator.remove()
                                break
                            }
                        }
                        mAdminOrderAdapter?.notifyDataSetChanged()
                    }

                    override fun onChildMoved(dataSnapshot: DataSnapshot, s: String?) {}
                    override fun onCancelled(databaseError: DatabaseError) {}
                })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mAdminOrderAdapter?.release()
        mFragmentAdminOrderBinding = null
    }
}