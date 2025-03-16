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

    @Value("${upload.path}")
    private String uploadPath;

    @Mock
    private MockMultipartFile mockFile;
    @BeforeEach
    void setUp() {
        this.mockFile= new MockMultipartFile(
                "file", "testProfilePic.png", "image/png", "test content".getBytes());
        this.uploadPath = "tmp/uploads/";
        fileUploadService = new FileUploadService();
        fileUploadService.setUploadPath(uploadPath);
   }

    @Test
    void UploadFile_SuccessfulUpload() throws IOException {
        Assertions.assertNotNull(uploadPath, "Upload path should be injected");
        String filepath = fileUploadService.uploadFile(mockFile);

        Assertions.assertTrue(filepath.contains("testProfilePic.png"));
        File file = new File(filepath);
        Assertions.assertTrue(file.exists());
    }

    @Test
    void UploadFile_UploadPathNull_FailedUpload(){
        fileUploadService.setUploadPath(null);
        IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () ->
                fileUploadService.uploadFile(mockFile));
        Assertions.assertTrue(exception.getMessage().contains("Upload path is empty"));
    }

    @Test
    void UploadFile_UploadPathEmpty_FailedUpload(){
        fileUploadService.setUploadPath("");
        IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () ->
                fileUploadService.uploadFile(mockFile));
        Assertions.assertTrue(exception.getMessage().contains("Upload path is empty"));
    }

    @Test
    void UploadFile_DirectoryNotExist_DirectoryCreated() throws IOException {
        fileUploadService.setUploadPath("/tmp/nonExistentDirectory/");
        String filePath = fileUploadService.uploadFile(mockFile);
        File dir = new File(filePath);
        Assertions.assertTrue(dir.exists());
        Assertions.assertTrue(filePath.contains("testProfilePic.png"));
    }
}
