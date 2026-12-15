package com.cacing.worm

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(GameView(this))
    }
}

class GameView(context: Context) : View(context) {
    private val handler = Handler(Looper.getMainLooper())
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bg = Paint().apply { color = Color.parseColor("#05070F") }
    private var W = 0f; private var H = 0f
    private var worm = mutableListOf<Pair<Float, Float>>()
    private var dir = 0f; private var speed = 6f
    private var foodX = 0f; private var foodY = 0f
    private var score = 0; private var running = true; private var gameOver = false
    private var lastTouchX = 0f; private var lastTouchY = 0f

    private val runnable = object : Runnable {
        override fun run() {
            if (running) {
                if (!gameOver) update()
                invalidate()
                handler.postDelayed(this, 16)
            }
        }
    }

    init { handler.post(runnable); spawnFood() }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        W = w.toFloat(); H = h.toFloat()
        if (worm.isEmpty()) {
            val cx = W / 2f; val cy = H / 2f
            for (i in 0..12) worm.add(Pair(cx - i * 18f, cy))
            dir = 0f; speed = 6f
        }
    }

    private fun spawnFood() {
        foodX = (60 + Math.random() * (W - 120)).toFloat()
        foodY = (120 + Math.random() * (H - 240)).toFloat()
    }

    private fun update() {
        if (worm.isEmpty()) return
        val head = worm[0]
        val nx = head.first + kotlin.math.cos(dir) * speed
        val ny = head.second + kotlin.math.sin(dir) * speed
        if (nx < 0 || nx > W || ny < 0 || ny > H) { gameOver = true; return }
        for (i in 4 until worm.size) {
            val p = worm[i]
            if (kotlin.math.hypot(p.first - nx, p.second - ny) < 14f) { gameOver = true; return }
        }
        worm.add(0, Pair(nx, ny))
        if (kotlin.math.hypot(nx - foodX, ny - foodY) < 26f) {
            score += 10; speed = kotlin.math.min(11f, speed + 0.15f); spawnFood()
        } else worm.removeAt(worm.size - 1)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, W, H, bg)
        paint.color = Color.parseColor("#101830"); paint.strokeWidth = 1f
        var gx = 0f; while (gx < W) { canvas.drawLine(gx, 0f, gx, H, paint); gx += 50f }
        var gy = 0f; while (gy < H) { canvas.drawLine(0f, gy, W, gy, paint); gy += 50f }
        paint.style = Paint.Style.FILL; paint.color = Color.parseColor("#FF2A5F")
        canvas.drawCircle(foodX, foodY, 22f, paint)
        paint.color = Color.parseColor("#FF9EB5")
        canvas.drawCircle(foodX, foodY, 12f, paint)
        for (i in worm.size - 1 downTo 0) {
            val p = worm[i]; val t = i.toFloat() / worm.size; val r = 16f - t * 6f
            paint.color = if (i == 0) Color.parseColor("#00E5FF") else Color.rgb((30 + 180 * (1 - t)).toInt(), (220 - 100 * t).toInt(), 255)
            canvas.drawCircle(p.first, p.second, r, paint)
        }
        if (worm.isNotEmpty()) {
            val h = worm[0]; paint.color = Color.WHITE
            val ex = kotlin.math.cos(dir) * 8f; val ey = kotlin.math.sin(dir) * 8f
            val px = -kotlin.math.sin(dir) * 7f; val py = kotlin.math.cos(dir) * 7f
            canvas.drawCircle(h.first + ex + px, h.second + ey + py, 5f, paint)
            canvas.drawCircle(h.first + ex - px, h.second + ey - py, 5f, paint)
            paint.color = Color.BLACK
            canvas.drawCircle(h.first + ex + px, h.second + ey + py, 2.5f, paint)
            canvas.drawCircle(h.first + ex - px, h.second + ey - py, 2.5f, paint)
        }
        paint.color = Color.WHITE; paint.textSize = 48f; paint.isFakeBoldText = true
        canvas.drawText("SCORE: " + score, 40f, 80f, paint)
        paint.textSize = 32f; paint.isFakeBoldText = false
        canvas.drawText("Wormzone", 40f, H - 40f, paint)
        if (gameOver) {
            paint.color = Color.argb(180, 0, 0, 0); canvas.drawRect(0f, 0f, W, H, paint)
            paint.color = Color.parseColor("#FF2A5F"); paint.textSize = 90f; paint.isFakeBoldText = true
            val text = "GAME OVER"; canvas.drawText(text, (W - paint.measureText(text)) / 2f, H / 2f - 40f, paint)
            paint.color = Color.WHITE; paint.textSize = 48f
            val s2 = "Score: " + score; canvas.drawText(s2, (W - paint.measureText(s2)) / 2f, H / 2f + 40f, paint)
            paint.textSize = 42f
            val s3 = "TAP TO RESTART"; canvas.drawText(s3, (W - paint.measureText(s3)) / 2f, H / 2f + 140f, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (gameOver) { if (event.action == MotionEvent.ACTION_DOWN) restart(); return true }
        when (event.action) {
            MotionEvent.ACTION_DOWN -> { lastTouchX = event.x; lastTouchY = event.y }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - lastTouchX; val dy = event.y - lastTouchY
                if (kotlin.math.hypot(dx, dy) > 10f) dir = kotlin.math.atan2(dy, dx)
            }
            MotionEvent.ACTION_UP -> {
                val dx = event.x - lastTouchX; val dy = event.y - lastTouchY
                if (kotlin.math.hypot(dx, dy) > 20f) dir = kotlin.math.atan2(dy, dx)
            }
        }
        return true
    }

    private fun restart() {
        val cx = W / 2f; val cy = H / 2f; worm.clear()
        for (i in 0..12) worm.add(Pair(cx - i * 18f, cy))
        dir = 0f; speed = 6f; score = 0; gameOver = false; spawnFood()
    }

    override fun onDetachedFromWindow() { super.onDetachedFromWindow(); running = false }
}
