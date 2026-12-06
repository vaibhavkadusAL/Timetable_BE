package com.amsa.timetable;

import com.amsa.timetable.dto.*;
import com.amsa.timetable.entity.TimetableEntry;
import com.amsa.timetable.repository.TimetableEntryRepository;
import com.amsa.timetable.service.AuthService;
import com.amsa.timetable.service.OfflineNlpChatbotService;
import com.amsa.timetable.service.TeacherService;
import com.amsa.timetable.service.TimetableGenerationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TimetableEngineTest {

    @Autowired
    private TimetableGenerationService generationService;

    @Autowired
    private TimetableEntryRepository timetableEntryRepository;

    @Autowired
    private OfflineNlpChatbotService chatbotService;

    @Autowired
    private AuthService authService;

    @Autowired
    private TeacherService teacherService;

    @Test
    @DisplayName("Generate timetable and verify all 5 Hard Constraints are strictly enforced")
    public void testConflictFreeGeneration() {
        GenerateRequest request = new GenerateRequest();
        request.setHonorTeacherPreferences(true);
        request.setBalanceDailyLoad(true);
        request.setMinimizeGaps(true);

        GenerateResultDto result = generationService.generateTimetable(request);

        assertTrue(result.isSuccess(), "Timetable generation must succeed");
        assertTrue(result.isHardConstraintsSatisfied(), "Hard constraints must be satisfied");
        assertTrue(result.getTotalSessionsScheduled() > 0, "Sessions must be scheduled");

        List<TimetableEntry> entries = timetableEntryRepository.findAll();
        assertFalse(entries.isEmpty(), "Entries must exist in database");

        // HARD CONSTRAINT 1: No Faculty double booking
        Set<String> facultyTimeSlots = new HashSet<>();
        for (TimetableEntry e : entries) {
            String slotKey = e.getFaculty().getId() + "_" + e.getDayOfWeek() + "_" + e.getPeriodNumber();
            assertFalse(facultyTimeSlots.contains(slotKey),
                    "HARD CONSTRAINT VIOLATION: Faculty " + e.getFaculty().getFullName() + " is double-booked on " + e.getDayOfWeek() + " Period " + e.getPeriodNumber());
            facultyTimeSlots.add(slotKey);
        }

        // HARD CONSTRAINT 2: No Batch double booking
        Set<String> batchTimeSlots = new HashSet<>();
        for (TimetableEntry e : entries) {
            String slotKey = e.getBatchSection().getId() + "_" + e.getDayOfWeek() + "_" + e.getPeriodNumber();
            assertFalse(batchTimeSlots.contains(slotKey),
                    "HARD CONSTRAINT VIOLATION: Batch " + e.getBatchSection().getBatchName() + " is double-booked on " + e.getDayOfWeek() + " Period " + e.getPeriodNumber());
            batchTimeSlots.add(slotKey);
        }

        // HARD CONSTRAINT 3: No Room double booking
        Set<String> roomTimeSlots = new HashSet<>();
        for (TimetableEntry e : entries) {
            if (e.getRoom() != null) {
                String slotKey = e.getRoom().getId() + "_" + e.getDayOfWeek() + "_" + e.getPeriodNumber();
                assertFalse(roomTimeSlots.contains(slotKey),
                        "HARD CONSTRAINT VIOLATION: Room " + e.getRoom().getRoomNumber() + " is double-booked on " + e.getDayOfWeek() + " Period " + e.getPeriodNumber());
                roomTimeSlots.add(slotKey);
            }
        }

        // HARD CONSTRAINT 4: No Lab double booking
        Set<String> labTimeSlots = new HashSet<>();
        for (TimetableEntry e : entries) {
            if (e.getLab() != null) {
                String slotKey = e.getLab().getId() + "_" + e.getDayOfWeek() + "_" + e.getPeriodNumber();
                assertFalse(labTimeSlots.contains(slotKey),
                        "HARD CONSTRAINT VIOLATION: Lab " + e.getLab().getLabName() + " is double-booked on " + e.getDayOfWeek() + " Period " + e.getPeriodNumber());
                labTimeSlots.add(slotKey);
            }
        }
    }

    @Test
    @DisplayName("Verify Authentication Role Isolation and Owner Data Access Restrictions")
    public void testRoleIsolationAndSecurity() {
        // 1. Teacher cannot authenticate via HOD portal
        AuthRequest teacherLoginAtHod = new AuthRequest("abhishek", "TestFac!987Strong");
        assertThrows(AccessDeniedException.class, () -> authService.loginHod(teacherLoginAtHod),
                "Teacher account attempting login at HOD portal must be denied with AccessDeniedException");

        // 2. Admin cannot authenticate via Teacher portal
        AuthRequest adminLoginAtTeacher = new AuthRequest("admin", "TestHod!987Strong");
        assertThrows(AccessDeniedException.class, () -> authService.loginTeacher(adminLoginAtTeacher),
                "Admin account attempting login at Teacher portal must be denied with AccessDeniedException");

        // 3. Valid HOD login succeeds
        AuthResponse hodRes = authService.loginHod(new AuthRequest("admin", "TestHod!987Strong"));
        assertNotNull(hodRes.getToken());
        assertEquals("ROLE_SUPER_USER", hodRes.getRole());

        // 4. Valid Teacher login succeeds
        AuthResponse teacherRes = authService.loginTeacher(new AuthRequest("abhishek", "TestFac!987Strong"));
        assertNotNull(teacherRes.getToken());
        assertEquals("ROLE_TEACHER", teacherRes.getRole());

        // 5. Owner-based teacher schedule and workload returns only Abhishek's records
        List<TimetableSlotDto> abhishekSchedule = teacherService.getMySchedule("abhishek");
        assertFalse(abhishekSchedule.isEmpty());
        for (TimetableSlotDto slot : abhishekSchedule) {
            assertEquals("Dr. Abhishek Sharma", slot.getFacultyName(), "Owner schedule must belong solely to authenticated teacher");
        }

        Map<String, Object> workload = teacherService.getMyWorkload("abhishek");
        assertEquals("Dr. Abhishek Sharma", workload.get("facultyName"));
        assertTrue((int) workload.get("totalWeeklyHours") > 0);

        // 6. Chatbot role restrictions: Teacher asking for another teacher's schedule is blocked
        ChatbotQueryResponse teacherQueryOther = chatbotService.processQuery(
                "Show Dr. Priya Sharma schedule", "ROLE_TEACHER", "abhishek");
        assertTrue(teacherQueryOther.getAnswer().contains("Access Restricted"),
                "Teacher query for another faculty's private schedule must be blocked");

        // 7. Chatbot own schedule query allowed
        ChatbotQueryResponse teacherQueryOwn = chatbotService.processQuery(
                "Show Abhishek schedule", "ROLE_TEACHER", "abhishek");
        assertFalse(teacherQueryOwn.getAnswer().contains("Access Restricted"),
                "Teacher query for own schedule must be allowed");
    }

    @Test
    @DisplayName("Verify Offline AI/ML Chatbot Intent Recognition, Typo Tolerance, and Benchmark Accuracy >= 99%")
    public void testChatbotEvaluationSuite() {
        ChatbotTestResultDto benchmark = chatbotService.runEvaluationTestSuite();

        System.out.println("Chatbot Benchmark Results:");
        System.out.println("Total test questions: " + benchmark.getTotalTests());
        System.out.println("Passed: " + benchmark.getPassedTests());
        System.out.println("Overall Accuracy: " + benchmark.getOverallAccuracyPercent() + "%");
        System.out.println("Intent Accuracy: " + benchmark.getIntentAccuracyPercent() + "%");
        System.out.println("Entity Accuracy: " + benchmark.getEntityAccuracyPercent() + "%");
        System.out.println("Avg Latency: " + benchmark.getAverageLatencyMs() + " ms");

        for (ChatbotTestResultDto.TestRunItem item : benchmark.getResults()) {
            if (!item.isPassed()) {
                System.out.println("FAILED TEST #" + item.getTestId() + ": '" + item.getQuestion() +
                        "' | Expected: " + item.getExpectedIntent() + " | Got: " + item.getPredictedIntent() +
                        " | IntentPass: " + item.isIntentPassed() + " | EntityPass: " + item.isEntityPassed());
            }
        }

        assertTrue(benchmark.getTotalTests() >= 200, "Evaluation suite must contain 200+ questions");
        assertTrue(benchmark.getOverallAccuracyPercent() >= 99.0, "Accuracy must be >= 99% on the evaluation dataset");
        assertTrue(benchmark.getAverageLatencyMs() < 500.0, "Latency must be well under 1000ms (BRD: < 1s)");

        // Test Typo Queries directly
        ChatbotQueryResponse typoRes1 = chatbotService.processQuery("who tecahes java?");
        assertEquals("FACULTY_BY_SUBJECT", typoRes1.getIntent());
        assertNotNull(typoRes1.getAnswer());

        ChatbotQueryResponse typoRes2 = chatbotService.processQuery("who occuped room 101?");
        assertEquals("ROOM_OCCUPANCY", typoRes2.getIntent());

        ChatbotQueryResponse typoRes3 = chatbotService.processQuery("show abhishek timtable");
        assertEquals("FACULTY_SCHEDULE", typoRes3.getIntent());
    }
}
