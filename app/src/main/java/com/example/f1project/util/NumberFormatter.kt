package com.example.f1project.util

import java.math.BigDecimal

fun formatPoints(points: Double?): String {
    if (points == null || !points.isFinite()) return "—"
    return BigDecimal.valueOf(points).stripTrailingZeros().toPlainString().replace('.', ',')
}
