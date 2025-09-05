package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobApplication;
import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.JobApplicationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobPostingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobApplicationService;
import nz.ac.canterbury.seng302.homehelper.service.SendEmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class JobApplicationServiceTest {
    JobApplicationRepository jobApplicationRepository = mock(JobApplicationRepository.class);
    JobPostingRepository jobPostingRepository = mock(JobPostingRepository.class);
    UserRepository userRepository = mock(UserRepository.class);
    UserService userService = mock(UserService.class);
    SendEmailService sendEmailService = mock(SendEmailService.class);
    ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);


    @Test
    void createApplication_NoError_shouldReturnId() {
        UserProfile user = new UserProfile("Kat", "irish", "kir@gamil.com", "1234Test!", BigDecimal.valueOf(50));
        Job job = new Job();
        JobPosting jobPosted = new JobPosting(job, 3, BigDecimal.valueOf(2));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(jobPostingRepository.findJobPostingByJobId(1L)).thenReturn(Optional.of(jobPosted));

        ArgumentCaptor<JobApplication> appCaptor = ArgumentCaptor.forClass(JobApplication.class);
        JobApplicationService service = new JobApplicationService(
                jobApplicationRepository, jobPostingRepository, userRepository, userService, sendEmailService, events);
        Long id = service.createApplication(1L, "Hello!", 2L);
        verify(jobApplicationRepository).save(appCaptor.capture());
        verify(jobPostingRepository).save(jobPosted);
        JobApplication applicationSaved = appCaptor.getValue();
        assertEquals("Hello!", applicationSaved.getApplicationMessage());
        assertEquals(user, applicationSaved.getUser());
        assertEquals(applicationSaved.getJobApplicationId(), id);
        assertTrue(jobPosted.getJobApplications().contains(applicationSaved));
    }

    @Test
    void createApplication_userNotFound_shouldThrowException() {

        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        when(jobPostingRepository.findById(100L)).thenReturn(Optional.of(new JobPosting(new Job(), 3, BigDecimal.valueOf(2))));

        JobApplicationService service = new JobApplicationService(jobApplicationRepository, jobPostingRepository, userRepository, userService, sendEmailService, events);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createApplication(100L, "message", 1L));
        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void createApplication_jobPostingNotFound_shouldThrowException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(new UserProfile("Kat", "Irish", "kat@gmail.com", "1234Test!", BigDecimal.valueOf(50))));
        when(jobPostingRepository.findById(100L)).thenReturn(Optional.empty());

        JobApplicationService service = new JobApplicationService(
                jobApplicationRepository, jobPostingRepository, userRepository, userService, sendEmailService, events);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createApplication(100L, "message", 1L));
        assertEquals("JobPosting not found", ex.getMessage());
        verify(jobApplicationRepository, never()).save(any());
    }
}
