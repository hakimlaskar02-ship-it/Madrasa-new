package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.sync.CloudSyncStatus
import com.example.ui.components.MadrasaHeaderIdentityBadge
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.util.SmartImage
import com.example.ui.viewmodel.MadrasaProfile
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.Sand100
import com.example.ui.theme.SuccessGreen

@Composable
fun CloudSyncDialog(
    syncStatus: CloudSyncStatus,
    isAdmin: Boolean,
    madrasaProfile: MadrasaProfile = MadrasaProfile(),
    onDismiss: () -> Unit,
    onRefreshFromCloud: () -> Unit,
    onUploadAllToCloud: () -> Unit,
    onShareReportToWhatsApp: () -> Unit,
    onConfigureFirebase: (projectId: String, apiKey: String, appId: String) -> Boolean
) {
    val context = LocalContext.current
    val madrasaColors = LocalMadrasaColors.current
    var showConfigFields by remember { mutableStateOf(false) }
    var projectId by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var appId by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when (syncStatus) {
                            is CloudSyncStatus.Connected -> Icons.Default.CloudDone
                            is CloudSyncStatus.Syncing -> Icons.Default.CloudUpload
                            else -> Icons.Default.Cloud
                        },
                        contentDescription = null,
                        tint = when (syncStatus) {
                            is CloudSyncStatus.Connected -> SuccessGreen
                            is CloudSyncStatus.Syncing -> Gold600
                            else -> Emerald800
                        },
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "অনলাইন ক্লাউড সিঙ্ক",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "সকল সদস্যের ফোনে লাইভ আপডেট",
                            fontSize = 11.sp,
                            color = Emerald700
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // App Profile / Institutional Identity Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = madrasaColors.headerBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (madrasaProfile.photoUrl.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp)
                            ) {
                                SmartImage(
                                    model = madrasaProfile.photoUrl,
                                    contentDescription = madrasaProfile.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(104.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .background(
                                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, madrasaColors.headerBg.copy(alpha = 0.88f))
                                            )
                                        )
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MadrasaHeaderIdentityBadge(
                                photoUrl = madrasaProfile.photoUrl,
                                size = 44.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = madrasaProfile.name,
                                    color = madrasaColors.headerAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = madrasaProfile.address,
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = madrasaProfile.establishedYear,
                                    color = madrasaColors.headerSubtext.copy(alpha = 0.85f),
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }
                }

                // Sync Status Banner
                val (statusBg, statusBorder, statusText, statusSubtext, statusIconTint) = when (syncStatus) {
                    is CloudSyncStatus.Connected -> Tuple5(
                        if (madrasaColors.isDark) Color(0xFF063827) else Color(0xFFE8F5E9),
                        SuccessGreen.copy(alpha = 0.5f),
                        "🟢 লাইভ ক্লাউড ডাটাবেজ সক্রিয়",
                        "অ্যাডমিন কোনো তথ্য পরিবর্তন করলে সকল সদস্যের ফোনে স্বয়ংক্রিয়ভাবে আপডেট চলে যাবে।",
                        if (madrasaColors.isDark) com.example.ui.theme.LuxuryMintGreen else SuccessGreen
                    )
                    is CloudSyncStatus.Syncing -> Tuple5(
                        if (madrasaColors.isDark) Color(0xFF332607) else Gold100,
                        Gold500.copy(alpha = 0.5f),
                        "🔄 ক্লাউডে তথ্য আদান-প্রদান হচ্ছে...",
                        syncStatus.message,
                        if (madrasaColors.isDark) com.example.ui.theme.LuxuryBrightGold else Gold600
                    )
                    is CloudSyncStatus.Error -> Tuple5(
                        if (madrasaColors.isDark) Color(0xFF3B0D0D) else Color(0xFFFFEBEE),
                        DangerRed.copy(alpha = 0.5f),
                        "⚠️ ক্লাউড সংযোগে ত্রুটি",
                        syncStatus.message,
                        if (madrasaColors.isDark) com.example.ui.theme.DangerCoral else DangerRed
                    )
                    else -> Tuple5(
                        MaterialTheme.colorScheme.surfaceVariant,
                        Gold400.copy(alpha = 0.35f),
                        "📱 লোকাল মেমোরি মোড (একই ফোন)",
                        "তথ্যগুলো বর্তমানে এই ফোনে সংরক্ষিত আছে। সবার ফোনে লাইভ দেখতে ক্লাউড কানেক্ট করুন বা হোয়াটসঅ্যাপে স্টেটমেন্ট শেয়ার করুন।",
                        if (madrasaColors.isDark) com.example.ui.theme.LuxuryBrightGold else Emerald800
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = statusBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, statusBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = statusText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = statusIconTint
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = statusSubtext,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                }

                // How it works explanation card
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "কীভাবে সবার ফোনে কাজ করবে?",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "১. অ্যাডমিন পিন কোড দিয়ে লগইন করে কোনো নতুন সদস্য, চাঁদা গ্রহণ, খরচ বা নোটিশ যোগ/এডিট করবেন।\n" +
                                    "২. এই তথ্য সরাসরি অনলাইন ক্লাউডে (Firebase) চলে যাবে।\n" +
                                    "৩. অন্যান্য সাধারণ সদস্যরা তাদের নিজস্ব ফোনে অ্যাপটি চালু করলেই সাথে সাথে রিয়েল-টাইমে নতুন তথ্য দেখতে পাবেন।",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 17.sp
                        )
                    }
                }

                // Action Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pull / Refresh data from cloud button
                    Button(
                        onClick = {
                            onRefreshFromCloud()
                            Toast.makeText(context, "ক্লাউড থেকে ডাটা আনা হচ্ছে...", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ক্লাউড থেকে ডাটা আনুন (Refresh)", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }

                    // Upload all data to cloud button (Admin)
                    if (isAdmin) {
                        OutlinedButton(
                            onClick = {
                                onUploadAllToCloud()
                                Toast.makeText(context, "ক্লাউডে তথ্য আপলোড শুরু হয়েছে", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("লোকাল তথ্য ক্লাউডে আপলোড করুন", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // Share Full Report to WhatsApp button
                    OutlinedButton(
                        onClick = onShareReportToWhatsApp,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("সব মাসের ফুল রিপোর্ট দেখুন ও WhatsApp শেয়ার", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }

                    // Custom Firebase Config Toggle (for Admin)
                    if (isAdmin) {
                        TextButton(
                            onClick = { showConfigFields = !showConfigFields },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = Gold600, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showConfigFields) "Firebase সেটিংস লুকান" else "Firebase প্রোজেক্ট সেটিংস (ঐচ্ছিক)",
                                color = Gold600,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Expandable Firebase Config Fields
                if (showConfigFields && isAdmin) {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Sand100),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Firebase Credentials (সরাসরি নিজস্ব প্রজেক্ট লিঙ্ক):",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = projectId,
                                onValueChange = { projectId = it },
                                label = { Text("Firebase Project ID") },
                                placeholder = { Text("যেমন: azgar-madrasa") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = apiKey,
                                onValueChange = { apiKey = it },
                                label = { Text("Web API Key") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = appId,
                                onValueChange = { appId = it },
                                label = { Text("Application ID (App ID)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (projectId.isNotBlank() && apiKey.isNotBlank()) {
                                        val success = onConfigureFirebase(projectId, apiKey, appId)
                                        if (success) {
                                            Toast.makeText(context, "Firebase সফলভাবে সংযুক্ত হয়েছে!", Toast.LENGTH_SHORT).show()
                                            showConfigFields = false
                                        } else {
                                            Toast.makeText(context, "সংযোগ ব্যর্থ হয়েছে!", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        Toast.makeText(context, "Project ID এবং API Key আবশ্যক", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("সংরক্ষণ ও সংযোগ করুন", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Emerald800)
            ) {
                Text("ঠিক আছে")
            }
        }
    )
}

// Helper 5-tuple
private data class Tuple5<A, B, C, D, E>(
    val a: A, val b: B, val c: C, val d: D, val e: E
)

private val Gold400 = Color(0xFFE5B045)
