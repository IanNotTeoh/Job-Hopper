package nz.ac.canterbury.seng302.homehelper.integration.repository;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TempUserRepositoryTest {

    // Injecting the dependencies of the following auto wired beans into this test file
    @Autowired
    private TempUserRepository tempUserRepository;

    @MockBean
    private JavaMailSender javaMailSender;

    @Test
    public void FindByUniqueCode_ValidUUID_ReturnsCorrectTempUser() {
        TempUser user = new TempUser("Alice", "Doe", "alice@example.com", "password123");
        UUID uniqueCode = UUID.randomUUID();
        user.setUniqueCode(uniqueCode);
        tempUserRepository.save(user);
        Optional<TempUser> foundUser = tempUserRepository.findByUniqueCode(uniqueCode);
        assertTrue(foundUser.isPresent());
        assertEquals("Alice", foundUser.get().getFirstName());
        assertEquals(uniqueCode, foundUser.get().getUniqueCode());
    }

    @Test
    public void ClearUniqueCode_UserWithUUID_TempUserIsDeleted() {
        TempUser user = new TempUser("Bob","Doe", "bob@example.com",
                "SecurePassword123");
        UUID uniqueCode = UUID.randomUUID();
        user.setUniqueCode(uniqueCode);
        user = tempUserRepository.save(user);
        tempUserRepository.deleteTempUserByUUID(user.getUniqueCode());
        Optional<TempUser> updatedUser = tempUserRepository.findByEmail(user.getEmail());
        assertFalse(updatedUser.isPresent());
    }
}
