package com.eligo.android.data.model

import com.eligo.android.data.SessionHolder
import com.squareup.moshi.Json

// ============================================================
// 用户 & 资料
// ============================================================

// 用户 & 资料 —— 严格对齐后端 MyProfileView
data class UserInfo(
    @Json(name = "userId") val userId: Long = 1,
    /** 后端字段是 nickname！displayName 是兼容别名 */
    @Json(name = "nickname") val nickname: String = "",
    @Json(name = "avatar") val avatar: FileRef? = null,
    @Json(name = "birthDate") val birthDate: String? = null,
    @Json(name = "gender") val gender: String? = null,
    @Json(name = "region") val region: RegionView? = null,
    @Json(name = "email") val email: String? = null,
    @Json(name = "bio") val bio: String? = null,
    @Json(name = "interestTags") val interestTags: List<String>? = null,
    @Json(name = "profileCompleted") val profileCompleted: Boolean = false
) {
    /** 兼容旧代码的别名 */
    val displayName: String get() = nickname.ifBlank { "用户$userId" }
    /** 昵称首字占位 */
    fun avatarInitial(): String = nickname.take(1).ifBlank { "E" }
}

/** 后端 RegionView —— 嵌套省市区 */
data class RegionView(
    @Json(name = "provinceCode") val provinceCode: String? = null,
    @Json(name = "provinceName") val provinceName: String? = null,
    @Json(name = "cityCode") val cityCode: String? = null,
    @Json(name = "cityName") val cityName: String? = null,
    @Json(name = "districtCode") val districtCode: String? = null,
    @Json(name = "districtName") val districtName: String? = null
)

// ============================================================
// 文件/资源引用（后端 cover/media/avatar 都用这个结构）
// ============================================================

data class FileRef(
    @Json(name = "fileId") val fileId: Long? = null,
    @Json(name = "url") val url: String? = null,
    @Json(name = "purpose") val purpose: String? = null,
    @Json(name = "contentType") val contentType: String? = null,
    @Json(name = "sizeBytes") val sizeBytes: Long? = null
) {
    /** 有时 url 是相对路径，需要补 base */
    fun resolvedUrl(base: String? = null): String? {
        val raw = url ?: return null
        if (raw.startsWith("http")) return raw
        val b = base ?: return raw
        return b.removeSuffix("/") + raw
    }
}

// ============================================================
// 活动 —— 核心模型
// ============================================================

data class ActivityItem(
    @Json(name = "activityId") val activityId: Long,
    @Json(name = "title") val title: String,
    @Json(name = "categoryCode") val categoryCode: String? = null,
    @Json(name = "cover") val cover: FileRef? = null,
    @Json(name = "owner") val owner: OwnerRef? = null,
    @Json(name = "startsAt") val startsAt: String? = null,
    @Json(name = "endsAt") val endsAt: String? = null,
    @Json(name = "participantCount") val participantCount: Int = 0,
    @Json(name = "capacity") val capacity: Int = 0,
    @Json(name = "registrationStatus") val registrationStatus: Boolean = false,
    @Json(name = "placeName") val placeName: String? = null,
    @Json(name = "addressDetail") val addressDetail: String? = null,
    @Json(name = "feeType") val feeType: String? = null,
    @Json(name = "regionCode") val regionCode: String? = null,
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "media") val media: List<FileRef>? = null,
    @Json(name = "organizer") val organizer: OrganizerInfo? = null,
    @Json(name = "favoriteStatus") val favoriteStatus: Boolean? = false
) {
    val feeText: String get() = when (feeType) {
        "FREE" -> "免费"
        "PAID" -> "收费"
        else -> feeType ?: "免费"
    }
    val statusText: String get() = if (registrationStatus) "已报名" else "可报名"
}

data class OwnerRef(
    @Json(name = "ownerId") val ownerId: Long,
    @Json(name = "displayName") val displayName: String,
    @Json(name = "avatar") val avatar: FileRef? = null
)

data class OrganizerInfo(
    @Json(name = "organizerId") val organizerId: Long,
    @Json(name = "displayName") val displayName: String,
    @Json(name = "avatar") val avatar: FileRef? = null,
    @Json(name = "followedByMe") val followedByMe: Boolean? = false
)

// 活动列表分页包装
data class ActivityPage(
    @Json(name = "items") val items: List<ActivityItem> = emptyList(),
    @Json(name = "nextCursor") val nextCursor: String? = null,
    @Json(name = "hasMore") val hasMore: Boolean = false
)

// 通用分页包装——后端所有列表接口都返回这个结构 {items, nextCursor, hasMore}
data class Page<T>(
    @Json(name = "items") val items: List<T> = emptyList(),
    @Json(name = "nextCursor") val nextCursor: String? = null,
    @Json(name = "hasMore") val hasMore: Boolean = false
)

// ============================================================
// 活动报名 / 收藏 / 评论
// ============================================================

data class ParticipationItem(
    @Json(name = "participationId") val participationId: Long,
    @Json(name = "activity") val activity: ActivityItem? = null
)

data class CommentItem(
    @Json(name = "id") val id: Long,
    @Json(name = "authorName") val authorName: String,
    @Json(name = "content") val content: String,
    @Json(name = "createdAt") val createdAt: String? = null
)

// ============================================================
// 帖子 / 动态
// ============================================================

data class PostItem(
    @Json(name = "postId") val postId: Long,
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String,
    @Json(name = "author") val author: PostAuthor? = null,
    @Json(name = "publishedAt") val publishedAt: String? = null,
    @Json(name = "activity") val activity: ActivityItem? = null,
    @Json(name = "media") val media: List<FileRef>? = null,
    @Json(name = "likedByMe") val likedByMe: Boolean? = false,
    @Json(name = "likeCount") val likeCount: Int? = 0
)

data class PostAuthor(
    @Json(name = "authorId") val authorId: Long,
    @Json(name = "displayName") val displayName: String,
    @Json(name = "avatar") val avatar: FileRef? = null
)

// ============================================================
// 聊天 —— 会话 + 消息
// ============================================================

/**
 * ChatConversation — 严格对齐后端 ChatConversation VO。
 * 后端字段：id, userAId, userBId, userAUnreadCount, userBUnreadCount,
 *          lastMessagePreview, lastMessageType, lastMessageAt, ...
 */
data class ChatConversation(
    @Json(name = "id") val id: Long,
    @Json(name = "userAId") val userAId: Long,
    @Json(name = "userBId") val userBId: Long,
    @Json(name = "userAUnreadCount") val userAUnreadCount: Int = 0,
    @Json(name = "userBUnreadCount") val userBUnreadCount: Int = 0,
    @Json(name = "lastMessagePreview") val lastMessagePreview: String? = null,
    @Json(name = "lastMessageType") val lastMessageType: Int = 1,
    @Json(name = "lastMessageAt") val lastMessageAt: String? = null
) {
    /** 对方 userId（哪个不是当前用户就是对方） */
    val peerUserId: Long get() = if (userAId == SessionHolder.userId) userBId else userAId

    /** 当前用户对应的未读数 */
    val unreadCount: Int get() =
        if (userAId == SessionHolder.userId) userAUnreadCount else userBUnreadCount

    /** 兜底显示 "用户{userId}" */
    val displayPeerName: String get() = "用户$peerUserId"

    /** 兼容旧代码的别名 */
    val conversationId: Long get() = id
    val peerName: String? = null
    val peerAvatar: FileRef? = null
    val lastMessage: String? get() = lastMessagePreview
}

data class ChatMessage(
    @Json(name = "id") val id: Long,
    @Json(name = "conversationId") val conversationId: Long,
    @Json(name = "senderUserId") val senderUserId: Long,
    @Json(name = "content") val content: String? = null,
    /** 1 文本 / 2 图片 / 3 语音 */
    @Json(name = "messageType") val messageType: Int = 1,
    @Json(name = "fileId") val fileId: Long? = null,
    @Json(name = "voiceFileId") val voiceFileId: Long? = null,
    @Json(name = "voiceDurationSeconds") val voiceDurationSeconds: Int? = null,
    @Json(name = "sentAt") val sentAt: String? = null
) {
    val createdAt: String? get() = sentAt
    val isMine: Boolean get() = senderUserId == SessionHolder.userId
    val isText: Boolean get() = messageType == 1
    val isImage: Boolean get() = messageType == 2
    val isVoice: Boolean get() = messageType == 3
}

data class ChatMessagePage(
    @Json(name = "items") val items: List<ChatMessage> = emptyList(),
    @Json(name = "nextCursor") val nextCursor: String? = null,
    @Json(name = "hasMore") val hasMore: Boolean = false
)

// ============================================================
// DTO：请求体
// ============================================================

data class CommentRequest(
    @Json(name = "content") val content: String
)

data class CreatePostRequest(
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String,
    @Json(name = "activityId") val activityId: Long? = null
)

data class SendMessageRequest(
    @Json(name = "content") val content: String? = null,
    /** 1 文本 / 2 图片 / 3 语音 */
    @Json(name = "messageType") val messageType: Int = 1,
    @Json(name = "fileId") val fileId: Long? = null,
    @Json(name = "voiceFileId") val voiceFileId: Long? = null,
    @Json(name = "voiceDurationSeconds") val voiceDurationSeconds: Int? = null
)

/**
 * 更新资料请求 —— 严格对齐后端 UpdateProfileRequest
 * birthDate/gender/provinceCode/cityCode/districtCode 都是 @NotNull
 * 前端必须给默认值（深圳福田 MALE 1970-01-01）
 */
data class UpdateProfileRequest(
    @Json(name = "nickname") val nickname: String? = null,
    @Json(name = "birthDate") val birthDate: String = "1970-01-01",
    @Json(name = "gender") val gender: String = "MALE",
    @Json(name = "provinceCode") val provinceCode: String = "440000",
    @Json(name = "cityCode") val cityCode: String = "440300",
    @Json(name = "districtCode") val districtCode: String = "440304",
    @Json(name = "email") val email: String? = null,
    @Json(name = "bio") val bio: String? = null
)

/**
 * 好友关系 —— 对齐后端 UserFollowEntity
 * 后端返回的不是 FriendUser 而是 UserFollowEntity
 */
data class FriendUser(
    @Json(name = "id") val id: Long? = null,
    @Json(name = "followedId") val followedId: Long? = null,
    @Json(name = "followerId") val followerId: Long? = null,
    @Json(name = "status") val status: Int? = null
) {
    /** 后端没有 displayName，前端兜底显示 */
    val displayName: String get() = followedId?.let { "用户$it" } ?: "未知用户"
    /** 哪个不是我，就是对方 */
    val friendId: Long get() = if (followerId == SessionHolder.userId) followedId ?: 0 else followerId ?: 0
}
