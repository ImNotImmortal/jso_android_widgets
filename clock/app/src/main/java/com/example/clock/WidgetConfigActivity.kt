package com.example.clock

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clock.ui.theme.ClockTheme

class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        val initialTimePercent = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            loadTimePercent(this, appWidgetId)
        } else {
            loadGlobalTimePercent(this)
        }
        val initialDatePercent = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            loadDatePercent(this, appWidgetId)
        } else {
            loadGlobalDatePercent(this)
        }
        val initialBgColor = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            loadBgColor(this, appWidgetId)
        } else {
            loadGlobalBgColor(this)
        }
        val initialTextColor = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            loadTextColor(this, appWidgetId)
        } else {
            loadGlobalTextColor(this)
        }
        val initialAlignment = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            loadAlignment(this, appWidgetId)
        } else {
            loadGlobalAlignment(this)
        }
        val initialIs24Hour = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            loadIs24Hour(this, appWidgetId)
        } else {
            loadGlobalIs24Hour(this)
        }

        setContent {
            ClockTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    WidgetConfigScreen(
                        modifier = Modifier.padding(innerPadding),
                        initialTimePercent = initialTimePercent,
                        initialDatePercent = initialDatePercent,
                        initialBgColor = initialBgColor,
                        initialTextColor = initialTextColor,
                        initialAlignment = initialAlignment,
                        initialIs24Hour = initialIs24Hour,
                        isEditing = appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID,
                    ) { timePercent, datePercent, bgColor, textColor, alignment, is24Hour ->
                        saveGlobalConfig(this, timePercent, datePercent, bgColor, textColor, alignment, is24Hour)
                        val appWidgetManager = AppWidgetManager.getInstance(this)

                        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                            saveWidgetConfig(this, appWidgetId, timePercent, datePercent, bgColor, textColor, alignment, is24Hour)
                            DigitalClockWidget.updateAppWidget(this, appWidgetManager, appWidgetId)

                            val resultValue = Intent().apply {
                                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                            }
                            setResult(RESULT_OK, resultValue)
                        } else {
                            // Otvorené z aplikácie – aktualizujeme všetky aktívne widgety na ploche
                            val myProvider = ComponentName(this, DigitalClockWidget::class.java)
                            val ids = appWidgetManager.getAppWidgetIds(myProvider)
                            for (id in ids) {
                                saveWidgetConfig(this, id, timePercent, datePercent, bgColor, textColor, alignment, is24Hour)
                                DigitalClockWidget.updateAppWidget(this, appWidgetManager, id)
                            }
                            setResult(RESULT_OK)
                        }
                        finish()
                    }
                }
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "com.example.clock.DigitalClockWidget"
        private const val PREF_PREFIX_KEY = "widget_"

        fun saveWidgetConfig(context: Context, appWidgetId: Int, timePercent: Float, datePercent: Float, bgColor: Color, textColor: Color, alignment: Int, is24Hour: Boolean) {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            prefs.edit().apply {
                putFloat("${PREF_PREFIX_KEY}_time_pct_$appWidgetId", timePercent)
                putFloat("${PREF_PREFIX_KEY}_date_pct_$appWidgetId", datePercent)
                putInt("${PREF_PREFIX_KEY}_bgcolor_$appWidgetId", bgColor.toArgb())
                putInt("${PREF_PREFIX_KEY}_textcolor_$appWidgetId", textColor.toArgb())
                putInt("${PREF_PREFIX_KEY}_alignment_$appWidgetId", alignment)
                putBoolean("${PREF_PREFIX_KEY}_is24h_$appWidgetId", is24Hour)
                apply()
            }
        }

        fun saveGlobalConfig(context: Context, timePercent: Float, datePercent: Float, bgColor: Color, textColor: Color, alignment: Int, is24Hour: Boolean) {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            prefs.edit().apply {
                putFloat("${PREF_PREFIX_KEY}_global_time_pct", timePercent)
                putFloat("${PREF_PREFIX_KEY}_global_date_pct", datePercent)
                putInt("${PREF_PREFIX_KEY}_global_bgcolor", bgColor.toArgb())
                putInt("${PREF_PREFIX_KEY}_global_textcolor", textColor.toArgb())
                putInt("${PREF_PREFIX_KEY}_global_alignment", alignment)
                putBoolean("${PREF_PREFIX_KEY}_global_is24h", is24Hour)
                apply()
            }
        }

        fun loadGlobalTimePercent(context: Context): Float {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            return prefs.getFloat("${PREF_PREFIX_KEY}_global_time_pct", 60f)
        }

        fun loadGlobalDatePercent(context: Context): Float {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            return prefs.getFloat("${PREF_PREFIX_KEY}_global_date_pct", 80f)
        }

        fun loadGlobalBgColor(context: Context): Color {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val colorInt = prefs.getInt("${PREF_PREFIX_KEY}_global_bgcolor", 0x00000000)
            return Color(colorInt)
        }

        fun loadGlobalTextColor(context: Context): Color {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val colorInt = prefs.getInt("${PREF_PREFIX_KEY}_global_textcolor", android.graphics.Color.WHITE)
            return Color(colorInt)
        }

        fun loadGlobalAlignment(context: Context): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            return prefs.getInt("${PREF_PREFIX_KEY}_global_alignment", 1) // default: center
        }

        fun loadGlobalIs24Hour(context: Context): Boolean {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            return prefs.getBoolean("${PREF_PREFIX_KEY}_global_is24h", true)
        }

        fun loadTimePercent(context: Context, appWidgetId: Int): Float {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val specific = prefs.getFloat("${PREF_PREFIX_KEY}_time_pct_$appWidgetId", -1f)
            if (specific != -1f) return specific
            return loadGlobalTimePercent(context)
        }

        fun loadDatePercent(context: Context, appWidgetId: Int): Float {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val specific = prefs.getFloat("${PREF_PREFIX_KEY}_date_pct_$appWidgetId", -1f)
            if (specific != -1f) return specific
            return loadGlobalDatePercent(context)
        }

        fun loadIs24Hour(context: Context, appWidgetId: Int): Boolean {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            if (prefs.contains("${PREF_PREFIX_KEY}_is24h_$appWidgetId")) {
                return prefs.getBoolean("${PREF_PREFIX_KEY}_is24h_$appWidgetId", true)
            }
            return loadGlobalIs24Hour(context)
        }

        fun loadTimeSize(context: Context, appWidgetId: Int): Float {
            val pct = loadTimePercent(context, appWidgetId).coerceIn(50f, 100f)
            return 36f + (((pct - 50f) / 50f) * (80f - 36f))
        }

        fun loadDateSize(context: Context, appWidgetId: Int): Float {
            val pct = loadDatePercent(context, appWidgetId).coerceIn(80f, 100f)
            return 16f + (((pct - 80f) / 20f) * (32f - 16f))
        }

        fun loadBgColor(context: Context, appWidgetId: Int): Color {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val specific = prefs.getInt("${PREF_PREFIX_KEY}_bgcolor_$appWidgetId", -2)
            if (specific != -2) return Color(specific)
            return loadGlobalBgColor(context)
        }

        fun loadTextColor(context: Context, appWidgetId: Int): Color {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val specific = prefs.getInt("${PREF_PREFIX_KEY}_textcolor_$appWidgetId", -2)
            if (specific != -2) return Color(specific)
            return loadGlobalTextColor(context)
        }

        fun loadAlignment(context: Context, appWidgetId: Int): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val specific = prefs.getInt("${PREF_PREFIX_KEY}_alignment_$appWidgetId", -1)
            if (specific != -1) return specific
            return loadGlobalAlignment(context)
        }

        fun deleteWidgetConfig(context: Context, appWidgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            prefs.edit().apply {
                remove("${PREF_PREFIX_KEY}_time_pct_$appWidgetId")
                remove("${PREF_PREFIX_KEY}_date_pct_$appWidgetId")
                remove("${PREF_PREFIX_KEY}_bgcolor_$appWidgetId")
                remove("${PREF_PREFIX_KEY}_textcolor_$appWidgetId")
                remove("${PREF_PREFIX_KEY}_alignment_$appWidgetId")
                remove("${PREF_PREFIX_KEY}_is24h_$appWidgetId")
                apply()
            }
        }

        fun isColorLight(color: Color): Boolean {
            if (color.alpha < 0.1f) return false
            val red = color.red
            val green = color.green
            val blue = color.blue
            val luminance = ((0.299f * red) + (0.587f * green) + (0.114f * blue))
            return luminance > 0.6f
        }
    }
}

@Composable
fun WidgetConfigScreen(
    modifier: Modifier = Modifier,
    initialTimePercent: Float = 60f,
    initialDatePercent: Float = 80f,
    initialBgColor: Color = Color(0x00000000),
    initialTextColor: Color = Color.White,
    initialAlignment: Int = 1,
    initialIs24Hour: Boolean = true,
    isEditing: Boolean = false,
    onSave: (Float, Float, Color, Color, Int, Boolean) -> Unit,
) {
    var timePercent by remember { mutableFloatStateOf(initialTimePercent.coerceIn(50f, 100f)) }
    var datePercent by remember { mutableFloatStateOf(initialDatePercent.coerceIn(80f, 100f)) }
    var selectedBgColor by remember { mutableStateOf(initialBgColor) }
    var selectedTextColor by remember { mutableStateOf(initialTextColor) }
    var alignment by remember { mutableIntStateOf(initialAlignment.coerceIn(0, 2)) }
    var is24Hour by remember { mutableStateOf(initialIs24Hour) }

    val scrollState = rememberScrollState()

    val sampleTime = if (is24Hour) "14:35:08" else "02:35:08"
    val sampleDate = "22. November, Sunday"

    val timeSp = 36f + (((timePercent - 50f) / 50f) * (80f - 36f))
    val dateSp = 16f + (((datePercent - 80f) / 20f) * (32f - 16f))

    val widgetColors = listOf(
        Color(0x00000000), // 1. Transparentné (Default)
        Color(0xD91E1E2C), // 2. Pôvodná polopriehľadná tmavej modro-fialová
        Color(0xB3000000), // 3. Čistá čierna (priehľadná)
        Color(0xCC212121), // 4. Tmavá sivá (Charcoal)
        Color(0xCC0F172A), // 5. Tmavá modrá (Navy)
        Color(0xCC1E293B), // 6. Slate Blue
        Color(0xCC064E3B), // 7. Tmavá smaragdová (Emerald)
        Color(0xCC312E81), // 8. Hlboká indigo
        Color(0xCC4C1D95), // 9. Kráľovská fialová (Purple)
        Color(0xCC7F1D1D), // 10. Vínová červená (Wine)
        Color(0xCC78350F), // 11. Teplá jantárová (Amber)
        Color(0xCC14532D), // 12. Lesná zelená (Forest)
        Color(0xCC134E4A), // 13. Morská teal
        Color(0xCC831843), // 14. Ružová coral
        Color(0xCCFFFFFF), // 15. Jemná biela
        Color(0xCCF3F4F6), // 16. Svetlá sivá
        Color(0xCCE0F2FE), // 17. Pastelová modrá (Sky)
        Color(0xCCDCFCE7), // 18. Pastelová mentolová (Mint)
        Color(0xCCFFE4E6), // 19. Pastelová ružová (Rose)
        Color(0xCCFEF3C7), // 20. Pastelová žltá (Amber light)
    )

    val textColors = listOf(
        Color(0xFFFFFFFF), // 1. Biela
        Color(0xFFF3F4F6), // 2. Off-white
        Color(0xFFE5E7EB), // 3. Veľmi svetlá sivá
        Color(0xFFD1D5DB), // 4. Svetlá sivá
        Color(0xFF9CA3AF), // 5. Stredná sivá
        Color(0xFF6B7280), // 6. Sivá
        Color(0xFF4B5563), // 7. Tmavá sivá
        Color(0xFF374151), // 8. Charcoal
        Color(0xFF1F2937), // 9. Hlboká tmavá sivá
        Color(0xFF000000), // 10. Čierna
    )

    val isTransparent = selectedBgColor.alpha < 0.1f
    val previewContainerColor = if (isTransparent) Color(0xFF2A2A3D) else selectedBgColor
    val dateTextColor = selectedTextColor.copy(alpha = 0.8f)

    val horizontalAlignment = when (alignment) {
        0 -> Alignment.Start
        2 -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    val textAlign = when (alignment) {
        0 -> TextAlign.Left
        2 -> TextAlign.Right
        else -> TextAlign.Center
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState),
        ) {
            // Hlavička s nadpisom a Reset tlačidlom
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.config_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.config_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = {
                        is24Hour = true
                        timePercent = 60f
                        datePercent = 80f
                        alignment = 1
                        selectedTextColor = Color.White
                        selectedBgColor = Color(0x00000000)
                    },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.reset_button),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Živý náhľad widgetu
            Card(
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = previewContainerColor,
                ),
                shape = RoundedCornerShape(24.dp),
                border = if (isTransparent) {
                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                } else {
                    null
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = horizontalAlignment,
                ) {
                    if (isTransparent) {
                        Text(
                            text = "TRANSPARENTNÉ POZADIE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                    }
                    Text(
                        text = sampleTime,
                        fontSize = timeSp.sp,
                        fontWeight = FontWeight.Bold,
                        color = selectedTextColor,
                        textAlign = textAlign,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = sampleDate,
                        fontSize = dateSp.sp,
                        color = dateTextColor,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 1. Formát času (24h / 12h) - na prvom mieste
            Text(
                text = stringResource(R.string.time_format_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { is24Hour = true },
                    modifier = Modifier.weight(1f),
                    colors = if (is24Hour) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                    border = if (!is24Hour) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                ) {
                    Text(
                        text = stringResource(R.string.format_24h),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Button(
                    onClick = { is24Hour = false },
                    modifier = Modifier.weight(1f),
                    colors = if (!is24Hour) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                    border = if (is24Hour) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                ) {
                    Text(
                        text = stringResource(R.string.format_12h),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Nastavenie veľkosti času
            Text(
                text = stringResource(R.string.time_size_label, timePercent.toInt()),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Slider(
                value = timePercent,
                onValueChange = { timePercent = it },
                valueRange = 50f..100f,
                steps = 50,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Nastavenie veľkosti dátumu
            Text(
                text = stringResource(R.string.date_size_label, datePercent.toInt()),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Slider(
                value = datePercent,
                onValueChange = { datePercent = it },
                valueRange = 80f..100f,
                steps = 20,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Zarovnanie textu (Vľavo, Na stred, Vpravo)
            Text(
                text = stringResource(R.string.alignment_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { alignment = 0 },
                    modifier = Modifier.weight(1f),
                    colors = if (alignment == 0) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                    border = if (alignment != 0) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                ) {
                    Text(
                        text = stringResource(R.string.align_left),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Button(
                    onClick = { alignment = 1 },
                    modifier = Modifier.weight(1f),
                    colors = if (alignment == 1) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                    border = if (alignment != 1) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                ) {
                    Text(
                        text = stringResource(R.string.align_center),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Button(
                    onClick = { alignment = 2 },
                    modifier = Modifier.weight(1f),
                    colors = if (alignment == 2) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                    border = if (alignment != 2) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                ) {
                    Text(
                        text = stringResource(R.string.align_right),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Farba textu (10 odtieňov)
            Text(
                text = stringResource(R.string.text_color_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(textColors) { color ->
                    val isSelected = color == selectedTextColor
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable { selectedTextColor = color },
                    ) {
                        Card(
                            shape = CircleShape,
                            border = BorderStroke(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f),
                            ),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            modifier = Modifier.fillMaxSize(),
                        ) {}
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 6. Farba pozadia
            Text(
                text = stringResource(R.string.bg_color_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(widgetColors) { color ->
                    val isSelected = color == selectedBgColor
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable { selectedBgColor = color },
                    ) {
                        Card(
                            shape = CircleShape,
                            border = BorderStroke(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                            ),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            modifier = Modifier.fillMaxSize(),
                        ) {}
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onSave(timePercent, datePercent, selectedBgColor, selectedTextColor, alignment, is24Hour) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(
                text = if (isEditing) stringResource(R.string.save_changes) else stringResource(R.string.save_and_add_widget),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
