package com.example

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY id ASC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM users ORDER BY koin DESC")
    fun getLeaderboard(): Flow<List<User>>
}

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges ORDER BY id DESC")
    fun getAllChallengesFlow(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges ORDER BY id DESC")
    suspend fun getAllChallenges(): List<Challenge>

    @Query("SELECT * FROM challenges WHERE id = :id LIMIT 1")
    suspend fun getChallengeById(id: Int): Challenge?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: Challenge): Long

    @Query("DELETE FROM challenges WHERE id = :id")
    suspend fun deleteChallengeById(id: Int)

    @Update
    suspend fun updateChallenge(challenge: Challenge)
}

@Dao
interface SubmissionDao {
    @Query("SELECT * FROM submissions WHERE userId = :userId")
    fun getSubmissionsByUserFlow(userId: Int): Flow<List<Submission>>

    @Query("SELECT * FROM submissions WHERE userId = :userId AND tanggalSelesai = :date")
    suspend fun getSubmissionsByUserAndDate(userId: Int, date: String): List<Submission>

    @Query("SELECT * FROM submissions WHERE userId = :userId AND challengeId = :challengeId LIMIT 1")
    suspend fun getSubmission(userId: Int, challengeId: Int): Submission?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: Submission)

    @Query("SELECT COUNT(*) FROM submissions WHERE userId = :userId")
    fun getCompletedCountFlow(userId: Int): Flow<Int>

    @Query("SELECT * FROM submissions")
    fun getAllSubmissionsFlow(): Flow<List<Submission>>
}

@Dao
interface RedeemRequestDao {
    @Query("SELECT * FROM redeem_requests ORDER BY id DESC")
    fun getAllRedeemRequestsFlow(): Flow<List<RedeemRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRedeemRequest(request: RedeemRequest)

    @Update
    suspend fun updateRedeemRequest(request: RedeemRequest)
}

@Dao
interface ScreenTimeEvidenceDao {
    @Query("SELECT * FROM screentime_evidences ORDER BY id DESC")
    fun getAllScreenTimeEvidencesFlow(): Flow<List<ScreenTimeEvidence>>

    @Query("SELECT * FROM screentime_evidences WHERE userId = :userId ORDER BY uploadDate DESC")
    fun getScreenTimeEvidencesByUserFlow(userId: Int): Flow<List<ScreenTimeEvidence>>

    @Query("SELECT * FROM screentime_evidences WHERE userId = :userId")
    suspend fun getScreenTimeEvidencesByUser(userId: Int): List<ScreenTimeEvidence>

    @Query("SELECT * FROM screentime_evidences WHERE userId = :userId AND uploadDate = :date LIMIT 1")
    suspend fun getScreenTimeEvidenceByUserAndDate(userId: Int, date: String): ScreenTimeEvidence?

    @Query("SELECT * FROM screentime_evidences WHERE userId = :userId ORDER BY uploadDate DESC LIMIT 2")
    suspend fun getLastTwoScreenTimes(userId: Int): List<ScreenTimeEvidence>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScreenTimeEvidence(evidence: ScreenTimeEvidence): Long
}

@Dao
interface ChallengeEvidenceDao {
    @Query("SELECT * FROM challenge_evidences ORDER BY id DESC")
    fun getAllChallengeEvidencesFlow(): Flow<List<ChallengeEvidence>>

    @Query("SELECT * FROM challenge_evidences WHERE userId = :userId")
    fun getChallengeEvidencesByUserFlow(userId: Int): Flow<List<ChallengeEvidence>>

    @Query("SELECT * FROM challenge_evidences WHERE userId = :userId")
    suspend fun getChallengeEvidencesByUser(userId: Int): List<ChallengeEvidence>

    @Query("SELECT * FROM challenge_evidences WHERE userId = :userId AND challengeId = :challengeId LIMIT 1")
    suspend fun getChallengeEvidenceByUserAndChallenge(userId: Int, challengeId: Int): ChallengeEvidence?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallengeEvidence(evidence: ChallengeEvidence): Long
}

@Dao
interface ResearchValidityDao {
    @Query("SELECT * FROM research_validities")
    fun getAllResearchValiditiesFlow(): Flow<List<ResearchValidity>>

    @Query("SELECT * FROM research_validities WHERE userId = :userId LIMIT 1")
    suspend fun getResearchValidityByUserId(userId: Int): ResearchValidity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResearchValidity(validity: ResearchValidity)

    @Update
    suspend fun updateResearchValidity(validity: ResearchValidity)
}

@Database(
    entities = [
        User::class,
        Challenge::class,
        Submission::class,
        RedeemRequest::class,
        ScreenTimeEvidence::class,
        ChallengeEvidence::class,
        ResearchValidity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MindGuardDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun submissionDao(): SubmissionDao
    abstract fun redeemRequestDao(): RedeemRequestDao
    abstract fun screenTimeEvidenceDao(): ScreenTimeEvidenceDao
    abstract fun challengeEvidenceDao(): ChallengeEvidenceDao
    abstract fun researchValidityDao(): ResearchValidityDao
}
