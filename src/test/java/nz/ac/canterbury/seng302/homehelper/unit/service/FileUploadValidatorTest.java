package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.validator.FileUploadValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import static org.mockito.Mockito.when;

@Import(FileUploadValidator.class)
public class FileUploadValidatorTest {
    private FileUploadValidator fileUploadValidation;

    @Mock
    private MockMultipartFile mockFile;
    @BeforeEach
    public void setUp() {
        this.mockFile= new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", "test content".getBytes());
        fileUploadValidation = new FileUploadValidator();
    }

    @Test
    public void ValidateFile_FileEmpty_ThrowsException() {
        MultipartFile mockFile = Mockito.mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(true);
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            fileUploadValidation.validateFile(mockFile);
        });
        Assertions.assertEquals("Error: File is empty<br>Image must be of type png, jpg or svg", exception.getMessage());
    }

    @Test
    public void ValidateFile_InvalidFile_ThrowsException() {
        MultipartFile mockFile = new MockMultipartFile(
                "file", "testProfilePic.notAnImage", "image/notAnImage", "test content".getBytes());
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            fileUploadValidation.validateFile(mockFile);
        });
        Assertions.assertEquals("Error: Image must be of type png, jpg or svg",exception.getMessage());
    }

    @Test
    public void ValidateFile_ValidFile_ReturnTrue() {
        this.mockFile= new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", "test content".getBytes());
        Assertions.assertDoesNotThrow(()->fileUploadValidation.validateFile(mockFile));
    }
}
