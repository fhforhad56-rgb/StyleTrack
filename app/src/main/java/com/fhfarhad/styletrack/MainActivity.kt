package com.fhfarhad.styletrack

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val navy = Color.rgb(22, 42, 74)
    private val blue = Color.rgb(43, 105, 190)
    private val green = Color.rgb(35, 145, 104)
    private val ink = Color.rgb(35, 43, 55)
    private val muted = Color.rgb(112, 122, 137)
    private val line = Color.rgb(226, 231, 238)
    private lateinit var body: LinearLayout
    private lateinit var pageTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showScreen("Home")
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 14, stroke: Int? = null): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != null) setStroke(dp(1), stroke)
        }
    }

    private fun text(value: String, size: Float, color: Int = ink, bold: Boolean = false): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun addGap(parent: LinearLayout, height: Int = 12) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun label(value: String): TextView = text(value, 13f, muted, true).apply {
        setPadding(0, dp(8), 0, dp(5))
    }

    private fun field(hint: String): EditText = EditText(this).apply {
        this.hint = hint
        textSize = 15f
        setSingleLine(true)
        setPadding(dp(13), 0, dp(13), 0)
        background = rounded(Color.WHITE, 10, line)
        setTextColor(ink)
        layoutParams = LinearLayout.LayoutParams(-1, dp(48))
    }

    private fun button(caption: String, color: Int = blue, action: () -> Unit): Button {
        return Button(this).apply {
            text = caption
            textSize = 14f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(color, 11)
            setOnClickListener { action() }
            minHeight = dp(48)
            stateListAnimator = null
        }
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(15), dp(14), dp(15), dp(14))
        background = rounded(Color.WHITE, 14, line)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(11)
        }
    }

    private fun showScreen(screen: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(247, 249, 252))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(14))
            setBackgroundColor(Color.WHITE)
        }
        header.addView(text("StyleTrack", 23f, navy, true))
        header.addView(text("SMART INSPECTION MANAGEMENT", 10f, muted, true))
        addGap(header, 13)
        pageTitle = text(screen, 20f, ink, true)
        header.addView(pageTitle)
        root.addView(header)

        val scroll = ScrollView(this)
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(18))
        }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bottomNav(screen))
        setContentView(root)

        when (screen) {
            "Home" -> home()
            "Entry" -> entry()
            "Styles" -> styles()
            "Report" -> report()
            else -> settings()
        }
    }

    private fun bottomNav(selected: String): LinearLayout {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(4), dp(7), dp(4), dp(7))
            elevation = dp(8).toFloat()
        }
        listOf("Home", "Entry", "Styles", "Report", "Settings").forEach { item ->
            val b = TextView(this).apply {
                text = item
                textSize = 11f
                gravity = Gravity.CENTER
                setTypeface(null, if (item == selected) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(if (item == selected) blue else muted)
                setPadding(0, dp(8), 0, dp(8))
                setOnClickListener { showScreen(item) }
            }
            nav.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        return nav
    }

    private fun home() {
        val welcome = card()
        welcome.setBackgroundColor(navy)
        welcome.addView(text("Inspection Overview", 17f, Color.WHITE, true))
        addGap(welcome, 5)
        welcome.addView(text("Your daily style inspection workspace", 12f, Color.rgb(220, 230, 244)))
        body.addView(welcome)

        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        metric(row1, "Yanshan BD", "0", blue)
        metric(row1, "TPO Textile", "0", green)
        body.addView(row1)
        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        metric(row2, "Others", "0", navy)
        metric(row2, "Total Sessions", "0", muted)
        body.addView(row2)

        val quick = card()
        quick.addView(text("Quick Actions", 16f, ink, true))
        addGap(quick, 10)
        quick.addView(button("+  New Inspection") { showScreen("Entry") })
        addGap(quick, 8)
        quick.addView(button("Import Buyer Excel", green) { showScreen("Settings") })
        body.addView(quick)

        val recent = card()
        recent.addView(text("Recent Inspections", 16f, ink, true))
        addGap(recent, 8)
        recent.addView(text("No inspection records yet.", 13f, muted))
        body.addView(recent)
    }

    private fun metric(parent: LinearLayout, title: String, value: String, accent: Int) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), dp(13), dp(10), dp(13))
            background = rounded(Color.WHITE, 13, line)
        }
        box.addView(text(title, 11f, muted, true))
        addGap(box, 5)
        box.addView(text(value, 24f, accent, true))
        val lp = LinearLayout.LayoutParams(0, -2, 1f)
        lp.marginEnd = dp(7)
        lp.bottomMargin = dp(9)
        parent.addView(box, lp)
    }

    private fun entry() {
        val c = card()
        c.addView(text("New Inspection", 17f, ink, true))
        c.addView(label("STYLE NUMBER"))
        val style = field("Enter or search Style No.")
        c.addView(style)
        c.addView(label("BUYING HOUSE"))
        val buyer = Spinner(this)
        buyer.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            listOf("Select buying house", "Yanshan BD", "TPO Textile", "Others"))
        c.addView(buyer)
        c.addView(label("INSPECTION TYPE"))
        c.addView(text("Automatically assigned from saved inspection history", 12f, muted))
        c.addView(label("DATE"))
        c.addView(field("DD / MM / YYYY"))
        c.addView(label("FACTORY NAME"))
        c.addView(field("Enter factory name"))
        c.addView(label("CHECK QUANTITY"))
        val check = field("Enter checked quantity")
        c.addView(check)
        c.addView(label("PASS QUANTITY"))
        val pass = field("Enter passed quantity")
        c.addView(pass)
        c.addView(label("DEFECT QUANTITY"))
        val defect = text("Will be calculated automatically", 13f, green, true)
        c.addView(defect)
        c.addView(label("DEFECT RATIO"))
        val ratio = text("—", 13f, green, true)
        c.addView(ratio)
        val calculate = button("Calculate Defects", green) {
            val a = check.text.toString().toIntOrNull()
            val b = pass.text.toString().toIntOrNull()
            if (a == null || b == null || a <= 0 || b < 0 || b > a) {
                Toast.makeText(this, "Enter valid quantities. Pass must not exceed Check.", Toast.LENGTH_LONG).show()
            } else {
                val d = a - b
                defect.text = d.toString()
                ratio.text = String.format("%.2f%%", d * 100.0 / a)
            }
        }
        c.addView(calculate)
        addGap(c, 10)
        c.addView(button("Save Entry") {
            Toast.makeText(this, "Entry screen preview: database will be added in Step 4.", Toast.LENGTH_LONG).show()
        })
        body.addView(c)
    }

    private fun styles() {
        val c = card()
        c.addView(text("Style Library", 17f, ink, true))
        addGap(c, 6)
        c.addView(text("Imported and manually added styles will appear here.", 13f, muted))
        c.addView(label("SEARCH STYLE"))
        c.addView(field("Search by Style No."))
        c.addView(button("Add Manual Style") {
            Toast.makeText(this, "Manual style creation will be connected in Step 4.", Toast.LENGTH_SHORT).show()
        })
        body.addView(c)
    }

    private fun report() {
        val c = card()
        c.addView(text("Monthly Work Summary", 17f, ink, true))
        addGap(c, 6)
        c.addView(text("Unique styles and inspection sessions will be counted separately.", 13f, muted))
        listOf("Yanshan BD — 0 unique styles", "TPO Textile — 0 unique styles",
            "Others — 0 unique styles", "Total inspection sessions — 0",
            "1st / 2nd / 3rd Time breakdown — 0").forEach {
            addGap(c, 9)
            c.addView(text(it, 13f, ink))
        }
        addGap(c, 14)
        c.addView(button("Export Monthly PDF") {
            Toast.makeText(this, "PDF export will be connected after database setup.", Toast.LENGTH_LONG).show()
        })
        body.addView(c)
    }

    private fun settings() {
        val c = card()
        c.addView(text("Settings", 17f, ink, true))
        listOf("Excel Import Center", "Backup & Restore", "Factory Management",
            "Buying House Mapping", "App Information").forEach {
            addGap(c, 10)
            c.addView(text("•  $it", 14f, ink))
        }
        addGap(c, 15)
        c.addView(button("Import Buyer Excel", green) {
            Toast.makeText(this, "Excel import will be implemented in Step 4.", Toast.LENGTH_LONG).show()
        })
        body.addView(c)
        val note = card()
        note.addView(text("StyleTrack v1.0.0", 13f, navy, true))
        note.addView(text("Smart Inspection Management", 12f, muted))
        body.addView(note)
    }
}
