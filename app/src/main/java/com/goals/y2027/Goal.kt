package com.goals.y2027

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Goal(
    var id: Long,
    var title: String,
    var current: Double,
    var target: Double,
    var unit: String,
    var step: Double,
    var colorIdx: Int,
) {
    /** Phần trăm hoàn thành = đã hoàn thành / mục tiêu (0..100) */
    val percent: Double
        get() = if (target <= 0.0) 0.0 else (current / target * 100.0).coerceIn(0.0, 100.0)
}

object Store {
    private fun sp(c: Context) = c.getSharedPreferences("goals", Context.MODE_PRIVATE)

    private fun defaults(): MutableList<Goal> = mutableListOf(
        Goal(1, "Gia đình và sức khỏe vẫn tốt", 0.0, 1.0, "", 1.0, 0),
        Goal(2, "Có được 40 triệu đầu tiên", 0.0, 40.0, "triệu", 1.0, 1),
        Goal(3, "Tập gym đủ 150 buổi", 0.0, 150.0, "buổi", 1.0, 2),
        Goal(4, "GPA HK 262 đạt 4.0 và HK 271 đạt 3.8 trở lên", 0.0, 2.0, "kỳ", 1.0, 3),
        Goal(5, "Có được bằng lái xe hạng A", 0.0, 1.0, "", 1.0, 4),
        Goal(6, "Có bằng TOEIC 850+", 0.0, 850.0, "điểm", 10.0, 5),
        Goal(7, "Duy trì học tiếng Trung đủ 3 tháng", 0.0, 3.0, "tháng", 1.0, 6),
    )

    fun load(c: Context): MutableList<Goal> {
        val raw = sp(c).getString("data", null) ?: return defaults().also { save(c, it) }
        val out = mutableListOf<Goal>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(
                    Goal(
                        o.getLong("id"), o.getString("title"), o.getDouble("current"),
                        o.getDouble("target"), o.getString("unit"), o.getDouble("step"),
                        o.getInt("color"),
                    )
                )
            }
        } catch (e: Exception) {
            return defaults()
        }
        return out
    }

    fun save(c: Context, list: List<Goal>) {
        val arr = JSONArray()
        for (g in list) {
            arr.put(
                JSONObject().put("id", g.id).put("title", g.title).put("current", g.current)
                    .put("target", g.target).put("unit", g.unit).put("step", g.step)
                    .put("color", g.colorIdx)
            )
        }
        sp(c).edit().putString("data", arr.toString()).apply()
    }
}
