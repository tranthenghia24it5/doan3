package com.pro.foodorder.model

data class ChatMessage(
    val text: String,
    val isFromUser: Boolean // true: Người dùng gửi (nằm bên phải), false: AI phản hồi (nằm bên trái)
)