package com.amsa.timetable.service;

import com.amsa.timetable.entity.FacultySubjectMapping;
import com.amsa.timetable.entity.User;
import com.amsa.timetable.repository.FacultySubjectMappingRepository;
import com.amsa.timetable.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FacultyService {

    private final UserRepository userRepository;
    private final FacultySubjectMappingRepository mappingRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public FacultyService(UserRepository userRepository, FacultySubjectMappingRepository mappingRepository,
                          PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepository = userRepository;
        this.mappingRepository = mappingRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    public List<User> getAllFaculty() {
        return userRepository.findAll();
    }

    public List<User> getTeachingFaculty() {
        return userRepository.findByRole("ROLE_TEACHER");
    }

    public User getFacultyById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("Faculty member not found: " + id));
    }

    public User createFacultyUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists: " + user.getUsername());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword() != null ? user.getPassword() : "Teacher@123"));
        if (user.getRole() == null) user.setRole("ROLE_TEACHER");
        User saved = userRepository.save(user);
        auditService.log("CREATE_FACULTY", "User", saved.getId().toString(), "Created faculty account: " + saved.getFullName());
        return saved;
    }

    public void deleteFaculty(Long id) {
        User user = getFacultyById(id);
        // Also remove mappings
        List<FacultySubjectMapping> mappings = mappingRepository.findByFacultyId(id);
        mappingRepository.deleteAll(mappings);
        userRepository.delete(user);
        auditService.log("DELETE_FACULTY", "User", id.toString(), "Deleted faculty: " + user.getFullName());
    }

    // --- Faculty Subject Mappings & Preferred Slots ---
    public List<FacultySubjectMapping> getMappingsByFaculty(Long facultyId) {
        return mappingRepository.findByFacultyId(facultyId);
    }

    public List<FacultySubjectMapping> getAllMappings() {
        return mappingRepository.findAll();
    }

    public FacultySubjectMapping saveMapping(FacultySubjectMapping mapping) {
        FacultySubjectMapping saved = mappingRepository.save(mapping);
        auditService.log("SAVE_FACULTY_MAPPING", "FacultySubjectMapping", saved.getId().toString(),
                "Mapped Faculty " + saved.getFaculty().getFullName() + " to Subject " + saved.getSubject().getSubjectName() + " (" + saved.getSessionType() + ")");
        return saved;
    }

    public List<FacultySubjectMapping> saveAllMappingsForFaculty(Long facultyId, List<FacultySubjectMapping> mappings) {
        List<FacultySubjectMapping> existing = mappingRepository.findByFacultyId(facultyId);
        mappingRepository.deleteAll(existing);
        List<FacultySubjectMapping> saved = mappingRepository.saveAll(mappings);
        auditService.log("UPDATE_FACULTY_PREFERENCES", "FacultySubjectMapping", facultyId.toString(),
                "Updated " + saved.size() + " subject/slot preferences for faculty ID: " + facultyId);
        return saved;
    }

    public void deleteMapping(Long mappingId) {
        mappingRepository.deleteById(mappingId);
        auditService.log("DELETE_FACULTY_MAPPING", "FacultySubjectMapping", mappingId.toString(), "Deleted faculty mapping");
    }
}
