package com.pro.foodorder.activity

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.pro.foodorder.ControllerApplication
import com.pro.foodorder.R
import com.pro.foodorder.adapter.ChatAdapter
import com.pro.foodorder.model.ChatMessage
import com.pro.foodorder.model.Food
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ChatActivity : AppCompatActivity() {

    private lateinit var rcvChat: RecyclerView
    private lateinit var edtMessage: EditText
    private lateinit var imgSend: ImageView
    private lateinit var chatAdapter: ChatAdapter

    private val mListMessage = ArrayList<ChatMessage>()

    private val OPENROUTER_API_KEY =
        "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"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // Khởi tạo menu rỗng để sẵn sàng đón nhận dữ liệu tải về từ Firebase
    private var menuText: String = "Đang cập nhật thực đơn từ hệ thống..."

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        rcvChat = findViewById(R.id.rcv_chat)
        edtMessage = findViewById(R.id.edt_message)
        imgSend = findViewById(R.id.img_send)

        val tvTitle = findViewById<TextView>(R.id.tv_title)
        val imgBack = findViewById<ImageView>(R.id.img_back)

        tvTitle.text = "Tư vấn món ăn AI"
        imgBack.visibility = View.VISIBLE

        imgBack.setOnClickListener {
            finish()
        }

        chatAdapter = ChatAdapter(mListMessage)
        rcvChat.layoutManager = LinearLayoutManager(this)
        rcvChat.adapter = chatAdapter

        // Tin nhắn chào mở đầu của AI
        if (mListMessage.isEmpty()) {
            mListMessage.add(
                ChatMessage(
                    "Xin chào 👋\nChào mừng anh chị đến với hệ thống tư vấn món ăn tự động 🍜\nAnh/chị muốn tư vấn điều gì ạ?",
                    false
                )
            )
        }

        // Tự động kết nối và đồng bộ thực đơn thực tế từ Firebase Realtime
        loadMenuFromFirebase()

        imgSend.setOnClickListener {
            val userText = edtMessage.text.toString().trim()
            if (userText.isEmpty()) return@setOnClickListener

            addMessage(userText, true)
            edtMessage.setText("")

            addMessage("Đang kết nối với nhân viên AI...", false)
            val thinkingIndex = mListMessage.size - 1

            lifecycleScope.launch {
                val response = callOpenRouterApi(userText)
                mListMessage[thinkingIndex] = ChatMessage(response, false)
                chatAdapter.notifyItemChanged(thinkingIndex)
                rcvChat.scrollToPosition(mListMessage.size - 1)
            }
        }
    }

    private fun addMessage(text: String, isUser: Boolean) {
        mListMessage.add(ChatMessage(text, isUser))
        chatAdapter.notifyItemInserted(mListMessage.size - 1)
        rcvChat.scrollToPosition(mListMessage.size - 1)
    }

    // Hàm lắng nghe biến động dữ liệu món ăn thời gian thực từ Firebase
    private fun loadMenuFromFirebase() {
        ControllerApplication[this]
            .bookingDatabaseReference
            .parent?.child("food")
            ?.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val sb = StringBuilder()
                    for (dataSnapshot in snapshot.children) {
                        val food = dataSnapshot.getValue(Food::class.java)
                        if (food != null) {
                            // Tạo chuỗi định dạng danh sách món ăn gửi kèm cho AI
                            sb.append("- ${food.name} : ${food.realPrice} VND\n")
                        }
                    }

                    val resultMenu = sb.toString().trim()
                    if (resultMenu.isNotEmpty()) {
                        menuText = resultMenu
                    } else {
                        menuText = "Hiện tại quán chưa cập nhật món ăn nào."
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    menuText = "Không thể tải thực đơn do lỗi kết nối Firebase."
                }
            })
    }

    // Thiết lập vai trò và ngữ cảnh hoạt động cố định cho Mô hình ngôn ngữ lớn (LLM)
    private fun getSystemPrompt(): String {
        return """
Bạn là nhân viên phục vụ của quán ăn FoodOrder.

QUY TẮC:
- Chỉ được dùng món trong MENU dưới đây.
- Không tự tiện bịa đặt hoặc tạo món mới nằm ngoài danh sách.
- Trả lời lịch sự, lễ phép, như nhân viên thật tại nhà hàng.
- Nếu khách gọi sai món hoặc món không tồn tại → báo ngay cho khách biết quán không có món này.
- Nếu khách gọi món có sẵn → tiến hành xác nhận lại thông tin món ăn kèm số lượng + tính tổng tiền thanh toán tạm tính cho khách.
- Có thể gợi ý các món ăn phù hợp có trong thực đơn để gia tăng trải nghiệm.

MENU HIỆN TẠI CỦA QUÁN:
$menuText

Ví dụ:
Khách: "1 bún bò"
Bạn: "Dạ anh/chị xác nhận 1 Bún bò Huế (35,000đ) đúng không ạ?"
""".trimIndent()
    }

    // Hàm xử lý gọi API kết nối đến OpenRouter chạy mạng nền IO
    private suspend fun callOpenRouterApi(prompt: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val systemPrompt = JSONObject.quote(getSystemPrompt())
                val userPrompt = JSONObject.quote(prompt)

                val json = """
                {
                  "model": "openai/gpt-3.5-turbo",
                  "messages": [
                    {
                      "role": "system",
                      "content": $systemPrompt
                    },
                    {
                      "role": "user",
                      "content": $userPrompt
                    }
                  ]
                }
                """.trimIndent()

                val body = json.toRequestBody("application/json".toMediaType())

                val request = Request.Builder()
                    .url("https://openrouter.ai/api/v1/chat/completions")
                    .addHeader("Authorization", "Bearer $OPENROUTER_API_KEY")
                    .addHeader("HTTP-Referer", "https://foodorder.com")
                    .addHeader("X-Title", "FoodOrder")
                    .post(body)
                    .build()

                val response = client.newCall(request).execute()
                val responseText = response.body?.string() ?: ""

                if (!response.isSuccessful) {
                    return@withContext "Lỗi API: ${response.code}"
                }

                val jsonObject = JSONObject(responseText)
                val choices = jsonObject.getJSONArray("choices")

                if (choices.length() > 0) {
                    return@withContext choices.getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content")
                }

                return@withContext "AI không phản hồi."

            } catch (e: Exception) {
                return@withContext "Lỗi hệ thống: ${e.message}"
            }
        }
    }
}