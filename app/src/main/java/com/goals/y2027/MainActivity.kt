package com.goals.y2027

import android.app.Activity
import android.app.AlertDialog
import android.content.res.Configuration
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private var dark = false
    private lateinit var goals: MutableList<Goal>
    private lateinit var content: LinearLayout

    private val bg get() = if (dark) 0xFF101114.toInt() else 0xFFF4F5F9.toInt()
    private val surface get() = if (dark) 0xFF1C1E24.toInt() else 0xFFFFFFFF.toInt()
    private val text get() = if (dark) 0xFFECEDEF.toInt() else 0xFF16181D.toInt()
    private val sub get() = if (dark) 0xFF9AA0A9.toInt() else 0xFF626976.toInt()
    private val track get() = if (dark) 0xFF2B2E36.toInt() else 0xFFE3E6EE.toInt()
    private val accent get() = if (dark) 0xFF81C995.toInt() else 0xFF16A34A.toInt()

    private val lightColors = longArrayOf(
        0xFF1E88E5, 0xFFE53935, 0xFF8E24AA, 0xFFF4511E, 0xFF00897B, 0xFFF9A825, 0xFF558B2F, 0xFF6D4C41,
    )
    private val darkColors = longArrayOf(
        0xFF64B5F6, 0xFFFF8A80, 0xFFCE93D8, 0xFFFFAB91, 0xFF4DB6AC, 0xFFFFD54F, 0xFFAED581, 0xFFBCAAA4,
    )

    private fun goalColor(i: Int): Int =
        (if (dark) darkColors else lightColors)[i % lightColors.size].toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        goals = Store.load(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(12))
        }
        root.addView(ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f)
            isVerticalScrollBarEnabled = false
            addView(content)
        })
        root.addView(TextView(this).apply {
            this.text = "＋  Thêm mục tiêu"
            textSize = 16f
            gravity = Gravity.CENTER
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(if (dark) 0xFF101114.toInt() else 0xFFFFFFFF.toInt())
            background = rounded(accent, 16)
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(52)).apply {
                setMargins(dp(16), dp(4), dp(16), dp(16))
            }
            setOnClickListener { showEditor(null) }
        })
        setContentView(root)
        render()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, r: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(r).toFloat()
    }

    private fun tv(t: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        this.text = t
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun fmt(d: Double): String =
        if (d % 1.0 == 0.0) d.toLong().toString() else "%.1f".format(d)

    private fun bar(percent: Double, color: Int, heightDp: Int): View {
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = rounded(track, heightDp)
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(heightDp))
            weightSum = 100f
        }
        wrap.addView(View(this).apply {
            background = rounded(color, heightDp)
            layoutParams = LinearLayout.LayoutParams(0, MATCH_PARENT, percent.toFloat())
        })
        return wrap
    }

    private fun render() {
        content.removeAllViews()

        // Tổng quan
        val overall = if (goals.isEmpty()) 0.0 else goals.sumOf { it.percent } / goals.size
        val done = goals.count { it.percent >= 100.0 }
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(surface, 20)
            setPadding(dp(18), dp(16), dp(18), dp(18))
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { bottomMargin = dp(14) }
        }
        head.addView(tv("Mục tiêu 2027", 24f, text, true))
        head.addView(tv("Đã hoàn thành $done/${goals.size} mục tiêu", 13f, sub).apply {
            setPadding(0, dp(2), 0, dp(12))
        })
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        row.addView(LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
            addView(bar(overall, accent, 12))
        })
        row.addView(tv("${overall.toInt()}%", 18f, accent, true).apply { setPadding(dp(12), 0, 0, 0) })
        head.addView(row)
        content.addView(head)

        if (goals.isEmpty()) {
            content.addView(tv("Chưa có mục tiêu nào. Bấm “Thêm mục tiêu” bên dưới.", 14f, sub))
        }
        goals.forEach { content.addView(card(it)) }
    }

    private fun card(g: Goal): View {
        val color = goalColor(g.colorIdx)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(surface, 18)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { bottomMargin = dp(10) }
            setOnClickListener { showEditor(g) }
        }
        val done = g.percent >= 100.0
        card.addView(tv((if (done) "✅ " else "") + g.title, 16f, text, true))

        val nums = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }
        val unit = if (g.unit.isBlank()) "" else " ${g.unit}"
        nums.addView(tv("${fmt(g.current)} / ${fmt(g.target)}$unit", 14f, sub).apply {
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
        })
        nums.addView(tv("${g.percent.toInt()}%", 20f, color, true))
        card.addView(nums)
        card.addView(bar(g.percent, color, 10))

        val btns = LinearLayout(this).apply {
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        btns.addView(tv("Sửa", 13f, sub).apply {
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
        })
        btns.addView(stepButton("−", color) { change(g, -g.step) })
        btns.addView(stepButton("+", color) { change(g, g.step) })
        card.addView(btns)
        return card
    }

    private fun stepButton(label: String, color: Int, onClick: () -> Unit) = TextView(this).apply {
        this.text = label
        textSize = 22f
        gravity = Gravity.CENTER
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(color)
        background = rounded(track, 12)
        layoutParams = LinearLayout.LayoutParams(dp(56), dp(40)).apply { leftMargin = dp(8) }
        setOnClickListener { onClick() }
    }

    private fun change(g: Goal, delta: Double) {
        g.current = (g.current + delta).coerceAtLeast(0.0)
        Store.save(this, goals)
        render()
    }

    private fun field(hint: String, value: String, number: Boolean): EditText = EditText(this).apply {
        this.hint = hint
        setText(value)
        inputType = if (number) InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
    }

    private fun label(t: String) = tv(t, 12f, sub).apply { setPadding(0, dp(10), 0, 0) }

    private fun showEditor(g: Goal?) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(8), dp(22), 0)
        }
        val fTitle = field("Tên mục tiêu", g?.title ?: "", false)
        val fCur = field("Đã hoàn thành", fmt(g?.current ?: 0.0), true)
        val fTar = field("Mục tiêu", fmt(g?.target ?: 1.0), true)
        val fUnit = field("Đơn vị (buổi, triệu, điểm…) – có thể để trống", g?.unit ?: "", false)
        val fStep = field("Mỗi lần bấm +/−", fmt(g?.step ?: 1.0), true)
        box.addView(label("Tên mục tiêu")); box.addView(fTitle)
        box.addView(label("Đã hoàn thành")); box.addView(fCur)
        box.addView(label("Mục tiêu (con số cần đạt)")); box.addView(fTar)
        box.addView(label("Đơn vị")); box.addView(fUnit)
        box.addView(label("Bước tăng/giảm của nút +/−")); box.addView(fStep)

        val b = AlertDialog.Builder(this)
            .setTitle(if (g == null) "Thêm mục tiêu" else "Sửa mục tiêu")
            .setView(ScrollView(this).apply { addView(box) })
            .setPositiveButton("Lưu", null)
            .setNegativeButton("Hủy", null)
        if (g != null) b.setNeutralButton("Xóa") { _, _ -> confirmDelete(g) }
        val dlg = b.create()
        dlg.show()
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val title = fTitle.text.toString().trim()
            val cur = fCur.text.toString().replace(',', '.').toDoubleOrNull()
            val tar = fTar.text.toString().replace(',', '.').toDoubleOrNull()
            val step = fStep.text.toString().replace(',', '.').toDoubleOrNull() ?: 1.0
            if (title.isEmpty() || cur == null || tar == null || tar <= 0.0 || step <= 0.0) {
                Toast.makeText(this, "Nhập tên, số đã làm và mục tiêu (> 0)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val unit = fUnit.text.toString().trim()
            if (g == null) {
                goals.add(Goal(System.currentTimeMillis(), title, cur, tar, unit, step, goals.size))
            } else {
                g.title = title; g.current = cur; g.target = tar; g.unit = unit; g.step = step
            }
            Store.save(this, goals)
            render()
            dlg.dismiss()
        }
    }

    private fun confirmDelete(g: Goal) {
        AlertDialog.Builder(this)
            .setTitle("Xóa mục tiêu?")
            .setMessage(g.title)
            .setPositiveButton("Xóa") { _, _ ->
                goals.remove(g)
                Store.save(this, goals)
                render()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
