package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Expense
import com.example.ui.components.BengaliNumberUtils
import com.example.ui.components.Extruded3DText
import com.example.ui.theme.DangerRed
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.util.ImagePickerOptionDialog
import com.example.ui.util.ImageUtils
import com.example.ui.util.SmartImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val EXPENSE_CATEGORIES = listOf(
    "শিক্ষক ও স্টাফ বেতন",
    "এতিমখানা খাদ্য",
    "ইউটিলিটি বিল",
    "মেরামত ও সংস্কার",
    "শিক্ষা উপকরণ",
    "অনুষ্ঠান ও মাহফিল",
    "অন্যান্য খরচ"
)

@Composable
fun ExpensesScreen(
    expenses: List<Expense>,
    isAdmin: Boolean,
    onAddExpense: (title: String, category: String, amount: Int, date: String, voucher: String, receiptPhotoUrl: String) -> Unit,
    onUpdateExpense: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var expenseToEdit by remember { mutableStateOf<Expense?>(null) }
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }
    var viewReceiptUrl by remember { mutableStateOf<String?>(null) }
    var selectedCategoryFilter by remember { mutableStateOf("সব") }

    val categories = listOf("সব") + EXPENSE_CATEGORIES
    val filteredExpenses = if (selectedCategoryFilter == "সব") {
        expenses
    } else {
        expenses.filter { it.category == selectedCategoryFilter }
    }

    val totalAmount = expenses.sumOf { it.amount.toLong() }

    val madrasaColors = com.example.ui.theme.LocalMadrasaColors.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = madrasaColors.fabContainer,
                    contentColor = madrasaColors.fabContent,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(bottom = 72.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "ব্যয় যোগ করুন")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ব্যয় যোগ করুন", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(madrasaColors.canvasBgTop, madrasaColors.canvasBgBottom)
                    )
                )
                .padding(padding)
        ) {
            // Header Bar with deep contrast
            Surface(
                color = madrasaColors.headerBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Extruded3DText(
                            text = "মাদ্রাসার যাবতীয় ব্যয়",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = HindSiliguriFontFamily,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            extrudeColor = Color(0xFF031430),
                            highlightColor = Color.Transparent,
                            shadowColor = Color.Black.copy(alpha = 0.55f),
                            extrudeOffsetX = 0.9.dp,
                            extrudeOffsetY = 1.5.dp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Extruded3DText(
                            text = "মোট ব্যয়: ${BengaliNumberUtils.formatTaka(totalAmount)}",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = HindSiliguriFontFamily,
                                color = madrasaColors.headerAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            extrudeColor = Color(0xFF031430),
                            highlightColor = Color.Transparent,
                            shadowColor = Color.Black.copy(alpha = 0.50f),
                            extrudeOffsetX = 0.7.dp,
                            extrudeOffsetY = 1.2.dp
                        )
                    }

                    if (isAdmin) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = madrasaColors.fabContainer.copy(alpha = 0.35f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, madrasaColors.headerAccent.copy(alpha = 0.6f))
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
            }

            // Category Filter Scrollable Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategoryFilter == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategoryFilter = cat },
                        label = { Text(cat, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF2B7DE9),
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF143C7B),
                            labelColor = Color(0xFFCDE2FC)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }

            // Expenses List
            if (filteredExpenses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(54.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "এখনও কোনো তথ্য পাওয়া যায়নি",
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
                    items(filteredExpenses, key = { it.id }) { expense ->
                        ExpenseCard(
                            expense = expense,
                            isAdmin = isAdmin,
                            onEdit = { expenseToEdit = expense },
                            onDelete = { expenseToDelete = expense },
                            onViewReceipt = {
                                if (expense.receiptPhotoUrl.isNotBlank()) {
                                    viewReceiptUrl = expense.receiptPhotoUrl
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Add Expense Dialog
    if (showAddDialog) {
        val todayStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
        ExpenseFormDialog(
            title = "নতুন ব্যয়ের ভাউচার এন্ট্রি",
            initialTitle = "",
            initialCategory = EXPENSE_CATEGORIES.first(),
            initialAmount = 0,
            initialDate = todayStr,
            initialVoucher = "",
            initialReceiptPhotoUrl = "",
            onDismiss = { showAddDialog = false },
            onSave = { title, category, amount, date, voucher, receiptPhotoUrl ->
                onAddExpense(title, category, amount, date, voucher, receiptPhotoUrl)
                showAddDialog = false
            }
        )
    }

    // Edit Expense Dialog
    expenseToEdit?.let { expense ->
        ExpenseFormDialog(
            title = "ব্যয়ের তথ্য সম্পাদনা",
            initialTitle = expense.title,
            initialCategory = expense.category,
            initialAmount = expense.amount,
            initialDate = expense.expenseDate,
            initialVoucher = expense.voucherNumber,
            initialReceiptPhotoUrl = expense.receiptPhotoUrl,
            onDismiss = { expenseToEdit = null },
            onSave = { title, category, amount, date, voucher, receiptPhotoUrl ->
                onUpdateExpense(
                    expense.copy(
                        title = title,
                        category = category,
                        amount = amount,
                        expenseDate = date,
                        voucherNumber = voucher,
                        receiptPhotoUrl = receiptPhotoUrl
                    )
                )
                expenseToEdit = null
            }
        )
    }

    // Delete Confirmation Dialog
    expenseToDelete?.let { expense ->
        AlertDialog(
            onDismissRequest = { expenseToDelete = null },
            title = { Text("ব্যয়ের রেকর্ড মুছে ফেলবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text("\"${expense.title}\" (${BengaliNumberUtils.formatTaka(expense.amount)}) রেকর্ডটি মুছে ফেলতে চান? ডাটাবেস থেকে এটি সাথে সাথে সবার ফোন থেকেও মুছে যাবে।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteExpense(expense)
                        expenseToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { expenseToDelete = null }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // Full Receipt Photo Preview Dialog
    viewReceiptUrl?.let { receiptUrl ->
        Dialog(onDismissRequest = { viewReceiptUrl = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ব্যয়ের রসিদ / ভাউচার ছবি", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        IconButton(onClick = { viewReceiptUrl = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center
                    ) {
                        SmartImage(
                            model = receiptUrl,
                            contentDescription = "Receipt Full Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(onClick = { viewReceiptUrl = null }) {
                        Text("বন্ধ করুন")
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseCard(
    expense: Expense,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onViewReceipt: () -> Unit
) {
    val madrasaColors = com.example.ui.theme.LocalMadrasaColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = madrasaColors.cardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, madrasaColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Receipt Photo Thumbnail or Icon
            if (expense.receiptPhotoUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                        .clickable { onViewReceipt() },
                    contentAlignment = Alignment.Center
                ) {
                    SmartImage(
                        model = expense.receiptPhotoUrl,
                        contentDescription = "Receipt thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Expense Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = expense.category,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = expense.expenseDate,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (expense.voucherNumber.isNotBlank()) "ভাউচার: ${expense.voucherNumber}" else "রসিদ সংরক্ষিত",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = BengaliNumberUtils.formatTaka(expense.amount),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = com.example.ui.theme.LuxuryBrightGold
                    )
                }
            }

            if (isAdmin) {
                Spacer(modifier = Modifier.width(2.dp))
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = com.example.ui.theme.LuxuryBrightGold, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = com.example.ui.theme.DangerCoral, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormDialog(
    title: String,
    initialTitle: String,
    initialCategory: String,
    initialAmount: Int,
    initialDate: String,
    initialVoucher: String,
    initialReceiptPhotoUrl: String = "",
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, amount: Int, date: String, voucher: String, receiptPhotoUrl: String) -> Unit
) {
    var expenseTitle by remember { mutableStateOf(initialTitle) }
    var category by remember { mutableStateOf(initialCategory) }
    var amountText by remember { mutableStateOf(if (initialAmount > 0) initialAmount.toString() else "") }
    var date by remember { mutableStateOf(initialDate) }
    var voucher by remember { mutableStateOf(initialVoucher) }
    var receiptPhotoUrl by remember { mutableStateOf(initialReceiptPhotoUrl) }
    var isCategoryExpanded by remember { mutableStateOf(false) }
    var showImagePickerDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            receiptPhotoUrl = ImageUtils.bitmapToBase64(bitmap)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            receiptPhotoUrl = ImageUtils.uriToBase64(context, uri)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Receipt Photo Section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                            .clickable { showImagePickerDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (receiptPhotoUrl.isNotBlank()) {
                            SmartImage(
                                model = receiptPhotoUrl,
                                contentDescription = "Receipt photo",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Upload Receipt",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = if (receiptPhotoUrl.isNotBlank()) "রসিদের ছবি যুক্ত আছে" else "ভাউচার / রসিদের ছবি (ঐচ্ছিক)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(modifier = Modifier.padding(top = 4.dp)) {
                            TextButton(
                                onClick = { showImagePickerDialog = true },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF93C5FD))
                            ) {
                                Text(if (receiptPhotoUrl.isNotBlank()) "ছবি পরিবর্তন" else "ছবি তুলুন / বাছুন", fontSize = 11.sp)
                            }
                            if (receiptPhotoUrl.isNotBlank()) {
                                TextButton(
                                    onClick = { receiptPhotoUrl = "" },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("মুছে দিন", color = com.example.ui.theme.DangerCoral, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = expenseTitle,
                    onValueChange = { expenseTitle = it },
                    label = { Text("খরচের বিবরণ / কারণ *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Category dropdown
                ExposedDropdownMenuBox(
                    expanded = isCategoryExpanded,
                    onExpandedChange = { isCategoryExpanded = !isCategoryExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("খরচের খাত") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isCategoryExpanded,
                        onDismissRequest = { isCategoryExpanded = false }
                    ) {
                        EXPENSE_CATEGORIES.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    isCategoryExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("পরিমাণ (টাকা ₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("তারিখ (দিন-মাস-বছর)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = voucher,
                    onValueChange = { voucher = it },
                    label = { Text("ভাউচার বা রসিদ নম্বর (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toIntOrNull() ?: 0
                    if (expenseTitle.isNotBlank() && amount > 0) {
                        onSave(expenseTitle.trim(), category, amount, date.trim(), voucher.trim(), receiptPhotoUrl)
                    }
                },
                enabled = expenseTitle.isNotBlank() && (amountText.toIntOrNull() ?: 0) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("সংরক্ষণ করুন")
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
