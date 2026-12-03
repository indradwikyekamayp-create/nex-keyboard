package com.nexmedia.keyboard.ime

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import kotlin.math.hypot
import kotlin.math.max

/**
 * Transparent glowing ink ribbon overlay drawn as the user swipes/coret-coret across keys.
 */
class SwipeTrailView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private data class TrailPt(val x: Float, val y: Float)

    private val points = mutableListOf<TrailPt>()
    private val path = Path()
    private var trailAlpha = 255
    private var fadeAnim: ValueAnimator? = null
    private var accentColor: Int = Color.parseColor("#38BDF8")

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = resources.displayMetrics.density * 14f
        pathEffect = CornerPathEffect(resources.displayMetrics.density * 16f)
    }

    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = resources.displayMetrics.density * 5f
        pathEffect = CornerPathEffect(resources.displayMetrics.density * 16f)
    }

    fun setAccentColor(color: Int) {
        accentColor = color
        invalidate()
    }

    fun startTrail(x: Float, y: Float) {
        fadeAnim?.cancel()
        trailAlpha = 255
        points.clear()
        points.add(TrailPt(x, y))
        rebuildPath()
        invalidate()
    }

    fun appendPoint(x: Float, y: Float) {
        val last = points.lastOrNull()
        if (last == null || hypot(x - last.x, y - last.y) >= 4f) {
            points.add(TrailPt(x, y))
            if (points.size > 90) points.removeAt(0)
            rebuildPath()
            invalidate()
        }
    }

    fun fadeOut() {
        fadeAnim?.cancel()
        if (points.isEmpty()) return
        fadeAnim = ValueAnimator.ofInt(trailAlpha, 0).apply {
            duration = 260L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                trailAlpha = it.animatedValue as Int
                invalidate()
            }
            start()
        }
    }

    fun clearImmediate() {
        fadeAnim?.cancel()
        points.clear()
        path.reset()
        invalidate()
    }

    private fun rebuildPath() {
        path.reset()
        if (points.isEmpty()) return
        path.moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val cur = points[i]
            path.quadTo(prev.x, prev.y, (prev.x + cur.x) / 2f, (prev.y + cur.y) / 2f)
        }
        val last = points.last()
        path.lineTo(last.x, last.y)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (points.size < 2 || trailAlpha <= 2) return
        val r = Color.red(accentColor)
        val g = Color.green(accentColor)
        val b = Color.blue(accentColor)
        glowPaint.color = Color.argb((trailAlpha * 0.34f).toInt().coerceIn(0, 255), r, g, b)
        corePaint.color = Color.argb((trailAlpha * 0.92f).toInt().coerceIn(0, 255),
            minOf(255, r + 60), minOf(255, g + 60), minOf(255, b + 60))
        canvas.drawPath(path, glowPaint)
        canvas.drawPath(path, corePaint)
    }
}

/**
 * Container around keysContainer that detects single-finger glide gestures ("coret-coret")
 * without interfering with normal multi-touch tapping or emoji scroll lists.
 */
class KeysStageFrame @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    var glideEnabled: Boolean = false
    var onGlideStart: ((Float, Float) -> Boolean)? = null
    var onGlideMove: ((Float, Float) -> Unit)? = null
    var onGlideEnd: ((Boolean) -> Unit)? = null

    private var downX = 0f
    private var downY = 0f
    private var downValid = false
    private var isGliding = false
    private val touchSlopPx = resources.displayMetrics.density * 22f

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val content = getChildAt(0)
        if (content != null) {
            measureChildWithMargins(content, widthMeasureSpec, 0, heightMeasureSpec, 0)
            val w = content.measuredWidth
            val h = content.measuredHeight
            for (i in 1 until childCount) {
                getChildAt(i).measure(
                    MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY)
                )
            }
            setMeasuredDimension(w, h)
        } else {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (!glideEnabled) {
            isGliding = false
            downValid = false
            return false
        }
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                isGliding = false
                downX = ev.x
                downY = ev.y
                downValid = onGlideStart?.invoke(ev.x, ev.y) == true
                return false
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                // Multi-finger fast typing: never hijack as swipe
                downValid = false
                isGliding = false
                return false
            }
            MotionEvent.ACTION_MOVE -> {
                if (downValid && ev.pointerCount == 1) {
                    val dist = hypot(ev.x - downX, ev.y - downY)
                    if (dist >= touchSlopPx) {
                        isGliding = true
                        onGlideMove?.invoke(ev.x, ev.y)
                        return true
                    }
                }
                return false
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (isGliding) {
                    onGlideEnd?.invoke(true)
                }
                isGliding = false
                downValid = false
                return false
            }
        }
        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isGliding) return super.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                onGlideMove?.invoke(event.x, event.y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isGliding = false
                downValid = false
                onGlideEnd?.invoke(event.actionMasked == MotionEvent.ACTION_UP)
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}

object SwipeLexicon {
    private val words = listOf(
        // Indonesian daily + chat
        "halo", "hai", "apa", "kabar", "kamu", "aku", "saya", "kita", "kami", "dia", "mereka",
        "lagi", "ngapain", "sedang", "mau", "bisa", "boleh", "tidak", "nggak", "gak", "iya",
        "sudah", "udah", "belum", "nanti", "sekarang", "besok", "hari", "ini", "pagi", "siang",
        "sore", "malam", "tidur", "makan", "minum", "jalan", "pulang", "kerja", "kuliah", "sekolah",
        "rumah", "kantor", "sehat", "baik", "santai", "sibuk", "maaf", "sorry", "makasih", "terima",
        "kasih", "sama", "tolong", "semangat", "sayang", "cinta", "kangen", "rindu", "cantik",
        "ganteng", "manis", "lucu", "keren", "bagus", "oke", "siap", "gas", "yuk", "ayok",
        "tunggu", "sebentar", "dimana", "kapan", "kenapa", "gimana", "banget", "sekali", "bang",
        "kak", "bro", "sis", "beb", "yang", "dan", "atau", "juga", "tapi", "kalau", "karena",
        "untuk", "dengan", "dari", "sampai", "sini", "situ", "sana", "semua", "baru", "lama",
        "cepat", "pelan", "senang", "sedih", "kesal", "marah", "goda", "canda", "serius",
        "janji", "temu", "ketemu", "chat", "telpon", "video", "foto", "kirim", "baca", "balas",
        "otw", "gws", "tysm", "asap", "wfh", "weekend", "libur", "liburan", "kopi", "teh",
        // English common
        "hello", "hey", "hi", "how", "are", "you", "good", "morning", "night", "afternoon",
        "thanks", "thank", "please", "sorry", "yes", "yeah", "nope", "okay", "sure", "fine",
        "great", "awesome", "nice", "cool", "love", "miss", "like", "want", "need", "have",
        "what", "when", "where", "why", "who", "doing", "today", "tomorrow", "tonight", "later",
        "now", "soon", "wait", "home", "work", "busy", "free", "sleep", "eat", "coffee",
        "happy", "sad", "tired", "ready", "come", "going", "here", "there", "with", "for",
        "from", "about", "really", "very", "much", "more", "always", "never", "maybe"
    )

    fun resolveWord(rawTrail: String, extraWords: List<String> = emptyList()): String {
        val clean = rawTrail.lowercase().replace(Regex("[^a-z]"), "")
        if (clean.length <= 1) return clean
        val first = clean.first()
        val last = clean.last()
        val allPool = (extraWords.map { it.lowercase().replace(Regex("[^a-z]"), "") } + words)
            .filter { it.length >= 2 }
            .distinct()

        // Exact match first
        allPool.firstOrNull { it == clean }?.let { return it }

        var bestWord: String? = null
        var bestScore = -1
        for (candidate in allPool) {
            if (candidate.first() != first || candidate.last() != last) continue
            if (isSubsequence(candidate, clean)) {
                val lenPenalty = kotlin.math.abs(candidate.length - clean.length)
                val score = 100 - lenPenalty * 4 + candidate.length * 3
                if (score > bestScore) {
                    bestScore = score
                    bestWord = candidate
                }
            }
        }
        if (bestWord != null) return bestWord

        // Looser fallback: starts with same letter & most chars match in order
        for (candidate in allPool) {
            if (candidate.first() != first) continue
            if (isSubsequence(candidate, clean)) {
                val score = 60 - kotlin.math.abs(candidate.length - clean.length) * 5 + candidate.length * 2
                if (score > bestScore) {
                    bestScore = score
                    bestWord = candidate
                }
            }
        }
        return bestWord ?: clean
    }

    private fun isSubsequence(needle: String, haystack: String): Boolean {
        var ni = 0
        var hi = 0
        while (ni < needle.length && hi < haystack.length) {
            if (needle[ni] == haystack[hi]) ni++
            hi++
        }
        return ni == needle.length
    }
}

data class KeyHitTarget(
    val key: KeySpec,
    val view: View,
    val rectInContainer: Rect
) {
    fun contains(x: Int, y: Int): Boolean = rectInContainer.contains(x, max(rectInContainer.top, y))
}
