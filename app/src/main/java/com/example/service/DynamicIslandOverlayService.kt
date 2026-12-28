package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.IslandStateBus
import com.example.model.CutoutStyle
import com.example.model.IslandActivity
import com.example.model.IslandMode
import com.example.model.IslandSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class DynamicIslandOverlayService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var windowManager: WindowManager? = null
    private var rootPill: LinearLayout? = null
    private var dotView: View? = null
    private var titleView: TextView? = null
    private var subtitleView: TextView? = null
    private var isExpanded = false
    private var downY = 0f

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()
        if (!Settings.canDrawOverlays(this)) {
            IslandStateBus.setOverlayRunning(false)
            stopSelf()
            return
        }
        setupOverlayView()
        observeState()
        IslandStateBus.setOverlayRunning(true)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun startForegroundNotification() {
        val channelId = "dynamic_island_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                getString(R.string.overlay_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.overlay_channel_desc)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, DynamicIslandOverlayService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_island_stat)
            .setContentTitle(getString(R.string.overlay_notif_title))
            .setContentText(getString(R.string.overlay_notif_text))
            .setContentIntent(openIntent)
            .setOngoing(true)
            .addAction(0, getString(R.string.overlay_stop), stopIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun dp(value: Float): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value,
        resources.displayMetrics
    ).toInt()

    private fun setupOverlayView() {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm

        val pill = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16f), dp(8f), dp(16f), dp(8f))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(28f).toFloat()
                setColor(Color.BLACK)
                setStroke(dp(1f), Color.parseColor("#33FFFFFF"))
            }
            elevation = dp(12f).toFloat()
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val dot = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#A855F7"))
            }
        }
        topRow.addView(dot, LinearLayout.LayoutParams(dp(9f), dp(9f)).apply {
            marginEnd = dp(8f)
        })

        val title = TextView(this).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            text = "Dynamic Island"
        }
        topRow.addView(
            title,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        pill.addView(topRow)

        val subtitle = TextView(this).apply {
            setTextColor(Color.parseColor("#B5BACF"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            visibility = View.GONE
            setPadding(0, dp(4f), 0, 0)
        }
        pill.addView(subtitle)

        pill.setOnClickListener {
            if (isExpanded) {
                startActivity(
                    Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } else {
                isExpanded = true
                IslandStateBus.setMode(IslandMode.EXPANDED)
            }
        }

        pill.setOnLongClickListener {
            isExpanded = !isExpanded
            IslandStateBus.setMode(if (isExpanded) IslandMode.EXPANDED else IslandMode.COMPACT)
            true
        }

        pill.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> downY = event.rawY
                MotionEvent.ACTION_UP -> {
                    val deltaY = event.rawY - downY
                    if (deltaY < -dp(24f) && isExpanded) {
                        isExpanded = false
                        IslandStateBus.setMode(IslandMode.COMPACT)
                        return@setOnTouchListener true
                    }
                }
            }
            false
        }

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val s = IslandStateBus.settings.value
        val params = WindowManager.LayoutParams(
            dp(168f * s.widthScale),
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = if (s.nowBarStyle) Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            else Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = if (s.nowBarStyle) dp(28f) else dp(s.yOffsetDp)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        rootPill = pill
        dotView = dot
        titleView = title
        subtitleView = subtitle
        runCatching { wm.addView(pill, params) }
    }

    private fun observeState() {
        serviceScope.launch {
            combine(
                IslandStateBus.activity,
                IslandStateBus.mode,
                IslandStateBus.settings
            ) { activity, mode, settings ->
                Triple(activity, mode, settings)
            }.collect { (activity, mode, settings) ->
                applyOverlayState(activity, mode, settings)
            }
        }
    }

    private fun applyOverlayState(
        activity: IslandActivity,
        mode: IslandMode,
        settings: IslandSettings
    ) {
        val pill = rootPill ?: return
        val wm = windowManager ?: return
        if (mode == IslandMode.HIDDEN) {
            pill.visibility = View.GONE
            return
        }
        pill.visibility = View.VISIBLE
        isExpanded = mode == IslandMode.EXPANDED

        val (title, sub, dotHex) = when (activity) {
            is IslandActivity.Music -> Triple(
                "${activity.track.title} • ${if (activity.track.isPlaying) "Ijro" else "Pauza"}",
                "${activity.track.artist} — ${activity.outputLabel}",
                "#A855F7"
            )
            is IslandActivity.Call -> Triple(
                activity.callerName,
                if (activity.isIncoming) "Kiruvchi qo‘ng‘iroq" else "Qo‘ng‘iroq: ${activity.durationSec} s",
                "#22C55E"
            )
            is IslandActivity.Timer -> Triple(
                "${activity.label}: ${formatTime(activity.remainingSec)}",
                if (activity.isRunning) "Jarayonda" else "To‘xtatilgan",
                "#F59E0B"
            )
            is IslandActivity.Battery -> Triple(
                "Batareya ${activity.level}%",
                if (activity.isCharging) activity.chargingSource else "${activity.temperatureC}°C",
                if (activity.isCharging) "#22C55E" else "#38BDF8"
            )
            is IslandActivity.Weather -> Triple(
                "${activity.city} ${activity.tempC}°C",
                "${activity.conditionUz} • Shamol ${activity.windKmh} km/soat",
                "#38BDF8"
            )
            is IslandActivity.Notification -> Triple(
                "${activity.appName} • ${activity.sender}",
                activity.message,
                "#EC4899"
            )
            is IslandActivity.Download -> Triple(
                "${activity.title} (${activity.progressPercent}%)",
                "${activity.speedLabel} • ${activity.etaLabel}",
                "#38BDF8"
            )
            is IslandActivity.Clipboard -> Triple(
                "Nusxalandi",
                activity.text,
                "#A855F7"
            )
            is IslandActivity.NetworkSpeed -> Triple(
                "↓ ${activity.downKbps} KB/s",
                "↑ ${activity.upKbps} KB/s • ${activity.networkType}",
                "#22C55E"
            )
            is IslandActivity.Compass -> Triple(
                "${activity.azimuthDeg}° ${activity.cardinalUz}",
                "Kompas yo‘nalishi",
                "#F59E0B"
            )
            is IslandActivity.SystemAlert -> Triple(
                activity.title,
                activity.subtitle,
                "#A855F7"
            )
            is IslandActivity.AiReply -> Triple(
                activity.title,
                activity.body,
                "#A855F7"
            )
            is IslandActivity.Navigation -> Triple(
                "${activity.distanceText} • ${activity.instruction}",
                "${activity.street} (${activity.etaText})",
                "#22C55E"
            )
            is IslandActivity.VoiceRecord -> Triple(
                "Ovoz yozilmoqda ${formatTime(activity.durationSec)}",
                "Mikrofon faol",
                "#EF4444"
            )
            is IslandActivity.Sports -> Triple(
                "${activity.homeTeam} ${activity.homeScore}:${activity.awayScore} ${activity.awayTeam}",
                "Jonli • ${activity.minute}",
                "#22C55E"
            )
            is IslandActivity.Delivery -> Triple(
                "${activity.serviceName} • ${activity.etaMinutes} daq",
                activity.statusText,
                "#F59E0B"
            )
            is IslandActivity.GamingMode -> Triple(
                "${activity.fpsEstimate} FPS • ${activity.tempC}°C",
                "Bo‘sh RAM: ${activity.ramFreePercent}%",
                "#EC4899"
            )
            IslandActivity.Idle -> Triple("Dynamic Island", "Faol va tayyor", "#A855F7")
        }

        val isNotch = !settings.nowBarStyle && settings.cutoutStyle == CutoutStyle.WATERDROP_NOTCH
        titleView?.text = title
        subtitleView?.text = sub
        subtitleView?.visibility = if (isExpanded) View.VISIBLE else View.GONE
        (dotView?.background as? GradientDrawable)?.setColor(Color.parseColor(dotHex))
        pill.setPadding(
            dp(16f),
            if (isNotch) dp(12f) else dp(8f),
            dp(16f),
            dp(10f)
        )
        (pill.background as? GradientDrawable)?.apply {
            val r = dp(settings.cornerRadiusDp).toFloat()
            if (isNotch) {
                // Flat top edge merges cleanly into bezel-attached waterdrop/U/V notch.
                cornerRadii = floatArrayOf(0f, 0f, 0f, 0f, r, r, r, r)
                setStroke(0, Color.TRANSPARENT)
            } else {
                cornerRadius = r
                setStroke(
                    dp(1f),
                    if (isExpanded) Color.parseColor("#66A855F7") else Color.parseColor("#33FFFFFF")
                )
            }
        }

        val targetWidthDp = when (mode) {
            IslandMode.MINIMAL -> if (isNotch) 96f * settings.widthScale else 112f * settings.widthScale
            IslandMode.COMPACT -> 196f * settings.widthScale
            IslandMode.EXPANDED -> 320f * settings.widthScale
            IslandMode.HIDDEN -> if (isNotch) 52f else 0f
        }
        val lp = (pill.layoutParams as? WindowManager.LayoutParams) ?: return
        lp.width = dp(targetWidthDp.coerceAtMost(360f))
        lp.gravity = if (settings.nowBarStyle) Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        else Gravity.TOP or Gravity.CENTER_HORIZONTAL
        lp.y = when {
            settings.nowBarStyle -> dp(28f)
            isNotch -> 0
            else -> dp(settings.yOffsetDp)
        }
        runCatching { wm.updateViewLayout(pill, lp) }

        if (!settings.batterySaver) {
            pill.animate()
                .scaleX(if (isExpanded) 1.02f else 1f)
                .scaleY(if (isExpanded) 1.02f else 1f)
                .setDuration((260 / settings.animationSpeed).toLong())
                .setInterpolator(OvershootInterpolator(1.4f))
                .start()
        }
    }

    private fun formatTime(sec: Int): String {
        val m = sec / 60
        val s = sec % 60
        return "%02d:%02d".format(m, s)
    }

    override fun onDestroy() {
        IslandStateBus.setOverlayRunning(false)
        rootPill?.let { runCatching { windowManager?.removeView(it) } }
        rootPill = null
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val NOTIF_ID = 4109
        const val ACTION_STOP = "com.example.action.STOP_OVERLAY"

        fun start(context: Context) {
            val intent = Intent(context, DynamicIslandOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, DynamicIslandOverlayService::class.java))
        }
    }
}
