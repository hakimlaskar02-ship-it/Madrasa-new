package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Member
import com.example.ui.components.BengaliNumberUtils
import com.example.ui.theme.DangerRed
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.Sand100
import com.example.ui.util.ImagePickerOptionDialog
import com.example.ui.util.ImageUtils
import com.example.ui.util.SmartImage

private val AVATAR_COLORS = listOf(
    Color(0xFF064E3B),
    Color(0xFF0F766E),
    Color(0xFFB45309),
    Color(0xFF1E3A8A),
    Color(0xFF4C1D95),
    Color(0xFF701A75)
)

private val DESIGNATION_OPTIONS = listOf(
    "সভাপতি",
    "সহ-সভাপতি",
    "সাধারণ সম্পাদক",
    "যুগ্ম সাধারণ সম্পাদক",
    "কোষাধ্যক্ষ",
    "সহ-কোষাধ্যক্ষ",
    "সাংগঠনিক সম্পাদক",
    "প্রচার সম্পাদক",
    "কার্যনির্বাহী সদস্য",
    "সম্মানিত উপদেষ্টা",
    "সাধারণ সদস্য"
)

@Composable
fun MembersScreen(
    members: List<Member>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedDesignation: String,
    onDesignationSelected: (String) -> Unit,
    isAdmin: Boolean,
    onAddMember: (name: String, phone: String, address: String, designation: String, due: Int, photoUrl: String) -> Unit,
    onUpdateMember: (Member) -> Unit,
    onDeleteMember: (Member) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var memberToEdit by remember { mutableStateOf<Member?>(null) }
    var memberToDelete by remember { mutableStateOf<Member?>(null) }
    var memberToViewDetails by remember { mutableStateOf<Member?>(null) }

    val filterChips = listOf("সব") + DESIGNATION_OPTIONS.take(5)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = Color(0xFFD97706),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(bottom = 72.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "নতুন সদস্য")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("নতুন সদস্য", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Header Bar with high-contrast background
            Surface(
                color = Color(0xFF041810),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "কমিটির সদস্যবৃন্দ",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "মোট ${BengaliNumberUtils.toBengali(members.size)} জন সদস্য নিবন্ধিত",
                                color = Color(0xFFFDE047),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (isAdmin) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0xFFD97706).copy(alpha = 0.3f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE047).copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "অ্যাডমিন মোড",
                                    color = Color(0xFFFDE047),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search Input with crisp high-contrast styling
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("নাম, মোবাইল বা পদবি দিয়ে খুঁজুন...", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f)) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFFFDE047))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.White)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF0E3324),
                            unfocusedContainerColor = Color(0xFF092419),
                            focusedBorderColor = Color(0xFFFDE047),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                        )
                    )
                }
            }

            // Designation Filter Scrollable Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterChips.forEach { designation ->
                    val isSelected = selectedDesignation == designation
                    FilterChip(
                        selected = isSelected,
                        onClick = { onDesignationSelected(designation) },
                        label = { Text(designation, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }

            // Members List
            if (members.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(54.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "কোনো সদস্য পাওয়া যায়নি",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(members, key = { it.id }) { member ->
                        MemberCard(
                            member = member,
                            isAdmin = isAdmin,
                            onCardClick = { memberToViewDetails = member },
                            onEditClick = { memberToEdit = member },
                            onDeleteClick = { memberToDelete = member },
                            onCallClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.phone}"))
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }
    }

    // Add Member Dialog
    if (showAddDialog) {
        MemberFormDialog(
            title = "নতুন সদস্য যোগ করুন",
            initialName = "",
            initialPhone = "",
            initialAddress = "",
            initialDesignation = "সাধারণ সদস্য",
            initialDue = 500,
            initialPhotoUrl = "",
            onDismiss = { showAddDialog = false },
            onSave = { name, phone, address, designation, due, photoUrl ->
                onAddMember(name, phone, address, designation, due, photoUrl)
                showAddDialog = false
            }
        )
    }

    // Edit Member Dialog
    memberToEdit?.let { member ->
        MemberFormDialog(
            title = "সদস্য তথ্য সম্পাদনা",
            initialName = member.name,
            initialPhone = member.phone,
            initialAddress = member.address,
            initialDesignation = member.designation,
            initialDue = member.monthlyDue,
            initialPhotoUrl = member.photoUrl,
            onDismiss = { memberToEdit = null },
            onSave = { name, phone, address, designation, due, photoUrl ->
                onUpdateMember(
                    member.copy(
                        name = name,
                        phone = phone,
                        address = address,
                        designation = designation,
                        monthlyDue = due,
                        photoUrl = photoUrl
                    )
                )
                memberToEdit = null
            }
        )
    }

    // Delete Confirmation Dialog
    memberToDelete?.let { member ->
        AlertDialog(
            onDismissRequest = { memberToDelete = null },
            title = { Text("সদস্য মুছে ফেলবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text("${member.name} কে সদস্য তালিকা থেকে মুছে ফেলতে চান? ডাটাবেস থেকে এটি সাথে সাথে সবার ফোন থেকেও মুছে যাবে।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMember(member)
                        memberToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { memberToDelete = null }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // Member Details View Dialog
    memberToViewDetails?.let { member ->
        MemberDetailsDialog(
            member = member,
            isAdmin = isAdmin,
            onDismiss = { memberToViewDetails = null },
            onEdit = {
                memberToViewDetails = null
                memberToEdit = member
            },
            onCall = {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.phone}"))
                context.startActivity(intent)
            }
        )
    }
}

@Composable
fun MemberCard(
    member: Member,
    isAdmin: Boolean,
    onCardClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onCallClick: () -> Unit
) {
    val initial = if (member.name.isNotBlank()) member.name.take(1) else "স"
    val avatarBg = AVATAR_COLORS[member.avatarColorIndex % AVATAR_COLORS.size]

    Card(
        onClick = onCardClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar Circle with Photo Support
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                if (member.photoUrl.isNotBlank()) {
                    SmartImage(
                        model = member.photoUrl,
                        contentDescription = member.name,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = initial,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = initial,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Member Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = member.designation,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "চাঁদা: ${BengaliNumberUtils.formatTaka(member.monthlyDue)}/মাস",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = member.phone,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Action Buttons
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onCallClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Call",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (isAdmin) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = DangerRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberFormDialog(
    title: String,
    initialName: String,
    initialPhone: String,
    initialAddress: String,
    initialDesignation: String,
    initialDue: Int,
    initialPhotoUrl: String = "",
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, address: String, designation: String, due: Int, photoUrl: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    var address by remember { mutableStateOf(initialAddress) }
    var designation by remember { mutableStateOf(initialDesignation) }
    var dueText by remember { mutableStateOf(initialDue.toString()) }
    var photoUrl by remember { mutableStateOf(initialPhotoUrl) }
    var isDesignationExpanded by remember { mutableStateOf(false) }
    var showImagePickerDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            photoUrl = ImageUtils.bitmapToBase64(bitmap)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUrl = ImageUtils.uriToBase64(context, uri)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Photo Selector Section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable { showImagePickerDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUrl.isNotBlank()) {
                            SmartImage(
                                model = photoUrl,
                                contentDescription = "Member photo",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = "Upload Photo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = if (photoUrl.isNotBlank()) "ছবি যুক্ত করা হয়েছে" else "সদস্যের ছবি যোগ করুন (ঐচ্ছিক)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(modifier = Modifier.padding(top = 4.dp)) {
                            TextButton(
                                onClick = { showImagePickerDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(if (photoUrl.isNotBlank()) "ছবি পরিবর্তন" else "ছবি তুলুন / বাছুন", fontSize = 11.5.sp)
                            }
                            if (photoUrl.isNotBlank()) {
                                TextButton(
                                    onClick = { photoUrl = "" },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("মুছে দিন", color = DangerRed, fontSize = 11.5.sp)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("সদস্যের পুরো নাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("ঠিকানা / গ্রাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Designation Dropdown
                ExposedDropdownMenuBox(
                    expanded = isDesignationExpanded,
                    onExpandedChange = { isDesignationExpanded = !isDesignationExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = designation,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("কমিটির পদবি") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDesignationExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isDesignationExpanded,
                        onDismissRequest = { isDesignationExpanded = false }
                    ) {
                        DESIGNATION_OPTIONS.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    designation = option
                                    isDesignationExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = dueText,
                    onValueChange = { dueText = it },
                    label = { Text("ধার্যকৃত মাসিক চাঁদা (টাকা ₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val due = dueText.toIntOrNull() ?: 500
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onSave(name.trim(), phone.trim(), address.trim(), designation, due, photoUrl)
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )

    if (showImagePickerDialog) {
        ImagePickerOptionDialog(
            onDismiss = { showImagePickerDialog = false },
            onPickFromGallery = {
                galleryLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onTakePhoto = {
                cameraLauncher.launch(null)
            }
        )
    }
}

@Composable
fun MemberDetailsDialog(
    member: Member,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onCall: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    if (member.photoUrl.isNotBlank()) {
                        SmartImage(
                            model = member.photoUrl,
                            contentDescription = member.name,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = member.name.take(1),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(member.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(member.designation, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailRow(icon = Icons.Default.Phone, label = "মোবাইল:", value = member.phone)
                DetailRow(icon = Icons.Default.LocationOn, label = "ঠিকানা:", value = member.address.ifBlank { "উল্লেখ নেই" })
                DetailRow(icon = Icons.Default.Payments, label = "মাসিক চাঁদা:", value = "${BengaliNumberUtils.formatTaka(member.monthlyDue)} / প্রতি মাস")
                if (member.joinedDate.isNotBlank()) {
                    DetailRow(icon = Icons.Default.Person, label = "যোগদানের তারিখ:", value = member.joinedDate)
                }
            }
        },
        confirmButton = {
            Row {
                Button(
                    onClick = onCall,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("কল করুন")
                }
                if (isAdmin) {
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(onClick = onEdit) {
                        Text("সম্পাদনা")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন")
            }
        }
    )
}

@Composable
fun DetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(6.dp))
        Text(value, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
    }
}
