package com.example.ui.components

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AnalysisEngine
import com.example.model.MatrixNodeKey
import com.example.model.StudentProfile
import com.example.ui.theme.BkColors
import com.example.ui.theme.HudSubPanel
import com.example.viewmodel.AssistantUiState
import kotlinx.coroutines.flow.SharedFlow
import java.util.Locale
import java.util.UUID

private fun cleanForSpeech(raw: String): String =
    raw.replace(Regex("[*_`#]"), "")
        .replace("·", ", ")
        .replace(Regex("\\s+"), " ")
        .trim()

@Composable
fun IronManHelmetIcon(
    isSpeaking: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(38.dp)) {
        val w = size.width
        val h = size.height
        fun sx(v: Float) = (v / 64f) * w
        fun sy(v: Float) = (v / 64f) * h

        // Outer ring
        drawCircle(
            color = Color(0xFF091322),
            radius = sx(30f),
            center = Offset(w / 2f, h / 2f)
        )
        drawCircle(
            color = if (isSpeaking) BkColors.AmberAccent else BkColors.CyanAccent,
            radius = sx(30f),
            center = Offset(w / 2f, h / 2f),
            style = Stroke(width = sx(2.2f))
        )

        // Crimson helmet shell
        val shell = Path().apply {
            moveTo(sx(17f), sy(24f))
            cubicTo(sx(17f), sy(13f), sx(24f), sy(9f), sx(32f), sy(9f))
            cubicTo(sx(40f), sy(9f), sx(47f), sy(13f), sx(47f), sy(24f))
            lineTo(sx(49f), sy(38f))
            cubicTo(sx(49f), sy(46f), sx(41f), sy(55f), sx(32f), sy(55f))
            cubicTo(sx(23f), sy(55f), sx(15f), sy(46f), sx(15f), sy(38f))
            close()
        }
        drawPath(shell, color = BkColors.CrimsonHelmet)
        drawPath(shell, color = Color(0xFFFBBF24), style = Stroke(width = sx(1.5f)))

        // Gold faceplate
        val faceplate = Path().apply {
            moveTo(sx(22f), sy(19f))
            lineTo(sx(27f), sy(14f))
            lineTo(sx(37f), sy(14f))
            lineTo(sx(42f), sy(19f))
            lineTo(sx(43f), sy(32f))
            lineTo(sx(39f), sy(48f))
            lineTo(sx(35f), sy(51f))
            lineTo(sx(29f), sy(51f))
            lineTo(sx(25f), sy(48f))
            lineTo(sx(21f), sy(32f))
            close()
        }
        drawPath(faceplate, color = BkColors.AmberAccent)

        // Glowing cyan eyes
        val eyeColor = if (isSpeaking) Color(0xFF67E8F9) else BkColors.CyanAccent
        val leftEye = Path().apply {
            moveTo(sx(22f), sy(28f))
            lineTo(sx(30f), sy(30f))
            lineTo(sx(29f), sy(33f))
            lineTo(sx(23f), sy(32f))
            close()
        }
        val rightEye = Path().apply {
            moveTo(sx(42f), sy(28f))
            lineTo(sx(34f), sy(30f))
            lineTo(sx(35f), sy(33f))
            lineTo(sx(41f), sy(32f))
            close()
        }
        drawPath(leftEye, color = eyeColor)
        drawPath(rightEye, color = eyeColor)

        // Chin grille
        drawLine(
            color = BkColors.CyanAccent,
            start = Offset(sx(28f), sy(44f)),
            end = Offset(sx(36f), sy(44f)),
            strokeWidth = sx(1.6f)
        )
    }
}

@Composable
fun IronManCornerFab(
    isSpeaking: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = BkColors.PanelBg.copy(alpha = 0.96f),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isSpeaking) BkColors.AmberAccent else BkColors.CyanAccent.copy(alpha = 0.7f)
        ),
        shadowElevation = 10.dp,
        modifier = modifier.testTag("iron_man_assistant_fab")
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, top = 6.dp, bottom = 6.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IronManHelmetIcon(isSpeaking = isSpeaking || isLoading)
            Column {
                Text(
                    text = when {
                        isSpeaking -> stringResource(R.string.assistant_fab_speaking)
                        isLoading -> stringResource(R.string.assistant_fab_loading)
                        else -> stringResource(R.string.assistant_fab_idle)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = BkColors.TextPrimary
                )
                Text(
                    text = if (isSpeaking) "Ketuk untuk stop" else stringResource(R.string.assistant_fab_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = BkColors.CyanAccent
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IronManAssistantHost(
    activeStudent: StudentProfile?,
    selectedMatrixNode: MatrixNodeKey,
    assistantState: AssistantUiState,
    speechEvents: SharedFlow<String>,
    onAskGemini: (String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var sheetOpen by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    var spokenTranscript by remember { mutableStateOf("") }
    var customInput by remember { mutableStateOf("") }
    var ttsError by remember { mutableStateOf<String?>(null) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val idLocale = Locale("id", "ID")
                val res = engine?.setLanguage(idLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.language = Locale.getDefault()
                }
                engine?.setSpeechRate(1.0f)
                engine?.setPitch(0.95f)
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(tts) {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                isSpeaking = true
            }

            override fun onDone(utteranceId: String?) {
                isSpeaking = false
            }

            @Deprecated("Deprecated in API 21")
            override fun onError(utteranceId: String?) {
                isSpeaking = false
            }
        })
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speak(rawText: String) {
        val cleaned = cleanForSpeech(rawText)
        if (cleaned.isEmpty()) return
        ttsError = null
        spokenTranscript = cleaned
        if (!ttsReady) {
            ttsError = "Mesin Text-to-Speech perangkat belum siap; teks tetap ditampilkan di bawah."
            isSpeaking = false
            return
        }
        val utteranceId = UUID.randomUUID().toString()
        val result = tts.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result == TextToSpeech.ERROR) {
            isSpeaking = false
            ttsError = "Gagal memutar suara pada perangkat."
        }
    }

    fun stopSpeech() {
        tts.stop()
        isSpeaking = false
    }

    LaunchedEffect(speechEvents) {
        speechEvents.collect { reply ->
            speak(reply)
        }
    }

    IronManCornerFab(
        isSpeaking = isSpeaking,
        isLoading = assistantState is AssistantUiState.Loading,
        onClick = {
            if (!sheetOpen) {
                sheetOpen = true
                speak(
                    AnalysisEngine.buildAssistantBriefingScript(
                        siswa = activeStudent,
                        mode = "ringkasan",
                        selectedMatrixNode = selectedMatrixNode
                    )
                )
            } else if (isSpeaking) {
                stopSpeech()
            } else {
                speak(
                    AnalysisEngine.buildAssistantBriefingScript(
                        siswa = activeStudent,
                        mode = "ringkasan",
                        selectedMatrixNode = selectedMatrixNode
                    )
                )
            }
        },
        modifier = modifier
    )

    if (sheetOpen) {
        ModalBottomSheet(
            onDismissRequest = {
                stopSpeech()
                sheetOpen = false
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = BkColors.PanelBg,
            contentColor = BkColors.TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IronManHelmetIcon(isSpeaking = isSpeaking || assistantState is AssistantUiState.Loading)
                        Column {
                            Text(
                                text = stringResource(R.string.assistant_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = BkColors.TextPrimary
                            )
                            Text(
                                text = when {
                                    assistantState is AssistantUiState.Loading -> "Meminta jawaban Gemini AI…"
                                    isSpeaking -> "Sedang berbicara…"
                                    activeStudent != null -> "Aktif: ${activeStudent.nama}"
                                    else -> "Siap membacakan profil"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = BkColors.CyanAccent
                            )
                        }
                    }

                    if (isSpeaking) {
                        OutlinedButton(
                            onClick = { stopSpeech() },
                            border = BorderStroke(1.dp, BkColors.RoseAccent),
                            modifier = Modifier.testTag("assistant_stop_button")
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = null, tint = BkColors.RoseAccent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Stop", color = BkColors.RoseAccent)
                        }
                    }
                }

                // Quick Voice Briefings
                Text(
                    text = "RINGKASAN SUARA CEPAT",
                    style = MaterialTheme.typography.labelMedium,
                    color = BkColors.TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BriefingButton(
                        label = "Bacakan Ringkasan",
                        onClick = {
                            onClearError()
                            speak(AnalysisEngine.buildAssistantBriefingScript(activeStudent, "ringkasan", selectedMatrixNode))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    BriefingButton(
                        label = "Strategi Kelas",
                        onClick = {
                            onClearError()
                            speak(AnalysisEngine.buildAssistantBriefingScript(activeStudent, "kelas", selectedMatrixNode))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BriefingButton(
                        label = "Saran Orang Tua",
                        onClick = {
                            onClearError()
                            speak(AnalysisEngine.buildAssistantBriefingScript(activeStudent, "ortu", selectedMatrixNode))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    BriefingButton(
                        label = "Simpul Matrix Aktif",
                        onClick = {
                            onClearError()
                            speak(AnalysisEngine.buildAssistantBriefingScript(activeStudent, "matrix", selectedMatrixNode))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (spokenTranscript.isNotBlank()) {
                    HudSubPanel(borderColor = BkColors.BorderCyan) {
                        Text(
                            text = "TEKS TERBACA:",
                            style = MaterialTheme.typography.labelSmall,
                            color = BkColors.CyanAccent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = spokenTranscript,
                            style = MaterialTheme.typography.bodySmall,
                            color = BkColors.TextPrimary
                        )
                    }
                }

                if (assistantState is AssistantUiState.Error) {
                    Surface(
                        color = BkColors.RoseBg,
                        border = BorderStroke(1.dp, BkColors.RoseAccent.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = assistantState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (!ttsError.isNullOrBlank()) {
                    Text(ttsError!!, style = MaterialTheme.typography.bodySmall, color = BkColors.AmberLight)
                }

                OutlinedTextField(
                    value = customInput,
                    onValueChange = { customInput = it },
                    label = {
                        Text(
                            if (activeStudent != null) {
                                "Tanya Gemini untuk ${activeStudent.nama}…"
                            } else {
                                "Tanya seputar konseling SD…"
                            }
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("assistant_question_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val q = customInput.trim()
                            if (q.isNotEmpty()) {
                                customInput = ""
                                onAskGemini(q)
                            }
                        },
                        enabled = customInput.isNotBlank() && assistantState !is AssistantUiState.Loading,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("assistant_ask_button")
                    ) {
                        if (assistantState is AssistantUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = BkColors.DeepSpace
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tanya & Bicara", fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = { speak(customInput) },
                        enabled = customInput.isNotBlank(),
                        modifier = Modifier.testTag("assistant_speak_direct_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bacakan")
                    }
                }
            }
        }
    }
}

@Composable
private fun BriefingButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = BkColors.SubPanelBg,
        border = BorderStroke(1.dp, BkColors.BorderCyan),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.RecordVoiceOver,
                contentDescription = null,
                tint = BkColors.CyanAccent,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = BkColors.TextPrimary
            )
        }
    }
}
