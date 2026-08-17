package com.buildsol.sakhicare

import com.buildsol.sakhicare.data.remote.dto.*
import com.buildsol.sakhicare.data.remote.fake.FakeAuthApiService
import com.buildsol.sakhicare.data.remote.fake.FakeEntitlementApiService
import com.buildsol.sakhicare.data.remote.fake.FakeProfileApiService
import com.buildsol.sakhicare.data.remote.fake.FakeSyncApiService
import com.buildsol.sakhicare.data.remote.fake.MockDataProvider
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests for the fake remote/API layer.
 *
 * These tests intentionally test the behavior of the fake API as it exists today.
 * They do not test Room, repositories, ViewModels, or WorkManager.
 *
 * Required test dependency:
 * testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:<version>")
 */
class RemoteApiServiceTest {

    private lateinit var authApi: FakeAuthApiService
    private lateinit var profileApi: FakeProfileApiService
    private lateinit var entitlementApi: FakeEntitlementApiService
    private lateinit var syncApi: FakeSyncApiService

    // Keep the original fake-server state so tests remain isolated.
    private lateinit var originalCycles: List<CycleDto>
    private lateinit var originalMoodLogs: List<MoodLogDto>
    private lateinit var originalFlowLogs: List<FlowLogDto>
    private lateinit var originalDischargeLogs: List<DischargeLogDto>
    private lateinit var originalPainLogs: List<PainLogDto>

    @Before
    fun setUp() {
        authApi = FakeAuthApiService()
        profileApi = FakeProfileApiService()
        entitlementApi = FakeEntitlementApiService()
        syncApi = FakeSyncApiService()

        originalCycles = MockDataProvider.cycles.toList()
        originalMoodLogs = MockDataProvider.moodLogs.toList()
        originalFlowLogs = MockDataProvider.flowLogs.toList()
        originalDischargeLogs = MockDataProvider.dischargeLogs.toList()
        originalPainLogs = MockDataProvider.painLogs.toList()
    }

    @After
    fun tearDown() {
        MockDataProvider.cycles.clear()
        MockDataProvider.cycles.addAll(originalCycles)

        MockDataProvider.moodLogs.clear()
        MockDataProvider.moodLogs.addAll(originalMoodLogs)

        MockDataProvider.flowLogs.clear()
        MockDataProvider.flowLogs.addAll(originalFlowLogs)

        MockDataProvider.dischargeLogs.clear()
        MockDataProvider.dischargeLogs.addAll(originalDischargeLogs)

        MockDataProvider.painLogs.clear()
        MockDataProvider.painLogs.addAll(originalPainLogs)
    }

    // -------------------------------------------------------------------------
    // AUTH
    // -------------------------------------------------------------------------

    @Test
    fun `register returns valid auth response`() = runTest {
        val response = authApi.register(
            RegisterRequestDto(
                email = "test@example.com",
                password = "password123",
                relationship = "SELF"
            )
        )

        assertNotNull(response.userId)
        assertTrue(response.userId.isNotBlank())

        assertTrue(response.accessToken.startsWith("fake-access-"))
        assertTrue(response.refreshToken.startsWith("fake-refresh-"))

        assertEquals(3600L, response.expiresIn)
    }

    @Test
    fun `login with valid credentials returns auth response`() = runTest {
        val response = authApi.login(
            LoginRequestDto(
                email = "test@example.com",
                password = "correct-password"
            )
        )

        assertEquals(MockDataProvider.MOCK_PROFILE_ID, response.userId)
        assertEquals("fake-access-token", response.accessToken)
        assertEquals("fake-refresh-token", response.refreshToken)
        assertEquals(3600L, response.expiresIn)
    }

    @Test
    fun `login with wrong password throws invalid credentials`() = runTest {
        val exception = assertThrows(Exception::class.java) {
            runBlocking {
                authApi.login(
                    LoginRequestDto(
                        email = "test@example.com",
                        password = "wrongpass"
                    )
                )
            }
        }

        assertEquals("401: invalid credentials", exception.message)
    }

    @Test
    fun `refresh returns refreshed access token and same refresh token`() = runTest {
        val refreshToken = "existing-refresh-token"

        val response = authApi.refresh(
            RefreshRequestDto(refreshToken = refreshToken)
        )

        assertEquals(MockDataProvider.MOCK_PROFILE_ID, response.userId)
        assertEquals("fake-access-token-refreshed", response.accessToken)
        assertEquals(refreshToken, response.refreshToken)
        assertEquals(3600L, response.expiresIn)
    }

    // -------------------------------------------------------------------------
    // PROFILE
    // -------------------------------------------------------------------------

    @Test
    fun `get profile returns mock profile`() = runTest {
        val response = profileApi.getProfile("Bearer fake-token")

        assertEquals(MockDataProvider.profile, response)
        assertEquals(MockDataProvider.MOCK_PROFILE_ID, response.id)
        assertEquals("SELF", response.relationship)
    }

    @Test
    fun `update profile returns supplied profile`() = runTest {
        val updatedProfile = ProfileDto(
            id = MockDataProvider.MOCK_PROFILE_ID,
            relationship = "MOM",
            createdAt = 123456L
        )

        val response = profileApi.updateProfile(
            token = "Bearer fake-token",
            body = updatedProfile
        )

        assertEquals(updatedProfile, response)
    }

    // -------------------------------------------------------------------------
    // ENTITLEMENT
    // -------------------------------------------------------------------------

    @Test
    fun `free entitlement is not premium and has no expiry`() = runTest {
        val api = FakeEntitlementApiService(mockIsPremium = false)

        val response = api.getEntitlement("Bearer fake-token")

        assertFalse(response.isPremium)
        assertNull(response.expiresAt)
    }

    @Test
    fun `premium entitlement is premium and has future expiry`() = runTest {
        val before = System.currentTimeMillis()

        val api = FakeEntitlementApiService(mockIsPremium = true)

        val response = api.getEntitlement("Bearer fake-token")

        val after = System.currentTimeMillis()

        assertTrue(response.isPremium)
        assertNotNull(response.expiresAt)

        assertTrue(response.expiresAt!! > before)
        assertTrue(response.expiresAt!! > after)
    }

    // -------------------------------------------------------------------------
    // CYCLE SYNC
    // -------------------------------------------------------------------------

    @Test
    fun `pull cycles with zero since returns seeded cycles`() = runTest {
        val response = syncApi.pullCycles(
            token = "Bearer fake-token",
            since = 0L
        )

        assertEquals(MockDataProvider.cycles, response)
        assertTrue(response.isNotEmpty())
    }

    @Test
    fun `pull cycles only returns cycles newer than since`() = runTest {
        val since = MockDataProvider.cycles
            .minOf { it.updatedAt }

        val response = syncApi.pullCycles(
            token = "Bearer fake-token",
            since = since
        )

        assertTrue(response.all { it.updatedAt > since })
        assertTrue(response.none { it.updatedAt == since })
    }

    @Test
    fun `push cycle then pull cycle returns pushed cycle`() = runTest {
        val cycle = CycleDto(
            id = "test-cycle",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            startDate = 1_000L,
            endDate = 5_000L,
            avgCycleLength = 28,
            avgPeriodLength = 5,
            updatedAt = 10_000L
        )

        val pushResult = syncApi.pushCycles(
            token = "Bearer fake-token",
            items = listOf(cycle)
        )

        assertTrue(pushResult.success)
        assertEquals(listOf("test-cycle"), pushResult.syncedIds)
        assertTrue(pushResult.failedIds.isEmpty())

        val pulled = syncApi.pullCycles(
            token = "Bearer fake-token",
            since = 0L
        )

        assertEquals(cycle, pulled.first { it.id == "test-cycle" })
    }

    @Test
    fun `pushing existing cycle replaces old version`() = runTest {
        val updatedCycle = MockDataProvider.cycles
            .first()
            .copy(
                avgCycleLength = 30,
                updatedAt = 999_999L
            )

        val result = syncApi.pushCycles(
            token = "Bearer fake-token",
            items = listOf(updatedCycle)
        )

        assertTrue(result.success)

        val matching = MockDataProvider.cycles.filter {
            it.id == updatedCycle.id
        }

        assertEquals(1, matching.size)
        assertEquals(30, matching.single().avgCycleLength)
        assertEquals(999_999L, matching.single().updatedAt)
    }

    @Test
    fun `pushing deleted cycle removes it from remote store`() = runTest {
        val existing = MockDataProvider.cycles.first()

        val deletedCycle = existing.copy(
            updatedAt = existing.updatedAt + 1,
            isMarkedForDeletion = true
        )

        val result = syncApi.pushCycles(
            token = "Bearer fake-token",
            items = listOf(deletedCycle)
        )

        assertTrue(result.success)
        assertEquals(listOf(existing.id), result.syncedIds)

        assertFalse(
            MockDataProvider.cycles.any { it.id == existing.id }
        )
    }

    // -------------------------------------------------------------------------
    // MOOD LOG SYNC
    // -------------------------------------------------------------------------

    @Test
    fun `push and pull mood log round trip works`() = runTest {
        val mood = MoodLogDto(
            id = "test-mood",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            cycleId = "cycle-4",
            logDate = 20_000L,
            stressLevel = 5,
            moodLabel = "Happy",
            updatedAt = 20_000L
        )

        val pushResult = syncApi.pushMoodLogs(
            token = "Bearer fake-token",
            items = listOf(mood)
        )

        assertTrue(pushResult.success)
        assertEquals(listOf("test-mood"), pushResult.syncedIds)

        val pulled = syncApi.pullMoodLogs(
            token = "Bearer fake-token",
            since = 19_999L
        )
        println(pulled.toString())
        assertEquals(mood, pulled.last())
    }

    @Test
    fun `pushing deleted mood log removes it`() = runTest {
        val existing = MockDataProvider.moodLogs.first()

        val result = syncApi.pushMoodLogs(
            token = "Bearer fake-token",
            items = listOf(
                existing.copy(
                    updatedAt = existing.updatedAt + 1,
                    isMarkedForDeletion = true
                )
            )
        )

        assertTrue(result.success)
        assertFalse(
            MockDataProvider.moodLogs.any { it.id == existing.id }
        )
    }

    // -------------------------------------------------------------------------
    // FLOW LOG SYNC
    // -------------------------------------------------------------------------

    @Test
    fun `push and pull flow log round trip works`() = runTest {
        val flow = FlowLogDto(
            id = "test-flow",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            cycleId = "cycle-4",
            logDate = 30_000L,
            padCount = 4,
            flowIntensity = "HEAVY",
            updatedAt = 30_000L
        )

        val pushResult = syncApi.pushFlowLogs(
            token = "Bearer fake-token",
            items = listOf(flow)
        )

        assertTrue(pushResult.success)

        val pulled = syncApi.pullFlowLogs(
            token = "Bearer fake-token",
            since = 29_999L
        )

        assertEquals(flow, pulled.last())
    }

    @Test
    fun `pushing deleted flow log removes it`() = runTest {
        val existing = MockDataProvider.flowLogs.first()

        val result = syncApi.pushFlowLogs(
            token = "Bearer fake-token",
            items = listOf(
                existing.copy(
                    updatedAt = existing.updatedAt + 1,
                    isMarkedForDeletion = true
                )
            )
        )

        assertTrue(result.success)
        assertFalse(
            MockDataProvider.flowLogs.any { it.id == existing.id }
        )
    }

    // -------------------------------------------------------------------------
    // DISCHARGE LOG SYNC
    // -------------------------------------------------------------------------

    @Test
    fun `push and pull discharge log round trip works`() = runTest {
        val discharge = DischargeLogDto(
            id = "test-discharge",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            logDate = 40_000L,
            colorCategory = "Clear & White",
            shade = "Egg-white",
            texture = "Watery",
            odor = "None",
            updatedAt = 40_000L
        )

        val pushResult = syncApi.pushDischargeLogs(
            token = "Bearer fake-token",
            items = listOf(discharge)
        )

        assertTrue(pushResult.success)

        val pulled = syncApi.pullDischargeLogs(
            token = "Bearer fake-token",
            since = 39_999L
        )

        assertEquals(discharge, pulled.last())
    }

    @Test
    fun `pushing deleted discharge log removes it`() = runTest {
        val existing = MockDataProvider.dischargeLogs.first()

        val result = syncApi.pushDischargeLogs(
            token = "Bearer fake-token",
            items = listOf(
                existing.copy(
                    updatedAt = existing.updatedAt + 1,
                    isMarkedForDeletion = true
                )
            )
        )

        assertTrue(result.success)
        assertFalse(
            MockDataProvider.dischargeLogs.any { it.id == existing.id }
        )
    }

    // -------------------------------------------------------------------------
    // PAIN LOG SYNC
    // -------------------------------------------------------------------------

    @Test
    fun `push and pull pain log round trip works`() = runTest {
        val pain = PainLogDto(
            id = "test-pain",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            logDate = 50_000L,
            zone = "LowerBack",
            intensityLevel = 6,
            updatedAt = 50_000L
        )

        val pushResult = syncApi.pushPainLogs(
            token = "Bearer fake-token",
            items = listOf(pain)
        )

        assertTrue(pushResult.success)

        val pulled = syncApi.pullPainLogs(
            token = "Bearer fake-token",
            since = 49_999L
        )

        assertEquals(pain, pulled.last())
    }

    @Test
    fun `pushing deleted pain log removes it`() = runTest {
        val existing = MockDataProvider.painLogs.first()

        val result = syncApi.pushPainLogs(
            token = "Bearer fake-token",
            items = listOf(
                existing.copy(
                    updatedAt = existing.updatedAt + 1,
                    isMarkedForDeletion = true
                )
            )
        )

        assertTrue(result.success)
        assertFalse(
            MockDataProvider.painLogs.any { it.id == existing.id }
        )
    }

    // -------------------------------------------------------------------------
    // FAILURE / RETRY BEHAVIOR
    // -------------------------------------------------------------------------

    @Test
    fun `cycle push reports simulated failure`() = runTest {
        val api = FakeSyncApiService(
            simulateFailureIds = setOf("cycle-fail")
        )

        val cycle = CycleDto(
            id = "cycle-fail",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            startDate = 60_000L,
            endDate = null,
            avgCycleLength = 28,
            avgPeriodLength = 5,
            updatedAt = 60_000L
        )

        val result = api.pushCycles(
            token = "Bearer fake-token",
            items = listOf(cycle)
        )

        assertFalse(result.success)
        assertTrue(result.syncedIds.isEmpty())
        assertEquals(listOf("cycle-fail"), result.failedIds)

        // Failed records must not be written to the fake remote store.
        assertFalse(
            MockDataProvider.cycles.any { it.id == "cycle-fail" }
        )
    }

    @Test
    fun `successful and failed items are reported separately`() = runTest {
        val api = FakeSyncApiService(
            simulateFailureIds = setOf("cycle-fail")
        )

        val successCycle = CycleDto(
            id = "cycle-success",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            startDate = 70_000L,
            endDate = null,
            avgCycleLength = 28,
            avgPeriodLength = 5,
            updatedAt = 70_000L
        )

        val failedCycle = CycleDto(
            id = "cycle-fail",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            startDate = 80_000L,
            endDate = null,
            avgCycleLength = 28,
            avgPeriodLength = 5,
            updatedAt = 80_000L
        )

        val result = api.pushCycles(
            token = "Bearer fake-token",
            items = listOf(successCycle, failedCycle)
        )

        assertFalse(result.success)
        assertEquals(listOf("cycle-success"), result.syncedIds)
        assertEquals(listOf("cycle-fail"), result.failedIds)

        assertTrue(
            MockDataProvider.cycles.any { it.id == "cycle-success" }
        )

        assertFalse(
            MockDataProvider.cycles.any { it.id == "cycle-fail" }
        )
    }

    // -------------------------------------------------------------------------
    // ALL SYNC TYPES
    // -------------------------------------------------------------------------

    @Test
    fun `all sync endpoints support push and pull`() = runTest {
        val cycle = CycleDto(
            id = "all-cycle",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            startDate = 100_000L,
            endDate = null,
            avgCycleLength = 28,
            avgPeriodLength = 5,
            updatedAt = 100_000L
        )

        val mood = MoodLogDto(
            id = "all-mood",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            cycleId = "all-cycle",
            logDate = 100_001L,
            stressLevel = 2,
            moodLabel = "Calm",
            updatedAt = 100_001L
        )

        val flow = FlowLogDto(
            id = "all-flow",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            cycleId = "all-cycle",
            logDate = 100_002L,
            padCount = 2,
            flowIntensity = "MEDIUM",
            updatedAt = 100_002L
        )

        val discharge = DischargeLogDto(
            id = "all-discharge",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            logDate = 100_003L,
            colorCategory = "Clear & White",
            shade = "White",
            texture = "Creamy",
            odor = "None",
            updatedAt = 100_003L
        )

        val pain = PainLogDto(
            id = "all-pain",
            profileId = MockDataProvider.MOCK_PROFILE_ID,
            logDate = 100_004L,
            zone = "CenterPelvis",
            intensityLevel = 3,
            updatedAt = 100_004L
        )

        assertTrue(syncApi.pushCycles("token", listOf(cycle)).success)
        assertTrue(syncApi.pushMoodLogs("token", listOf(mood)).success)
        assertTrue(syncApi.pushFlowLogs("token", listOf(flow)).success)
        assertTrue(syncApi.pushDischargeLogs("token", listOf(discharge)).success)
        assertTrue(syncApi.pushPainLogs("token", listOf(pain)).success)

        assertEquals(cycle, syncApi.pullCycles("token", 99_999L).last())
        assertEquals(mood, syncApi.pullMoodLogs("token", 99_999L).last())
        assertEquals(flow, syncApi.pullFlowLogs("token", 99_999L).last())
        assertEquals(discharge, syncApi.pullDischargeLogs("token", 99_999L).last())
        assertEquals(pain, syncApi.pullPainLogs("token", 99_999L).last())
    }
}
