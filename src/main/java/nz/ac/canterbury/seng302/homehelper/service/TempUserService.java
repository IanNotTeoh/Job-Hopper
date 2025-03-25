package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.TempUser;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.TempUserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class TempUserService {


    private final PasswordEncoder passwordEncoder;
    private final TempUserRepository tempUserRepository;
    private final UserRepository userRepository;


    @Autowired
    public TempUserService(TempUserRepository tempUserRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.tempUserRepository = tempUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public TempUser getTempUserByEmail(String email) {
        Optional<TempUser> tempUser = tempUserRepository.findByEmail(email);
        return tempUser.isPresent() ? tempUser.get() : null;
    }

    /**
     * This makes hte token of theuser with matching uid to be null
     * this function should only be use when the user has been confirm in the
     * singupCdoeController
     *
     * @param uuid uniqueCode the unique verification code linked to the user
     */
    public void deleteTempUserByUUID(UUID uuid) {
        TempUser tempUser = getUserByUniqueCode(uuid);
        UserProfile user = new UserProfile(tempUser.getFirstName(), tempUser.getLastName(), tempUser.getEmail(), tempUser.getPassword(), tempUser.getCreatedTimestamp());
        user.grantAuthority("ROLE_USER");
        this.tempUserRepository.deleteTempUserByUUID(uuid);
        this.userRepository.save(user);
    }

    /**
     * Retrieves a user associated with the given unique code.
     * This code is generated and stored when the user registers,
     * and is sent to the user via email for verification purposes.
     *
     * @param uniqueCode uniqueCode the unique verification code linked to the user
     * @return an  containing the user if found, otherwise empty
     */
    public TempUser getUserByUniqueCode(UUID uniqueCode) {
        Optional<TempUser> tempUser = this.tempUserRepository.findByUniqueCode(uniqueCode);
        return tempUser.orElse(null);
    }


    /**
     * Adds a user to persistence, hashes and set the password and set the date of creation
     *
     * @param user object to persist
     * @return the saved user object
     */
    public TempUser addTempUser(TempUser user) throws IllegalArgumentException {
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        UUID uuid = UUID.randomUUID();
        user.setUniqueCode(uuid);
        user.setPassword(hashedPassword);
        user.setCreatedTimestamp(LocalDateTime.now().toLocalDate());
        return tempUserRepository.save(user);
    }
}
