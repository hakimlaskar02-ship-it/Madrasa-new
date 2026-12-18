package com.example.data.sync

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.local.MadrasaDao
import com.example.data.model.DueRecord
import com.example.data.model.Expense
import com.example.data.model.MadrasaProject
import com.example.data.model.Member
import com.example.data.model.Notice
import com.example.ui.viewmodel.MadrasaProfile
import com.example.ui.viewmodel.PaymentInfo
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

sealed class CloudSyncStatus {
    object Disconnected : CloudSyncStatus()
    object Connecting : CloudSyncStatus()
    data class Connected(val lastSyncTime: String, val isListening: Boolean) : CloudSyncStatus()
    data class Syncing(val message: String) : CloudSyncStatus()
    data class Error(val message: String) : CloudSyncStatus()
}

class FirebaseSyncManager(
    private val context: Context,
    private val dao: MadrasaDao,
    private val scope: CoroutineScope
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("madrasa_cloud_sync_prefs", Context.MODE_PRIVATE)

    private val _syncStatus = MutableStateFlow<CloudSyncStatus>(CloudSyncStatus.Disconnected)
    val syncStatus: StateFlow<CloudSyncStatus> = _syncStatus.asStateFlow()

    private val _livePaymentInfo = MutableStateFlow<PaymentInfo?>(null)
    val livePaymentInfo: StateFlow<PaymentInfo?> = _livePaymentInfo.asStateFlow()

    private val _liveMadrasaProfile = MutableStateFlow<MadrasaProfile?>(null)
    val liveMadrasaProfile: StateFlow<MadrasaProfile?> = _liveMadrasaProfile.asStateFlow()

    private var firestore: FirebaseFirestore? = null
    private val activeListeners = mutableListOf<ListenerRegistration>()

    init {
        checkAndInitializeFirebase()
    }

    fun checkAndInitializeFirebase() {
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                firestore = FirebaseFirestore.getInstance()
                _syncStatus.value = CloudSyncStatus.Connected(
                    lastSyncTime = prefs.getString("last_sync_time", "এখনই সংযুক্ত") ?: "এখনই সংযুক্ত",
                    isListening = true
                )
                startRealtimeListeners()
            } else {
                // Preconfigured Firebase credentials provided by the admin
                val defaultProjectId = "madrasa-e564d"
                val defaultApiKey = "AIzaSyDzfSF_nc85Y7-uGTN4vdxnBjb1a6avhDg"
                val defaultAppId = "1:241855000505:web:353bc8274aa5d18ce6d068"

                val projectId = prefs.getString("fb_project_id", defaultProjectId)?.ifBlank { defaultProjectId } ?: defaultProjectId
                val apiKey = prefs.getString("fb_api_key", defaultApiKey)?.ifBlank { defaultApiKey } ?: defaultApiKey
                val appId = prefs.getString("fb_app_id", defaultAppId)?.ifBlank { defaultAppId } ?: defaultAppId

                if (projectId.isNotBlank() && apiKey.isNotBlank()) {
                    val options = FirebaseOptions.Builder()
                        .setProjectId(projectId)
                        .setApiKey(apiKey)
                        .setApplicationId(if (appId.isNotBlank()) appId else "com.aistudio.madrasa.azgarsid")
                        .build()
                    FirebaseApp.initializeApp(context, options)
                    firestore = FirebaseFirestore.getInstance()
                    _syncStatus.value = CloudSyncStatus.Connected("কাস্টম ক্লাউড সক্রিয়", true)
                    startRealtimeListeners()
                } else {
                    _syncStatus.value = CloudSyncStatus.Disconnected
                }
            }
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Initialization error", e)
            _syncStatus.value = CloudSyncStatus.Error(e.localizedMessage ?: "ক্লাউড সংযোগ ব্যর্থ")
        }
    }

    fun configureCustomFirebase(projectId: String, apiKey: String, appId: String): Boolean {
        return try {
            prefs.edit()
                .putString("fb_project_id", projectId.trim())
                .putString("fb_api_key", apiKey.trim())
                .putString("fb_app_id", appId.trim())
                .apply()

            if (FirebaseApp.getApps(context).isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setProjectId(projectId.trim())
                    .setApiKey(apiKey.trim())
                    .setApplicationId(if (appId.isNotBlank()) appId.trim() else "com.aistudio.madrasa.azgarsid")
                    .build()
                FirebaseApp.initializeApp(context, options)
            }
            firestore = FirebaseFirestore.getInstance()
            _syncStatus.value = CloudSyncStatus.Connected("সফলভাবে কনফিগার হয়েছে", true)
            startRealtimeListeners()
            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Custom Firebase setup failed", e)
            _syncStatus.value = CloudSyncStatus.Error(e.localizedMessage ?: "কনফিগারেশন ব্যর্থ")
            false
        }
    }

    fun isCloudAvailable(): Boolean {
        return firestore != null
    }

    private fun formatFirestoreError(error: Exception): String {
        val isPermissionDenied = (error as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
            error.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
        return if (isPermissionDenied) {
            "Firebase Firestore-এর অ্যাক্সেস পারমিশন (Rules) বন্ধ বা মেয়াদ শেষ হয়ে গেছে। Firebase Console > Firestore Database > Rules চেক করুন।"
        } else {
            error.localizedMessage ?: "ক্লাউড থেকে ডাটা আনতে সমস্যা হয়েছে"
        }
    }

    private fun extractLongId(doc: DocumentSnapshot, fieldName: String = "id"): Long? {
        val raw = doc.get(fieldName)
        when (raw) {
            is Number -> return raw.toLong()
            is String -> raw.toLongOrNull()?.let { return it }
        }
        val digits = doc.id.substringAfterLast("_").toLongOrNull()
        if (digits != null) return digits
        return doc.id.hashCode().toLong().and(0x7FFFFFFFL)
    }

    private fun parseMembers(snapshot: QuerySnapshot): List<Member> {
        val membersList = mutableListOf<Member>()
        for (doc in snapshot.documents) {
            val id = extractLongId(doc) ?: continue
            val name = doc.getString("name") ?: ""
            val phone = doc.getString("phone") ?: ""
            val address = doc.getString("address") ?: ""
            val designation = doc.getString("designation") ?: "সাধারণ সদস্য"
            val monthlyDue = doc.getLong("monthlyDue")?.toInt() ?: 500
            val avatarColorIndex = doc.getLong("avatarColorIndex")?.toInt() ?: 0
            val photoUrl = doc.getString("photoUrl") ?: ""
            val joinedDate = doc.getString("joinedDate") ?: ""
            val isActive = doc.getBoolean("isActive") ?: true

            membersList.add(
                Member(
                    id = id,
                    name = name,
                    phone = phone,
                    address = address,
                    designation = designation,
                    monthlyDue = monthlyDue,
                    avatarColorIndex = avatarColorIndex,
                    photoUrl = photoUrl,
                    joinedDate = joinedDate,
                    isActive = isActive
                )
            )
        }
        return membersList
    }

    private fun parseDues(snapshot: QuerySnapshot): List<DueRecord> {
        val duesList = mutableListOf<DueRecord>()
        for (doc in snapshot.documents) {
            val id = doc.getLong("id") ?: 0L
            val memberId = (doc.get("memberId") as? Number)?.toLong()
                ?: doc.getString("memberId")?.toLongOrNull()
                ?: continue
            val year = doc.getLong("year")?.toInt() ?: 2026
            val month = doc.getLong("month")?.toInt() ?: 9
            val isPaid = doc.getBoolean("isPaid") ?: false
            val amountPaid = doc.getLong("amountPaid")?.toInt() ?: 0
            val paymentDate = doc.getString("paymentDate") ?: ""
            val rawMethod = doc.getString("paymentMethod") ?: "ক্যাশ (Cash)"
            val paymentMethod = sanitizePaymentMethod(rawMethod)
            val receiptNote = doc.getString("receiptNote") ?: ""

            duesList.add(
                DueRecord(
                    id = id,
                    memberId = memberId,
                    year = year,
                    month = month,
                    isPaid = isPaid,
                    amountPaid = amountPaid,
                    paymentDate = paymentDate,
                    paymentMethod = paymentMethod,
                    receiptNote = receiptNote
                )
            )
        }
        return duesList
    }

    private fun sanitizePaymentMethod(method: String): String {
        val trimmed = method.trim()
        return when {
            trimmed.isBlank() || trimmed == "নগদ" -> "ক্যাশ (Cash)"
            trimmed.contains("বিকাশ") || trimmed.contains("bKash", ignoreCase = true) -> "PhonePe"
            trimmed.contains("রকেট") || trimmed.contains("Rocket", ignoreCase = true) -> "Paytm"
            trimmed.contains("নগদ অ্যাপ") || trimmed.contains("Nagad", ignoreCase = true) -> "Google Pay (GPay)"
            else -> trimmed
        }
    }

    private fun parseExpenses(snapshot: QuerySnapshot): List<Expense> {
        val expList = mutableListOf<Expense>()
        for (doc in snapshot.documents) {
            val id = extractLongId(doc) ?: continue
            val title = doc.getString("title") ?: ""
            val category = doc.getString("category") ?: "সাধারণ"
            val amount = doc.getLong("amount")?.toInt() ?: 0
            val expenseDate = doc.getString("expenseDate") ?: ""
            val recordedBy = doc.getString("recordedBy") ?: "কোষাধ্যক্ষ"
            val voucherNumber = doc.getString("voucherNumber") ?: ""
            val receiptPhotoUrl = doc.getString("receiptPhotoUrl") ?: doc.getString("receiptImageUrl") ?: ""

            expList.add(
                Expense(
                    id = id,
                    title = title,
                    category = category,
                    amount = amount,
                    expenseDate = expenseDate,
                    recordedBy = recordedBy,
                    voucherNumber = voucherNumber,
                    receiptPhotoUrl = receiptPhotoUrl
                )
            )
        }
        return expList
    }

    private fun parseNotices(snapshot: QuerySnapshot): List<Notice> {
        val noticeList = mutableListOf<Notice>()
        for (doc in snapshot.documents) {
            val id = extractLongId(doc) ?: continue
            val title = doc.getString("title") ?: ""
            val content = doc.getString("content") ?: ""
            val date = doc.getString("date") ?: ""
            val priority = doc.getString("priority") ?: "সাধারণ"
            val isPinned = doc.getBoolean("isPinned") ?: false

            noticeList.add(
                Notice(
                    id = id,
                    title = title,
                    content = content,
                    date = date,
                    priority = priority,
                    isPinned = isPinned
                )
            )
        }
        return noticeList
    }

    private fun parseProjects(snapshot: QuerySnapshot): List<MadrasaProject> {
        val projList = mutableListOf<MadrasaProject>()
        for (doc in snapshot.documents) {
            val id = extractLongId(doc) ?: continue
            val title = doc.getString("title") ?: ""
            val description = doc.getString("description") ?: ""
            val targetAmount = doc.getLong("targetAmount") ?: 0L
            val raisedAmount = doc.getLong("raisedAmount") ?: 0L
            val status = doc.getString("status") ?: "চলমান"
            val startDate = doc.getString("startDate") ?: ""

            projList.add(
                MadrasaProject(
                    id = id,
                    title = title,
                    description = description,
                    targetAmount = targetAmount,
                    raisedAmount = raisedAmount,
                    status = status,
                    startDate = startDate
                )
            )
        }
        return projList
    }

    private fun parsePaymentInfo(snapshot: DocumentSnapshot): PaymentInfo {
        val rawBankName = snapshot.getString("bankName")
        val rawBranch = snapshot.getString("bankBranch")
        val isOldBd = rawBankName?.contains("বাংলাদেশ") == true ||
            rawBankName?.contains("ইসলামী") == true ||
            rawBankName?.contains("Bangladesh", ignoreCase = true) == true ||
            rawBankName?.contains("Islami", ignoreCase = true) == true ||
            rawBranch?.contains("ঢাকা") == true ||
            rawBranch?.contains("Dhaka", ignoreCase = true) == true

        val bankName = if (isOldBd || rawBankName.isNullOrBlank()) {
            "State Bank of India (SBI)"
        } else rawBankName
        val bankBranch = if (isOldBd || rawBranch.isNullOrBlank()) {
            "কলকাতা পার্ক স্ট্রিট শাখা (Kolkata)"
        } else rawBranch

        return PaymentInfo(
            phonePeNumber = snapshot.getString("phonePeNumber")?.ifBlank { "+91 98301 23456" } ?: "+91 98301 23456",
            googlePayNumber = snapshot.getString("googlePayNumber")?.ifBlank { "+91 98301 23456" } ?: "+91 98301 23456",
            paytmNumber = snapshot.getString("paytmNumber")?.ifBlank { "+91 98301 23456" } ?: "+91 98301 23456",
            upiId = snapshot.getString("upiId")?.ifBlank { "madrasa@sbi" } ?: "madrasa@sbi",
            bankName = bankName,
            bankAccountName = snapshot.getString("bankAccountName")?.ifBlank { "আলী আজগার সিদ্দিকিয়া মাদ্রাসা পরিচালনা কমিটি" }
                ?: "আলী আজগার সিদ্দিকিয়া মাদ্রাসা পরিচালনা কমিটি",
            bankAccountNumber = snapshot.getString("bankAccountNumber")?.ifBlank { "39201948572" } ?: "39201948572",
            bankIfsc = snapshot.getString("bankIfsc")?.ifBlank { "SBIN0000001" } ?: "SBIN0000001",
            bankBranch = bankBranch,
            referenceInstruction = snapshot.getString("referenceInstruction")?.ifBlank {
                "ইউপিআই বা ব্যাংকে পাঠানোর সময় রেফারেন্সে সদস্যের নাম বা মোবাইল নম্বর লিখুন।"
            } ?: "ইউপিআই বা ব্যাংকে পাঠানোর সময় রেফারেন্সে সদস্যের নাম বা মোবাইল নম্বর লিখুন।"
        )
    }

    private fun parseMadrasaProfile(snapshot: DocumentSnapshot): MadrasaProfile {
        val rawName = snapshot.getString("name")?.ifBlank { null }
        val normalizedName = when (rawName) {
            null, "আল আজগার সিদ্দিকিয়া মাদ্রাসা" -> "আলী আজগার সিদ্দিকিয়া মাদ্রাসা"
            else -> rawName
        }
        return MadrasaProfile(
            name = normalizedName,
            subtitle = snapshot.getString("subtitle")?.ifBlank { "সদস্য চাঁদা ও আয়-ব্যয় ব্যবস্থাপনা কমিটি (Kolkata)" }
                ?: "সদস্য চাঁদা ও আয়-ব্যয় ব্যবস্থাপনা কমিটি (Kolkata)",
            address = snapshot.getString("address")?.ifBlank { "কলকাতা, পশ্চিমবঙ্গ, ভারত" }
                ?: "কলকাতা, পশ্চিমবঙ্গ, ভারত",
            establishedYear = snapshot.getString("establishedYear")?.ifBlank { "প্রতিষ্ঠিত: ২০২১" }
                ?: "প্রতিষ্ঠিত: ২০২১",
            aboutText = snapshot.getString("aboutText")?.ifBlank {
                "দ্বীনি ও নৈতিক শিক্ষার প্রসার এবং সামাজিক কল্যাণমূলক কার্যক্রমে নিবেদিত একটি ঐতিহ্যবাহী ইসলামী শিক্ষা প্রতিষ্ঠান।"
            } ?: "দ্বীনি ও নৈতিক শিক্ষার প্রসার এবং সামাজিক কল্যাণমূলক কার্যক্রমে নিবেদিত একটি ঐতিহ্যবাহী ইসলামী শিক্ষা প্রতিষ্ঠান।",
            photoUrl = snapshot.getString("photoUrl") ?: ""
        )
    }

    private fun markConnectedNow() {
        val nowStr = SimpleDateFormat("hh:mm a, dd MMM yyyy", Locale.US).format(Date())
        prefs.edit().putString("last_sync_time", nowStr).apply()
        _syncStatus.value = CloudSyncStatus.Connected(nowStr, true)
    }

    fun startRealtimeListeners() {
        val db = firestore ?: return
        stopRealtimeListeners()

        try {
            // Listen for Members (Add, Edit, Delete synced in real-time)
            val membersReg = db.collection("madrasa_members")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("FirebaseSyncManager", "Members listen error: ${error.message}")
                        _syncStatus.value = CloudSyncStatus.Error(formatFirestoreError(error))
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        if (snapshot.metadata.isFromCache && snapshot.isEmpty) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            val membersList = parseMembers(snapshot)
                            dao.syncMembers(membersList)
                            if (!snapshot.metadata.isFromCache) {
                                markConnectedNow()
                            }
                        }
                    }
                }
            activeListeners.add(membersReg)

            // Listen for Dues (Add, Edit, Delete synced in real-time)
            val duesReg = db.collection("madrasa_dues")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("FirebaseSyncManager", "Dues listen error: ${error.message}")
                        _syncStatus.value = CloudSyncStatus.Error(formatFirestoreError(error))
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        if (snapshot.metadata.isFromCache && snapshot.isEmpty) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            val duesList = parseDues(snapshot)
                            dao.syncDues(duesList)
                        }
                    }
                }
            activeListeners.add(duesReg)

            // Listen for Expenses (Add, Edit, Delete synced in real-time)
            val expensesReg = db.collection("madrasa_expenses")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("FirebaseSyncManager", "Expenses listen error: ${error.message}")
                        _syncStatus.value = CloudSyncStatus.Error(formatFirestoreError(error))
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        if (snapshot.metadata.isFromCache && snapshot.isEmpty) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            val expList = parseExpenses(snapshot)
                            dao.syncExpenses(expList)
                        }
                    }
                }
            activeListeners.add(expensesReg)

            // Listen for Notices (Add, Edit, Delete synced in real-time)
            val noticesReg = db.collection("madrasa_notices")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("FirebaseSyncManager", "Notices listen error: ${error.message}")
                        _syncStatus.value = CloudSyncStatus.Error(formatFirestoreError(error))
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        if (snapshot.metadata.isFromCache && snapshot.isEmpty) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            val noticeList = parseNotices(snapshot)
                            dao.syncNotices(noticeList)
                        }
                    }
                }
            activeListeners.add(noticesReg)

            // Listen for Projects (Add, Edit, Delete synced in real-time)
            val projectsReg = db.collection("madrasa_projects")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("FirebaseSyncManager", "Projects listen error: ${error.message}")
                        _syncStatus.value = CloudSyncStatus.Error(formatFirestoreError(error))
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        if (snapshot.metadata.isFromCache && snapshot.isEmpty) return@addSnapshotListener
                        scope.launch(Dispatchers.IO) {
                            val projList = parseProjects(snapshot)
                            dao.syncProjects(projList)
                        }
                    }
                }
            activeListeners.add(projectsReg)

            // Listen for Kolkata / Indian Payment Settings
            val settingsReg = db.collection("madrasa_settings").document("payment_info")
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
                    _livePaymentInfo.value = parsePaymentInfo(snapshot)
                }
            activeListeners.add(settingsReg)

            // Listen for Institution Profile & Real Madrasa Building Photo
            val profileReg = db.collection("madrasa_settings").document("institution_profile")
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
                    _liveMadrasaProfile.value = parseMadrasaProfile(snapshot)
                }
            activeListeners.add(profileReg)

        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Failed to start snapshot listeners", e)
            _syncStatus.value = CloudSyncStatus.Error(formatFirestoreError(e))
        }
    }

    suspend fun pullAllFromCloud(): Boolean = withContext(Dispatchers.IO) {
        val db = firestore ?: run {
            _syncStatus.value = CloudSyncStatus.Error("Firebase সংযুক্ত নয়")
            return@withContext false
        }
        _syncStatus.value = CloudSyncStatus.Syncing("ক্লাউড থেকে তথ্য আনা হচ্ছে...")
        try {
            val membersSnap = suspendCoroutine<Result<QuerySnapshot>> { cont ->
                db.collection("madrasa_members").get()
                    .addOnSuccessListener { cont.resume(Result.success(it)) }
                    .addOnFailureListener { cont.resume(Result.failure(it)) }
            }.getOrThrow()
            dao.syncMembers(parseMembers(membersSnap))

            val duesSnap = suspendCoroutine<Result<QuerySnapshot>> { cont ->
                db.collection("madrasa_dues").get()
                    .addOnSuccessListener { cont.resume(Result.success(it)) }
                    .addOnFailureListener { cont.resume(Result.failure(it)) }
            }.getOrThrow()
            dao.syncDues(parseDues(duesSnap))

            val expSnap = suspendCoroutine<Result<QuerySnapshot>> { cont ->
                db.collection("madrasa_expenses").get()
                    .addOnSuccessListener { cont.resume(Result.success(it)) }
                    .addOnFailureListener { cont.resume(Result.failure(it)) }
            }.getOrThrow()
            dao.syncExpenses(parseExpenses(expSnap))

            val noticesSnap = suspendCoroutine<Result<QuerySnapshot>> { cont ->
                db.collection("madrasa_notices").get()
                    .addOnSuccessListener { cont.resume(Result.success(it)) }
                    .addOnFailureListener { cont.resume(Result.failure(it)) }
            }.getOrThrow()
            dao.syncNotices(parseNotices(noticesSnap))

            val projSnap = suspendCoroutine<Result<QuerySnapshot>> { cont ->
                db.collection("madrasa_projects").get()
                    .addOnSuccessListener { cont.resume(Result.success(it)) }
                    .addOnFailureListener { cont.resume(Result.failure(it)) }
            }.getOrThrow()
            dao.syncProjects(parseProjects(projSnap))

            val settingsSnap = suspendCoroutine<Result<DocumentSnapshot>> { cont ->
                db.collection("madrasa_settings").document("payment_info").get()
                    .addOnSuccessListener { cont.resume(Result.success(it)) }
                    .addOnFailureListener { cont.resume(Result.failure(it)) }
            }.getOrNull()
            if (settingsSnap != null && settingsSnap.exists()) {
                _livePaymentInfo.value = parsePaymentInfo(settingsSnap)
            }

            val profileSnap = suspendCoroutine<Result<DocumentSnapshot>> { cont ->
                db.collection("madrasa_settings").document("institution_profile").get()
                    .addOnSuccessListener { cont.resume(Result.success(it)) }
                    .addOnFailureListener { cont.resume(Result.failure(it)) }
            }.getOrNull()
            if (profileSnap != null && profileSnap.exists()) {
                _liveMadrasaProfile.value = parseMadrasaProfile(profileSnap)
            }

            markConnectedNow()
            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Pull from cloud error", e)
            _syncStatus.value = CloudSyncStatus.Error(formatFirestoreError(e))
            false
        }
    }

    fun stopRealtimeListeners() {
        activeListeners.forEach { it.remove() }
        activeListeners.clear()
    }

    // --- Push Operations from Admin ---

    suspend fun uploadMember(member: Member) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        val data = hashMapOf(
            "id" to member.id,
            "name" to member.name,
            "phone" to member.phone,
            "address" to member.address,
            "designation" to member.designation,
            "monthlyDue" to member.monthlyDue,
            "avatarColorIndex" to member.avatarColorIndex,
            "photoUrl" to member.photoUrl,
            "joinedDate" to member.joinedDate,
            "isActive" to member.isActive,
            "updatedAt" to System.currentTimeMillis()
        )
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_members")
                .document("member_${member.id}")
                .set(data, SetOptions.merge())
                .addOnSuccessListener { cont.resume(Unit) }
                .addOnFailureListener { e ->
                    Log.e("FirebaseSyncManager", "Failed to upload member", e)
                    cont.resume(Unit)
                }
        }
    }

    fun cleanupOrphanedDuesInFirestore(validMemberIds: Set<Long>) {
        val db = firestore ?: return
        db.collection("madrasa_dues")
            .get()
            .addOnSuccessListener { snapshot ->
                val batch = db.batch()
                var deleteCount = 0
                for (doc in snapshot.documents) {
                    val memberId = doc.getLong("memberId")
                    if (memberId == null || !validMemberIds.contains(memberId)) {
                        batch.delete(doc.reference)
                        deleteCount++
                    }
                }
                if (deleteCount > 0) {
                    batch.commit().addOnSuccessListener {
                        Log.d("FirebaseSyncManager", "Cleaned up $deleteCount orphaned dues from Firestore")
                    }
                }
            }
    }

    suspend fun clearAllCloudDues() = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_dues")
                .get()
                .addOnSuccessListener { snapshot ->
                    val batch = db.batch()
                    for (doc in snapshot.documents) {
                        batch.delete(doc.reference)
                    }
                    batch.commit().addOnCompleteListener { cont.resume(Unit) }
                }
                .addOnFailureListener { cont.resume(Unit) }
        }
    }

    suspend fun deleteMember(member: Member) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_members")
                .document("member_${member.id}")
                .delete()
                .addOnCompleteListener {
                    db.collection("madrasa_dues")
                        .whereEqualTo("memberId", member.id)
                        .get()
                        .addOnSuccessListener { duesDocs ->
                            val batch = db.batch()
                            for (doc in duesDocs.documents) {
                                batch.delete(doc.reference)
                            }
                            batch.commit().addOnCompleteListener { cont.resume(Unit) }
                        }
                        .addOnFailureListener { cont.resume(Unit) }
                }
        }
    }

    suspend fun uploadDueRecord(due: DueRecord) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        val docId = "due_${due.memberId}_${due.year}_${due.month}"
        val data = hashMapOf(
            "id" to due.id,
            "memberId" to due.memberId,
            "year" to due.year,
            "month" to due.month,
            "isPaid" to due.isPaid,
            "amountPaid" to due.amountPaid,
            "paymentDate" to due.paymentDate,
            "paymentMethod" to due.paymentMethod,
            "receiptNote" to due.receiptNote,
            "updatedAt" to System.currentTimeMillis()
        )
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_dues")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnCompleteListener { cont.resume(Unit) }
        }
    }

    suspend fun uploadExpense(expense: Expense) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        val data = hashMapOf(
            "id" to expense.id,
            "title" to expense.title,
            "category" to expense.category,
            "amount" to expense.amount,
            "expenseDate" to expense.expenseDate,
            "recordedBy" to expense.recordedBy,
            "voucherNumber" to expense.voucherNumber,
            "receiptPhotoUrl" to expense.receiptPhotoUrl,
            "updatedAt" to System.currentTimeMillis()
        )
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_expenses")
                .document("expense_${expense.id}")
                .set(data, SetOptions.merge())
                .addOnCompleteListener { cont.resume(Unit) }
        }
    }

    suspend fun deleteExpense(expense: Expense) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_expenses")
                .document("expense_${expense.id}")
                .delete()
                .addOnCompleteListener { cont.resume(Unit) }
        }
    }

    suspend fun uploadNotice(notice: Notice) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        val data = hashMapOf(
            "id" to notice.id,
            "title" to notice.title,
            "content" to notice.content,
            "date" to notice.date,
            "priority" to notice.priority,
            "isPinned" to notice.isPinned,
            "updatedAt" to System.currentTimeMillis()
        )
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_notices")
                .document("notice_${notice.id}")
                .set(data, SetOptions.merge())
                .addOnCompleteListener { cont.resume(Unit) }
        }
    }

    suspend fun deleteNotice(notice: Notice) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_notices")
                .document("notice_${notice.id}")
                .delete()
                .addOnCompleteListener { cont.resume(Unit) }
        }
    }

    suspend fun uploadProject(project: MadrasaProject) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        val data = hashMapOf(
            "id" to project.id,
            "title" to project.title,
            "description" to project.description,
            "targetAmount" to project.targetAmount,
            "raisedAmount" to project.raisedAmount,
            "status" to project.status,
            "startDate" to project.startDate,
            "updatedAt" to System.currentTimeMillis()
        )
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_projects")
                .document("project_${project.id}")
                .set(data, SetOptions.merge())
                .addOnCompleteListener { cont.resume(Unit) }
        }
    }

    suspend fun deleteProject(project: MadrasaProject) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_projects")
                .document("project_${project.id}")
                .delete()
                .addOnCompleteListener { cont.resume(Unit) }
        }
    }

    suspend fun uploadPaymentSettings(paymentInfo: PaymentInfo) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        val data = hashMapOf(
            "phonePeNumber" to paymentInfo.phonePeNumber,
            "googlePayNumber" to paymentInfo.googlePayNumber,
            "paytmNumber" to paymentInfo.paytmNumber,
            "upiId" to paymentInfo.upiId,
            "bankName" to paymentInfo.bankName,
            "bankAccountName" to paymentInfo.bankAccountName,
            "bankAccountNumber" to paymentInfo.bankAccountNumber,
            "bankIfsc" to paymentInfo.bankIfsc,
            "bankBranch" to paymentInfo.bankBranch,
            "referenceInstruction" to paymentInfo.referenceInstruction,
            "updatedAt" to System.currentTimeMillis()
        )
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_settings")
                .document("payment_info")
                .set(data, SetOptions.merge())
                .addOnCompleteListener { cont.resume(Unit) }
        }
    }

    suspend fun uploadMadrasaProfile(profile: MadrasaProfile) = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext
        val data = hashMapOf(
            "name" to profile.name,
            "subtitle" to profile.subtitle,
            "address" to profile.address,
            "establishedYear" to profile.establishedYear,
            "aboutText" to profile.aboutText,
            "photoUrl" to profile.photoUrl,
            "updatedAt" to System.currentTimeMillis()
        )
        suspendCoroutine<Unit> { cont ->
            db.collection("madrasa_settings")
                .document("institution_profile")
                .set(data)
                .addOnSuccessListener { cont.resume(Unit) }
                .addOnFailureListener { e ->
                    Log.e("FirebaseSyncManager", "Failed to upload institution profile", e)
                    cont.resume(Unit)
                }
        }
    }

    // --- Bulk Operations ---

    suspend fun syncAllLocalToCloud(
        members: List<Member>,
        dues: List<DueRecord>,
        expenses: List<Expense>,
        notices: List<Notice>,
        projects: List<MadrasaProject>,
        paymentInfo: PaymentInfo,
        madrasaProfile: MadrasaProfile? = null
    ): Boolean = withContext(Dispatchers.IO) {
        val db = firestore ?: return@withContext false
        _syncStatus.value = CloudSyncStatus.Syncing("ক্লাউডে তথ্য আপলোড হচ্ছে...")

        try {
            // Upload members
            members.forEach { uploadMember(it) }
            // Upload dues
            dues.forEach { uploadDueRecord(it) }
            // Upload expenses
            expenses.forEach { uploadExpense(it) }
            // Upload notices
            notices.forEach { uploadNotice(it) }
            // Upload projects
            projects.forEach { uploadProject(it) }
            // Upload payment settings
            uploadPaymentSettings(paymentInfo)
            // Upload institution profile & photo
            if (madrasaProfile != null) {
                uploadMadrasaProfile(madrasaProfile)
            }

            val nowStr = java.text.SimpleDateFormat("hh:mm a, dd MMM yyyy", java.util.Locale.US).format(java.util.Date())
            prefs.edit().putString("last_sync_time", nowStr).apply()
            _syncStatus.value = CloudSyncStatus.Connected(nowStr, true)
            true
        } catch (e: Exception) {
            Log.e("FirebaseSyncManager", "Bulk upload error", e)
            _syncStatus.value = CloudSyncStatus.Error(e.localizedMessage ?: "আপলোড ব্যর্থ")
            false
        }
    }
}
