package com.streamflow.analytics.domain

/**
 * Контракт для трекінгу. Живе в domain шарі, але це НЕ UseCase.
 *
 * Чому інтерфейс, а не клас:
 *  - ViewModel і справжні UseCase-и залежать від цього контракту
 *  - Реалізація (AnalyticsTrackerImpl) живе в data шарі
 *  - В тестах підставляємо fake без жодних моків
 *
 * Чому не UseCase:
 *  - UseCase моделює бізнес-сценарій ("купити підписку", "знайти відео")
 *  - Аналітика — це cross-cutting concern, як логування
 *  - Заводити TrackEventUseCase, GetSessionUseCase, IdentifyUserUseCase —
 *    це інфляція UseCase-ів і ритуальне програмування
 *
 * За шар відповідальності тут — domain, тому що:
 *  - AnalyticsEvent — це частина domain мови (доменна модель того, що
 *    відбувається в застосунку)
 *  - Не хочемо щоб presentation шар знав про data деталі
 */
interface Analytics {
    /** Викликається з ViewModel або справжнього UseCase. Не блокує. */
    fun track(event: AnalyticsEvent, extras: Map<String, Any?> = emptyMap())

    /** Коли користувач залогінився або вийшов. */
    suspend fun identify(userId: String?)

    /** Викликається на app background або перед logout. */
    suspend fun flush()
}
