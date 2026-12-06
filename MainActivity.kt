package uk.co.scamshield

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DeepTeal = Color(0xFF082F35)
private val PanelTeal = Color(0xFF10464D)
private val Aqua = Color(0xFF48D6C6)
private val Coral = Color(0xFFFF826F)
private val SoftWhite = Color(0xFFF2FAF8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedText = if (intent?.action == Intent.ACTION_SEND) {
            intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        } else ""
        setContent { ScamShieldApp(sharedText) }
    }
}

@Composable
fun ScamShieldApp(initialSharedText: String) {
    var input by remember { mutableStateOf(initialSharedText) }
    var result by remember { mutableStateOf<ScanResult?>(null) }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Aqua,
        background = DeepTeal,
        surface = PanelTeal,
        onPrimary = DeepTeal,
        onBackground = SoftWhite,
        onSurface = SoftWhite
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = DeepTeal) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("◉", color = Aqua, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("SCAMSHIELD UK", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Your everyday digital safety companion", color = Aqua, fontSize = 12.sp)
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = PanelTeal),
                    shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Stay one step ahead", color = SoftWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Check suspicious messages and links before you act.", color = SoftWhite.copy(alpha = .82f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = Aqua)
                            Spacer(Modifier.width(8.dp))
                            Text("Privacy-first checks on your device", color = Aqua, fontSize = 12.sp)
                        }
                    }
                }

                Text("CHECK SOMETHING", color = Aqua, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it; result = null },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    label = { Text("Paste a message or link") },
                    placeholder = { Text("Or share text here from another app…") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Aqua,
                        unfocusedBorderColor = SoftWhite.copy(alpha = .35f),
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite,
                        focusedLabelColor = Aqua,
                        unfocusedLabelColor = SoftWhite.copy(alpha = .7f)
                    )
                )
                Button(
                    onClick = { result = LocalChecks.analyse(input) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Aqua, contentColor = DeepTeal),
                    enabled = input.isNotBlank()
                ) {
                    Icon(Icons.Default.Security, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Check for warning signs", fontWeight = FontWeight.Bold)
                }

                result?.let { ScanResultCard(it) }

                Text("PROTECTION TOOLS", color = Aqua, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                ToolCard(Icons.Default.Share, "Share to ScamShield", "Use your phone's Share menu to send suspicious text here.")
                ToolCard(Icons.Default.QrCodeScanner, "QR code checker", "QR scanning is planned for the next build.")
                ToolCard(Icons.Default.Link, "Website safety", "We will add reputable threat-intelligence checks after validation.")

                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF153B40)),
                    shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = Coral)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Early prototype: this version uses basic on-device warning signs only. A clean result does not prove a message, link or caller is safe. Never share passwords, one-time codes or banking details.",
                            color = SoftWhite.copy(alpha = .9f), fontSize = 12.sp
                        )
                    }
                }
                Text("SCAMSHIELD UK • BUILD 0.1.0", color = SoftWhite.copy(alpha = .45f), fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

data class ScanResult(val level: String, val reasons: List<String>, val advice: String)

object LocalChecks {
    fun analyse(raw: String): ScanResult {
        val text = raw.lowercase()
        val reasons = mutableListOf<String>()
        val urgent = listOf("act now", "within 24 hours", "immediately", "final warning", "account will be closed")
        val credential = listOf("password", "one-time passcode", "verification code", "security code", "pin number")
        val payment = listOf("gift card", "crypto", "cryptocurrency", "pay a fee", "bank transfer")
        val impersonation = listOf("hmrc", "royal mail", "dvla", "your bank", "police", "action fraud")

        if (urgent.any { text.contains(it) }) reasons += "Pressure or urgency language"
        if (credential.any { text.contains(it) }) reasons += "Request or mention of sensitive security details"
        if (payment.any { text.contains(it) }) reasons += "Unusual or potentially risky payment method"
        if (impersonation.any { text.contains(it) }) reasons += "Possible impersonation of a trusted organisation"
        if (Regex("https?://|www\\.").containsMatchIn(text)) reasons += "Contains a web link that has not been reputation-checked"
        if (Regex("\\b\\d{5,}\\b").containsMatchIn(text)) reasons += "Contains a long number; check whether it is being used to pressure you"

        val level = when {
            reasons.size >= 3 -> "HIGHER RISK SIGNS"
            reasons.isNotEmpty() -> "CAUTION"
            else -> "NO COMMON WARNING SIGNS FOUND"
        }
        val advice = when {
            reasons.size >= 3 -> "Do not click, pay or reply yet. Verify independently using the organisation's official app or a number you already trust."
            reasons.isNotEmpty() -> "Pause and verify the sender independently. Do not use contact details or links in the message."
            else -> "This basic check found no listed warning signs. That does not mean the content is safe; verify unexpected requests independently."
        }
        return ScanResult(level, reasons, advice)
    }
}

@Composable
fun ScanResultCard(result: ScanResult) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF173E43)),
        shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(result.level, color = if (result.level == "HIGHER RISK SIGNS") Coral else Aqua,
                fontWeight = FontWeight.Bold)
            if (result.reasons.isEmpty()) Text("No matching patterns were detected.", color = SoftWhite)
            result.reasons.forEach { Text("• $it", color = SoftWhite, fontSize = 13.sp) }
            Divider(color = SoftWhite.copy(alpha = .18f))
            Text(result.advice, color = SoftWhite, fontSize = 13.sp)
        }
    }
}

@Composable
fun ToolCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = PanelTeal),
        shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Aqua, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = SoftWhite, fontWeight = FontWeight.SemiBold)
                Text(detail, color = SoftWhite.copy(alpha = .7f), fontSize = 12.sp)
            }
        }
    }
}
