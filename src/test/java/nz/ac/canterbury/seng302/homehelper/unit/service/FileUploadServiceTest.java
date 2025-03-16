package nz.ac.canterbury.seng302.homehelper.unit.service;


import nz.ac.canterbury.seng302.homehelper.service.FileUploadService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import java.io.File;
import java.io.IOException;

@Import(FileUploadService.class)
public class FileUploadServiceTest {

    private FileUploadService fileUploadService;


    @Mock
    private MockMultipartFile mockFile;
    @BeforeEach
    void setUp() {
        this.mockFile= new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", "test content".getBytes());
        fileUploadService = new FileUploadService();
   }

    @Test
    void UploadFile_SuccessfulUpload() throws IOException {
        String filepath = fileUploadService.uploadFile(mockFile);

        Assertions.assertTrue(filepath.contains("testProfilePic.png"));
        File file = new File(filepath);
        Assertions.assertTrue(file.exists());
    }

    @Test
    void UploadFile_DirectoryNotExist_DirectoryCreated() throws IOException {
        String filePath = fileUploadService.uploadFile(mockFile);
        File dir = new File(filePath);
        Assertions.assertTrue(dir.exists());
        Assertions.assertTrue(filePath.contains("testProfilePic.png"));
    }
}
