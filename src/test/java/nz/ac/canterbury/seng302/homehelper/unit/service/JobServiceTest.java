package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.repository.*;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        jobService = new JobService(jobRepository, renovationService);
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
    }
