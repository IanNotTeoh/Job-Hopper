package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LoginService {

    private final UserRepository userRepository;

    @Autowired
    public LoginService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<UserProfile> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

//    public List<UserProfile> getLogin(String email){
//        if (email == null || email.trim().isEmpty()) {
//            return userRepository.findAll();
//        }
//        return userRepository.findByNameContainingIgnoreCase(email);
//
//    }

}

