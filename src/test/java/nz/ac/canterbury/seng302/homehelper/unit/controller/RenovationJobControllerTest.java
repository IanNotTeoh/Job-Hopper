package nz.ac.canterbury.seng302.homehelper.unit.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationJobController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.FileUploadService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validator.FileUploadValidator;
import nz.ac.canterbury.seng302.homehelper.validator.RenovationValidator;
import nz.ac.canterbury.seng302.homehelper.validator.SessionValidator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(RenovationJobController.class)
public class RenovationJobControllerTest {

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
    private FileUploadService fileUploadService;
    @MockBean
    private FileUploadValidator fileUploadValidator;


    @Test
    void transformJsonStringToListOfString_validJson_returnsList() throws Exception {
        String json = "[\"/jobImage/1.png\", \"/jobImage/2.png\"]";
        Method method = RenovationJobController.class.getDeclaredMethod("transformJsonStringToListOfString", String.class);
        method.setAccessible(true);

        List<String> result = (List<String>) method.invoke(renovationJobController, json);
        assertEquals(List.of("/jobImage/1.png", "/jobImage/2.png"), result);
    }

    @Test
    void transformJsonStringToListOfString_emptyJson_returnsEmptyList() throws Exception {
        String json = "[]";
        Method method = RenovationJobController.class.getDeclaredMethod("transformJsonStringToListOfString", String.class);
        method.setAccessible(true);

        List<String> result = (List<String>) method.invoke(renovationJobController, json);
        assertEquals(new ArrayList<>(), result);
    }

    @Test
    void transformJsonStringToListOfString_nullInput_throwsException() throws Exception {
        String json = null;
        Method method = RenovationJobController.class.getDeclaredMethod("transformJsonStringToListOfString", String.class);
        method.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class,
                () -> method.invoke(renovationJobController, json));
        assertNotNull(exception.getCause());
    }

    @Test
    void transformJsonStringToListOfString_malformedJson_throwsException() throws Exception {
        String json = "[image.png]";
        Method method = RenovationJobController.class.getDeclaredMethod("transformJsonStringToListOfString", String.class);
        method.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class,
                () -> method.invoke(renovationJobController, json));
        assertTrue(exception.getCause() instanceof JsonProcessingException);
    }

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
    void updateImages_pastImages_newImages_imagesAreUpdates() throws NoSuchMethodException, IOException, InvocationTargetException, IllegalAccessException {
        List<String> allImages= List.of("/jobImage/1.png", "/jobImage/2.png", "/jobImage/3.png");
        List<String> keptImage = List.of("/jobImage/1.png","/jobImage/3.png");
        MultipartFile mockImage = new MockMultipartFile(
                "jobImageUpload",
                "image1.png",
                "image/png",
                "Dummy image content".getBytes()
        );
        List<MultipartFile> newImages = List.of(mockImage);
        boolean areNewImages=true;


        Job job = new Job();
        job.setJobId(1L);
        job.setImageFilenames(allImages);

        when(fileUploadService.uploadJobImage(mockImage,1L)).thenReturn(
                "/jobImage/image1.png");

        Method method = RenovationJobController.class.getDeclaredMethod(
                "updateImages", List.class, List.class, Job.class, boolean.class);
        method.setAccessible(true);
        method.setAccessible(true);
        method.invoke(renovationJobController, keptImage, newImages, job, areNewImages);

        List<String> expected = List.of("/jobImage/1.png", "/jobImage/3.png", "/jobImage/image1.png");
        assertEquals(expected, job.getImageFilenames());
    }

    @Test
    void updateImages_pastImages_noNewImages_imagesAreUpdates() throws NoSuchMethodException, IOException, InvocationTargetException, IllegalAccessException {
        List<String> allImages= List.of("/jobImage/1.png", "/jobImage/2.png", "/jobImage/3.png");
        List<String> keptImage = List.of("/jobImage/1.png","/jobImage/3.png");
        List<MultipartFile> newImages = List.of();
        boolean areNewImages=false;
        Job job = new Job();
        job.setJobId(1L);
        job.setImageFilenames(allImages);

        when(fileUploadService.uploadJobImage(null,1L)).thenReturn(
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
        List<String> allImages= List.of("/jobImage/1.png", "/jobImage/2.png", "/jobImage/3.png");
        List<String> keptImage = List.of();
        MultipartFile mockImage = new MockMultipartFile(
                "jobImageUpload",
                "image1.png",
                "image/png",
                "Dummy image content".getBytes()
        );
        List<MultipartFile> newImages = List.of(mockImage);
        boolean areNewImages=true;


        Job job = new Job();
        job.setJobId(1L);
        job.setImageFilenames(allImages);

        when(fileUploadService.uploadJobImage(mockImage,1L)).thenReturn(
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
        List<String> allImages= List.of("/jobImage/1.png", "/jobImage/2.png", "/jobImage/3.png");
        List<String> keptImage = List.of();

        List<MultipartFile> newImages = List.of();
        boolean areNewImages=true;


        Job job = new Job();
        job.setJobId(1L);
        job.setImageFilenames(allImages);

        when(fileUploadService.uploadJobImage(null,1L)).thenReturn(
                "/jobImage/image1.png");

        Method method = RenovationJobController.class.getDeclaredMethod(
                "updateImages", List.class, List.class, Job.class, boolean.class);
        method.setAccessible(true);
        method.setAccessible(true);
        method.invoke(renovationJobController, keptImage, newImages, job, areNewImages);

        List<String> expected = List.of();
        assertEquals(expected, job.getImageFilenames());
    }
}
