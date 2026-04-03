package net.engineeringdigest.journalApp.service;

import lombok.extern.slf4j.Slf4j;
import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Service
@Component
@Slf4j
public class JournalEntryService {

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private UserService userService;

    private static final Logger logger= LoggerFactory.getLogger(JournalEntryService.class);

    // SAVE ENTRY WITH USER
    @Transactional
    public void saveEntry(JournalEntry entry, String userName) {

        try{
            User user = userService.findByUserName(userName);

            if (user == null) return;

            entry.setDate(LocalDateTime.now());

            JournalEntry saved = journalEntryRepository.save(entry);

            if(user.getJournalEntries() == null){
                user.setJournalEntries(new ArrayList<>());
            }

            user.getJournalEntries().add(saved);

            userService.saveUser(user);

        }catch(Exception e){
             logger.info("hahahahhaha");
             throw new RuntimeException("An error occured while saving the entry0",e);
        }
    }

    // SAVE ENTRY (simple)
    public void saveEntry(JournalEntry journalEntry){
        journalEntryRepository.save(journalEntry);
    }

    // GET ALL
    public List<JournalEntry> getAll() {
        return journalEntryRepository.findAll();
    }

    // GET BY ID
    public JournalEntry getById(ObjectId id) {
        return journalEntryRepository.findById(id).orElse(null);
    }

    // DELETE
    @Transactional
    public boolean deleteById(ObjectId id, String userName) {
        boolean removed=false;
        try {
            User user = userService.findByUserName(userName);

            if (user != null) {
                if (user.getJournalEntries() != null) {   // ✅ small safety fix
                     removed = user.getJournalEntries().removeIf(x -> x.getId().equals(id));
                    if (removed) {
                        userService.saveUser(user);
                        journalEntryRepository.deleteById(id);
                    }
//                    return removed;
                }
//            userService.saveUser(user);
            }
        }catch (Exception e){
            log.error("error",e);
            throw new RuntimeException(" an Error occured while deleting the entry");
        }
        return removed;


    }

    // FIND BY ID
    public Optional<JournalEntry> findById(ObjectId id) {
        return journalEntryRepository.findById(id);
    }

    // ✅ ONLY COMPLETED METHOD (no structure change)
    public List<JournalEntry> findByUserName(String userName){
        User user = userService.findByUserName(userName);

        if(user != null && user.getJournalEntries() != null){
            return user.getJournalEntries();
        }

        return new ArrayList<>();
    }
}