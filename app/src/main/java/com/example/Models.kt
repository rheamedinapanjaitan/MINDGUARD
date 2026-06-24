package com.example
 
import androidx.room.Entity
import androidx.room.PrimaryKey
 
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val nama: String,
    val namaKarakter: String,
    val alienType: String, // e.g. "classic", "denim", "cute", "cosmic"
    val koin: Int = 0,
    val streak: Int = 0,
    val streakTertinggi: Int = 0,
    val totalChallengesSolved: Int = 0,
    val lastChallengeDate: String? = null,
    val isAdmin: Boolean = false,
    val avgScreenTime: Float = 4.5f, // simulation or tracked avg
    val hasAgreedEthics: Boolean = false
)
 
@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val judul: String,
    val deskripsi: String,
    val poin: Int = 10,
    val tanggal: String, // "YYYY-MM-DD" or general "ALL"
    val evidenceType: String = "REFLEKSI" // "FOTO", "REFLEKSI", "FOTO_REFLEKSI"
)
 
@Entity(tableName = "submissions")
data class Submission(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val challengeId: Int,
    val tanggalSelesai: String
)
 
@Entity(tableName = "redeem_requests")
data class RedeemRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val userNama: String,
    val userEmail: String,
    val koinTukar: Int = 50,
    val redeemType: String, // "DONASI" or "PRIBADI"
    val tanggalRedeem: String,
    val status: String = "PENDING" // "PENDING", "DISETUJUI", "DITOLAK"
)

@Entity(tableName = "screentime_evidences")
data class ScreenTimeEvidence(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val imageUrl: String,
    val screenTime: Float,
    val uploadDate: String, // "YYYY-MM-DD"
    val note: String = "",
    val topApps: String = "" // e.g., "WhatsApp, Instagram, Youtube"
)

@Entity(tableName = "challenge_evidences")
data class ChallengeEvidence(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val challengeId: Int,
    val imageUrl: String = "",
    val reflectionText: String = "",
    val completedDate: String
)

@Entity(tableName = "research_validities")
data class ResearchValidity(
    @PrimaryKey val userId: Int,
    val validityScore: Int = 0,
    val honestyPosttest: String = "Belum Mengisi", // "Sangat Jujur", "Jujur", "Kadang Memperkirakan", "Sering Memperkirakan"
    val flaggedForReview: Boolean = false
)
