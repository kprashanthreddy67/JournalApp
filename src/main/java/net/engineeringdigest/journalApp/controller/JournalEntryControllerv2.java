package net.engineeringdigest.journalApp.controller;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.service.JournalEntryService;
import net.engineeringdigest.journalApp.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/journal")
public class JournalEntryControllerv2 {

    @Autowired
    private JournalEntryService journalEntryService;

    @Autowired
    private UserService userService;

    // ✅ GET ALL
//    @GetMapping
//    public List<JournalEntry> getAll(){
//        return journalEntryService.getAll();
//    }

    // ✅ GET BY USERNAME
    @GetMapping
    public ResponseEntity<List<JournalEntry>> getAllJournalEntriesOfUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User user = userService.findByUserName(userName);

        if(user == null){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        List<JournalEntry> all = user.getJournalEntries();

        if(all != null && !all.isEmpty()){
            return new ResponseEntity<>(all, HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // ✅ CREATE ENTRY
    @PostMapping
    public ResponseEntity<JournalEntry> createEntry(@RequestBody JournalEntry myEntry
                                                    ){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            User user = userService.findByUserName(userName);

            if(user == null){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            journalEntryService.saveEntry(myEntry, userName);

            return new ResponseEntity<>(myEntry, HttpStatus.CREATED);

        } catch (Exception e){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    // ✅ GET BY ID
    @GetMapping("/id/{myId}")
    public ResponseEntity<JournalEntry> getJournalEntryById(@PathVariable ObjectId myId){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
         User user=userService.findByUserName(userName);
        List<JournalEntry> collect= user.getJournalEntries().stream().filter(x ->x.getId().equals(myId)).collect(Collectors.toList());
        if(!collect .isEmpty()){
            Optional<JournalEntry> journalEntry=journalEntryService.findById(myId);
            if(journalEntry.isPresent()){
                return new ResponseEntity<>(journalEntry.get(),HttpStatus.OK);
            }
        }
//        Optional<JournalEntry> journalEntry = journalEntryService.findById(myId);
         return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//        return journalEntry
//                .map(entry -> new ResponseEntity<>(entry, HttpStatus.OK))
//                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // ✅ DELETE
    @DeleteMapping("/id/{myId}")
    public ResponseEntity<Void> deleteJournalEntryById(@PathVariable ObjectId myId
                                                       ){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        boolean removed=journalEntryService.deleteById(myId, userName);
        if(removed){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }else {

            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // ✅ PUT (UPDATE) — SAME AS VIDEO STYLE
    @PutMapping("/id/{myId}")
    public ResponseEntity<?> updateJournalById(
            @PathVariable ObjectId myId,
            @RequestBody JournalEntry newEntry

    ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
//        String userName = authentication.getName();
        User user=userService.findByUserName(userName);
        List<JournalEntry> collect= user.getJournalEntries().stream().filter(x ->x.getId().equals(myId)).collect(Collectors.toList());
        if(!collect .isEmpty()){
            Optional<JournalEntry> journalEntry=journalEntryService.findById(myId);
            if(journalEntry.isPresent()){
                JournalEntry old=journalEntry.get();
                old.setTitle(
                        newEntry.getTitle() != null && !newEntry.getTitle().equals("")
                                ? newEntry.getTitle()
                                : old.getTitle()
                );

                old.setContent(
                        newEntry.getContent() != null && !newEntry.getContent().equals("")
                                ? newEntry.getContent()
                                : old.getContent()
                );

                old.setDate(java.time.LocalDateTime.now());

                journalEntryService.saveEntry(old);

                return new ResponseEntity<>(old, HttpStatus.OK);
            }
        }





        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}