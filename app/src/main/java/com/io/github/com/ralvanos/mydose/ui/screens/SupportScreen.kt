package com.io.github.com.ralvanos.mydose.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feedback & Support") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Feedback", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Questions, ideas, or bug reports are welcome.")
            
            Text("ralvanos@protonmail.com", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:ralvanos@protonmail.com")
                        putExtra(Intent.EXTRA_SUBJECT, "mydose Feedback")
                    }
                    context.startActivity(Intent.createChooser(intent, "Send email"))
                }) {
                    Icon(Icons.Default.Email, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 4.dp))
                    Text("Open in email app")
                }
                IconButton(onClick = {
                    copyToClipboard(context, "ralvanos@protonmail.com")
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy email")
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Support the app", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Designed to be fully free and ad-free for everyone to use. I welcome any constructive feedback. My goal is to make more apps like this—simple, enjoyable, and without the hassles of ads or paywalls.")
            Text("If you'd like to support my work, donations are completely voluntary and always appreciated. For those who choose to contribute and would like recognition, I'll gladly find a way to feature your name. If you're interested in collaborating, sharing ideas, or brainstorming future apps together, I'd love to connect!")
            
            Text("\"Doubt kills more dreams than failure ever will\" - Suzy Kassem", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Light)

            CryptoAddressItem(label = "Bitcoin", address = "bc1qm0pwaxjyd809v7d606duklmcujn9sygnkgyunx", context = context)
            CryptoAddressItem(label = "Monero", address = "82sVJnuXRSRGv8RnZGPhpQYssmSAQXT8aXu81CB9iifMB73HKmuMcGNWxmV5s8ELUoaHtJeY13akB7m5f6DMjCDW1mFjtKV", context = context)
        }
    }
}

@Composable
private fun CryptoAddressItem(label: String, address: String, context: Context) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(address, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 4.dp))
            TextButton(
                onClick = { copyToClipboard(context, address) },
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text("Copy $label address")
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Copied Text", text)
    clipboard.setPrimaryClip(clip)
}
