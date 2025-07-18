package nz.ac.canterbury.seng302.homehelper.unit.service;

import jakarta.persistence.EntityNotFoundException;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.repository.*;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class JobServiceTest {
    private JobRepository jobRepository;
    private RenovationService renovationService;
    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobRepository = mock(JobRepository.class);
        renovationService = mock(RenovationService.class);
        TagRepository mockTagRepo = mock(TagRepository.class);
        jobService = new JobService(jobRepository, renovationService, mockTagRepo);
    }

    @Test
    void getAllJobImagePaths_returnFormattedPaths() {
        Job job = new Job();
        List<String> images = List.of("/Users/John/Desktop/RenovationSite" +
                "/resources/static/images/jobImages/2_9275863e-a007-4d3d-b407" +
                "-dfaebf498843.png","/Users/JoHn/Desktop/RenovationSite" +
                "/resources/static/images/jobImages/2_7b95acc9-89a1-49b1-9b5a-9603cb47beff.png");
        job.setImageFilenames(images);

        when(jobRepository.findJobByJobId(1L)).thenReturn(Optional.of(job));

        List<String> formattedImagePaths = jobService.getJobImagePaths(1L);
        assertEquals(2,formattedImagePaths.size());
        assertEquals("/jobImage/2_9275863e-a007-4d3d-b407-dfaebf498843.png",
                formattedImagePaths.get(0));
        assertEquals("/jobImage/2_7b95acc9-89a1-49b1-9b5a-9603cb47beff.png",
                formattedImagePaths.get(1));

    }
    @Test
    void getAllJobImagePaths_returnEmptyList() {
        Job job = new Job();
        when(jobRepository.findJobByJobId(2L)).thenReturn(Optional.of(job));

        List<String> formattedImagePaths = jobService.getJobImagePaths(2L);
        assertEquals(0,formattedImagePaths.size());
        assertEquals(new ArrayList<>(),formattedImagePaths);

    }

    @Test
    void getAllJobImagePaths_imagePathWithDifferentTypes() {
        Job job = new Job();
        List<String> images = List.of("/Users/John/Desktop/jobImages/1_IMAGE" +
                ".png","/Users/John/Desktop/jobImages/1_IMAGE.jpeg","/Users" +
                "/John/Desktop/jobImages/1_IMAGE.jpg","/Users/John/Desktop" +
                "/jobImages/1_IMAGE.svg");
        job.setImageFilenames(images);
        when(jobRepository.findJobByJobId(3L)).thenReturn(Optional.of(job));

        List<String> formattedImagePaths = jobService.getJobImagePaths(3L);
        assertEquals(4,formattedImagePaths.size());
        assertEquals("/jobImage/1_IMAGE.png",formattedImagePaths.get(0));
        assertEquals("/jobImage/1_IMAGE.jpeg",formattedImagePaths.get(1));
        assertEquals("/jobImage/1_IMAGE.jpg",formattedImagePaths.get(2));
        assertEquals("/jobImage/1_IMAGE.svg",formattedImagePaths.get(3));
    }
    @Test
    void getJobImageFiles_ReturnsFileList_WhenJobExists() throws IOException {
        Long jobId = 1L;
        String filename1 = "jobImages/1_image1.png";
        String filename2 = "jobImages/1_image2.png";

        Job job = new Job();
        job.setImageFilenames(List.of(filename1, filename2));

        Mockito.when(jobRepository.findJobByJobId(jobId)).thenReturn(Optional.of(job));
        File image1 = File.createTempFile("image1", ".png");
        File image2 = File.createTempFile("image2", ".png");
        JobService spyService = Mockito.spy(jobService);
        Mockito.doReturn(image1).when(spyService).getJobImage(filename1);
        Mockito.doReturn(image2).when(spyService).getJobImage(filename2);
        List<File> files = spyService.getJobImageFiles(jobId);
        assertEquals(2, files.size());
        assertEquals(image1.getName(), files.get(0).getName());
        assertEquals(image2.getName(), files.get(1).getName());
        image1.delete();
        image2.delete();
    }

    @Test
    void getJobImageFiles_ThrowsException_WhenJobNotFound() {
        Long jobId = 1L;
        Mockito.when(jobRepository.findJobByJobId(jobId)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> jobService.getJobImageFiles(jobId));
    }

    @Test
    void getJobImage_ReturnFile_ExistingFile() throws IOException {
        File image1 = File.createTempFile("image1", ".png");
        Files.write(image1.toPath(),"this contnt".getBytes());
        Job job = new Job();
        job.setImageFilenames(List.of(image1.getAbsolutePath()));
        File imageFromDB = jobService.getJobImage(image1.getAbsolutePath());
        assertTrue(imageFromDB.exists());
        assertEquals(image1.getName(), imageFromDB.getName());
        image1.delete();
    }
    @Test
    void getJobImage_ReturnFile_DoesNotExistingFile(){
        String image1 = "/jobImage/image12.png";

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> jobService.getJobImage(image1));
        assertTrue(ex.getMessage().contains("Job image not found"));
    }

}
