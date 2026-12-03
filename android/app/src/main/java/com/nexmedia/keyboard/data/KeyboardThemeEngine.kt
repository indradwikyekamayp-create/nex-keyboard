package com.nexmedia.keyboard.data

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable

data class KeyboardTheme(
    val id: String,
    val name: String,
    val tagline: String,
    val patternType: String,
    val bgColor: Int,
    val bgEndColor: Int,
    val glowColor1: Int,
    val glowColor2: Int,
    val toolbarBg: Int,
    val keyBg: Int,
    val keyPressed: Int,
    val keyBorder: Int,
    val specialBg: Int,
    val specialPressed: Int,
    val accent: Int,
    val accentSoft: Int,
    val textColor: Int,
    val hintColor: Int,
    val cardBg: Int,
    val inputBg: Int
)

object KeyboardThemeEngine {
    val themes: List<KeyboardTheme> = listOf(
        KeyboardTheme(
            id = "super_amoled",
            name = "Super AMOLED",
            tagline = "Hitam Pekat #000000 • Tajam & Jernih",
            patternType = "amoled",
            bgColor = Color.parseColor("#000000"),
            bgEndColor = Color.parseColor("#000000"),
            glowColor1 = Color.parseColor("#2A38BDF8"),
            glowColor2 = Color.parseColor("#220EA5E9"),
            toolbarBg = Color.parseColor("#E606080C"),
            keyBg = Color.parseColor("#CC0D1017"),
            keyPressed = Color.parseColor("#EE16263D"),
            keyBorder = Color.parseColor("#AA38BDF8"),
            specialBg = Color.parseColor("#CC080A0F"),
            specialPressed = Color.parseColor("#EE111E30"),
            accent = Color.parseColor("#38BDF8"),
            accentSoft = Color.parseColor("#0C2238"),
            textColor = Color.parseColor("#FFFFFF"),
            hintColor = Color.parseColor("#7DD3FC"),
            cardBg = Color.parseColor("#F005070B"),
            inputBg = Color.parseColor("#FF000000")
        ),
        KeyboardTheme(
            id = "astronot",
            name = "Astronot AMOLED",
            tagline = "Astronot & Planet • Hitam Pekat",
            patternType = "astronot",
            bgColor = Color.parseColor("#000000"),
            bgEndColor = Color.parseColor("#03060F"),
            glowColor1 = Color.parseColor("#4438BDF8"),
            glowColor2 = Color.parseColor("#386366F1"),
            toolbarBg = Color.parseColor("#E0070B14"),
            keyBg = Color.parseColor("#B80D1424"),
            keyPressed = Color.parseColor("#EE1D3557"),
            keyBorder = Color.parseColor("#AA60A5FA"),
            specialBg = Color.parseColor("#B8080D18"),
            specialPressed = Color.parseColor("#EE162742"),
            accent = Color.parseColor("#60A5FA"),
            accentSoft = Color.parseColor("#112240"),
            textColor = Color.parseColor("#FFFFFF"),
            hintColor = Color.parseColor("#93C5FD"),
            cardBg = Color.parseColor("#EB060A14"),
            inputBg = Color.parseColor("#D9000000")
        ),
        KeyboardTheme(
            id = "antarbintang",
            name = "Antarbintang",
            tagline = "Nebula Kosmik & Konstelasi Bintang",
            patternType = "interstellar",
            bgColor = Color.parseColor("#000000"),
            bgEndColor = Color.parseColor("#090414"),
            glowColor1 = Color.parseColor("#4D8B5CF6"),
            glowColor2 = Color.parseColor("#4006B6D4"),
            toolbarBg = Color.parseColor("#E0090612"),
            keyBg = Color.parseColor("#B8120D24"),
            keyPressed = Color.parseColor("#EE311F5E"),
            keyBorder = Color.parseColor("#AAA78BFA"),
            specialBg = Color.parseColor("#B80B0818"),
            specialPressed = Color.parseColor("#EE241645"),
            accent = Color.parseColor("#C084FC"),
            accentSoft = Color.parseColor("#241242"),
            textColor = Color.parseColor("#FFFFFF"),
            hintColor = Color.parseColor("#DDD6FE"),
            cardBg = Color.parseColor("#EB080512"),
            inputBg = Color.parseColor("#D9000000")
        ),
        KeyboardTheme(
            id = "dark_rose",
            name = "Rose Gelap",
            tagline = "Mawar Merah Gelap • Hitam AMOLED",
            patternType = "rose",
            bgColor = Color.parseColor("#000000"),
            bgEndColor = Color.parseColor("#120208"),
            glowColor1 = Color.parseColor("#55E11D48"),
            glowColor2 = Color.parseColor("#389F1239"),
            toolbarBg = Color.parseColor("#E0100308"),
            keyBg = Color.parseColor("#B81C060F"),
            keyPressed = Color.parseColor("#EE5C0F29"),
            keyBorder = Color.parseColor("#AAF43F5E"),
            specialBg = Color.parseColor("#B813040A"),
            specialPressed = Color.parseColor("#EE420A1E"),
            accent = Color.parseColor("#FB7185"),
            accentSoft = Color.parseColor("#3B0A18"),
            textColor = Color.parseColor("#FFF1F2"),
            hintColor = Color.parseColor("#FDA4AF"),
            cardBg = Color.parseColor("#EB0E0307"),
            inputBg = Color.parseColor("#D9000000")
        ),
        KeyboardTheme(
            id = "sakura_neon",
            name = "Sakura Hitam",
            tagline = "Bunga Sakura & Cahaya Neon AMOLED",
            patternType = "sakura",
            bgColor = Color.parseColor("#000000"),
            bgEndColor = Color.parseColor("#100214"),
            glowColor1 = Color.parseColor("#55EC4899"),
            glowColor2 = Color.parseColor("#38A855F7"),
            toolbarBg = Color.parseColor("#E00E0314"),
            keyBg = Color.parseColor("#B81A0724"),
            keyPressed = Color.parseColor("#EE59146E"),
            keyBorder = Color.parseColor("#AAEC4899"),
            specialBg = Color.parseColor("#B8120519"),
            specialPressed = Color.parseColor("#EE3F0E50"),
            accent = Color.parseColor("#F472B6"),
            accentSoft = Color.parseColor("#3B0B42"),
            textColor = Color.parseColor("#FDF2F8"),
            hintColor = Color.parseColor("#F9A8D4"),
            cardBg = Color.parseColor("#EB0D0312"),
            inputBg = Color.parseColor("#D9000000")
        ),
        KeyboardTheme(
            id = "bunga_lotus",
            name = "Bunga Malam",
            tagline = "Bunga Lotus & Cahaya Emas AMOLED",
            patternType = "lotus",
            bgColor = Color.parseColor("#000000"),
            bgEndColor = Color.parseColor("#0B0612"),
            glowColor1 = Color.parseColor("#44F59E0B"),
            glowColor2 = Color.parseColor("#40C084FC"),
            toolbarBg = Color.parseColor("#E00C0910"),
            keyBg = Color.parseColor("#B816111D"),
            keyPressed = Color.parseColor("#EE3D2B16"),
            keyBorder = Color.parseColor("#AAFBBF24"),
            specialBg = Color.parseColor("#B80F0B14"),
            specialPressed = Color.parseColor("#EE2E2111"),
            accent = Color.parseColor("#FBBF24"),
            accentSoft = Color.parseColor("#2B1F0B"),
            textColor = Color.parseColor("#FEFCE8"),
            hintColor = Color.parseColor("#FDE68A"),
            cardBg = Color.parseColor("#EB0B0810"),
            inputBg = Color.parseColor("#D9000000")
        ),
        KeyboardTheme(
            id = "cyber_purple",
            name = "Cyber AMOLED",
            tagline = "Grid Neon Tajam & Hitam Pekat",
            patternType = "cyber",
            bgColor = Color.parseColor("#000000"),
            bgEndColor = Color.parseColor("#070314"),
            glowColor1 = Color.parseColor("#448B5CF6"),
            glowColor2 = Color.parseColor("#3806B6D4"),
            toolbarBg = Color.parseColor("#E0080514"),
            keyBg = Color.parseColor("#B8110B26"),
            keyPressed = Color.parseColor("#EE342073"),
            keyBorder = Color.parseColor("#AA8B5CF6"),
            specialBg = Color.parseColor("#B80C071B"),
            specialPressed = Color.parseColor("#EE241652"),
            accent = Color.parseColor("#A78BFA"),
            accentSoft = Color.parseColor("#1F1245"),
            textColor = Color.parseColor("#FFFFFF"),
            hintColor = Color.parseColor("#C4B5FD"),
            cardBg = Color.parseColor("#EB070412"),
            inputBg = Color.parseColor("#D9000000")
        ),
        KeyboardTheme(
            id = "dark_luxury",
            name = "Luxury Gold",
            tagline = "Hitam Pekat & Kilau Emas 24K",
            patternType = "luxury",
            bgColor = Color.parseColor("#000000"),
            bgEndColor = Color.parseColor("#0D0A04"),
            glowColor1 = Color.parseColor("#40F59E0B"),
            glowColor2 = Color.parseColor("#2EEAB308"),
            toolbarBg = Color.parseColor("#E00A0906"),
            keyBg = Color.parseColor("#B814120D"),
            keyPressed = Color.parseColor("#EE3B3014"),
            keyBorder = Color.parseColor("#AAD97706"),
            specialBg = Color.parseColor("#B80E0C08"),
            specialPressed = Color.parseColor("#EE2B230F"),
            accent = Color.parseColor("#F59E0B"),
            accentSoft = Color.parseColor("#291E08"),
            textColor = Color.parseColor("#FEFCE8"),
            hintColor = Color.parseColor("#FCD34D"),
            cardBg = Color.parseColor("#EB090805"),
            inputBg = Color.parseColor("#D9000000")
        ),
        KeyboardTheme(
            id = "aurora_borealis",
            name = "Aurora AMOLED",
            tagline = "Gelombang Aurora & Hitam Pekat",
            patternType = "aurora",
            bgColor = Color.parseColor("#000000"),
            bgEndColor = Color.parseColor("#021210"),
            glowColor1 = Color.parseColor("#4410B981"),
            glowColor2 = Color.parseColor("#3838BDF8"),
            toolbarBg = Color.parseColor("#E0040E0D"),
            keyBg = Color.parseColor("#B8081C19"),
            keyPressed = Color.parseColor("#EE10423A"),
            keyBorder = Color.parseColor("#AA34D399"),
            specialBg = Color.parseColor("#B8051311"),
            specialPressed = Color.parseColor("#EE0B302B"),
            accent = Color.parseColor("#34D399"),
            accentSoft = Color.parseColor("#082E28"),
            textColor = Color.parseColor("#ECFDF5"),
            hintColor = Color.parseColor("#6EE7B7"),
            cardBg = Color.parseColor("#EB030C0B"),
            inputBg = Color.parseColor("#D9000000")
        ),
        KeyboardTheme(
            id = "nex_light",
            name = "White Blue Clean",
            tagline = "Putih Bersih & Biru Modern",
            patternType = "white_blue",
            bgColor = Color.parseColor("#F5F8FF"),
            bgEndColor = Color.parseColor("#E3EEFF"),
            glowColor1 = Color.parseColor("#443B82F6"),
            glowColor2 = Color.parseColor("#3306B6D4"),
            toolbarBg = Color.parseColor("#F5FFFFFF"),
            keyBg = Color.parseColor("#FFFFFFFF"),
            keyPressed = Color.parseColor("#FFDBEAFE"),
            keyBorder = Color.parseColor("#B8C7DCF7"),
            specialBg = Color.parseColor("#FFE4EEFC"),
            specialPressed = Color.parseColor("#FFC7DDFB"),
            accent = Color.parseColor("#2563EB"),
            accentSoft = Color.parseColor("#FFDBEAFE"),
            textColor = Color.parseColor("#0F172A"),
            hintColor = Color.parseColor("#3B5998"),
            cardBg = Color.parseColor("#FAFFFFFF"),
            inputBg = Color.parseColor("#FFF0F6FF")
        ),
        KeyboardTheme(
            id = "minimal_white",
            name = "Crystal Light",
            tagline = "Putih Kristal & Cahaya Pastel",
            patternType = "crystal",
            bgColor = Color.parseColor("#EEF3FB"),
            bgEndColor = Color.parseColor("#DCE7F9"),
            glowColor1 = Color.parseColor("#4460A5FA"),
            glowColor2 = Color.parseColor("#33C084FC"),
            toolbarBg = Color.parseColor("#F2FFFFFF"),
            keyBg = Color.parseColor("#FFFFFFFF"),
            keyPressed = Color.parseColor("#FFDBEAFE"),
            keyBorder = Color.parseColor("#BACBD5E1"),
            specialBg = Color.parseColor("#FFE2EAF6"),
            specialPressed = Color.parseColor("#FFBFDBFE"),
            accent = Color.parseColor("#2563EB"),
            accentSoft = Color.parseColor("#FFDBEAFE"),
            textColor = Color.parseColor("#0F172A"),
            hintColor = Color.parseColor("#475569"),
            cardBg = Color.parseColor("#FAFFFFFF"),
            inputBg = Color.parseColor("#FFF4F7FC")
        ),
        KeyboardTheme(
            id = "nex_dark",
            name = "Dark Glow",
            tagline = "Mode Gelap & Cahaya Neon Halus",
            patternType = "dark_glow",
            bgColor = Color.parseColor("#080B12"),
            bgEndColor = Color.parseColor("#111827"),
            glowColor1 = Color.parseColor("#6638BDF8"),
            glowColor2 = Color.parseColor("#55818CF8"),
            toolbarBg = Color.parseColor("#EA0E1523"),
            keyBg = Color.parseColor("#D9162033"),
            keyPressed = Color.parseColor("#FF1E3A5F"),
            keyBorder = Color.parseColor("#9938BDF8"),
            specialBg = Color.parseColor("#DE0F172A"),
            specialPressed = Color.parseColor("#FF1D4ED8"),
            accent = Color.parseColor("#38BDF8"),
            accentSoft = Color.parseColor("#2E38BDF8"),
            textColor = Color.parseColor("#F8FAFC"),
            hintColor = Color.parseColor("#93C5FD"),
            cardBg = Color.parseColor("#F00C1322"),
            inputBg = Color.parseColor("#FF090E1A")
        )
    )

    fun isLightTheme(themeId: String): Boolean =
        themeId == "nex_light" || themeId == "minimal_white"

    fun resolve(themeId: String): KeyboardTheme =
        themes.firstOrNull { it.id == themeId } ?: themes.first()

    fun cornerRadiusDp(shape: String): Float = when (shape) {
        "flat" -> 3f
        "pill" -> 18f
        "bubble" -> 26f
        else -> 9f
    }

    fun withAlpha(color: Int, pct: Int): Int {
        val baseA = Color.alpha(color) / 255f
        val alpha = ((pct.coerceIn(20, 100) / 100f) * baseA * 255).toInt().coerceIn(0, 255)
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    fun makeKeyDrawable(
        normalBg: Int,
        pressedBg: Int,
        borderColor: Int,
        radiusPx: Float,
        borderWidthPx: Int,
        patternType: String = "amoled",
        keyIndex: Int = 0,
        accentColor: Int = Color.parseColor("#38BDF8")
    ): Drawable {
        val pressed = KeyPillArtDrawable(
            fillColor = pressedBg,
            borderColor = borderColor,
            accentColor = accentColor,
            radiusPx = radiusPx,
            borderWidthPx = borderWidthPx,
            patternType = patternType,
            keyIndex = keyIndex,
            isPressed = true
        )
        val normal = KeyPillArtDrawable(
            fillColor = normalBg,
            borderColor = borderColor,
            accentColor = accentColor,
            radiusPx = radiusPx,
            borderWidthPx = borderWidthPx,
            patternType = patternType,
            keyIndex = keyIndex,
            isPressed = false
        )
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
    }

    fun makeRoundedBox(bgColor: Int, borderColor: Int, radiusPx: Float, borderWidthPx: Int = 2): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx
            setColor(bgColor)
            if (borderWidthPx > 0) setStroke(borderWidthPx, borderColor)
        }

    fun makeBackdropDrawable(theme: KeyboardTheme, radiusPx: Float = 0f): Drawable =
        ThemeBackdropDrawable(theme, radiusPx)
}

class ThemeBackdropDrawable(
    private val theme: KeyboardTheme,
    private val cornerRadiusPx: Float = 0f
) : Drawable() {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPaint1 = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPaint2 = Paint(Paint.ANTI_ALIAS_FLAG)
    private val artPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val accentArtPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val clipPath = Path()

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        val w = bounds.width().toFloat().coerceAtLeast(1f)
        val h = bounds.height().toFloat().coerceAtLeast(1f)
        val l = bounds.left.toFloat()
        val t = bounds.top.toFloat()

        bgPaint.shader = LinearGradient(
            l, t, l + w, t + h,
            theme.bgColor, theme.bgEndColor, Shader.TileMode.CLAMP
        )
        glowPaint1.shader = RadialGradient(
            l + w * 0.22f, t + h * 0.28f, w * 0.62f,
            theme.glowColor1, Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
        glowPaint2.shader = RadialGradient(
            l + w * 0.80f, t + h * 0.78f, w * 0.56f,
            theme.glowColor2, Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val w = b.width().toFloat()
        val h = b.height().toFloat()
        if (w <= 0f || h <= 0f) return

        val saveCount = canvas.save()
        if (cornerRadiusPx > 0f) {
            clipPath.reset()
            clipPath.addRoundRect(
                b.left.toFloat(), b.top.toFloat(), b.right.toFloat(), b.bottom.toFloat(),
                cornerRadiusPx, cornerRadiusPx, Path.Direction.CW
            )
            canvas.clipPath(clipPath)
        }

        canvas.drawRect(b, bgPaint)
        canvas.drawRect(b, glowPaint1)
        canvas.drawRect(b, glowPaint2)

        canvas.translate(b.left.toFloat(), b.top.toFloat())
        when (theme.patternType) {
            "astronot" -> drawAstronotArt(canvas, w, h)
            "interstellar" -> drawInterstellarArt(canvas, w, h)
            "rose" -> drawRoseArt(canvas, w, h)
            "sakura" -> drawSakuraArt(canvas, w, h)
            "lotus" -> drawLotusArt(canvas, w, h)
            "cyber" -> drawCyberArt(canvas, w, h)
            "luxury" -> drawLuxuryArt(canvas, w, h)
            "aurora" -> drawAuroraArt(canvas, w, h)
            "white_blue" -> drawWhiteBlueArt(canvas, w, h)
            "crystal" -> drawCrystalArt(canvas, w, h)
            "dark_glow" -> drawDarkGlowArt(canvas, w, h)
            else -> drawAmoledArt(canvas, w, h)
        }
        canvas.restoreToCount(saveCount)
    }

    private fun drawAmoledArt(c: Canvas, w: Float, h: Float) {
        artPaint.style = Paint.Style.STROKE
        artPaint.strokeWidth = 2f
        artPaint.color = Color.argb(90, 56, 189, 248)
        c.drawLine(w * 0.08f, h * 0.02f, w * 0.92f, h * 0.02f, artPaint)
        artPaint.color = Color.argb(55, 56, 189, 248)
        val p = Path().apply {
            moveTo(0f, h * 0.85f)
            cubicTo(w * 0.35f, h * 0.65f, w * 0.65f, h * 0.95f, w, h * 0.70f)
        }
        c.drawPath(p, artPaint)
    }

    private fun drawAstronotArt(c: Canvas, w: Float, h: Float) {
        drawStars(c, w, h, 24)
        // Saturn / Planet with ring on left
        val px = w * 0.14f
        val py = h * 0.30f
        val pr = h * 0.11f
        accentArtPaint.style = Paint.Style.FILL
        accentArtPaint.color = Color.argb(120, 59, 130, 246)
        c.drawCircle(px, py, pr, accentArtPaint)
        artPaint.style = Paint.Style.STROKE
        artPaint.strokeWidth = 2.5f
        artPaint.color = Color.argb(150, 147, 197, 253)
        c.save()
        c.translate(px, py)
        c.rotate(-22f)
        c.drawOval(RectF(-pr * 1.9f, -pr * 0.45f, pr * 1.9f, pr * 0.45f), artPaint)
        c.restore()

        // Crisp Vector Astronaut floating on right
        val ax = w * 0.82f
        val ay = h * 0.56f
        val u = h * 0.11f
        // Jetpack & Body
        accentArtPaint.style = Paint.Style.FILL
        accentArtPaint.color = Color.argb(155, 226, 232, 240)
        c.drawRoundRect(RectF(ax - u * 0.65f, ay - u * 0.1f, ax + u * 0.65f, ay + u * 1.1f), u * 0.3f, u * 0.3f, accentArtPaint)
        // Helmet
        accentArtPaint.color = Color.argb(200, 248, 250, 252)
        c.drawCircle(ax, ay - u * 0.45f, u * 0.68f, accentArtPaint)
        // Visor glow
        accentArtPaint.color = Color.argb(220, 14, 165, 233)
        c.drawOval(RectF(ax - u * 0.44f, ay - u * 0.72f, ax + u * 0.44f, ay - u * 0.18f), accentArtPaint)
        // Visor highlight
        accentArtPaint.color = Color.argb(180, 255, 255, 255)
        c.drawCircle(ax - u * 0.18f, ay - u * 0.54f, u * 0.10f, accentArtPaint)
    }

    private fun drawInterstellarArt(c: Canvas, w: Float, h: Float) {
        drawStars(c, w, h, 32)
        // Constellation lines
        artPaint.style = Paint.Style.STROKE
        artPaint.strokeWidth = 1.6f
        artPaint.color = Color.argb(105, 192, 132, 252)
        val pts = listOf(0.12f to 0.25f, 0.24f to 0.42f, 0.36f to 0.28f, 0.50f to 0.50f, 0.68f to 0.26f, 0.85f to 0.40f)
        for (i in 0 until pts.lastIndex) {
            c.drawLine(w * pts[i].first, h * pts[i].second, w * pts[i + 1].first, h * pts[i + 1].second, artPaint)
        }
        accentArtPaint.style = Paint.Style.FILL
        accentArtPaint.color = Color.argb(210, 233, 213, 255)
        pts.forEach { (x, y) -> c.drawCircle(w * x, h * y, 3.2f, accentArtPaint) }

        // Shooting warp light streak
        artPaint.strokeWidth = 3f
        artPaint.color = Color.argb(150, 34, 211, 238)
        c.drawLine(w * 0.55f, h * 0.78f, w * 0.92f, h * 0.62f, artPaint)
    }

    private fun drawRoseArt(c: Canvas, w: Float, h: Float) {
        drawRoseFlower(c, w * 0.14f, h * 0.26f, h * 0.14f)
        drawRoseFlower(c, w * 0.86f, h * 0.74f, h * 0.16f)
        artPaint.style = Paint.Style.STROKE
        artPaint.strokeWidth = 2f
        artPaint.color = Color.argb(95, 251, 113, 133)
        val p = Path().apply {
            moveTo(0f, h * 0.88f)
            cubicTo(w * 0.3f, h * 0.62f, w * 0.68f, h * 0.96f, w, h * 0.74f)
        }
        c.drawPath(p, artPaint)
    }

    private fun drawRoseFlower(c: Canvas, cx: Float, cy: Float, r: Float) {
        accentArtPaint.style = Paint.Style.FILL
        accentArtPaint.color = Color.argb(90, 225, 29, 72)
        for (i in 0 until 6) {
            c.save()
            c.translate(cx, cy)
            c.rotate(i * 60f)
            c.drawOval(-r * 0.45f, -r, r * 0.45f, 0f, accentArtPaint)
            c.restore()
        }
        accentArtPaint.color = Color.argb(130, 251, 113, 133)
        for (i in 0 until 5) {
            c.save()
            c.translate(cx, cy)
            c.rotate(i * 72f + 18f)
            c.drawOval(-r * 0.30f, -r * 0.65f, r * 0.30f, 0f, accentArtPaint)
            c.restore()
        }
        accentArtPaint.color = Color.argb(180, 255, 228, 230)
        c.drawCircle(cx, cy, r * 0.18f, accentArtPaint)
    }

    private fun drawSakuraArt(c: Canvas, w: Float, h: Float) {
        artPaint.style = Paint.Style.STROKE
        artPaint.strokeWidth = h * 0.016f
        artPaint.color = Color.argb(95, 244, 114, 182)
        val wave = Path().apply {
            moveTo(0f, h * 0.82f)
            cubicTo(w * 0.28f, h * 0.68f, w * 0.65f, h * 0.96f, w, h * 0.76f)
        }
        c.drawPath(wave, artPaint)

        drawSakuraFlower(c, w * 0.10f, h * 0.24f, h * 0.09f, 165)
        drawSakuraFlower(c, w * 0.90f, h * 0.24f, h * 0.08f, 145)
        drawSakuraFlower(c, w * 0.50f, h * 0.85f, h * 0.10f, 175)

        accentArtPaint.style = Paint.Style.FILL
        accentArtPaint.color = Color.argb(135, 249, 168, 212)
        listOf(0.28f to 0.38f, 0.74f to 0.42f, 0.18f to 0.68f, 0.82f to 0.75f).forEach { (px, py) ->
            c.save()
            c.translate(w * px, h * py)
            c.rotate(32f)
            c.drawOval(-h * 0.025f, -h * 0.012f, h * 0.025f, h * 0.012f, accentArtPaint)
            c.restore()
        }
    }

    private fun drawSakuraFlower(c: Canvas, cx: Float, cy: Float, radius: Float, alpha: Int) {
        accentArtPaint.style = Paint.Style.FILL
        accentArtPaint.color = Color.argb(alpha, 244, 114, 182)
        for (i in 0 until 5) {
            c.save()
            c.translate(cx, cy)
            c.rotate(i * 72f)
            c.drawOval(-radius * 0.34f, -radius, radius * 0.34f, -radius * 0.14f, accentArtPaint)
            c.restore()
        }
        accentArtPaint.color = Color.argb((alpha + 30).coerceAtMost(255), 253, 242, 248)
        c.drawCircle(cx, cy, radius * 0.18f, accentArtPaint)
    }

    private fun drawLotusArt(c: Canvas, w: Float, h: Float) {
        val cx = w * 0.5f
        val cy = h * 0.82f
        val r = h * 0.22f
        accentArtPaint.style = Paint.Style.FILL
        listOf(-48f, -24f, 0f, 24f, 48f).forEachIndexed { idx, deg ->
            accentArtPaint.color = if (idx == 2) Color.argb(120, 251, 191, 36) else Color.argb(95, 192, 132, 252)
            c.save()
            c.translate(cx, cy)
            c.rotate(deg)
            c.drawOval(-r * 0.28f, -r, r * 0.28f, 0f, accentArtPaint)
            c.restore()
        }
        drawStars(c, w, h, 14)
    }

    private fun drawAuroraArt(c: Canvas, w: Float, h: Float) {
        artPaint.style = Paint.Style.STROKE
        artPaint.strokeCap = Paint.Cap.ROUND
        val ribbons = listOf(
            Color.argb(85, 52, 211, 153) to 0.28f,
            Color.argb(65, 56, 189, 248) to 0.50f
        )
        ribbons.forEachIndexed { idx, (col, yFrac) ->
            artPaint.color = col
            artPaint.strokeWidth = h * (0.09f - idx * 0.02f)
            val p = Path().apply {
                moveTo(-w * 0.05f, h * yFrac)
                cubicTo(w * 0.3f, h * (yFrac - 0.18f), w * 0.7f, h * (yFrac + 0.18f), w * 1.05f, h * (yFrac - 0.06f))
            }
            c.drawPath(p, artPaint)
        }
        drawStars(c, w, h, 14)
    }

    private fun drawCyberArt(c: Canvas, w: Float, h: Float) {
        artPaint.style = Paint.Style.STROKE
        artPaint.strokeWidth = 1.4f
        artPaint.color = Color.argb(55, 167, 139, 250)
        for (i in 1..4) c.drawLine(0f, h * (i / 5f), w, h * (i / 5f), artPaint)
        for (i in 0..8) {
            val xb = w * (i / 8f)
            val xt = w * 0.5f + (xb - w * 0.5f) * 0.55f
            c.drawLine(xt, 0f, xb, h, artPaint)
        }
        artPaint.color = Color.argb(140, 34, 211, 238)
        artPaint.strokeWidth = 2.5f
        c.drawLine(0f, h * 0.22f, w, h * 0.22f, artPaint)
    }

    private fun drawLuxuryArt(c: Canvas, w: Float, h: Float) {
        artPaint.style = Paint.Style.STROKE
        artPaint.strokeWidth = 2f
        artPaint.color = Color.argb(85, 251, 191, 36)
        c.drawLine(0f, h * 0.18f, w * 0.45f, 0f, artPaint)
        c.drawLine(w * 0.55f, h, w, h * 0.72f, artPaint)
        c.drawLine(w * 0.75f, 0f, w, h * 0.35f, artPaint)
    }

    private fun drawWhiteBlueArt(c: Canvas, w: Float, h: Float) {
        accentArtPaint.style = Paint.Style.FILL
        accentArtPaint.color = Color.argb(36, 37, 99, 235)
        c.drawCircle(w * 0.14f, h * 0.18f, h * 0.24f, accentArtPaint)
        accentArtPaint.color = Color.argb(30, 14, 165, 233)
        c.drawCircle(w * 0.88f, h * 0.85f, h * 0.28f, accentArtPaint)
        artPaint.style = Paint.Style.STROKE
        artPaint.strokeWidth = 2.5f
        artPaint.color = Color.argb(60, 37, 99, 235)
        val p = Path().apply {
            moveTo(0f, h * 0.86f)
            cubicTo(w * 0.35f, h * 0.66f, w * 0.65f, h * 0.96f, w, h * 0.72f)
        }
        c.drawPath(p, artPaint)
    }

    private fun drawCrystalArt(c: Canvas, w: Float, h: Float) {
        accentArtPaint.style = Paint.Style.FILL
        accentArtPaint.color = Color.argb(50, 59, 130, 246)
        c.drawPath(Path().apply { moveTo(0f, 0f); lineTo(w * 0.45f, 0f); lineTo(0f, h * 0.65f); close() }, accentArtPaint)
        accentArtPaint.color = Color.argb(40, 168, 85, 247)
        c.drawPath(Path().apply { moveTo(w, h); lineTo(w * 0.55f, h); lineTo(w, h * 0.35f); close() }, accentArtPaint)
    }

    private fun drawDarkGlowArt(c: Canvas, w: Float, h: Float) {
        // Multi-point luminescent cahaya-cahaya bokeh & light rays
        val orbs = listOf(
            Triple(0.16f, 0.24f, Color.argb(65, 56, 189, 248)),
            Triple(0.48f, 0.52f, Color.argb(55, 99, 102, 241)),
            Triple(0.82f, 0.30f, Color.argb(65, 34, 211, 238)),
            Triple(0.28f, 0.80f, Color.argb(50, 168, 85, 247)),
            Triple(0.74f, 0.78f, Color.argb(60, 59, 130, 246))
        )
        accentArtPaint.style = Paint.Style.FILL
        orbs.forEachIndexed { idx, (xr, yr, col) ->
            val cx = w * xr
            val cy = h * yr
            val r = h * (0.28f + (idx % 2) * 0.12f)
            accentArtPaint.shader = RadialGradient(cx, cy, r, col, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            c.drawCircle(cx, cy, r, accentArtPaint)
            accentArtPaint.shader = null
            // Crisp glowing light core
            accentArtPaint.color = Color.argb(120, 224, 242, 254)
            c.drawCircle(cx, cy, 2.2f, accentArtPaint)
        }
        artPaint.style = Paint.Style.STROKE
        artPaint.strokeWidth = 2.5f
        artPaint.color = Color.argb(90, 56, 189, 248)
        c.drawLine(w * 0.08f, 3f, w * 0.92f, 3f, artPaint)
    }

    private fun drawStars(c: Canvas, w: Float, h: Float, count: Int) {
        accentArtPaint.style = Paint.Style.FILL
        for (i in 0 until count) {
            val px = ((i * 73 + 19) % 97) / 100f * w
            val py = ((i * 41 + 11) % 89) / 100f * h
            val r = (1.3f + (i % 3) * 1.0f)
            accentArtPaint.color = Color.argb(150 + (i % 4) * 25, 255, 255, 255)
            c.drawCircle(px, py, r, accentArtPaint)
        }
    }

    override fun setAlpha(alpha: Int) { bgPaint.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { bgPaint.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/**
 * Custom key pill drawable that renders per-pill theme artwork and micro-glow variations
 * directly inside every key capsule while preserving sharp letter readability.
 */
class KeyPillArtDrawable(
    private val fillColor: Int,
    private val borderColor: Int,
    private val accentColor: Int,
    private val radiusPx: Float,
    private val borderWidthPx: Int,
    private val patternType: String,
    private val keyIndex: Int,
    private val isPressed: Boolean
) : Drawable() {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val artPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val clipPath = Path()
    private val rectF = RectF()

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        rectF.set(bounds)
        val inset = borderWidthPx / 2f
        if (inset > 0f) rectF.inset(inset, inset)
        clipPath.reset()
        clipPath.addRoundRect(rectF, radiusPx, radiusPx, Path.Direction.CW)

        val h = rectF.height().coerceAtLeast(1f)
        val topHighlight = if (isPressed) accentColor else blendAlpha(fillColor, 1.15f)
        bgPaint.shader = LinearGradient(
            rectF.left, rectF.top, rectF.left, rectF.top + h,
            topHighlight, fillColor, Shader.TileMode.CLAMP
        )
    }

    override fun draw(canvas: Canvas) {
        val w = rectF.width().coerceAtLeast(1f)
        val h = rectF.height().coerceAtLeast(1f)

        canvas.drawRoundRect(rectF, radiusPx, radiusPx, bgPaint)

        val save = canvas.save()
        canvas.clipPath(clipPath)
        canvas.translate(rectF.left, rectF.top)

        val variant = keyIndex % 4
        when (patternType) {
            "astronot" -> {
                artPaint.style = Paint.Style.FILL
                artPaint.color = Color.argb(if (isPressed) 140 else 80, 147, 197, 253)
                val sx = w * (0.20f + variant * 0.20f)
                val sy = h * (0.22f + ((keyIndex / 3) % 3) * 0.26f)
                canvas.drawCircle(sx, sy, 1.6f, artPaint)
                canvas.drawCircle(w - sx * 0.8f, h * 0.78f, 1.2f, artPaint)
                if (variant == 1 || variant == 3) {
                    artPaint.style = Paint.Style.STROKE
                    artPaint.strokeWidth = 1.4f
                    artPaint.color = Color.argb(55, 96, 165, 250)
                    canvas.drawCircle(w * 0.84f, h * 0.24f, h * 0.17f, artPaint)
                }
            }
            "interstellar" -> {
                artPaint.style = Paint.Style.STROKE
                artPaint.strokeWidth = 1.3f
                artPaint.color = Color.argb(65, 192, 132, 252)
                if (variant % 2 == 0) {
                    canvas.drawLine(w * 0.14f, h * 0.22f, w * 0.48f, h * 0.40f, artPaint)
                    canvas.drawLine(w * 0.48f, h * 0.40f, w * 0.82f, h * 0.20f, artPaint)
                } else {
                    canvas.drawLine(w * 0.18f, h * 0.78f, w * 0.82f, h * 0.65f, artPaint)
                }
                artPaint.style = Paint.Style.FILL
                artPaint.color = Color.argb(115, 233, 213, 255)
                canvas.drawCircle(w * 0.20f + variant * 4f, h * 0.24f, 1.5f, artPaint)
            }
            "rose" -> {
                artPaint.style = Paint.Style.FILL
                artPaint.color = Color.argb(if (isPressed) 85 else 52, 244, 63, 94)
                val px = if (variant % 2 == 0) w * 0.85f else w * 0.15f
                val py = if (variant < 2) h * 0.22f else h * 0.78f
                canvas.drawCircle(px, py, h * 0.26f, artPaint)
                artPaint.color = Color.argb(45, 253, 164, 175)
                canvas.drawOval(RectF(px - 7f, py - 3f, px + 7f, py + 3f), artPaint)
            }
            "sakura" -> {
                artPaint.style = Paint.Style.FILL
                artPaint.color = Color.argb(62, 244, 114, 182)
                val cx = if (variant % 2 == 0) w * 0.82f else w * 0.18f
                val cy = h * 0.26f
                for (p in 0 until 5) {
                    canvas.save()
                    canvas.translate(cx, cy)
                    canvas.rotate(p * 72f + keyIndex * 18f)
                    canvas.drawOval(RectF(-2.2f, -6.5f, 2.2f, -1f), artPaint)
                    canvas.restore()
                }
                artPaint.color = Color.argb(85, 253, 242, 248)
                canvas.drawCircle(cx, cy, 1.3f, artPaint)
            }
            "lotus" -> {
                artPaint.style = Paint.Style.FILL
                artPaint.color = Color.argb(56, 251, 191, 36)
                val cx = w * (0.25f + variant * 0.16f)
                canvas.drawOval(RectF(cx - 5f, h * 0.62f, cx + 5f, h * 0.96f), artPaint)
                artPaint.color = Color.argb(90, 253, 230, 138)
                canvas.drawCircle(w * 0.82f, h * 0.22f, 1.5f, artPaint)
            }
            "cyber" -> {
                artPaint.style = Paint.Style.STROKE
                artPaint.strokeWidth = 1.6f
                artPaint.color = Color.argb(if (isPressed) 160 else 85, 34, 211, 238)
                if (variant % 2 == 0) {
                    canvas.drawLine(4f, 6f, w * 0.34f, 6f, artPaint)
                    canvas.drawLine(4f, 6f, 4f, h * 0.38f, artPaint)
                } else {
                    canvas.drawLine(w - 4f, h - 6f, w * 0.66f, h - 6f, artPaint)
                    canvas.drawLine(w - 4f, h - 6f, w - 4f, h * 0.62f, artPaint)
                }
            }
            "luxury" -> {
                artPaint.style = Paint.Style.STROKE
                artPaint.strokeWidth = 1.4f
                artPaint.color = Color.argb(72, 251, 191, 36)
                canvas.drawLine(w * (0.1f + variant * 0.12f), 0f, w * (0.42f + variant * 0.12f), h, artPaint)
            }
            "aurora" -> {
                artPaint.style = Paint.Style.FILL
                artPaint.shader = LinearGradient(
                    0f, 0f, w, h,
                    Color.argb(46, 52, 211, 153),
                    Color.argb(36, 56, 189, 248),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, artPaint)
                artPaint.shader = null
            }
            "white_blue", "crystal" -> {
                // Glossy crystal top sheen + subtle blue pill arc motif
                artPaint.style = Paint.Style.FILL
                artPaint.shader = LinearGradient(
                    0f, 0f, 0f, h * 0.45f,
                    Color.argb(145, 255, 255, 255),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h * 0.45f, artPaint)
                artPaint.shader = null
                artPaint.color = Color.argb(if (isPressed) 68 else 32, 37, 99, 235)
                val cx = if (variant % 2 == 0) w * 0.84f else w * 0.16f
                canvas.drawCircle(cx, h * 0.80f, h * 0.24f, artPaint)
            }
            "dark_glow" -> {
                // Luminescent glowing cahaya inside each pill
                val glowCols = intArrayOf(
                    Color.argb(if (isPressed) 130 else 68, 56, 189, 248),
                    Color.argb(if (isPressed) 130 else 64, 129, 140, 248),
                    Color.argb(if (isPressed) 130 else 66, 34, 211, 238),
                    Color.argb(if (isPressed) 125 else 58, 96, 165, 250)
                )
                val cx = w * (0.24f + variant * 0.18f)
                val cy = h * (if (variant % 2 == 0) 0.24f else 0.74f)
                artPaint.style = Paint.Style.FILL
                artPaint.shader = RadialGradient(cx, cy, h * 0.65f, glowCols[variant], Color.TRANSPARENT, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, artPaint)
                artPaint.shader = null
                artPaint.color = Color.argb(105, 186, 230, 253)
                canvas.drawLine(w * 0.18f, 1.5f, w * 0.82f, 1.5f, artPaint)
            }
            else -> {
                // Super AMOLED top laser accent rim
                artPaint.style = Paint.Style.STROKE
                artPaint.strokeWidth = 1.5f
                artPaint.color = Color.argb(if (isPressed) 180 else 75, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
                canvas.drawLine(w * 0.18f, 1.5f, w * 0.82f, 1.5f, artPaint)
            }
        }
        canvas.restoreToCount(save)

        if (borderWidthPx > 0) {
            strokePaint.strokeWidth = borderWidthPx.toFloat()
            strokePaint.color = if (isPressed) accentColor else borderColor
            canvas.drawRoundRect(rectF, radiusPx, radiusPx, strokePaint)
        }
    }

    private fun blendAlpha(color: Int, factor: Float): Int {
        val a = Color.alpha(color)
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.argb(a, r, g, b)
    }

    override fun setAlpha(alpha: Int) { bgPaint.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { bgPaint.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
