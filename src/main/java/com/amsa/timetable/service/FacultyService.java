package com.amsa.timetable.service;

import com.amsa.timetable.dto.CreateFacultyRequest;
import com.amsa.timetable.dto.FacultyMappingRequest;
import com.amsa.timetable.dto.UserProfileDto;
import com.amsa.timetable.entity.BatchSection;
import com.amsa.timetable.entity.FacultySubjectMapping;
import com.amsa.timetable.entity.Subject;
import com.amsa.timetable.entity.User;
import com.amsa.timetable.repository.BatchSectionRepository;
import com.amsa.timetable.repository.FacultySubjectMappingRepository;
import com.amsa.timetable.repository.RefreshTokenRepository;
import com.amsa.timetable.repository.SubjectRepository;
import com.amsa.timetable.repository.UserRepository;
import com.amsa.timetable.security.PasswordPolicyValidator;
import com.amsa.timetable.security.TokenRevocationService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class FacultyService {

    private static final Set<String> ALLOWED_ROLES = Set.of("ROLE_TEACHER", "ROLE_SUPER_USER", "ROLE_ADMIN", "ROLE_HOD");

    private final UserRepository userRepository;
    private final FacultySubjectMappingRepository mappingRepository;
    private final SubjectRepository subjectRepository;
    private final BatchSectionRepository batchSectionRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicyValidator passwordPolicyValidator;
    private final TokenRevocationService tokenRevocationService;
    private final AuditService auditService;

    public FacultyService(
            UserRepository userRepository,
            FacultySubjectMappingRepository mappingRepository,
            SubjectRepository subjectRepository,
            BatchSectionRepository batchSectionRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            PasswordPolicyValidator passwordPolicyValidator,
            TokenRevocationService tokenRevocationService,
            AuditService auditService) {
        this.userRepository = userRepository;
        this.mappingRepository = mappingRepository;
        this.subjectRepository = subjectRepository;
        this.batchSectionRepository = batchSectionRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordPolicyValidator = passwordPolicyValidator;
        this.tokenRevocationService = tokenRevocationService;
        this.auditService = auditService;
    }

    public List<UserProfileDto> getAllFaculty() {
        return userRepository.findAll().stream().map(FacultyService::toDto).collect(Collectors.toList());
    }

    public List<UserProfileDto> getTeachingFaculty() {
        return userRepository.findByRole("ROLE_TEACHER").stream().map(FacultyService::toDto).collect(Collectors.toList());
    }

    public UserProfileDto getFacultyById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Faculty member not found."));
        return toDto(user);
    }

    public UserProfileDto createFacultyUser(CreateFacultyRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username already exists.");
        }
        passwordPolicyValidator.validateOrThrow(req.getPassword(), req.getUsername());

        String role = (req.getRole() != null && ALLOWED_ROLES.contains(req.getRole().toUpperCase()))
                ? req.getRole().toUpperCase()
                : "ROLE_TEACHER";

        User user = new User(
                req.getUsername(),
                passwordEncoder.encode(req.getPassword()),
                req.getFullName(),
                req.getEmail(),
                req.getDesignation() != null ? req.getDesignation() : "Assistant Professor",
                req.getDepartment() != null ? req.getDepartment() : "Computer Science",
                role
        );
        User saved = userRepository.save(user);
        auditService.log("CREATE_FACULTY", "User", saved.getId().toString(), "Created faculty account: " + saved.getUsername());
        return toDto(saved);
    }

    public void deleteFaculty(Long id, String actingUsername) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Faculty member not found."));
        if (actingUsername != null && actingUsername.equalsIgnoreCase(user.getUsername())) {
            throw new IllegalArgumentException("You cannot delete your own active account.");
        }
        tokenRevocationService.revokeAllForUser(user.getId());
        refreshTokenRepository.deleteByUserId(user.getId());
        List<FacultySubjectMapping> mappings = mappingRepository.findByFacultyId(id);
        mappingRepository.deleteAll(mappings);
        userRepository.delete(user);
        auditService.log("DELETE_FACULTY", "User", id.toString(), "Deleted faculty account ID: " + id);
    }

    public List<FacultySubjectMapping> getMappingsByFaculty(Long facultyId) {
        return mappingRepository.findByFacultyId(facultyId);
    }

    public List<FacultySubjectMapping> getAllMappings() {
        return mappingRepository.findAll();
    }

    public FacultySubjectMapping saveMapping(FacultyMappingRequest req) {
        if (req.getFaculty() == null || req.getFaculty().getId() == null) {
            throw new IllegalArgumentException("Faculty ID is required.");
        }
        return saveMappingForFaculty(req.getFaculty().getId(), req);
    }

    public FacultySubjectMapping saveMappingForFaculty(Long facultyId, FacultyMappingRequest req) {
        User faculty = userRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found."));
        Subject subject = subjectRepository.findById(req.getSubject().getId())
                .orElseThrow(() -> new IllegalArgumentException("Subject not found."));
        BatchSection batch = batchSectionRepository.findById(req.getBatchSection().getId())
                .orElseThrow(() -> new IllegalArgumentException("Batch section not found."));

        FacultySubjectMapping mapping = new FacultySubjectMapping(
                faculty,
                subject,
                batch,
                req.getSessionType() != null ? req.getSessionType().toUpperCase() : "LECTURE",
                req.getPreferredDay() != null ? req.getPreferredDay().toUpperCase() : null,
                req.getPreferredPeriodNumber(),
                req.getPreferenceNote()
        );
        FacultySubjectMapping saved = mappingRepository.save(mapping);
        auditService.log("SAVE_FACULTY_MAPPING", "FacultySubjectMapping", saved.getId().toString(),
                "Mapped Faculty " + faculty.getUsername() + " to Subject " + subject.getSubjectCode());
        return saved;
    }

    public List<FacultySubjectMapping> saveAllMappingsForFaculty(Long facultyId, List<FacultyMappingRequest> requests) {
        User faculty = userRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found."));
        List<FacultySubjectMapping> existing = mappingRepository.findByFacultyId(facultyId);
        mappingRepository.deleteAll(existing);

        List<FacultySubjectMapping> toSave = requests.stream().map(req -> {
            Subject subject = subjectRepository.findById(req.getSubject().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Subject not found."));
            BatchSection batch = batchSectionRepository.findById(req.getBatchSection().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Batch section not found."));
            return new FacultySubjectMapping(
                    faculty,
                    subject,
                    batch,
                    req.getSessionType() != null ? req.getSessionType().toUpperCase() : "LECTURE",
                    req.getPreferredDay() != null ? req.getPreferredDay().toUpperCase() : null,
                    req.getPreferredPeriodNumber(),
                    req.getPreferenceNote()
            );
        }).collect(Collectors.toList());

        List<FacultySubjectMapping> saved = mappingRepository.saveAll(toSave);
        auditService.log("UPDATE_FACULTY_PREFERENCES", "FacultySubjectMapping", facultyId.toString(),
                "Updated " + saved.size() + " mappings for faculty ID: " + facultyId);
        return saved;
    }

    public void deleteMapping(Long mappingId) {
        mappingRepository.deleteById(mappingId);
        auditService.log("DELETE_FACULTY_MAPPING", "FacultySubjectMapping", mappingId.toString(), "Deleted faculty mapping");
    }

    private static UserProfileDto toDto(User u) {
        return new UserProfileDto(u.getId(), u.getUsername(), u.getFullName(),
                u.getEmail(), u.getDesignation(), u.getDepartment(), u.getRole());
    }
}
