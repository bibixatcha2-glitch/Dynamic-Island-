package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AiUiState
import com.example.model.ChatEntry
import com.example.model.TranslateLang
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentMint

@Composable
fun AiStudioScreen(
    chatHistory: List<ChatEntry>,
    assistantState: AiUiState,
    translateState: AiUiState,
    sourceLang: TranslateLang,
    targetLang: TranslateLang,
    clipboardText: String?,
    accentColor: Color,
    onSendPrompt: (String, Boolean) -> Unit,
    onClearChat: () -> Unit,
    onSelectSourceLang: (TranslateLang) -> Unit,
    onSelectTargetLang: (TranslateLang) -> Unit,
    onSwapLangs: () -> Unit,
    onTranslate: (String, Boolean) -> Unit,
    onCopyText: (String) -> Unit,
    onStartVoiceInput: ((String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var modeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = AI Yordamchi, 1 = Live Tarjima
    var promptInput by remember { mutableStateOf("") }
    var translateInput by remember { mutableStateOf("") }
    var pushToIsland by remember { mutableStateOf(true) }

    Column(modifier = modifier.fillMaxSize()) {
        // Header + Mode Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AI Studio",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Dynamic Island ichida Gemini yordamchi va tarjimon",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (modeTab == 0 && chatHistory.isNotEmpty()) {
                    IconButton(onClick = onClearChat) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.action_clear),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StudioTabButton(
                    label = "AI Yordamchi",
                    icon = Icons.Rounded.AutoAwesome,
                    selected = modeTab == 0,
                    accent = accentColor,
                    testTag = "ai_tab_assistant",
                    onClick = { modeTab = 0 },
                    modifier = Modifier.weight(1f)
                )
                StudioTabButton(
                    label = "Live Tarjima",
                    icon = Icons.Rounded.Translate,
                    selected = modeTab == 1,
                    accent = AccentCyan,
                    testTag = "ai_tab_translate",
                    onClick = { modeTab = 1 },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Javobni orolchada ham ko‘rsatish",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Switch(
                    checked = pushToIsland,
                    onCheckedChange = { pushToIsland = it }
                )
            }
        }

        if (modeTab == 0) {
            // AI Assistant Chat
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (chatHistory.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = accentColor, modifier = Modifier.size(28.dp))
                                Text(
                                    text = "Tezkor savol bering yoki buyruq tanlang",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Javoblar real vaqtda ham shu yerda, ham Dynamic Island orolchasida paydo bo‘ladi.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val chips = listOf(
                                    "Dynamic Island batareyani qanday tejaydi?",
                                    "Bugungi kun uchun 3 ta samarali maslahat ber",
                                    "Ushbu xabarni qisqartir: ertaga soat 10:00 da loyiha bo‘yicha muhokama bo‘ladi"
                                )
                                chips.forEach { sample ->
                                    Surface(
                                        onClick = { onSendPrompt(sample, pushToIsland) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = sample,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(chatHistory, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (msg.isUser) accentColor else MaterialTheme.colorScheme.surface,
                                border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth(0.88f)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    if (!msg.isUser && msg.text.isEmpty() && msg.isStreaming) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(
                                                color = accentColor,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                "Javob yozilmoqda...",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (msg.isUser) Color(0xFF0A0B0F) else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (assistantState is AiUiState.Error) {
                    item {
                        Surface(
                            color = AccentCoral.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = assistantState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = AccentCoral,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = { onStartVoiceInput { spoken -> promptInput = spoken } },
                    modifier = Modifier.testTag("ai_voice_button")
                ) {
                    Icon(Icons.Rounded.Mic, stringResource(R.string.cd_voice_input), tint = accentColor)
                }
                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { promptInput = it },
                    placeholder = { Text("Savol yozing...") },
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )
                IconButton(
                    onClick = {
                        if (promptInput.isNotBlank()) {
                            onSendPrompt(promptInput, pushToIsland)
                            promptInput = ""
                        }
                    },
                    enabled = promptInput.isNotBlank() && assistantState !is AiUiState.Loading,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (promptInput.isNotBlank()) accentColor else MaterialTheme.colorScheme.surfaceVariant)
                        .testTag("ai_send_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        stringResource(R.string.cd_send),
                        tint = if (promptInput.isNotBlank()) Color(0xFF0A0B0F) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // Live Translate Mode
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Qaysi tildan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(TranslateLang.entries) { lang ->
                                    Surface(
                                        onClick = { onSelectSourceLang(lang) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (lang == sourceLang) AccentCyan else MaterialTheme.colorScheme.surface
                                    ) {
                                        Text(
                                            lang.labelUz,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (lang == sourceLang) Color(0xFF041824) else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                        IconButton(onClick = onSwapLangs) {
                            Icon(Icons.Rounded.SwapHoriz, stringResource(R.string.cd_swap_langs), tint = AccentCyan)
                        }
                    }
                }

                item {
                    Column {
                        Text("Qaysi tilga", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(TranslateLang.entries) { lang ->
                                Surface(
                                    onClick = { onSelectTargetLang(lang) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (lang == targetLang) accentColor else MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        lang.labelUz,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (lang == targetLang) Color(0xFF0A0B0F) else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = translateInput,
                        onValueChange = { translateInput = it },
                        label = { Text("${sourceLang.labelUz} matn kiriting") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("translate_input")
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (!clipboardText.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = { translateInput = clipboardText },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.ContentPaste, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Clipboard")
                            }
                        }
                        Button(
                            onClick = { onTranslate(translateInput, pushToIsland) },
                            enabled = translateInput.isNotBlank() && translateState !is AiUiState.Loading,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color(0xFF041824)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("translate_button")
                        ) {
                            Icon(Icons.Rounded.Translate, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tarjima qilish")
                        }
                    }
                }

                item {
                    when (translateState) {
                        AiUiState.Idle -> Unit
                        AiUiState.Loading -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(color = AccentCyan, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Tarjima qilinmoqda...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        is AiUiState.Streaming, is AiUiState.Success -> {
                            val resultText = if (translateState is AiUiState.Streaming) translateState.text else (translateState as AiUiState.Success).text
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            targetLang.labelUz,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AccentMint,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(onClick = { onCopyText(resultText) }) {
                                            Icon(Icons.Rounded.ContentCopy, stringResource(R.string.action_copy), tint = AccentCyan)
                                        }
                                    }
                                    Text(
                                        resultText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        is AiUiState.Error -> {
                            Surface(
                                color = AccentCoral.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    translateState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AccentCoral,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else Color.Transparent,
        modifier = modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
