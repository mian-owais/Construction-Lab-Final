package com.se423l.resume;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.se423l.resume.exception.IncompleteResumeException;
import com.se423l.resume.exception.InvalidCandidateException;
import com.se423l.resume.exception.UnsupportedFormatException;
import com.se423l.resume.model.CandidateInfo;
import com.se423l.resume.model.ResumeUpload;
import com.se423l.resume.model.ScreeningStatus;
import com.se423l.resume.scoring.WeightedScoringPolicy;
import com.se423l.resume.validation.CandidateValidator;
import com.se423l.resume.validation.ResumeValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit tests applying Equivalence Partitioning (EP) and Boundary-Value Analysis (BVA)
 * to candidate validation, resume upload validation, and score threshold classification.
 */
class ValidationAndBoundaryTest {
    private final CandidateValidator candidateValidator = new CandidateValidator();
    private final ResumeValidator resumeValidator = new ResumeValidator();
    private final WeightedScoringPolicy scoringPolicy = new WeightedScoringPolicy();

    // --- BVA: Experience years [0, 40] ---
    @ParameterizedTest(name = "Invalid experience boundary: {0} years")
    @ValueSource(ints = {-5, -1, 41, 60})
    void shouldRejectExperienceOutsideBounds(int years) {
        CandidateInfo candidate = new CandidateInfo("C-1", "Test User", "test@example.com", years);
        assertThrows(InvalidCandidateException.class, () -> candidateValidator.validate(candidate));
    }

    @ParameterizedTest(name = "Valid experience boundary: {0} years")
    @ValueSource(ints = {0, 1, 20, 39, 40})
    void shouldAcceptExperienceWithinBounds(int years) {
        CandidateInfo candidate = new CandidateInfo("C-1", "Test User", "test@example.com", years);
        assertDoesNotThrow(() -> candidateValidator.validate(candidate));
    }

    // --- EP: Email validity partitions ---
    @ParameterizedTest(name = "Invalid email partition: ''{0}''")
    @ValueSource(strings = {"", "   ", "plainaddress", "user@", "@domain.com", "user@domain"})
    void shouldRejectMalformedEmails(String email) {
        CandidateInfo candidate = new CandidateInfo("C-1", "Test User", email, 3);
        assertThrows(InvalidCandidateException.class, () -> candidateValidator.validate(candidate));
    }

    @Test
    @DisplayName("Null candidate fails fast with InvalidCandidateException")
    void shouldRejectNullCandidate() {
        assertThrows(InvalidCandidateException.class, () -> candidateValidator.validate(null));
    }

    // --- EP: Resume format partitions ---
    @ParameterizedTest(name = "Supported format: {0}")
    @ValueSource(strings = {"cv.txt", "resume.PDF", "profile.Docx"})
    void shouldAcceptSupportedFormats(String fileName) {
        String validBody = "Education: BS CS. Experience: Java developer with Spring.";
        assertDoesNotThrow(() -> resumeValidator.validateUpload(new ResumeUpload(fileName, validBody)));
    }

    @ParameterizedTest(name = "Unsupported format: {0}")
    @ValueSource(strings = {"resume.exe", "resume.png", "resume.csv", "resume", ""})
    void shouldRejectUnsupportedFormats(String fileName) {
        String validBody = "Education: BS CS. Experience: Java developer with Spring.";
        assertThrows(UnsupportedFormatException.class,
                () -> resumeValidator.validateUpload(new ResumeUpload(fileName, validBody)));
    }

    // --- BVA: Resume content length [20, 50000] ---
    @ParameterizedTest(name = "Invalid content length boundary: {0} chars")
    @ValueSource(ints = {0, 1, 19, 50001})
    void shouldRejectContentLengthOutsideBounds(int length) {
        String body = "a".repeat(length);
        assertThrows(IncompleteResumeException.class,
                () -> resumeValidator.validateUpload(new ResumeUpload("resume.txt", body)));
    }

    @ParameterizedTest(name = "Valid content length boundary: {0} chars")
    @ValueSource(ints = {20, 21, 500, 50000})
    void shouldAcceptContentLengthWithinBounds(int length) {
        String body = "a".repeat(length);
        assertDoesNotThrow(() -> resumeValidator.validateUpload(new ResumeUpload("resume.txt", body)));
    }

    // --- BVA: Classification score thresholds (50.0, 70.0) ---
    @ParameterizedTest(name = "Score {0} with fallback={1} -> {2}")
    @CsvSource({
            "0.0,   false, REJECTED",
            "49.99, false, REJECTED",
            "50.0,  false, UNDER_REVIEW",
            "69.99, false, UNDER_REVIEW",
            "70.0,  false, SHORTLISTED",
            "100.0, false, SHORTLISTED",
            "95.0,  true,  MANUAL_REVIEW_FALLBACK"
    })
    void shouldClassifyScoresAtExactBoundaries(double totalScore, boolean fallback, ScreeningStatus expected) {
        assertEquals(expected, scoringPolicy.classify(totalScore, fallback));
    }
}
