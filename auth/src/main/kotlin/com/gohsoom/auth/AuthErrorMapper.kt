package com.gohsoom.auth

/**
 * Firebase Auth 에러를 사용자 친화적 메시지로 변환
 *
 * 사용법:
 * ```
 * // 기본 한국어 메시지
 * val message = AuthErrorMapper.getMessage(exception)
 *
 * // 커스텀 매핑
 * val mapper = AuthErrorMapper(
 *     mapOf(
 *         "EMAIL_EXISTS" to "This email is already in use",
 *         "WEAK_PASSWORD" to "Password too weak"
 *     )
 * )
 * val message = mapper.map(exception)
 * ```
 */
class AuthErrorMapper(
    private val customMessages: Map<String, String> = emptyMap()
) {
    fun map(error: Throwable): String {
        val message = error.message ?: return defaultMessage

        // 커스텀 매핑 우선
        for ((key, value) in customMessages) {
            if (message.contains(key, ignoreCase = true)) return value
        }

        // 기본 매핑
        return DEFAULT_MESSAGES.entries
            .firstOrNull { message.contains(it.key, ignoreCase = true) }
            ?.value ?: message
    }

    companion object {
        private const val defaultMessage = "알 수 없는 오류가 발생했습니다"

        private val DEFAULT_MESSAGES = mapOf(
            "EMAIL_EXISTS" to "이미 사용 중인 이메일입니다",
            "email-already-in-use" to "이미 사용 중인 이메일입니다",
            "WEAK_PASSWORD" to "비밀번호는 6자 이상이어야 합니다",
            "weak-password" to "비밀번호는 6자 이상이어야 합니다",
            "INVALID_EMAIL" to "유효하지 않은 이메일 형식입니다",
            "invalid-email" to "유효하지 않은 이메일 형식입니다",
            "EMAIL_NOT_FOUND" to "등록되지 않은 이메일입니다",
            "user-not-found" to "등록되지 않은 이메일입니다",
            "INVALID_PASSWORD" to "이메일 또는 비밀번호가 올바르지 않습니다",
            "INVALID_LOGIN_CREDENTIALS" to "이메일 또는 비밀번호가 올바르지 않습니다",
            "wrong-password" to "이메일 또는 비밀번호가 올바르지 않습니다",
            "USER_DISABLED" to "비활성화된 계정입니다",
            "user-disabled" to "비활성화된 계정입니다",
            "TOO_MANY_ATTEMPTS" to "너무 많이 시도했습니다. 잠시 후 다시 시도하세요",
            "too-many-requests" to "너무 많이 시도했습니다. 잠시 후 다시 시도하세요",
            "network-request-failed" to "네트워크 연결을 확인해주세요"
        )

        /**
         * 기본 매핑으로 바로 사용
         */
        fun getMessage(error: Throwable): String = AuthErrorMapper().map(error)
    }
}
