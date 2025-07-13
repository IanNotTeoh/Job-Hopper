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

import java.util.Map;

import static nz.ac.canterbury.seng302.homehelper.utility.ValidationMessages.*;
import static org.mockito.Mockito.when;

@Import(FileUploadValidator.class)
class FileUploadValidatorTest {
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
    void ValidateFile_ProfileImage_FileEmpty_ThrowsException() {
        MultipartFile mockedFile = Mockito.mock(MultipartFile.class);
        when(mockedFile.isEmpty()).thenReturn(true);
        Map<String, String> errors = fileUploadValidation.validateProfileImageFile(mockedFile);
        Assertions.assertEquals(String.join("<br>", EMPTY_FILE, INVALID_IMAGE_TYPE), errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateFile_InvalidTypeProfileImageFile_ThrowsException() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.notAnImage", "image/notAnImage", "test content".getBytes());
        Map<String, String> errors = fileUploadValidation.validateProfileImageFile(mockFile);
        Assertions.assertEquals(INVALID_IMAGE_TYPE, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateFile_InvalidType2ProfileImageFile_ThrowsException() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic", "File", "test content".getBytes());
        Map<String, String> errors = fileUploadValidation.validateProfileImageFile(mockFile);
        Assertions.assertEquals(INVALID_IMAGE_TYPE, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateFile_ValidProfileImageFile_ValidationSuccess() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", "test content".getBytes());
        Assertions.assertDoesNotThrow(() -> fileUploadValidation.validateProfileImageFile(mockFile));
    }

    @Test
    void ValidateFile_TooLargeProfileImageFile_ThrowsException() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", new byte[11 * 1024 * 1024]); //11MB
        Map<String, String> errors = fileUploadValidation.validateProfileImageFile(mockFile);
        Assertions.assertEquals(INVALID_PROFILE_IMAGE_SIZE, errors.get(FILE_ERROR_ATTRIBUTE));
    }

    @Test
    void ValidateProfileImageFile_MaxfileSize_ValidationSuccess() {
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", new byte[10 * 1024 * 1024]); // 10MB
        Assertions.assertDoesNotThrow(() -> fileUploadValidation.validateProfileImageFile(mockFile));
    }
}
