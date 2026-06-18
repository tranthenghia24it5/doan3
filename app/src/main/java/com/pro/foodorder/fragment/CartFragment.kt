package com.pro.foodorder.fragment

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.TextView
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.pro.foodorder.ControllerApplication
import com.pro.foodorder.R
import com.pro.foodorder.activity.MainActivity
import com.pro.foodorder.adapter.CartAdapter
import com.pro.foodorder.adapter.CartAdapter.IClickListener
import com.pro.foodorder.constant.Constant
import com.pro.foodorder.constant.GlobalFunction.hideSoftKeyboard
import com.pro.foodorder.constant.GlobalFunction.showToastMessage
import com.pro.foodorder.database.FoodDatabase.Companion.getInstance
import com.pro.foodorder.databinding.FragmentCartBinding
import com.pro.foodorder.event.ReloadListCartEvent
import com.pro.foodorder.model.Food
import com.pro.foodorder.model.Order
import com.pro.foodorder.prefs.DataStoreManager.Companion.user
import com.pro.foodorder.utils.StringUtil.isEmpty
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.*

class CartFragment : BaseFragment() {

    private var binding: FragmentCartBinding? = null
    private var mCartAdapter: CartAdapter? = null
    private var mListFoodCart: MutableList<Food>? = null
    private var mAmount = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCartBinding.inflate(inflater, container, false)

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        initToolbar()
        displayListFoodInCart()

        binding?.tvOrderCart?.setOnClickListener {
            onClickOrderCart()
        }

        return binding!!.root
    }

    override fun initToolbar() {
        (activity as? MainActivity)?.setToolBar(false, "Đơn hàng")
    }

    private fun displayListFoodInCart() {
        if (activity == null) return
        val linearLayoutManager = LinearLayoutManager(activity)
        binding?.rcvFoodCart?.layoutManager = linearLayoutManager

        val itemDecoration = DividerItemDecoration(activity, DividerItemDecoration.VERTICAL)
        binding?.rcvFoodCart?.addItemDecoration(itemDecoration)

        initDataFoodCart()
    }

    private fun initDataFoodCart() {
        mListFoodCart = ArrayList()
        mListFoodCart = getInstance(requireActivity())?.foodDAO()?.listFoodCart

        if (mListFoodCart.isNullOrEmpty()) {
            binding?.rcvFoodCart?.visibility = View.GONE
            calculateTotalPrice()
            return
        }

        binding?.rcvFoodCart?.visibility = View.VISIBLE
        mCartAdapter = CartAdapter(
            mListFoodCart,
            object : IClickListener {
                override fun clickDeteteFood(food: Food?, position: Int) {
                    if (food == null) return
                    deleteFoodFromCart(food, position)
                }

                override fun updateItemFood(food: Food?, position: Int) {
                    if (food == null) return
                    getInstance(requireActivity())?.foodDAO()?.updateFood(food)
                    mCartAdapter?.notifyItemChanged(position)
                    calculateTotalPrice()
                }
            })

        binding?.rcvFoodCart?.adapter = mCartAdapter
        calculateTotalPrice()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun clearCart() {
        mListFoodCart?.clear()
        mCartAdapter?.notifyDataSetChanged()
        calculateTotalPrice()
    }

    private fun calculateTotalPrice() {
        val listFoodCart = getInstance(requireActivity())?.foodDAO()?.listFoodCart
        if (listFoodCart.isNullOrEmpty()) {
            val strZero = "0${Constant.CURRENCY}"
            binding?.tvTotalPrice?.text = strZero
            mAmount = 0
            return
        }

        var totalPrice = 0
        for (food in listFoodCart) {
            totalPrice += food.totalPrice
        }

        val strTotalPrice = "$totalPrice${Constant.CURRENCY}"
        binding?.tvTotalPrice?.text = strTotalPrice
        mAmount = totalPrice
    }

    private fun deleteFoodFromCart(food: Food, position: Int) {
        AlertDialog.Builder(activity)
            .setTitle(getString(R.string.confirm_delete_food))
            .setMessage(getString(R.string.message_delete_food))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                getInstance(requireActivity())?.foodDAO()?.deleteFood(food)
                mListFoodCart?.removeAt(position)
                mCartAdapter?.notifyItemRemoved(position)
                calculateTotalPrice()
            }
            .setNegativeButton(getString(R.string.dialog_cancel)) { dialog: DialogInterface, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun onClickOrderCart() {
        if (activity == null) return
        if (mListFoodCart.isNullOrEmpty()) {
            showToastMessage(activity, getString(R.string.message_cart_empty))
            return
        }

        val viewDialog = layoutInflater.inflate(R.layout.layout_bottom_sheet_order, null)
        val bottomSheetDialog = BottomSheetDialog(requireActivity())
        bottomSheetDialog.setContentView(viewDialog)
        bottomSheetDialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED

        val tvFoodsOrder = viewDialog.findViewById<TextView>(R.id.tv_foods_order)
        val tvPriceOrder = viewDialog.findViewById<TextView>(R.id.tv_price_order)
        val edtNameOrder = viewDialog.findViewById<TextView>(R.id.edt_name_order)
        val edtPhoneOrder = viewDialog.findViewById<TextView>(R.id.edt_phone_order)
        val edtAddressOrder = viewDialog.findViewById<TextView>(R.id.edt_address_order)
        val tvCancelOrder = viewDialog.findViewById<TextView>(R.id.tv_cancel_order)
        val tvCreateOrder = viewDialog.findViewById<TextView>(R.id.tv_create_order)

        val rgPaymentMethod = viewDialog.findViewById<RadioGroup>(R.id.rg_payment_method)

        tvFoodsOrder.text = getStringListFoodsOrder()
        tvPriceOrder.text = binding?.tvTotalPrice?.text.toString()

        tvCancelOrder.setOnClickListener { bottomSheetDialog.dismiss() }

        tvCreateOrder.setOnClickListener {
            val strName = edtNameOrder.text.toString().trim()
            val strPhone = edtPhoneOrder.text.toString().trim()
            val strAddress = edtAddressOrder.text.toString().trim()

            if (isEmpty(strName) || isEmpty(strPhone) || isEmpty(strAddress)) {
                showToastMessage(activity, getString(R.string.message_enter_infor_order))
            } else {
                val id = System.currentTimeMillis()
                val strEmail = user?.email ?: ""

                if (rgPaymentMethod != null && rgPaymentMethod.checkedRadioButtonId == R.id.rb_payment_qr) {
                    val order = Order(
                        id, strName, strEmail, strPhone, strAddress, mAmount,
                        getStringListFoodsOrder(), Constant.TYPE_PAYMENT_QR_WAITING, Order.STATUS_NEW
                    )
                    bottomSheetDialog.dismiss()
                    showQrPaymentDialog(id, mAmount, order)
                } else {
                    val order = Order(
                        id, strName, strEmail, strPhone, strAddress, mAmount,
                        getStringListFoodsOrder(), Constant.TYPE_PAYMENT_CASH, Order.STATUS_NEW
                    )

                    ControllerApplication[requireActivity()]
                        .bookingDatabaseReference
                        .child(id.toString())
                        .setValue(order) { _: DatabaseError?, _: DatabaseReference? ->
                            showToastMessage(activity, getString(R.string.msg_order_success))
                            hideSoftKeyboard(requireActivity())
                            bottomSheetDialog.dismiss()
                            getInstance(requireActivity())?.foodDAO()?.deleteAllFood()
                            clearCart()
                        }
                }
            }
        }
        bottomSheetDialog.show()
    }

    private fun showQrPaymentDialog(orderId: Long, amount: Int, order: Order) {
        val viewDialog = layoutInflater.inflate(R.layout.layout_bottom_sheet_payment, null)
        val bottomSheetDialog = BottomSheetDialog(requireActivity())
        bottomSheetDialog.setContentView(viewDialog)
        bottomSheetDialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED

        val imgQrCode = viewDialog.findViewById<ImageView>(R.id.img_qr_code)
        val tvAmount = viewDialog.findViewById<TextView>(R.id.tv_payment_amount)
        val tvMemo = viewDialog.findViewById<TextView>(R.id.tv_qr_memo)
        val tvStatus = viewDialog.findViewById<TextView>(R.id.tv_payment_status)
        val btnConfirm = viewDialog.findViewById<TextView>(R.id.btn_confirm_transfer)

        tvAmount.text = "$amount${Constant.CURRENCY}"

        val bankId = "MB"
        val accountNum = "0945135004"
        val accountName = "TRAN THE NGHIA"
        val memo = "FOODORDER$orderId"

        tvMemo.text = "Nội dung chuyển khoản: $memo"

        val realAmount = amount * 1000

        val qrUrl = "https://img.vietqr.io/image/${bankId}-${accountNum}-qr_only.png?amount=${realAmount}&addInfo=${memo}&accountName=${accountName}"
        com.bumptech.glide.Glide.with(requireActivity()).load(qrUrl).into(imgQrCode)

        ControllerApplication[requireActivity()]
            .bookingDatabaseReference
            .child(orderId.toString())
            .setValue(order)

        btnConfirm.setOnClickListener {
            btnConfirm.visibility = View.GONE
            tvStatus.text = "Hệ thống đang đợi Admin duyệt nhận tiền..."
            tvStatus.setTextColor(android.graphics.Color.parseColor("#EA580C"))

            ControllerApplication[requireActivity()]
                .bookingDatabaseReference
                .child(orderId.toString())
                .child("payment")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val currentPaymentStatus = snapshot.getValue(Int::class.java) ?: 1

                        if (currentPaymentStatus == Order.PAYMENT_QR_SUCCESS) {
                            showToastMessage(activity, getString(R.string.msg_order_success))
                            hideSoftKeyboard(requireActivity())
                            bottomSheetDialog.dismiss()

                            getInstance(requireActivity())?.foodDAO()?.deleteAllFood()
                            clearCart()
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
        }

        bottomSheetDialog.show()
    }

    private fun getStringListFoodsOrder(): String {
        if (mListFoodCart.isNullOrEmpty()) {
            return ""
        }
        var result = ""
        for (food in mListFoodCart!!) {
            result = if (isEmpty(result)) {
                "- ${food.name} (${food.realPrice}${Constant.CURRENCY}) - ${getString(R.string.quantity)} ${food.count}"
            } else {
                result + "\n" + "- ${food.name} (${food.realPrice}${Constant.CURRENCY}) - ${getString(R.string.quantity)} ${food.count}"
            }
        }
        return result
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: ReloadListCartEvent?) {
        displayListFoodInCart()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        binding = null
    }
}