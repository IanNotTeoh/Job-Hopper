package nz.ac.canterbury.seng302.homehelper.integration.repository;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RenovationRepositoryIntegrationTest {

    @Autowired
    private RenovationRepository renovationRepository;
    @Autowired
    private RenovationService renovationService;
    @MockBean
    private JavaMailSender javaMailSender;
    @Autowired
    private UserRepository userRepository;

    private UserProfile validUser;
    private RenovationRecord renovationRecord1;
    private RenovationRecord renovationRecord2;

    @BeforeEach
    void setup() {
        validUser = new UserProfile("Greyrat", "Lucy", "lucygreyrat@gmail.com", "Password123!", BigDecimal.valueOf(50));
        validUser = userRepository.save(validUser);
        renovationRecord1 = new RenovationRecord("Kitchen Upgrade", "New cabinets", validUser);
        renovationRecord2 = new RenovationRecord("Bathroom Renovation", "Replaced sink", validUser);
        renovationRecord1.setPublicity(true);
        renovationRecord2.setPublicity(true);
        renovationRepository.save(renovationRecord1);
        renovationRepository.save(renovationRecord2);
    }

    @Test
    @Transactional
    void FindById_RenovationRecordExists_RecordFound() {
        Optional<RenovationRecord> foundRecord = renovationRepository.findById(renovationRecord1.getRenovationId());
        assertTrue(foundRecord.isPresent(), "Record should be found by ID");
        assertEquals(renovationRecord1.getName(), foundRecord.get().getName(), "Record name should match");
    }

    @Test
    @Transactional
    void FindAll_RenovationRecordsExist_TwoRecordsReturned() {
        List<RenovationRecord> allRecords = renovationRepository.findAll();
        assertEquals(2, allRecords.size(), "There should be two renovation records");
    }

    @Test
    @Transactional
    void FindAllRecordByUser_UserHasRenovationRecords_TwoRecordsReturned() {
        Optional<List<RenovationRecord>> userRecords = renovationRepository.findAllRecordByUser(validUser.getUid());
        assertTrue(userRecords.isPresent(), "Records for the user should be found");
        assertEquals(2, userRecords.get().size(), "User should have two renovation records");
    }

    @Test
    @Transactional
    void FindRecordByNameAndUid_RecordExistsByNameAndUid_RecordFound() {
        Optional<RenovationRecord> foundRecord = renovationRepository.findRecordByNameAndUid("Kitchen Upgrade", validUser.getUid());
        assertTrue(foundRecord.isPresent(), "Record should be found by name and user ID");
        assertEquals(renovationRecord1.getName(), foundRecord.get().getName(), "Record name should match");
    }

    @Test
    void CompareString_SimilarString_SimilarRecordNamesOutput() {
        Page<RenovationRecord> similarRecords = renovationService.getSimilarRecordNames("Kit", 0, 6, 2);
        List<RenovationRecord> content = similarRecords.getContent();
        assertEquals(content.get(0).getName(), renovationRecord1.getName());
    }

    @Test
    void CompareString_SimilarString_SimilarDescriptionNamesOutput() {
        Page<RenovationRecord> similarRecords = renovationService.getSimilarRecordNames("ink", 0, 6, 2);
        List<RenovationRecord> content = similarRecords.getContent();
        assertEquals(content.get(0).getName(), renovationRecord2.getName());
    }
}