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
        Assertions.assertEquals("File is empty<br>Image must be of type png, jpg or svg", exception.getMessage());
    }

    @Test
    public void ValidateFile_InvalidTypeFile_ThrowsException() {
        MultipartFile mockFile = new MockMultipartFile(
                "file", "testProfilePic.notAnImage", "image/notAnImage", "test content".getBytes());
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            fileUploadValidation.validateFile(mockFile);
        });
        Assertions.assertEquals("Image must be of type png, jpg or svg",exception.getMessage());
    }

    @Test
    public void ValidateFile_InvalidType2File_ThrowsException() {
        MultipartFile mockFile = new MockMultipartFile(
                "file", "testProfilePic", "File", "test content".getBytes());
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            fileUploadValidation.validateFile(mockFile);
        });
        Assertions.assertEquals("Image must be of type png, jpg or svg",exception.getMessage());
    }

    @Test
    public void ValidateFile_ValidFile_ValidationSuccess() {
        this.mockFile= new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", "test content".getBytes());
        Assertions.assertDoesNotThrow(()->fileUploadValidation.validateFile(mockFile));
    }

    @Test
    public void ValidateFile_TooLargeFile_ThrowsException() {
        this.mockFile= new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", new byte[11*1024*1024]); //11MB
        Exception exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            fileUploadValidation.validateFile(mockFile);
        });
        Assertions.assertEquals("Image must be less than 10MB", exception.getMessage());
    }

    @Test
    public void ValidateFile_MaxfileSize_ValidationSuccess() {
        this.mockFile= new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", new byte[10*1024*1024]); // 10MB
        Assertions.assertDoesNotThrow(()->fileUploadValidation.validateFile(mockFile));
    }


}
