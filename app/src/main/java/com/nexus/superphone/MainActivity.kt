package com.nexus.superphone

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val bg = Color.rgb(7, 11, 17)
    private val panel = Color.rgb(17, 25, 35)
    private val lime = Color.rgb(133, 255, 83)
    private val cyan = Color.rgb(64, 224, 255)
    private val white = Color.rgb(236, 244, 250)
    private val muted = Color.rgb(145, 162, 178)
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private var selectedPage = "INÍCIO"
    private val executor = Executors.newSingleThreadExecutor()
    private var brightnessValue = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::content.isInitialized) updateDashboardIfVisible()
    }

    private fun render() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(16), dp(12), dp(16), dp(10))
        }
        root.addView(header(), LinearLayout.LayoutParams(-1, -2))
        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(12), 0, dp(18)) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bottomNav(), LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
        showPage(selectedPage)
    }

    private fun header(): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(4), dp(4), dp(10))
        }
        val brand = text("NEXUS  /  SUPERPHONE X", 19f, lime, true)
        box.addView(brand)
        box.addView(text("OMEGA SYSTEM CONTROL  •  ${Build.MODEL}", 10f, muted, false))
        return box
    }

    private fun bottomNav(): View {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = rounded(panel, 18)
            setPadding(dp(3), dp(5), dp(3), dp(5))
        }
        listOf("INÍCIO", "VISUAL", "REDE", "SISTEMA").forEach { page ->
            val b = Button(this).apply {
                text = page
                textSize = 9f
                isAllCaps = false
                setTextColor(if (selectedPage == page) lime else muted)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener { selectedPage = page; showPage(page); refreshNav() }
                minWidth = 0
                minimumWidth = 0
                setPadding(dp(3), dp(7), dp(3), dp(7))
            }
            nav.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        return nav
    }

    private fun refreshNav() {
        // Rebuild the navigation row so the selected state is always accurate.
        val old = root.getChildAt(root.childCount - 1)
        root.removeView(old)
        root.addView(bottomNav(), LinearLayout.LayoutParams(-1, -2))
    }

    private fun showPage(page: String) {
        content.removeAllViews()
        when (page) {
            "INÍCIO" -> dashboard()
            "VISUAL" -> visualPage()
            "REDE" -> networkPage()
            else -> systemPage()
        }
    }

    private fun dashboard() {
        content.addView(sectionTitle("PAINEL DE CONTROLE", "Leituras do aparelho • atualizadas sob demanda"))
        val memory = memoryInfo()
        val battery = batteryInfo()
        val network = networkType()
        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row1.addView(metricCard("BATERIA", battery.first, battery.second), LinearLayout.LayoutParams(0, dp(106), 1f))
        row1.addView(space(10), LinearLayout.LayoutParams(dp(10), 1))
        row1.addView(metricCard("RAM DISPONÍVEL", memory.first, memory.second), LinearLayout.LayoutParams(0, dp(106), 1f))
        content.addView(row1)
        content.addView(space(10))
        content.addView(metricCard("CONECTIVIDADE", network, "Status detectado pelo Android"), LinearLayout.LayoutParams(-1, dp(92)))
        content.addView(space(12))
        content.addView(sectionTitle("MÓDULOS NEXUS", "Funções reais, sem promessas falsas"))
        moduleCard("NEXUS PERFORMANCE", "Medição básica de RAM, bateria e estado do aparelho", "ATIVO")
        moduleCard("NEXUS VISION X", "Ajuste de brilho da janela e painel de demonstração de cores", "DISPONÍVEL")
        moduleCard("INTERNET DIAGNOSTICS", "Teste TCP de latência para um endpoint público", "SOB DEMANDA")
        moduleCard("FLOATING CONTROL", "Atalho flutuante opcional, exige permissão do Android", "OPCIONAL")
        content.addView(actionButton("ATUALIZAR LEITURAS") { showPage("INÍCIO") })
        content.addView(text("Nota: este app não altera kernel, RAM física, frequência da GPU ou o hypervisor do aparelho.", 11f, muted, false).apply { setPadding(2, dp(10), 2, 0) })
    }

    private fun visualPage() {
        content.addView(sectionTitle("NEXUS VISION X", "Ajustes visuais permitidos nesta janela"))
        content.addView(metricCard("MODO DE EXIBIÇÃO", "NEON / CYBER", "As cores da interface são demonstrativas; não filtram todos os outros apps."))
        content.addView(space(12))
        content.addView(text("Brilho da janela: $brightnessValue%", 14f, white, true))
        val seek = SeekBar(this).apply {
            max = 100
            progress = brightnessValue
            progressTintList = android.content.res.ColorStateList.valueOf(lime)
            thumbTintList = android.content.res.ColorStateList.valueOf(cyan)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    brightnessValue = progress.coerceAtLeast(1)
                    window.attributes = window.attributes.apply { screenBrightness = brightnessValue / 100f }
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        content.addView(seek, LinearLayout.LayoutParams(-1, -2))
        content.addView(space(10))
        content.addView(text("Prévia de cores", 14f, white, true))
        val swatches = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(lime, cyan, Color.rgb(255, 167, 54), Color.rgb(157, 92, 255)).forEach { color ->
            val swatch = View(this).apply { background = rounded(color, 12) }
            val p = LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(7) }
            swatches.addView(swatch, p)
        }
        content.addView(swatches)
        content.addView(space(12))
        content.addView(actionButton("RESTAURAR BRILHO PADRÃO") {
            brightnessValue = 100
            window.attributes = window.attributes.apply { screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
            showPage("VISUAL")
        })
        content.addView(text("Limitação: Android não permite que um app comum aplique livremente um filtro global sobre qualquer aplicativo. Recursos globais dependem de acessibilidade, permissões e compatibilidade, e não são simulados aqui.", 11f, muted, false))
    }

    private fun networkPage() {
        content.addView(sectionTitle("INTERNET BOOSTER X", "Diagnóstico de rede • teste sob demanda"))
        content.addView(metricCard("REDE ATUAL", networkType(), "Fonte: ConnectivityManager"))
        content.addView(space(10))
        val result = text("Pronto para medir conexão TCP com cloudflare.com:443.", 13f, white, false)
        result.setPadding(dp(12), dp(12), dp(12), dp(12))
        result.background = rounded(panel, 14)
        content.addView(result)
        content.addView(space(10))
        content.addView(actionButton("TESTAR LATÊNCIA TCP") {
            result.text = "Testando conexão…"
            executor.execute {
                val started = System.nanoTime()
                val message = try {
                    Socket().use { socket ->
                        socket.connect(InetSocketAddress("cloudflare.com", 443), 3500)
                    }
                    val ms = (System.nanoTime() - started) / 1_000_000
                    "Conexão TCP estabelecida em ${ms} ms. Isso mede conexão ao endpoint, não o ping do jogo."
                } catch (e: Exception) {
                    "Falha no teste: ${e.javaClass.simpleName}. Verifique internet, DNS ou bloqueios."
                }
                runOnUiThread { result.text = message }
            }
        })
        content.addView(space(8))
        content.addView(text("Não altera magicamente o sinal nem garante menor ping. O resultado depende da rede, DNS, servidor e rota.", 11f, muted, false))
    }

    private fun systemPage() {
        content.addView(sectionTitle("SYSTEM LAB", "Capacidades e controles seguros"))
        moduleCard("MODELO", Build.MANUFACTURER + " " + Build.MODEL, "DETECTADO")
        moduleCard("ANDROID", "Versão ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}", "DETECTADO")
        moduleCard("ARQUITETURA", System.getProperty("os.arch") ?: "Não disponível", "INFORMAÇÃO")
        content.addView(space(8))
        content.addView(actionButton("CONFIGURAÇÕES DE SOBREPOSIÇÃO") {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else {
                Toast.makeText(this, "Permissão de sobreposição já concedida.", Toast.LENGTH_SHORT).show()
            }
        })
        content.addView(space(8))
        content.addView(actionButton("ATIVAR PAINEL FLUTUANTE") {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                Toast.makeText(this, "Conceda a permissão e toque novamente.", Toast.LENGTH_LONG).show()
            } else {
                startService(Intent(this, FloatingPanelService::class.java))
                Toast.makeText(this, "Painel flutuante iniciado.", Toast.LENGTH_SHORT).show()
            }
        })
        content.addView(space(8))
        content.addView(actionButton("DESATIVAR PAINEL FLUTUANTE") {
            stopService(Intent(this, FloatingPanelService::class.java))
            Toast.makeText(this, "Solicitação para encerrar o painel enviada.", Toast.LENGTH_SHORT).show()
        })
        content.addView(space(12))
        content.addView(text("O painel flutuante é apenas um atalho informativo. O app não possui privilégios para controlar CPU/GPU, alterar o kernel ou substituir o sistema Android.", 11f, muted, false))
    }

    private fun updateDashboardIfVisible() {
        if (selectedPage == "INÍCIO") showPage("INÍCIO")
    }

    private fun memoryInfo(): Pair<String, String> {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val avail = info.availMem / (1024.0 * 1024.0 * 1024.0)
        val total = info.totalMem / (1024.0 * 1024.0 * 1024.0)
        return String.format("%.1f GB", avail) to String.format("livre de %.1f GB visíveis ao Android", total)
    }

    private fun batteryInfo(): Pair<String, String> {
        val intent = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) (level * 100 / scale).toString() + "%" else "N/D"
        val temp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val tempText = if (temp > 0) String.format("Temperatura da bateria: %.1f °C", temp / 10f) else "Temperatura não informada"
        return pct to tempText
    }

    private fun networkType(): String {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return "Sem conexão ativa"
        val caps = cm.getNetworkCapabilities(network) ?: return "Estado desconhecido"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "Wi-Fi • internet validada" else "Wi-Fi • sem validação"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "Rede móvel • internet validada" else "Rede móvel • sem validação"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Conectada • transporte não identificado"
        }
    }

    private fun sectionTitle(title: String, subtitle: String): View {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(2, dp(3), 2, dp(12)) }
        box.addView(text(title, 16f, white, true))
        box.addView(text(subtitle, 11f, muted, false))
        return box
    }

    private fun moduleCard(title: String, description: String, status: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel, 16)
            setPadding(dp(13), dp(12), dp(13), dp(12))
        }
        val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        line.addView(text(title, 13f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
        line.addView(text(status, 9f, lime, true))
        box.addView(line)
        box.addView(text(description, 11f, muted, false).apply { setPadding(0, dp(5), 0, 0) })
        content.addView(box)
        content.addView(space(8))
    }

    private fun metricCard(title: String, value: String, detail: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel, 16)
            setPadding(dp(13), dp(12), dp(13), dp(12))
        }
        box.addView(text(title, 10f, muted, true))
        box.addView(text(value, 20f, lime, true).apply { setPadding(0, dp(5), 0, dp(2)) })
        box.addView(text(detail, 10f, muted, false))
        return box
    }

    private fun actionButton(label: String, action: () -> Unit): View = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 12f
        setTextColor(bg)
        background = rounded(lime, 14)
        setPadding(dp(12), dp(9), dp(12), dp(9))
        setOnClickListener { action() }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
            includeFontPadding = true
        }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun space(heightDp: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(heightDp))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
