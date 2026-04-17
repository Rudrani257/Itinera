package com.example.itinera.domain

import com.example.itinera.data.TimelineStop
import kotlin.math.max

/**
 * Lightweight contextual-bandit / Q-learning simulation for itinerary tuning.
 * We keep per-category weights and update them from interactions like skip,
 * rating, and longer dwell time.
 */
class RlRecommendationEngine(
    private val learningRate: Float = 0.18f,
    private val discountFactor: Float = 0.82f,
    seedCategories: List<String> = emptyList()
) {
    private val qValues: MutableMap<String, Float> = mutableMapOf()

    init {
        seedCategories.forEach { category -> qValues.putIfAbsent(category, 0.5f) }
    }

    fun qValueFor(category: String): Float = qValues.getOrPut(category) { 0.5f }

    fun applyReward(category: String, reward: Float) {
        val current = qValueFor(category)
        val maxFuture = qValues.values.maxOrNull() ?: 0.5f
        val updated = current + learningRate * (reward + discountFactor * maxFuture - current)
        qValues[category] = max(0f, updated)
    }

    fun rewardForSkip() = -0.45f
    fun rewardForLike() = 0.95f
    fun rewardForLongStay() = 0.70f
    fun rewardForLowRating() = -0.35f
    fun rewardForHighRating() = 0.85f

    fun rankStops(stops: List<TimelineStop>): List<TimelineStop> {
        val sorted = stops.sortedByDescending { qValueFor(it.category) }
        return sorted.map { it.copy(qScore = qValueFor(it.category)) }
    }

    fun summary(): Pair<String, String> {
        val top = qValues.maxByOrNull { it.value }?.key ?: "Balanced"
        val exploration = qValues.values.average().coerceIn(0.0, 1.0)
        return top to "${(exploration * 100).toInt()}%"
    }
}
