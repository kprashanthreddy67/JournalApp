package net.engineeringdigest.journalApp.service;

import lombok.extern.slf4j.Slf4j;
import net.engineeringdigest.journalApp.repository.UserRepository;
import net.engineeringdigest.journalApp.entity.User;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Component
@Slf4j
public class UserService {

    @Autowired
    private UserRepository userRepository;

//    private static final Logger logger= LoggerFactory.getLogger(UserService.class);

    private static final PasswordEncoder passwordEncoder =new BCryptPasswordEncoder();
    // SAVE ENTRY
    public boolean saveNewUser(User user){
//        journalEntry.setDate(LocalDateTime.now());
        try{
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setRoles(Arrays.asList("USER"));
            userRepository.save(user);
            return true;
        }catch(Exception e){
            log.debug("hahahahhaha");
            log.warn("hahahahhaha");
            log.info("hahahahhaha");
              log.error("error occured for {} :",user.getUserName(),e);
            log.trace("hahahahhaha");


            return false;
        }

    }
    public void saveAdmin(User user){
//        journalEntry.setDate(LocalDateTime.now());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(Arrays.asList("USER","ADMIN"));
        userRepository.save(user);
    }
    public void saveUser(User user){
//        journalEntry.setDate(LocalDateTime.now());
        userRepository.save(user);
    }

    // GET ALL ENTRIES
    public List<User> getAll(){
        return userRepository.findAll();
    }

    // GET ENTRY BY ID
//    public JournalEntry getById(ObjectId id){
//        return userRepository.findById(id).orElse(null);
//    }

    // DELETE ENTRY
    public void deleteById(ObjectId id){
        userRepository.deleteById(id);
    }

    // FIND ENTRY (USED IN UPDATE)
    public Optional<User> findById(ObjectId id){
        return userRepository.findById(id);
    }

    public User findByUserName(String userName){
        return userRepository.findByUserName(userName);
    }
}