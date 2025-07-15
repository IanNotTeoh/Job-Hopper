package nz.ac.canterbury.seng302.homehelper.unit.validator;

import nz.ac.canterbury.seng302.homehelper.validator.FileUploadValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@Import(FileUploadValidator.class)
class FileUploadValidatorTest {
    private final byte[] lessThanFiveMb = new byte[1];
    private final byte[] largerThanFiveMb = new byte[5 * 1024 * 1024];
    private FileUploadValidator fileUploadValidation;
    @Mock
    private MockMultipartFile mockFile;

    @BeforeEach
    void setUp() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", "test content".getBytes());
        fileUploadValidation = new FileUploadValidator();
    }

    @Test
    void ValidateFile_ProfileImage_FileEmpty_ErrorAddedToErrorMap() {
        MultipartFile mockedFile = Mockito.mock(MultipartFile.class);
        when(mockedFile.isEmpty()).thenReturn(true);
        Map<String, String> errors = fileUploadValidation.validateProfileImageFile(mockedFile);
        assertEquals(String.join("<br>", EMPTY_FILE, INVALID_IMAGE_TYPE), errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateFile_InvalidTypeProfileImageFile_ErrorAddedToErrorMap() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.notAnImage", "image/notAnImage", "test content".getBytes());
        Map<String, String> errors = fileUploadValidation.validateProfileImageFile(mockFile);
        assertEquals(INVALID_IMAGE_TYPE, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateFile_InvalidType2ProfileImageFile_ErrorAddedToErrorMap() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic", "File", "test content".getBytes());
        Map<String, String> errors = fileUploadValidation.validateProfileImageFile(mockFile);
        assertEquals(INVALID_IMAGE_TYPE, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateFile_ValidProfileImageFile_ValidationSuccess() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", "test content".getBytes());
        Assertions.assertDoesNotThrow(() -> fileUploadValidation.validateProfileImageFile(mockFile));
    }

    @Test
    void ValidateFile_TooLargeProfileImageFile_ErrorAddedToErrorMap() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", new byte[11 * 1024 * 1024]); //11MB
        Map<String, String> errors = fileUploadValidation.validateProfileImageFile(mockFile);
        assertEquals(INVALID_PROFILE_IMAGE_SIZE, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateProfileImageFile_MaxFileSize_ValidationSuccess() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", new byte[10 * 1024 * 1024]); // 10MB
        Assertions.assertDoesNotThrow(() -> fileUploadValidation.validateProfileImageFile(mockFile));
    }

    @Test
    void ValidateJobImages_MoreThanThreeUploaded_ErrorAddedToErrorMap() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("file", "img1.png", "image/png", lessThanFiveMb),
                new MockMultipartFile("file", "img2.png", "image/png", lessThanFiveMb),
                new MockMultipartFile("file", "img3.png", "image/png", lessThanFiveMb),
                new MockMultipartFile("file", "img4.png", "image/png", lessThanFiveMb)
        );

        Map<String, String> errors = new HashMap<>();
        fileUploadValidation.validateJobImage(files, errors);

        assertEquals(JOB_IMAGE_COUNT_LIMIT_EXCEEDED, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateJobImage_ImageEmpty_ErrorAddedToErrorMap() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("file", "empty.png", "image/png", new byte[0])
        );

        Map<String, String> errors = new HashMap<>();
        fileUploadValidation.validateJobImage(files, errors);

        assertEquals(EMPTY_FILE, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateJobImage_ImageSizeTooLarge_ErrorAddedToErrorMap() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("file", "img1.png", "image/png", lessThanFiveMb),
                new MockMultipartFile("file", "big.png", "image/png", largerThanFiveMb)
        );

        Map<String, String> errors = new HashMap<>();
        fileUploadValidation.validateJobImage(files, errors);

        assertEquals(INVALID_JOB_IMAGE_SIZE, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateJobImages_InvalidImageType_ErrorAddedToErrorMap() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("file", "pain.gif", "image/gif", lessThanFiveMb));

        Map<String, String> errors = new HashMap<>();
        fileUploadValidation.validateJobImage(files, errors);

        assertEquals(INVALID_IMAGE_TYPE, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateJobImages_ContentTypeIsNull_ErrorAddedToErrorMap() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("file", "unknown.bin", null, lessThanFiveMb));

        Map<String, String> errors = new HashMap<>();
        fileUploadValidation.validateJobImage(files, errors);

        assertEquals(INVALID_IMAGE_TYPE, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateJobImage_ImagesAreValid_NoErrorAddedToErrorMap() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("file", "img1.jpg", "image/jpeg", lessThanFiveMb),
                new MockMultipartFile("file", "img2.png", "image/png", lessThanFiveMb),
                new MockMultipartFile("file", "img3.svg", "image/svg+xml", lessThanFiveMb)
        );

        Map<String, String> errors = new HashMap<>();
        fileUploadValidation.validateJobImage(files, errors);

        assertTrue(errors.isEmpty());
    }
}
