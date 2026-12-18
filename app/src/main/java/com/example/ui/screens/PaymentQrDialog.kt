package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.MadrasaHeaderIdentityBadge
import com.example.ui.viewmodel.PaymentInfo

@Composable
fun PaymentQrDialog(
    paymentInfo: PaymentInfo,
    isAdmin: Boolean,
    madrasaPhotoUrl: String = "",
    onDismiss: () -> Unit,
    onUpdatePaymentSettings: (phonePe: String, gPay: String, paytm: String, upiId: String, bankAccount: String, bankIfsc: String, bankName: String, bankBranch: String) -> Unit
) {
    val context = LocalContext.current
    var isEditingSettings by remember { mutableStateOf(false) }

    fun copyToClipboard(text: String, label: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "$label কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    MadrasaHeaderIdentityBadge(
                        photoUrl = madrasaPhotoUrl,
                        size = 38.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "চাঁদা ও অনুদান পরিশোধ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "PhonePe • Google Pay • Paytm • Bank",
                            fontSize = 10.5.sp,
                            color = com.example.ui.theme.LuxuryBrightGold
                        )
                    }
                }

                if (isAdmin) {
                    IconButton(onClick = { isEditingSettings = true }) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit Payment Numbers",
                            tint = com.example.ui.theme.LuxuryBrightGold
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
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // QR Code Display Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_payment_qr),
                            contentDescription = "Payment QR Code",
                            modifier = Modifier
                                .size(160.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = Color(0xFF062758),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "যে কোনো UPI অ্যাপ দিয়ে স্ক্যান করুন",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF062758)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Kolkata / Indian Payment Methods
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // PhonePe
                    PaymentMethodCard(
                        serviceName = "PhonePe",
                        badgeBg = Color(0xFF9333EA).copy(alpha = 0.24f),
                        badgeText = Color(0xFFE9D5FF),
                        accountNumber = paymentInfo.phonePeNumber,
                        note = "মোবাইল নম্বর",
                        onCopy = { copyToClipboard(paymentInfo.phonePeNumber, "PhonePe নম্বর") }
                    )

                    // Google Pay
                    PaymentMethodCard(
                        serviceName = "Google Pay",
                        badgeBg = Color(0xFF3B82F6).copy(alpha = 0.24f),
                        badgeText = Color(0xFFBFDBFE),
                        accountNumber = paymentInfo.googlePayNumber,
                        note = "মোবাইল নম্বর",
                        onCopy = { copyToClipboard(paymentInfo.googlePayNumber, "Google Pay নম্বর") }
                    )

                    // Paytm
                    PaymentMethodCard(
                        serviceName = "Paytm",
                        badgeBg = Color(0xFF0EA5E9).copy(alpha = 0.24f),
                        badgeText = Color(0xFF7DD3FC),
                        accountNumber = paymentInfo.paytmNumber,
                        note = "মোবাইল নম্বর",
                        onCopy = { copyToClipboard(paymentInfo.paytmNumber, "Paytm নম্বর") }
                    )

                    // UPI ID
                    PaymentMethodCard(
                        serviceName = "UPI ID",
                        badgeBg = com.example.ui.theme.LuxuryBrightGold.copy(alpha = 0.20f),
                        badgeText = com.example.ui.theme.LuxuryBrightGold,
                        accountNumber = paymentInfo.upiId,
                        note = "সরাসরি ট্রান্সফার",
                        onCopy = { copyToClipboard(paymentInfo.upiId, "UPI ID") }
                    )

                    // Bank Account Card
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = com.example.ui.theme.LuxuryBrightGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "ব্যাংক হিসাব বিবরণী (Bank Transfer)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = com.example.ui.theme.LuxuryBrightGold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(paymentInfo.bankName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                            Text("হিসাবের নাম: ${paymentInfo.bankAccountName}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("শাখা: ${paymentInfo.bankBranch}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "A/C: ${paymentInfo.bankAccountNumber}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "IFSC: ${paymentInfo.bankIfsc}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF93C5FD)
                                    )
                                }
                                IconButton(
                                    onClick = { copyToClipboard(paymentInfo.bankAccountNumber, "ব্যাংক একাউন্ট নম্বর") }
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = "Copy Account",
                                        tint = com.example.ui.theme.LuxuryBrightGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Important Reference Instruction
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📌 বিশেষ দ্রষ্টব্য: ${paymentInfo.referenceInstruction}",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("বন্ধ করুন")
            }
        }
    )

    // Edit Payment Settings Dialog
    if (isEditingSettings) {
        EditPaymentSettingsDialog(
            currentPhonePe = paymentInfo.phonePeNumber,
            currentGPay = paymentInfo.googlePayNumber,
            currentPaytm = paymentInfo.paytmNumber,
            currentUpiId = paymentInfo.upiId,
            currentBank = paymentInfo.bankAccountNumber,
            currentIfsc = paymentInfo.bankIfsc,
            currentBankName = paymentInfo.bankName,
            currentBankBranch = paymentInfo.bankBranch,
            onDismiss = { isEditingSettings = false },
            onSave = { phonePe, gPay, paytm, upiId, bank, ifsc, bankName, bankBranch ->
                onUpdatePaymentSettings(phonePe, gPay, paytm, upiId, bank, ifsc, bankName, bankBranch)
                isEditingSettings = false
            }
        )
    }
}

@Composable
fun PaymentMethodCard(
    serviceName: String,
    badgeBg: Color,
    badgeText: Color,
    accountNumber: String,
    note: String,
    onCopy: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = serviceName,
                            color = badgeText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(note, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = accountNumber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "কপি করুন",
                    tint = Color(0xFF66B2FF),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun EditPaymentSettingsDialog(
    currentPhonePe: String,
    currentGPay: String,
    currentPaytm: String,
    currentUpiId: String,
    currentBank: String,
    currentIfsc: String,
    currentBankName: String,
    currentBankBranch: String,
    onDismiss: () -> Unit,
    onSave: (phonePe: String, gPay: String, paytm: String, upiId: String, bank: String, ifsc: String, bankName: String, bankBranch: String) -> Unit
) {
    var phonePe by remember { mutableStateOf(currentPhonePe) }
    var gPay by remember { mutableStateOf(currentGPay) }
    var paytm by remember { mutableStateOf(currentPaytm) }
    var upiId by remember { mutableStateOf(currentUpiId) }
    var bank by remember { mutableStateOf(currentBank) }
    var ifsc by remember { mutableStateOf(currentIfsc) }
    var bankName by remember { mutableStateOf(currentBankName) }
    var bankBranch by remember { mutableStateOf(currentBankBranch) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("পেমেন্ট তথ্য সম্পাদনা (West Bengal / India)", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = phonePe,
                    onValueChange = { phonePe = it },
                    label = { Text("PhonePe নম্বর") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = gPay,
                    onValueChange = { gPay = it },
                    label = { Text("Google Pay নম্বর") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = paytm,
                    onValueChange = { paytm = it },
                    label = { Text("Paytm নম্বর") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("UPI ID (যেমন: madrasa@sbi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("ব্যাংকের নাম (যেমন: State Bank of India)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bankBranch,
                    onValueChange = { bankBranch = it },
                    label = { Text("শাখা (যেমন: কলকাতা পার্ক স্ট্রিট শাখা)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bank,
                    onValueChange = { bank = it },
                    label = { Text("ব্যাংক একাউন্ট নম্বর") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ifsc,
                    onValueChange = { ifsc = it },
                    label = { Text("ব্যাংক IFSC কোড") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(phonePe, gPay, paytm, upiId, bank, ifsc, bankName, bankBranch) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD6E9FF))
            ) { Text("বাতিল") }
        }
    )
}
