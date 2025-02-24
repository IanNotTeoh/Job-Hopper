package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.LoginInfo;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoginService {

    private final UserRepository userRepository;

    @Autowired
    public LoginService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<LoginInfo> getLogin(String email){
        if (email == null || email.trim().isEmpty()) {
            return userRepository.findAll();
        }
        return userRepository.findByNameContainingIgnoreCase(email);

    }

}
