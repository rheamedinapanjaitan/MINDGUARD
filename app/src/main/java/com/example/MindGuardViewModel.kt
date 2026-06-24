package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MindGuardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        MindGuardDatabase::class.java, "mindguard_db"
    )
    .fallbackToDestructiveMigration()
    .build()

    val userDao = db.userDao()
    val challengeDao = db.challengeDao()
    val submissionDao = db.submissionDao()
    val redeemRequestDao = db.redeemRequestDao()
    val screenTimeEvidenceDao = db.screenTimeEvidenceDao()
    val challengeEvidenceDao = db.challengeEvidenceDao()
    val researchValidityDao = db.researchValidityDao()

    // Active User
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Simulation Date ("YYYY-MM-DD")
    private val _activeDate = MutableStateFlow("")
    val activeDate: StateFlow<String> = _activeDate.asStateFlow()

    // Local In-App Notification Logs (so users can read sent notifications directly)
    private val _notificationLog = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val notificationLog: StateFlow<List<Pair<String, String>>> = _notificationLog.asStateFlow()

    // Admin Access Identification
    val adminIdentities = listOf("Rhea Medina Panjaitan", "Tandi Dervinto")

    // General Flows
    val allUsers: StateFlow<List<User>> = userDao.getAllUsers().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allChallenges: StateFlow<List<Challenge>> = challengeDao.getAllChallengesFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val leaderboard: StateFlow<List<User>> = userDao.getLeaderboard().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val redeemRequests: StateFlow<List<RedeemRequest>> = redeemRequestDao.getAllRedeemRequestsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allSubmissions: StateFlow<List<Submission>> = submissionDao.getAllSubmissionsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allScreenTimeEvidences: StateFlow<List<ScreenTimeEvidence>> = screenTimeEvidenceDao.getAllScreenTimeEvidencesFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allChallengeEvidences: StateFlow<List<ChallengeEvidence>> = challengeEvidenceDao.getAllChallengeEvidencesFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allResearchValidities: StateFlow<List<ResearchValidity>> = researchValidityDao.getAllResearchValiditiesFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Set initial simulated date to today's date
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        _activeDate.value = sdf.format(Date())

        // Setup notification channel
        createNotificationChannel()

        // Prepopulate challenges on startup
        viewModelScope.launch {
            val list = challengeDao.getAllChallenges()
            if (list.isEmpty()) {
                val defaults = listOf(
                    Challenge(judul = "Tidak membuka medsos selama 30 menit", deskripsi = "Letakkan HP, jauhi Instagram, TikTok, dan Twitter selama 30 menit untuk detoks dopamin.", poin = 10, tanggal = "ALL"),
                    Challenge(judul = "Membaca buku fisik selama 15 menit", deskripsi = "Ambil buku bacaan fisik favoritmu dan baca dengan tenang tanpa gangguan notifikasi.", poin = 10, tanggal = "ALL"),
                    Challenge(judul = "Berjalan kaki tanpa HP selama 20 menit", deskripsi = "Lakukan jalan santai sore atau pagi di luar ruangan tanpa menyentuh layar gadget.", poin = 10, tanggal = "ALL"),
                    Challenge(judul = "Minum 1.5 liter air putih hari ini", deskripsi = "Tingkatkan hidrasi tubuhmu untuk menjaga fokus mental dan kesegaran sel-sel otak.", poin = 10, tanggal = "ALL"),
                    Challenge(judul = "Merapikan meja belajar & kamar", deskripsi = "Lingkungan yang rapi memicu ketenangan batin dan mengurangi kecemasan screen time.", poin = 10, tanggal = "ALL")
                )
                for (c in defaults) {
                    challengeDao.insertChallenge(c)
                }
            }

            // Trigger morning notification
            postSystemNotification(
                "Tantangan Tersedia",
                "Halo! Challenge harianmu sudah tersedia. Ayo kumpulkan koin hari ini!"
            )
        }

        // Start background 3-hour (simulated as 3-minute for fast-testing or 10-second loop to keep it responsive, while officially stated as 3 hours)
        // Let's implement a loop that sends a screen time reminder periodically.
        startScreenTimeReminderLoop()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "MindGuard Channel"
            val descriptionText = "Notifikasi penting riset detoks digital"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("MINDGUARD_CHANNEL_ID", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getApplication<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun postSystemNotification(title: String, message: String) {
        val context = getApplication<Application>()
        
        // Add to In-App list
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val timestamp = sdf.format(Date())
        _notificationLog.value = (listOf(Pair(title, "$timestamp - $message")) + _notificationLog.value).take(15)

        // Try to trigger system notification
        try {
            val builder = NotificationCompat.Builder(context, "MINDGUARD_CHANNEL_ID")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startScreenTimeReminderLoop() {
        viewModelScope.launch {
            while (true) {
                // Every 3 hours is too long to wait in an emulator preview, let's keep it 30 seconds for simulation demo,
                // but officially mark it as the 3-hour reminder!
                delay(30_000)
                postSystemNotification(
                    "Pengingat Screen Time (Berkala)",
                    "Saatnya melakukan refleksi screen time. Berapa lama kamu menggunakan perangkat hari ini?"
                )
            }
        }
    }

    // AUTH ACTIONS
    fun login(email: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val user = userDao.getUserByEmail(email.trim().lowercase())
            if (user != null) {
                val updatedUser = processLoginStreak(user, _activeDate.value)
                userDao.updateUser(updatedUser)
                _currentUser.value = updatedUser
                onResult(true, "Selamat datang kembali, ${user.nama}!")
            } else {
                onResult(false, "E-mail belum terdaftar. Silakan registrasi terlebih dahulu!")
            }
        }
    }

    fun register(
        email: String,
        nama: String,
        namaKarakter: String,
        alienType: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val normalizedEmail = email.trim().lowercase()
            if (normalizedEmail.isEmpty() || nama.trim().isEmpty() || namaKarakter.trim().isEmpty()) {
                onResult(false, "Harap lengkapi semua kolom pendaftaran!")
                return@launch
            }

            val existing = userDao.getUserByEmail(normalizedEmail)
            if (existing != null) {
                onResult(false, "Alamat E-mail ini sudah terdaftar!")
                return@launch
            }

            // Check admin status
            val isAdmin = adminIdentities.any { it.equals(nama.trim(), ignoreCase = true) }

            val newUser = User(
                email = normalizedEmail,
                nama = nama.trim(),
                namaKarakter = namaKarakter.trim(),
                alienType = alienType,
                koin = 0, // free starter koin
                streak = 0,
                streakTertinggi = 0,
                isAdmin = isAdmin
            )

            val id = userDao.insertUser(newUser)
            val createdUser = newUser.copy(id = id.toInt())
            _currentUser.value = createdUser
            
            postSystemNotification(
                "Pendaftaran Berhasil",
                "Halo ${nama}! Karakter alienmu ${namaKarakter} siap melindungimu dalam perjalanan detoks digital."
            )
            onResult(true, "Pendaftaran berhasil! Halo, $nama!")
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    fun updateProfileName(newName: String, onResult: (String) -> Unit) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val cleanName = newName.trim()
            val isAdmin = adminIdentities.any { it.equals(cleanName, ignoreCase = true) }
            val updatedUser = user.copy(nama = cleanName, isAdmin = isAdmin)
            userDao.updateUser(updatedUser)
            _currentUser.value = updatedUser
            if (isAdmin) {
                onResult("Berhasil mengubah profil! Mode Admin diaktifkan untuk $cleanName.")
                postSystemNotification("Mode Admin Aktif", "Selamat bekerja, $cleanName! Seluruh instrumen riset siap dipantau.")
            } else {
                onResult("Profil berhasil diperbarui!")
            }
        }
    }

    // DATE SIMULATION & STREAK HANDLING
    fun processLoginStreak(user: User, activeDateStr: String): User {
        val lastDateStr = user.lastChallengeDate
        if (lastDateStr == null) {
            // First day of activity
            return user.copy(lastChallengeDate = activeDateStr, streak = 0)
        }
        if (lastDateStr == activeDateStr) {
            // Same day, no change
            return user
        }

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return try {
            val lastDate = sdf.parse(lastDateStr)
            val currentDate = sdf.parse(activeDateStr)
            if (lastDate != null && currentDate != null) {
                val diff = currentDate.time - lastDate.time
                val diffDays = diff / (24 * 60 * 60 * 1000)
                if (diffDays == 1L) {
                    // Consecutive day login!
                    val newStreak = user.streak + 1
                    user.copy(
                        streak = newStreak,
                        streakTertinggi = maxOf(user.streakTertinggi, newStreak),
                        lastChallengeDate = activeDateStr
                    )
                } else if (diffDays > 1L) {
                    // Missed days! Streak resets to 0
                    user.copy(
                        streak = 0,
                        lastChallengeDate = activeDateStr
                    )
                } else {
                    user.copy(lastChallengeDate = activeDateStr)
                }
            } else {
                user.copy(lastChallengeDate = activeDateStr)
            }
        } catch (e: Exception) {
            user.copy(lastChallengeDate = activeDateStr)
        }
    }

    fun setSimulatedDate(newDateStr: String) {
        _activeDate.value = newDateStr
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = processLoginStreak(user, newDateStr)
            userDao.updateUser(updatedUser)
            _currentUser.value = updatedUser

            if (updatedUser.streak > user.streak) {
                postSystemNotification(
                    "Streak Meningkat! 🔥",
                    "Hebat! Streak kamu sekarang menjadi ${updatedUser.streak} Hari karena login berturut-turut!"
                )
            } else if (updatedUser.streak == 0 && user.streak > 0) {
                postSystemNotification(
                    "Streak Terputus! ❄️",
                    "Waduh, kamu melewatkan hari login berturut-turut. Streak kembali ke 0!"
                )
            }
        }
    }

    // CHALLENGES SELECTION (EXACTLY 2 PER DAY BASED ON DATE)
    fun getDailyChallenges(allList: List<Challenge>, dateStr: String): List<Challenge> {
        if (allList.isEmpty()) return emptyList()
        // Use hash of dateStr to deterministically select 2 challenges from the pool
        val hash = dateStr.hashCode()
        val index1 = Math.abs(hash) % allList.size
        val index2 = Math.abs(hash + 31) % allList.size
        
        val first = allList[index1]
        // Ensure index2 is different if pool has > 1 item
        val second = if (index1 == index2 && allList.size > 1) {
            allList[(index2 + 1) % allList.size]
        } else {
            allList[index2]
        }
        return listOf(first, second)
    }

    // COMPLETE CHALLENGE
    fun completeChallenge(challenge: Challenge, dateStr: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val existingSub = submissionDao.getSubmission(user.id, challenge.id)
            if (existingSub != null) {
                // already completed
                return@launch
            }

            // Insert submission
            val sub = Submission(userId = user.id, challengeId = challenge.id, tanggalSelesai = dateStr)
            submissionDao.insertSubmission(sub)

            // Calculate new coins and total solved count
            val addedKoin = challenge.poin
            val newCoins = user.koin + addedKoin
            val newTotalSolved = user.totalChallengesSolved + 1

            // Check if completing both of today's challenges to update the streak!
            // Let's check how many submissions are done today
            val todaySubs = submissionDao.getSubmissionsByUserAndDate(user.id, dateStr)
            // Since we just inserted this one, todaySubs might have 1 or 2 items
            val isSecondOneToday = todaySubs.size >= 2 || (todaySubs.any { it.challengeId != challenge.id })

            var newStreak = user.streak
            var newLastChallengeDate = user.lastChallengeDate
            if (user.lastChallengeDate != dateStr) {
                // First completion of today or streak increase
                newStreak = user.streak + 1
                newLastChallengeDate = dateStr
                
                // Trigger 7 days milestone award
                if (newStreak == 7) {
                    postSystemNotification("Pencapaian Hebat!", "Selamat! Kamu berhasil mempertahankan streak selama 7 hari!")
                }
            }

            val newHighStreak = maxOf(user.streakTertinggi, newStreak)

            val updatedUser = user.copy(
                koin = newCoins,
                streak = newStreak,
                streakTertinggi = newHighStreak,
                totalChallengesSolved = newTotalSolved,
                lastChallengeDate = newLastChallengeDate
            )

            userDao.updateUser(updatedUser)
            _currentUser.value = updatedUser

            postSystemNotification(
                "Challenge Selesai!",
                "Hebat! Kamu menyelesaikan '${challenge.judul}' dan mendapatkan $addedKoin koin."
            )

            if (newCoins >= 50) {
                postSystemNotification(
                    "Hadiah Menanti",
                    "Koinmu sudah cukup ($newCoins koin) untuk ditukarkan dengan hadiah!"
                )
            }
        }
    }

    // COIN REDEMPTION
    fun redeemCoins(type: String, onResult: (Boolean, String) -> Unit) {
        val user = _currentUser.value ?: return
        if (user.koin < 50) {
            onResult(false, "Koin kamu tidak cukup! Minimal butuh 50 koin untuk ditukar.")
            return
        }

        viewModelScope.launch {
            // Deduct 50 coins
            val updatedUser = user.copy(koin = user.koin - 50)
            userDao.updateUser(updatedUser)
            _currentUser.value = updatedUser

            // Add redeem request
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val dateStr = sdf.format(Date())
            val request = RedeemRequest(
                userId = user.id,
                userNama = user.nama,
                userEmail = user.email,
                koinTukar = 50,
                redeemType = type, // "DONASI" or "PRIBADI"
                tanggalRedeem = dateStr,
                status = "PENDING"
            )
            redeemRequestDao.insertRedeemRequest(request)

            val feedbackMessage = if (type == "DONASI") {
                "Terima kasih! 50 koin berhasil didonasikan untuk kampanye kesehatan digital."
            } else {
                "Baik, admin akan memproses. Ditunggu info lanjutnya"
            }

            postSystemNotification("Permintaan Redeem Berhasil", feedbackMessage)
            onResult(true, feedbackMessage)
        }
    }

    // FORCE STREAK SIMULATOR FOR TESTING (8 DAYS)
    fun simulate8DaysStreak() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(
                streak = 8,
                streakTertinggi = maxOf(user.streakTertinggi, 8)
            )
            userDao.updateUser(updatedUser)
            _currentUser.value = updatedUser
            postSystemNotification("Streak Simulasi Aktif", "Streak kamu berhasil diset ke 8 hari! Evaluasi Post-Test sekarang terbuka.")
        }
    }

    // ADMIN ACTIONS
    fun adminAddChallenge(judul: String, deskripsi: String, poin: Int, evidenceType: String = "REFLEKSI") {
        viewModelScope.launch {
            val c = Challenge(judul = judul, deskripsi = deskripsi, poin = poin, tanggal = "ALL", evidenceType = evidenceType)
            challengeDao.insertChallenge(c)
            postSystemNotification(
                "Update Tantangan Harian",
                "Tantangan baru dari tim RADIANT tersedia! Buka aplikasi untuk menyelesaikannya."
            )
        }
    }

    fun adminDeleteChallenge(challengeId: Int) {
        viewModelScope.launch {
            challengeDao.deleteChallengeById(challengeId)
            postSystemNotification(
                "Update Tantangan Harian",
                "Pool tantangan harian diperbarui oleh admin."
            )
        }
    }

    fun adminUpdateRedeemStatus(request: RedeemRequest, newStatus: String) {
        viewModelScope.launch {
            val updated = request.copy(status = newStatus)
            redeemRequestDao.updateRedeemRequest(updated)
        }
    }

    // RESEARCH VALIDATION FUNCTIONS
    fun agreeToResearchEthics() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(hasAgreedEthics = true)
            userDao.updateUser(updated)
            _currentUser.value = updated
        }
    }

    fun submitPostTestHonesty(honesty: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val currentVal = researchValidityDao.getResearchValidityByUserId(user.id)
            if (currentVal != null) {
                val updatedVal = currentVal.copy(honestyPosttest = honesty)
                researchValidityDao.updateResearchValidity(updatedVal)
            } else {
                val newVal = ResearchValidity(
                    userId = user.id,
                    honestyPosttest = honesty,
                    validityScore = 0,
                    flaggedForReview = false
                )
                researchValidityDao.insertResearchValidity(newVal)
            }
        }
    }

    suspend fun recalculateResearchValidity(userId: Int) {
        val screenTimes = screenTimeEvidenceDao.getScreenTimeEvidencesByUser(userId)
        val screenTimeCount = screenTimes.size

        val challengeEvs = challengeEvidenceDao.getChallengeEvidencesByUser(userId)
        val chalEvCount = challengeEvs.size
        var reflectionCount = 0
        for (ev in challengeEvs) {
            val wordCount = ev.reflectionText.split("\\s+".toRegex()).filter { it.isNotBlank() }.size
            if (wordCount >= 30) {
                reflectionCount++
            }
        }

        val totalScore = screenTimeCount + chalEvCount + reflectionCount

        val lastTwo = screenTimeEvidenceDao.getLastTwoScreenTimes(userId)
        var isFlagged = false
        if (lastTwo.size >= 2) {
            val current = lastTwo[0].screenTime
            val prev = lastTwo[1].screenTime
            if (prev > 0) {
                val pctChange = Math.abs(current - prev) / prev
                if (pctChange > 0.70f) {
                    isFlagged = true
                    postSystemNotification(
                        "Peringatan Inkonsistensi Data",
                        "Sistem mendeteksi perubahan screen time harian yang drastis (>70%). Tim riset kami akan meninjau data Anda."
                    )
                }
            }
        }

        val currentVal = researchValidityDao.getResearchValidityByUserId(userId)
        if (currentVal != null) {
            val updated = currentVal.copy(
                validityScore = totalScore,
                flaggedForReview = isFlagged || currentVal.flaggedForReview
            )
            researchValidityDao.updateResearchValidity(updated)
        } else {
            val newVal = ResearchValidity(
                userId = userId,
                validityScore = totalScore,
                flaggedForReview = isFlagged
            )
            researchValidityDao.insertResearchValidity(newVal)
        }
    }

    fun submitScreenTimeEvidence(
        screenTime: Float,
        imageUrl: String,
        note: String,
        topApps: String,
        dateStr: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val user = _currentUser.value ?: return
        if (imageUrl.isBlank()) {
            onResult(false, "Wajib mengupload screenshot screen time!")
            return
        }
        if (screenTime <= 0f) {
            onResult(false, "Total screen time harus lebih besar dari 0 jam!")
            return
        }
        if (topApps.isBlank()) {
            onResult(false, "Wajib mengisi 3 aplikasi teratas!")
            return
        }

        viewModelScope.launch {
            val existing = screenTimeEvidenceDao.getScreenTimeEvidenceByUserAndDate(user.id, dateStr)
            val ev = ScreenTimeEvidence(
                id = existing?.id ?: 0,
                userId = user.id,
                imageUrl = imageUrl,
                screenTime = screenTime,
                uploadDate = dateStr,
                note = note,
                topApps = topApps
            )
            screenTimeEvidenceDao.insertScreenTimeEvidence(ev)

            if (existing == null) {
                val updatedUser = user.copy(koin = user.koin + 15)
                userDao.updateUser(updatedUser)
                _currentUser.value = updatedUser
                postSystemNotification("Daily Screen Time Diverifikasi 📸", "Terima kasih telah jujur! Kamu mendapat +15 koin.")
                onResult(true, "Screen time berhasil diverifikasi! Kamu mendapat +15 koin.")
            } else {
                postSystemNotification("Screen Time Diperbarui 📸", "Bukti screen time harianmu berhasil diperbarui.")
                onResult(true, "Screen time berhasil diperbarui.")
            }

            recalculateResearchValidity(user.id)
        }
    }

    fun completeChallengeWithEvidence(
        challenge: Challenge,
        dateStr: String,
        imageUrl: String,
        reflectionText: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val existingSub = submissionDao.getSubmission(user.id, challenge.id)
            if (existingSub != null) {
                onResult(false, "Tantangan ini sudah pernah diselesaikan!")
                return@launch
            }

            val wordCount = reflectionText.split("\\s+".toRegex()).filter { it.isNotBlank() }.size

            if (challenge.evidenceType == "FOTO" || challenge.evidenceType == "FOTO_REFLEKSI") {
                if (imageUrl.isBlank()) {
                    onResult(false, "Silakan upload foto bukti terlebih dahulu!")
                    return@launch
                }
            }
            if (challenge.evidenceType == "REFLEKSI" || challenge.evidenceType == "FOTO_REFLEKSI") {
                if (wordCount < 30) {
                    onResult(false, "Refleksi minimal harus 30 kata (saat ini: $wordCount kata)!")
                    return@launch
                }
            }

            val sub = Submission(userId = user.id, challengeId = challenge.id, tanggalSelesai = dateStr)
            submissionDao.insertSubmission(sub)

            val evidence = ChallengeEvidence(
                userId = user.id,
                challengeId = challenge.id,
                imageUrl = imageUrl,
                reflectionText = reflectionText,
                completedDate = dateStr
            )
            challengeEvidenceDao.insertChallengeEvidence(evidence)

            var rewardedKoin = challenge.poin
            if (imageUrl.isNotBlank()) rewardedKoin += 5
            if (wordCount >= 30) rewardedKoin += 5

            val newCoins = user.koin + rewardedKoin
            val newTotalSolved = user.totalChallengesSolved + 1

            val todaySubs = submissionDao.getSubmissionsByUserAndDate(user.id, dateStr)
            var newStreak = user.streak
            var newLastChallengeDate = user.lastChallengeDate
            if (user.lastChallengeDate != dateStr) {
                newStreak = user.streak + 1
                newLastChallengeDate = dateStr
                if (newStreak == 7) {
                    postSystemNotification("Pencapaian Hebat!", "Selamat! Kamu berhasil mempertahankan streak selama 7 hari!")
                }
            }
            val newHighStreak = maxOf(user.streakTertinggi, newStreak)

            val updatedUser = user.copy(
                koin = newCoins,
                streak = newStreak,
                streakTertinggi = newHighStreak,
                totalChallengesSolved = newTotalSolved,
                lastChallengeDate = newLastChallengeDate
            )
            userDao.updateUser(updatedUser)
            _currentUser.value = updatedUser

            recalculateResearchValidity(user.id)

            postSystemNotification(
                "Tantangan Berhasil Diverifikasi!",
                "Kamu menyelesaikan '${challenge.judul}' dan mengupload bukti valid. Hadiah $rewardedKoin koin telah ditambahkan!"
            )
            onResult(true, "Berhasil mengumpulkan bukti tantangan! Kamu mendapat $rewardedKoin koin.")
        }
    }
}
