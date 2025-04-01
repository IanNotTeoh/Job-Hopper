package nz.ac.canterbury.seng302.homehelper.integration.repository;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.service.TempUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TempUserRepositoryTest {

    // Injecting the dependencies of the following auto wired beans into this test file
    @Autowired
    private TempUserRepository tempUserRepository;

    @Autowired
    private TempUserService tempUserService;

    @MockBean
    private JavaMailSender javaMailSender;

    @Test
    public void FindByUniqueCode_ValidUniqueCode_ReturnsCorrectTempUser() {
        TempUser user = new TempUser("Alice", "Doe", "alice@example.com", "password123");
        Integer uniqueCode = tempUserService.createUniqueSignupCode();
        user.setUniqueCode(uniqueCode);
        tempUserRepository.save(user);
        Optional<TempUser> foundUser = tempUserRepository.findByUniqueCode(uniqueCode);
        assertTrue(foundUser.isPresent());
        assertEquals("Alice", foundUser.get().getFirstName());
        assertEquals(uniqueCode, foundUser.get().getUniqueCode());
    }

    @Test
    public void ClearUniqueCode_UserWithUniqueCode_TempUserIsDeleted() {
        TempUser user = new TempUser("Bob","Doe", "bob@example.com",
                "SecurePassword123");
        Integer uniqueCode = tempUserService.createUniqueSignupCode();
        user.setUniqueCode(uniqueCode);
        user = tempUserRepository.save(user);
        tempUserRepository.deleteTempUserByUniqueCode(user.getUniqueCode());
        Optional<TempUser> updatedUser = tempUserRepository.findByEmail(user.getEmail());
        assertFalse(updatedUser.isPresent());
    }
}
