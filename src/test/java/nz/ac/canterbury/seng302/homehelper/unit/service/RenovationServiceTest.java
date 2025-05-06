package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
public class RenovationServiceTest {

    @Autowired
    private RenovationService renovationService;

    @MockBean
    private RenovationRecord renovationRecord;

    @Test
    public void UpdateRecord_ValidRecord_RecordAddedToRepo() {
        renovationService.updateRenovationRecord(renovationRecord);
    }
}
