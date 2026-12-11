package com.example.worldclocks

import android.app.Activity
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

class MainActivity : Activity() {

    private val clockCount = 6
    private lateinit var prefs: SharedPreferences

    private val clocks = arrayOfNulls<AnalogClockView>(clockCount)
    private val digitalLabels = arrayOfNulls<TextView>(clockCount)
    private val dateLabels = arrayOfNulls<TextView>(clockCount)

    private val handler = Handler(Looper.getMainLooper())
    private val digitalTicker = object : Runnable {
        override fun run() {
            updateDigitalLabels()
            handler.postDelayed(this, 1000 - System.currentTimeMillis() % 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("world_clocks", MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true // keep content clear of status/navigation bars
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }

        root.addView(TextView(this).apply {
            text = getString(R.string.app_name)
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(8))
        })

        // 3 rows × 2 columns = 6 clocks
        for (row in 0 until 3) {
            val rowLayout = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (col in 0 until 2) {
                val index = row * 2 + col
                val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                lp.setMargins(dp(4), dp(4), dp(4), dp(4))
                rowLayout.addView(makeClockCell(index), lp)
            }
            root.addView(rowLayout, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        }

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        handler.post(digitalTicker)
    }

    override fun onPause() {
        handler.removeCallbacks(digitalTicker)
        super.onPause()
    }

    private fun makeClockCell(index: Int): View {
        val cell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(6), dp(4), dp(6), dp(6))
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.parseColor("#1A2633"))
            }
        }

        // Country picker (drop-down list)
        val names = Countries.list.map { it.name }
        val spinner = Spinner(this)
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, names) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.setTextColor(Color.WHITE)
                v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                v.typeface = Typeface.DEFAULT_BOLD
                v.isSingleLine = true
                return v
            }
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val saved = prefs.getString("clock_$index", Countries.defaults[index])
        spinner.setSelection(names.indexOf(saved).coerceAtLeast(0))

        val clock = AnalogClockView(this)
        val digital = TextView(this).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
        }
        val date = TextView(this).apply {
            setTextColor(Color.parseColor("#90A4AE"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            gravity = Gravity.CENTER
        }

        clocks[index] = clock
        digitalLabels[index] = digital
        dateLabels[index] = date

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val place = Countries.list[position]
                clock.timeZone = TimeZone.getTimeZone(place.zoneId)
                prefs.edit().putString("clock_$index", place.name).apply()
                updateDigitalLabels()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        cell.addView(spinner, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        cell.addView(clock, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        cell.addView(digital)
        cell.addView(date)
        return cell
    }

    private fun updateDigitalLabels() {
        val now = Date()
        for (i in 0 until clockCount) {
            val tz = clocks[i]?.timeZone ?: continue
            val timeFmt = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).apply { timeZone = tz }
            val dateFmt = SimpleDateFormat("EEE d MMM", Locale.getDefault()).apply { timeZone = tz }
            digitalLabels[i]?.text = timeFmt.format(now)
            dateLabels[i]?.text = "${dateFmt.format(now)} · ${utcOffset(tz, now)}"
        }
    }

    private fun utcOffset(tz: TimeZone, now: Date): String {
        val totalMin = tz.getOffset(now.time) / 60000
        val sign = if (totalMin >= 0) "+" else "-"
        val h = abs(totalMin) / 60
        val m = abs(totalMin) % 60
        return if (m == 0) "UTC$sign$h" else "UTC$sign$h:" + String.format(Locale.US, "%02d", m)
    }

    private fun dp(v: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()
}
