package nz.ac.canterbury.seng302.homehelper.record;

import nz.ac.canterbury.seng302.homehelper.entity.JobPosting;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;

import java.time.LocalDateTime;

public record NotificationDTO(
        Long notifId,
        JobPosting jobPostingId,
        String message,
        LocalDateTime timestamp,
        UserProfile recipient
) { }
