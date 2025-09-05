package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validator.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(RenovationJobController.class)
class RenovationJobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationJobController renovationJobController;
    @MockBean
    private UserService userService;
    @MockBean
    private SessionValidator sessionValidator;
    @MockBean
    private RenovationValidator renovationValidator;
    @MockBean
    private RenovationService renovationService;
    @MockBean
    private JobService jobService;
    @MockBean
    private JobPostingService jobPostingService;
    @MockBean
    private FileUploadService fileUploadService;
    @MockBean
    private FileUploadValidator fileUploadValidator;
    @MockBean
    private LocationService locationService;
    @MockBean
    private LocationValidator locationValidator;
    @MockBean
    private NotificationService notificationService;
    @MockBean
    private JobValidator jobValidator;
    @MockBean
    private JobApplicationService jobApplicationService;
    @MockBean
    private PointsService pointsService;
    @MockBean
    private JavaMailSender javaMailSender;
    @MockBean
    private SendEmailService sendEmailService;

    @Test
    void displayEditRecord_validInputs_returnsEditJobHtml() throws Exception {
        when(sessionValidator.isUserLoggedIn(1L)).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(1L, 1L)).thenReturn(true);
        when(jobService.getOneJob(1L)).thenReturn(Optional.of(new Job()));
        when(renovationService.getOneRenovationRecord(1)).thenReturn(Optional.of(new RenovationRecord()));
        when(renovationService.getRoomsByRenovationId(any())).thenReturn(Optional.of(List.of()));
        when(renovationService.getRoomIds(any(), any())).thenReturn(List.of());

        mockMvc.perform(get("/renovation/1/job/edit/1/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("editJob.html"));
    }

    @Test
    void displayEditRecord_invalidInputs_returnsEditJobHtml() throws Exception {
        when(sessionValidator.isUserLoggedIn(1L)).thenReturn(true);
        when(sessionValidator.doesUserOwnThisRecord(1L, 1L)).thenReturn(true);
        when(jobService.getOneJob(1L)).thenReturn(Optional.empty());
        when(renovationService.getOneRenovationRecord(1)).thenReturn(Optional.of(new RenovationRecord()));
        when(renovationService.getRoomsByRenovationId(any())).thenReturn(Optional.of(List.of()));
        when(renovationService.getRoomIds(any(), any())).thenReturn(List.of());

        mockMvc.perform(get("/renovation/1/job/edit/1/1"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void updateImages_keepsSpecifiedImagesAndAddsNewImage() throws Exception {
        List<String> existingImages = List.of("/jobImage/1.png", "/jobImage/2.png", "/jobImage/3.png");
        List<String> keptFilenames = List.of("1.png", "3.png"); // Simulates what the frontend submits
        MultipartFile newImage = new MockMultipartFile(
                "jobImageUpload",
                "image1.png",
                "image/png",
                "Dummy image content".getBytes()
        );
        List<MultipartFile> newImages = List.of(newImage);
        Job job = new Job();
        job.setJobId(1L);
        job.setImageFilenames(existingImages);
        when(fileUploadService.uploadJobImage(newImage, 1L)).thenReturn("/jobImage/image1.png");
        Method method = RenovationJobController.class.getDeclaredMethod(
                "updateImages", List.class, List.class, Job.class, boolean.class);
        method.setAccessible(true);
        method.invoke(renovationJobController, keptFilenames, newImages, job, true);
        List<String> expected = List.of("/jobImage/1.png", "/jobImage/3.png", "/jobImage/image1.png");
        assertEquals(expected, job.getImageFilenames());
    }


    @Test
    void updateImages_pastImages_noNewImages_imagesAreUpdates() throws NoSuchMethodException, IOException, InvocationTargetException, IllegalAccessException {
        List<String> allImages = List.of("/jobImage/1.png", "/jobImage/2.png", "/jobImage/3.png");
        List<String> keptImage = List.of("1.png", "3.png");
        List<MultipartFile> newImages = List.of();
        boolean areNewImages = false;
        Job job = new Job();
        job.setJobId(1L);
        job.setImageFilenames(allImages);

        when(fileUploadService.uploadJobImage(null, 1L)).thenReturn(
                "/jobImage/image1.png");

        Method method = RenovationJobController.class.getDeclaredMethod(
                "updateImages", List.class, List.class, Job.class, boolean.class);
        method.setAccessible(true);
        method.setAccessible(true);
        method.invoke(renovationJobController, keptImage, newImages, job, areNewImages);

        List<String> expected = List.of("/jobImage/1.png", "/jobImage/3.png");
        assertEquals(expected, job.getImageFilenames());
    }

    @Test
    void updateImages_noPastImages_newImages_imagesAreUpdates() throws NoSuchMethodException, IOException, InvocationTargetException, IllegalAccessException {
        List<String> allImages = List.of("/jobImage/1.png", "/jobImage/2.png", "/jobImage/3.png");
        List<String> keptImage = List.of();
        MultipartFile mockImage = new MockMultipartFile(
                "jobImageUpload",
                "image1.png",
                "image/png",
                "Dummy image content".getBytes()
        );
        List<MultipartFile> newImages = List.of(mockImage);
        boolean areNewImages = true;


        Job job = new Job();
        job.setJobId(1L);
        job.setImageFilenames(allImages);

        when(fileUploadService.uploadJobImage(mockImage, 1L)).thenReturn(
                "/jobImage/image1.png");

        Method method = RenovationJobController.class.getDeclaredMethod(
                "updateImages", List.class, List.class, Job.class, boolean.class);
        method.setAccessible(true);
        method.setAccessible(true);
        method.invoke(renovationJobController, keptImage, newImages, job, areNewImages);

        List<String> expected = List.of("/jobImage/image1.png");
        assertEquals(expected, job.getImageFilenames());
    }

    @Test
    void updateImages_noPastImages_noNewImages_imagesAreUpdates() throws NoSuchMethodException, IOException, InvocationTargetException, IllegalAccessException {
        List<String> allImages = List.of("/jobImage/1.png", "/jobImage/2.png", "/jobImage/3.png");
        List<String> keptImage = List.of();

        List<MultipartFile> newImages = List.of();
        boolean areNewImages = true;
        Job job = new Job();
        job.setJobId(1L);
        job.setImageFilenames(allImages);

        when(fileUploadService.uploadJobImage(null, 1L)).thenReturn(
                "/jobImage/image1.png");

        Method method = RenovationJobController.class.getDeclaredMethod(
                "updateImages", List.class, List.class, Job.class, boolean.class);
        method.setAccessible(true);
        method.setAccessible(true);
        method.invoke(renovationJobController, keptImage, newImages, job, areNewImages);

        List<String> expected = List.of();
        assertEquals(expected, job.getImageFilenames());
    }

    @Test
    void postJobApplication_success_shouldReturnSuccessJson() throws Exception {
        when(sessionValidator.isUserLoggedIn(1L)).thenReturn(true);
        when(jobPostingService.isJobPosted(1L)).thenReturn(true);
        when(jobPostingService.getJobPostingByJobId(1L))
                .thenReturn(Optional.of(new JobPosting(new Job(), 3, BigDecimal.valueOf(2))));
        when(jobService.getOneJob(1L))
                .thenReturn(Optional.of(new Job()));
        when(jobValidator.validateApplication(anyString())).thenReturn(Collections.emptyMap());
        when(jobApplicationService.createApplication(1L, "message", 1L)).thenReturn(1L);
        mockMvc.perform(post("/job/{jobId}/application/{userId}", 1L, 1L)
                        .param("messageApplication", "message"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void postJobApplication_failUserNotLoggedIn_shouldReturnRedirectJson() throws Exception {
        when(sessionValidator.isUserLoggedIn(1L)).thenReturn(false);
        when(jobPostingService.isJobPosted(1L)).thenReturn(true);
        when(jobPostingService.getJobPostingByJobId(1L))
                .thenReturn(Optional.of(new JobPosting(new Job(), 3, BigDecimal.valueOf(2))));
        when(jobValidator.validateApplication(anyString())).thenReturn(Collections.emptyMap());
        when(jobApplicationService.createApplication(1L, "message", 1L)).thenReturn(1L);
        mockMvc.perform(post("/job/{jobId}/application/{userId}", 1L, 1L)
                        .param("messageApplication", "message"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.redirect").value("redirect:/login"));
    }

    @Test
    void postJobApplication_failJobNotPosted_shouldReturnRedirectJson() throws Exception {
        when(sessionValidator.isUserLoggedIn(1L)).thenReturn(true);
        when(jobPostingService.isJobPosted(1L)).thenReturn(false);
        mockMvc.perform(post("/job/{jobId}/application/{userId}", 1L, 1L)
                        .param("messageApplication", "message"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.redirect").value("redirect:/main"));
    }


}
