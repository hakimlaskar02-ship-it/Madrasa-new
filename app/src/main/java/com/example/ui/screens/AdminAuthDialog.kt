package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.MadrasaCrestLogo
import com.example.ui.components.MadrasaHeaderIdentityBadge
import com.example.ui.theme.DangerRed
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald800
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.SuccessGreen
import com.example.ui.util.ImagePickerOptionDialog
import com.example.ui.util.ImageUtils
import com.example.ui.util.SmartImage
import com.example.ui.viewmodel.MadrasaProfile

@Composable
fun AdminAuthDialog(
    isAdmin: Boolean,
    madrasaProfile: MadrasaProfile,
    onUnlock: (String) -> Boolean,
    onLock: () -> Unit,
    onChangePin: (oldPin: String, newPin: String) -> Boolean,
    onUpdateMadrasaPhoto: (String) -> Unit,
    onUpdateMadrasaProfile: (name: String, subtitle: String, address: String, establishedYear: String, aboutText: String, photoUrl: String) -> Unit,
    onResetDues: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val madrasaColors = LocalMadrasaColors.current

    var pinInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showImagePickerDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val encoded = ImageUtils.bitmapToBase64(bitmap, maxDimension = 1080, quality = 80)
            if (encoded.isNotBlank()) {
                onUpdateMadrasaPhoto(encoded)
                Toast.makeText(context, "মাদ্রাসার আসল ছবি সংরক্ষণ ও ক্লাউডে সিঙ্ক হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "ক্যামেরা ব্যবহারের অনুমতি প্রয়োজন", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = ImageUtils.uriToBase64(context, uri, maxDimension = 1080, quality = 80)
            if (encoded.isNotBlank()) {
                onUpdateMadrasaPhoto(encoded)
                Toast.makeText(context, "মাদ্রাসার আসল ছবি সংরক্ষণ ও ক্লাউডে সিঙ্ক হয়েছে", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "ছবি প্রসেস করা যায়নি, অন্য ছবি চেষ্টা করুন", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (isAdmin) {
        // Admin Settings & Institutional Photo Management Dialog
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LockOpen, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("অ্যাডমিন সেটিংস ও প্রোফাইল", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "আপনি বর্তমানে পূর্ণ অ্যাডমিন সুবিধায় যুক্ত আছেন। মাদ্রাসার আসল ভবনের ছবি আপলোড করলে তা ক্লাউডের মাধ্যমে সকল সদস্যের অ্যাপে স্বয়ংক্রিয়ভাবে প্রদর্শিত হবে।",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(11.dp)
                        )
                    }

                    // Real Madrasa Building Photo Upload & Profile Card
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "মাদ্রাসার আসল ভবনের ছবি",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = com.example.ui.theme.LuxuryBrightGold
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(132.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, madrasaColors.headerAccent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                    .background(madrasaColors.headerBg),
                                contentAlignment = Alignment.Center
                            ) {
                                if (madrasaProfile.photoUrl.isNotBlank()) {
                                    SmartImage(
                                        model = madrasaProfile.photoUrl,
                                        contentDescription = madrasaProfile.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, madrasaColors.headerBg.copy(alpha = 0.6f))
                                                )
                                            )
                                    )
                                    Text(
                                        text = madrasaProfile.name,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(8.dp)
                                    )
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        MadrasaCrestLogo(size = 44.dp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "এখনো আসল ছবি আপলোড করা হয়নি",
                                            color = Color.White,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showImagePickerDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_upload_madrasa_photo_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (madrasaProfile.photoUrl.isNotBlank()) "ছবি পরিবর্তন" else "ছবি আপলোড",
                                        fontSize = 12.sp
                                    )
                                }

                                if (madrasaProfile.photoUrl.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            onUpdateMadrasaPhoto("")
                                            Toast.makeText(context, "ছবি সরানো হয়েছে", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = com.example.ui.theme.DangerCoral),
                                        border = BorderStroke(1.dp, com.example.ui.theme.DangerCoral.copy(alpha = 0.55f)),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "ছবি মুছুন", modifier = Modifier.size(17.dp))
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = { showEditProfileDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF93C5FD)),
                                border = BorderStroke(1.dp, Color(0xFF5CA4FF)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("মাদ্রাসার নাম, ঠিকানা ও পরিচিতি সম্পাদনা", fontSize = 12.sp)
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { showChangePinDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF93C5FD)),
                        border = BorderStroke(1.dp, Color(0xFF5CA4FF)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("অ্যাডমিন পিন পরিবর্তন করুন", fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = { showResetConfirmDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = com.example.ui.theme.DangerCoral),
                        border = BorderStroke(1.dp, com.example.ui.theme.DangerCoral.copy(alpha = 0.55f))
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("সব চাঁদার হিসাব শূন্য (০) করুন", fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLock()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("লগআউট (সাধারণ দর্শক মোড)")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD6E9FF))
                ) {
                    Text("বন্ধ করুন")
                }
            }
        )
    } else {
        // Admin Login Screen with Real Madrasa Photo Banner
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = com.example.ui.theme.LuxuryBrightGold, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("অ্যাডমিন লগইন", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Elegant Institutional Photo Banner on Login Screen
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, madrasaColors.headerAccent.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(madrasaColors.headerBgSecondary, madrasaColors.headerBg)
                                )
                            )
                    ) {
                        if (madrasaProfile.photoUrl.isNotBlank()) {
                            SmartImage(
                                model = madrasaProfile.photoUrl,
                                contentDescription = madrasaProfile.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Dark Emerald overlay keeping building visible and text sharp
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            madrasaColors.headerBg.copy(alpha = if (madrasaProfile.photoUrl.isNotBlank()) 0.35f else 0.7f),
                                            madrasaColors.headerBg.copy(alpha = if (madrasaProfile.photoUrl.isNotBlank()) 0.85f else 0.92f)
                                        )
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MadrasaHeaderIdentityBadge(
                                photoUrl = madrasaProfile.photoUrl,
                                size = 40.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = madrasaProfile.name,
                                    color = madrasaColors.headerAccent,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = madrasaProfile.address,
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "তথ্য যোগ, ছবি পরিবর্তন বা সম্পাদনার জন্য মাদ্রাসার গোপন অ্যাডমিন পাসওয়ার্ড প্রদান করুন।",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            if (it.length <= 32) {
                                pinInput = it
                                errorMessage = ""
                            }
                        },
                        label = { Text("অ্যাডমিন পাসওয়ার্ড") },
                        placeholder = { Text("পাসওয়ার্ড লিখুন") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input"),
                        isError = errorMessage.isNotBlank()
                    )

                    if (errorMessage.isNotBlank()) {
                        Text(
                            text = errorMessage,
                            color = com.example.ui.theme.DangerCoral,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val success = onUnlock(pinInput)
                        if (success) {
                            onDismiss()
                        } else {
                            errorMessage = "ভুল পাসওয়ার্ড! পুনরায় চেষ্টা করুন।"
                        }
                    },
                    modifier = Modifier.testTag("admin_login_submit_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                ) {
                    Text("লগইন করুন")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD6E9FF))
                ) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (showImagePickerDialog) {
        ImagePickerOptionDialog(
            onDismiss = { showImagePickerDialog = false },
            onPickFromGallery = {
                galleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onTakePhoto = {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPermission) {
                    cameraLauncher.launch(null)
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
        )
    }

    if (showEditProfileDialog) {
        EditMadrasaProfileDialog(
            profile = madrasaProfile,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, subtitle, address, established, about ->
                onUpdateMadrasaProfile(name, subtitle, address, established, about, madrasaProfile.photoUrl)
                showEditProfileDialog = false
                Toast.makeText(context, "মাদ্রাসার পরিচিতি আপডেট ও সিঙ্ক হয়েছে", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Change PIN Dialog
    if (showChangePinDialog) {
        ChangePinDialog(
            onDismiss = { showChangePinDialog = false },
            onChangePin = { old, new ->
                val success = onChangePin(old, new)
                if (success) {
                    showChangePinDialog = false
                }
                success
            }
        )
    }

    // Reset All Dues Confirmation Dialog
    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("চাঁদা ও তহবিল ০ করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text("এটি সকল সদস্যের বর্তমান ও অতীতের পরিশোধিত চাঁদার রেকর্ড মুছে দেবে এবং অ্যাপটি একদম ফ্রেশ ০ টাকা দেখাবে। আপনি যখন নতুন করে চাঁদা এন্ট্রি করবেন তখন পুনরায় হিসাব যুক্ত হবে।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDues()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("হ্যাঁ, সব ০ করুন")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirmDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD6E9FF))
                ) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
fun EditMadrasaProfileDialog(
    profile: MadrasaProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, subtitle: String, address: String, establishedYear: String, aboutText: String) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var subtitle by remember { mutableStateOf(profile.subtitle) }
    var address by remember { mutableStateOf(profile.address) }
    var establishedYear by remember { mutableStateOf(profile.establishedYear) }
    var aboutText by remember { mutableStateOf(profile.aboutText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("মাদ্রাসা পরিচিতি সম্পাদনা", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("মাদ্রাসার নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("কমিটি উপশিরোনাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("ঠিকানা / এলাকা") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = establishedYear,
                    onValueChange = { establishedYear = it },
                    label = { Text("প্রতিষ্ঠাকাল") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = aboutText,
                    onValueChange = { aboutText = it },
                    label = { Text("প্রতিষ্ঠান পরিচিতি ও লক্ষ্য") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, subtitle, address, establishedYear, aboutText) },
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

@Composable
fun ChangePinDialog(
    onDismiss: () -> Unit,
    onChangePin: (String, String) -> Boolean
) {
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন পিন সেট করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = oldPin,
                    onValueChange = { oldPin = it },
                    label = { Text("বর্তমান পিন") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it },
                    label = { Text("নতুন পিন (কমপক্ষে ৪ সংখ্যা)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it },
                    label = { Text("নতুন পিন নিশ্চিত করুন") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg.isNotBlank()) {
                    Text(errorMsg, color = com.example.ui.theme.DangerCoral, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newPin != confirmPin) {
                        errorMsg = "নতুন পিন দুটি মেলেনি!"
                    } else if (newPin.length < 4) {
                        errorMsg = "পিন কমপক্ষে ৪ সংখ্যার হতে হবে!"
                    } else {
                        val ok = onChangePin(oldPin, newPin)
                        if (!ok) {
                            errorMsg = "বর্তমান পিন সঠিক নয়!"
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            ) {
                Text("পরিবর্তন করুন")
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
