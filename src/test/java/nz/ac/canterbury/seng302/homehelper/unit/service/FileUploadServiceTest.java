package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.service.FileUploadService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

@Import(FileUploadService.class)
class FileUploadServiceTest {

    private final Long MOCK_USER_ID = 1L;
    AutoCloseable closeable;
    private FileUploadService fileUploadService;
    @Mock
    private MockMultipartFile mockFile;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        closeable = MockitoAnnotations.openMocks(this);
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", "test content".getBytes());
        fileUploadService = new FileUploadService();

        injectValue(fileUploadService, "imagePathDirectory");
        injectValue(fileUploadService, "profileImagePathDirectory");
    }

    /**
     * This class is to inject the Spring @Value since this test isn't a SpringBootTest and hence can't fetch the
     * values from the Spring application.properties
     *
     * @param target    target class whose fields we are injecting into
     * @param fieldName name of the field
     * @throws NoSuchFieldException if no such field exists, exception is thrown
     */
    private void injectValue(Object target, String fieldName) throws NoSuchFieldException, IllegalAccessException {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, "");
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void UploadFile_ValidFile_SuccessfulUpload() throws IOException {
        String fileName = "testFile.png";
        mockFile = new MockMultipartFile("file", fileName, "image/png", "test content".getBytes());
        String filepath = fileUploadService.uploadProfileImage(mockFile, MOCK_USER_ID);
        File uploadedFile = new File(filepath);
        Assertions.assertTrue(uploadedFile.exists());
        boolean testImageDeleted = uploadedFile.delete();
        Assertions.assertTrue(testImageDeleted);
    }

    @Test
    void UploadFile_DirectoryNotExist_DirectoryCreated() throws IOException {
        String filePath = fileUploadService.uploadProfileImage(mockFile, MOCK_USER_ID);
        File dir = new File(filePath);
        Assertions.assertTrue(dir.exists());
        Assertions.assertTrue(filePath.contains("user_1.png"));
    }
}
