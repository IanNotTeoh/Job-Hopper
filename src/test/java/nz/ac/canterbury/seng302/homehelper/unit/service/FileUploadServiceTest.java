package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.service.FileUploadService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;

import java.io.File;
import java.io.IOException;

@Import(FileUploadService.class)
public class FileUploadServiceTest {

    private FileUploadService fileUploadService;

    @Mock
    private MockMultipartFile mockFile;

    private AutoCloseable autoCloseable;

    @BeforeEach
    void setUp() {
        autoCloseable = MockitoAnnotations.openMocks(this);
        this.mockFile = new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", "test content".getBytes());
        fileUploadService = new FileUploadService();
    }

    @AfterEach
    void tearDown() throws Exception {
        autoCloseable.close();
    }

    @Test
    void UploadFile_ValidFile_SuccessfulUpload() throws IOException {
        String fileName = "testFile.png";
        mockFile = new MockMultipartFile("file", fileName, "image/png", "test content".getBytes());
        String filepath = fileUploadService.uploadFile(mockFile);
        File uploadedFile = new File(filepath);
        Assertions.assertTrue(uploadedFile.exists());
        uploadedFile.delete();
    }

    @Test
    void UploadFile_DirectoryNotExist_DirectoryCreated() throws IOException {
        String filePath = fileUploadService.uploadFile(mockFile);
        File dir = new File(filePath);
        Assertions.assertTrue(dir.exists());
        Assertions.assertTrue(filePath.contains("testProfilePic.png"));
    }
}
