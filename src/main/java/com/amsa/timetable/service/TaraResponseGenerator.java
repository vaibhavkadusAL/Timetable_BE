package com.amsa.timetable.service;

import com.amsa.timetable.dto.ChatbotQueryResponse;
import com.amsa.timetable.dto.TimetableSlotDto;
import com.amsa.timetable.entity.TimetableEntry;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaraResponseGenerator {

    private final Random random = new Random();

    private final List<String> greetings = Arrays.asList(
            "Hello! 👋 I'm TARA, your Timetable & Academic Resource Assistant.\n\nI can help you with faculty schedules, class timetables, subjects, and room occupancies.\n\nWhat would you like to know?",
            "Hi there! 👋 I'm TARA, your Smart Offline Academic Assistant.\n\nAsk me about any faculty member, course timetable, classroom, or lab status.\n\nHow can I help you today?",
            "Namaste! 🙏 I am TARA, your Academic Resource Assistant.\n\nI'm ready to answer any questions about schedules, teachers, and classroom allocations.\n\nWhat would you like to check?",
            "Good day! 👋 I'm TARA. Feel free to ask about class routines, faculty teaching loads, room availability, or subjects.\n\nHow may I assist you?"
    );

    public String generateGreeting() {
        return greetings.get(random.nextInt(greetings.size()));
    }

    public boolean isGreeting(String text) {
        String clean = text.toLowerCase().trim().replaceAll("[^a-z0-9]", " ").replaceAll("\\s+", " ").trim();
        List<String> greetingWords = Arrays.asList(
                "hi", "hello", "hey", "namaste", "good morning", "good afternoon", "good evening",
                "hello tara", "hi tara", "hey tara", "namaste tara", "who are you", "what is tara", "tara"
        );
        return greetingWords.contains(clean) || clean.startsWith("hi tara") || clean.startsWith("hello tara");
    }

    public ChatbotQueryResponse formatFacultyBySubject(String subjectName, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("FACULTY_BY_SUBJECT");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.85);
            res.setAnswer("I couldn't find any faculty currently assigned to **" + subjectName + "** in the active timetable.");
            res.setSuggestions(Arrays.asList("Who teaches Python?", "Who teaches Operating Systems?", "Show full curriculum"));
            return res;
        }

        Map<String, List<String>> facultyBatches = new LinkedHashMap<>();
        for (TimetableEntry m : matches) {
            String fName = m.getFaculty().getFullName();
            String bName = m.getBatchSection().getBatchName();
            facultyBatches.computeIfAbsent(fName, k -> new ArrayList<>());
            if (!facultyBatches.get(fName).contains(bName)) {
                facultyBatches.get(fName).add(bName);
            }
        }

        StringBuilder sb = new StringBuilder();
        if (facultyBatches.size() == 1) {
            String fName = facultyBatches.keySet().iterator().next();
            List<String> bList = facultyBatches.get(fName);
            sb.append("**").append(subjectName).append("** is currently taught by **").append(fName).append("**");
            if (!bList.isEmpty()) {
                sb.append(" for ").append(String.join(", ", bList)).append(".");
            } else {
                sb.append(".");
            }
        } else {
            List<String> names = new ArrayList<>(facultyBatches.keySet());
            String last = names.remove(names.size() - 1);
            sb.append("**").append(subjectName).append("** is currently taught by **")
              .append(String.join(", ", names)).append(" and ").append(last).append("**.\n\n");
            for (String f : facultyBatches.keySet()) {
                sb.append("• **").append(f).append("**: ").append(String.join(", ", facultyBatches.get(f))).append("\n");
            }
        }

        res.setConfidence(0.98);
        res.setAnswer(sb.toString().trim());
        if (!facultyBatches.isEmpty()) {
            String firstFaculty = facultyBatches.keySet().iterator().next();
            res.setSuggestions(Arrays.asList("Show " + firstFaculty + "'s timetable", "Which room is used for " + subjectName + "?"));
        }
        return res;
    }

    public ChatbotQueryResponse formatSubjectsByFaculty(String facultyName, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("SUBJECTS_BY_FACULTY");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.85);
            res.setAnswer("I couldn't find any subjects currently assigned to **" + facultyName + "** in the active timetable.");
            return res;
        }

        Set<String> subjectSet = new LinkedHashSet<>();
        for (TimetableEntry m : matches) {
            String s = m.getSubject().getSubjectName();
            if (m.getSessionType() != null && m.getSessionType().equalsIgnoreCase("PRACTICAL")) {
                s += " (Practical)";
            }
            subjectSet.add(s);
        }

        List<String> list = new ArrayList<>(subjectSet);
        String subjectText;
        if (list.size() == 1) {
            subjectText = list.get(0);
        } else if (list.size() == 2) {
            subjectText = list.get(0) + " and " + list.get(1);
        } else {
            String last = list.remove(list.size() - 1);
            subjectText = String.join(", ", list) + ", and " + last;
        }

        res.setConfidence(0.99);
        res.setAnswer("**" + facultyName + "** currently teaches **" + subjectText + "**.");
        res.setSuggestions(Arrays.asList("Show " + facultyName + "'s timetable", "Show " + facultyName + "'s workload"));
        return res;
    }

    public ChatbotQueryResponse formatFacultyByClass(String batchName, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("FACULTY_BY_CLASS");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.8);
            res.setAnswer("I couldn't find any faculty members assigned to **" + batchName + "** in the current timetable.");
            return res;
        }

        Map<String, Set<String>> subjectToFaculty = new LinkedHashMap<>();
        for (TimetableEntry m : matches) {
            subjectToFaculty.computeIfAbsent(m.getSubject().getSubjectName(), k -> new LinkedHashSet<>())
                            .add(m.getFaculty().getFullName());
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Here are the faculty members teaching **").append(batchName).append("**:\n\n");
        for (Map.Entry<String, Set<String>> entry : subjectToFaculty.entrySet()) {
            sb.append("• **").append(entry.getKey()).append("**: ").append(String.join(", ", entry.getValue())).append("\n");
        }

        res.setConfidence(0.98);
        res.setAnswer(sb.toString().trim());
        res.setSuggestions(Arrays.asList("Show " + batchName + " timetable", "Which rooms does " + batchName + " use?"));
        return res;
    }

    public ChatbotQueryResponse formatRoomOccupancy(String roomNumber, String day, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("ROOM_OCCUPANCY");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.92);
            res.setAnswer("Room **" + roomNumber + "** is currently free" + (day != null ? " on " + day : "") + ".");
            return res;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Room **").append(roomNumber).append("** schedule").append(day != null ? " on " + day : "").append(":\n\n");
        for (TimetableEntry m : matches) {
            sb.append("• **").append(m.getDayOfWeek()).append(" ").append(m.getStartTime()).append("–").append(m.getEndTime())
              .append("**: ").append(m.getBatchSection().getBatchName()).append(" — ")
              .append(m.getSubject().getSubjectName()).append(" with ").append(m.getFaculty().getFullName()).append("\n");
        }

        res.setConfidence(0.98);
        res.setAnswer(sb.toString().trim());
        res.setSuggestions(Arrays.asList("Show Room " + roomNumber + " full timetable", "Is Room " + roomNumber + " free?"));
        return res;
    }

    public ChatbotQueryResponse formatLabOccupancy(String labName, String day, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("LAB_OCCUPANCY");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.9);
            res.setAnswer("No practical lab sessions are scheduled for **" + labName + "**" + (day != null ? " on " + day : "") + ".");
            return res;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("**").append(labName).append("** practical sessions").append(day != null ? " on " + day : "").append(":\n\n");
        for (TimetableEntry m : matches) {
            sb.append("• **").append(m.getDayOfWeek()).append(" ").append(m.getStartTime()).append("–").append(m.getEndTime())
              .append("**: ").append(m.getBatchSection().getBatchName()).append(" (")
              .append(m.getSubject().getSubjectName()).append(") conducted by ").append(m.getFaculty().getFullName()).append("\n");
        }

        res.setConfidence(0.97);
        res.setAnswer(sb.toString().trim());
        return res;
    }

    public ChatbotQueryResponse formatClassByRoom(String roomNumber, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("CLASS_BY_ROOM");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.85);
            res.setAnswer("No classes are currently assigned to Room **" + roomNumber + "**.");
            return res;
        }

        Set<String> batches = matches.stream().map(m -> m.getBatchSection().getBatchName()).collect(Collectors.toCollection(LinkedHashSet::new));
        res.setConfidence(0.98);
        res.setAnswer("Room **" + roomNumber + "** is scheduled for classes from: **" + String.join(", ", batches) + "**.");
        res.setSuggestions(Arrays.asList("Show Room " + roomNumber + " timetable", "Who teaches in Room " + roomNumber + "?"));
        return res;
    }

    public ChatbotQueryResponse formatRoomByClass(String batchName, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("ROOM_BY_CLASS");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.85);
            res.setAnswer("I couldn't find any room allocations for **" + batchName + "**.");
            return res;
        }

        Set<String> venues = new LinkedHashSet<>();
        for (TimetableEntry m : matches) {
            if (m.getRoom() != null) {
                venues.add("Room " + m.getRoom().getRoomNumber() + " (Theory)");
            }
            if (m.getLab() != null) {
                venues.add(m.getLab().getLabName() + " (Practical)");
            }
        }

        res.setConfidence(0.98);
        res.setAnswer("**" + batchName + "** uses the following facilities:\n• " + String.join("\n• ", venues));
        res.setSuggestions(Arrays.asList("Show " + batchName + " timetable"));
        return res;
    }

    public ChatbotQueryResponse formatSubjectByClass(String batchName, String day, String time, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("SUBJECT_BY_CLASS");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.85);
            res.setAnswer("I couldn't find any scheduled sessions for " + (batchName != null ? "**" + batchName + "**" : "that class") + (day != null ? " on " + day : "") + ".");
            return res;
        }

        if (matches.size() == 1) {
            TimetableEntry m = matches.get(0);
            String venue = m.getRoom() != null ? "Room " + m.getRoom().getRoomNumber() : m.getLab().getLabName();
            res.setConfidence(0.98);
            res.setAnswer("On **" + m.getDayOfWeek() + "** at **" + m.getStartTime() + "**, **" + m.getBatchSection().getBatchName() +
                    "** has **" + m.getSubject().getSubjectName() + "** with **" + m.getFaculty().getFullName() + "** in **" + venue + "**.");
            return res;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Schedule for **").append(batchName != null ? batchName : "Class").append("**").append(day != null ? " on " + day : "").append(":\n\n");
        for (TimetableEntry m : matches) {
            String venue = m.getRoom() != null ? "Room " + m.getRoom().getRoomNumber() : m.getLab().getLabName();
            sb.append("• **").append(m.getDayOfWeek()).append(" ").append(m.getStartTime()).append("–").append(m.getEndTime())
              .append("**: ").append(m.getSubject().getSubjectName()).append(" with ").append(m.getFaculty().getFullName())
              .append(" in ").append(venue).append("\n");
        }

        res.setConfidence(0.96);
        res.setAnswer(sb.toString().trim());
        return res;
    }

    public ChatbotQueryResponse formatFacultySchedule(String facultyName, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("FACULTY_SCHEDULE");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.85);
            res.setAnswer("There are no classes currently scheduled for **" + facultyName + "**.");
            return res;
        }

        Map<String, List<TimetableEntry>> byDay = new LinkedHashMap<>();
        for (TimetableEntry m : matches) {
            byDay.computeIfAbsent(m.getDayOfWeek(), k -> new ArrayList<>()).add(m);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Certainly! Here is **").append(facultyName).append("**'s weekly timetable (")
          .append(matches.size()).append(" sessions):\n\n");

        for (Map.Entry<String, List<TimetableEntry>> entry : byDay.entrySet()) {
            sb.append("📅 **").append(entry.getKey()).append("**\n");
            for (TimetableEntry m : entry.getValue()) {
                String venue = m.getRoom() != null ? "Room " + m.getRoom().getRoomNumber() : m.getLab().getLabName();
                sb.append("• ").append(m.getStartTime()).append("–").append(m.getEndTime()).append(" — ")
                  .append(m.getSubject().getSubjectName()).append(" — ")
                  .append(m.getBatchSection().getBatchName()).append(" — ").append(venue).append("\n");
            }
            sb.append("\n");
        }

        res.setConfidence(0.99);
        res.setAnswer(sb.toString().trim());
        res.setSuggestions(Arrays.asList("What subjects does " + facultyName + " teach?", "Show faculty workload"));
        return res;
    }

    public ChatbotQueryResponse formatClassSchedule(String batchName, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("CLASS_SCHEDULE");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.85);
            res.setAnswer("No timetable entries found for **" + batchName + "** in the current semester.");
            return res;
        }

        Map<String, List<TimetableEntry>> byDay = new LinkedHashMap<>();
        for (TimetableEntry m : matches) {
            byDay.computeIfAbsent(m.getDayOfWeek(), k -> new ArrayList<>()).add(m);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Sure! Here is the weekly timetable for **").append(batchName).append("** (")
          .append(matches.size()).append(" sessions):\n\n");

        for (Map.Entry<String, List<TimetableEntry>> entry : byDay.entrySet()) {
            sb.append("📅 **").append(entry.getKey()).append("**\n");
            for (TimetableEntry m : entry.getValue()) {
                String venue = m.getRoom() != null ? "Room " + m.getRoom().getRoomNumber() : m.getLab().getLabName();
                sb.append("• ").append(m.getStartTime()).append("–").append(m.getEndTime()).append(" — ")
                  .append(m.getSubject().getSubjectName()).append(" — ")
                  .append(m.getFaculty().getFullName()).append(" — ").append(venue).append("\n");
            }
            sb.append("\n");
        }

        res.setConfidence(0.99);
        res.setAnswer(sb.toString().trim());
        res.setSuggestions(Arrays.asList("Who teaches " + batchName + "?", "Which rooms does " + batchName + " use?"));
        return res;
    }

    public ChatbotQueryResponse formatRoomSchedule(String venueName, List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("ROOM_SCHEDULE");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.85);
            res.setAnswer("No schedule bookings found for **" + venueName + "** in the current timetable.");
            return res;
        }

        Map<String, List<TimetableEntry>> byDay = new LinkedHashMap<>();
        for (TimetableEntry m : matches) {
            byDay.computeIfAbsent(m.getDayOfWeek(), k -> new ArrayList<>()).add(m);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Here is the complete schedule for **").append(venueName).append("**:\n\n");

        for (Map.Entry<String, List<TimetableEntry>> entry : byDay.entrySet()) {
            sb.append("📅 **").append(entry.getKey()).append("**\n");
            for (TimetableEntry m : entry.getValue()) {
                sb.append("• ").append(m.getStartTime()).append("–").append(m.getEndTime()).append(" — ")
                  .append(m.getBatchSection().getBatchName()).append(" — ")
                  .append(m.getSubject().getSubjectName()).append(" — ").append(m.getFaculty().getFullName()).append("\n");
            }
            sb.append("\n");
        }

        res.setConfidence(0.99);
        res.setAnswer(sb.toString().trim());
        res.setSuggestions(Arrays.asList("Is " + venueName + " free today?", "Which classes use " + venueName + "?"));
        return res;
    }

    public ChatbotQueryResponse formatGeneralSearch(List<TimetableEntry> matches, List<TimetableSlotDto> dtos, String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("GENERAL_TIMETABLE_SEARCH");
        res.setMatchedSlots(dtos);

        if (matches.isEmpty()) {
            res.setConfidence(0.75);
            res.setAnswer("I couldn't find any timetable entries matching all those criteria. Would you like to search by subject or faculty name?");
            return res;
        }

        if (matches.size() == 1) {
            TimetableEntry m = matches.get(0);
            String venue = m.getRoom() != null ? "Room " + m.getRoom().getRoomNumber() : m.getLab().getLabName();
            res.setConfidence(0.98);
            res.setAnswer("Yes. On **" + m.getDayOfWeek() + "** at **" + m.getStartTime() + "**, **" +
                    m.getFaculty().getFullName() + "** is teaching **" + m.getSubject().getSubjectName() +
                    "** to **" + m.getBatchSection().getBatchName() + "** in **" + venue + "**.");
            return res;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Found **").append(matches.size()).append("** matching sessions:\n\n");
        for (TimetableEntry m : matches) {
            String venue = m.getRoom() != null ? "Room " + m.getRoom().getRoomNumber() : m.getLab().getLabName();
            sb.append("• **").append(m.getDayOfWeek()).append(" ").append(m.getStartTime()).append("–").append(m.getEndTime())
              .append("**: ").append(m.getSubject().getSubjectName()).append(" — ").append(m.getFaculty().getFullName())
              .append(" (").append(m.getBatchSection().getBatchName()).append(") in ").append(venue).append("\n");
        }

        res.setConfidence(0.96);
        res.setAnswer(sb.toString().trim());
        return res;
    }

    public ChatbotQueryResponse formatAmbiguousClarification(String rawQuery, List<String> options) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("CLARIFICATION_NEEDED");
        res.setConfidence(0.70);
        res.setAmbiguous(true);

        StringBuilder sb = new StringBuilder("I found a few possible ways to answer that. Did you mean:\n\n");
        for (int i = 0; i < options.size(); i++) {
            sb.append((i + 1)).append(". ").append(options.get(i)).append("\n");
        }
        sb.append("\nPlease let me know which one you'd like to check!");

        res.setAnswer(sb.toString());
        res.setSuggestions(options);
        return res;
    }

    public ChatbotQueryResponse formatLowConfidenceFallback(String rawQuery) {
        ChatbotQueryResponse res = new ChatbotQueryResponse();
        res.setQuery(rawQuery);
        res.setIntent("UNKNOWN");
        res.setConfidence(0.40);
        res.setAmbiguous(true);

        res.setAnswer("I'm not completely sure what you're looking for. You can ask me things like:\n" +
                "• *Who teaches Java?*\n" +
                "• *Show BCA 3rd Sem timetable.*\n" +
                "• *Is Room 101 free on Monday?*\n" +
                "• *Show Dr. Abhishek's schedule.*");
        res.setSuggestions(Arrays.asList("Who teaches Java?", "Show BCA 3 timetable", "Show Room 101 schedule", "Who teaches in Lab 1?"));
        return res;
    }
}
