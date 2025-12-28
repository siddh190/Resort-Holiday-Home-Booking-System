package com.examly.springapp.controller;

import com.examly.springapp.model.Guest;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/guests")
public class GuestController {

    private final List<Guest> guests = new ArrayList<>();
    private long idCounter = 1;

    @PostMapping
    public ResponseEntity<Guest> addGuest(@RequestBody Guest guest) {
        guest.setGuestId(idCounter++);
        guests.add(guest);
        return new ResponseEntity<>(guest, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Guest>> getAllGuests() {
        return new ResponseEntity<>(guests, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Guest> getGuestById(@PathVariable Long id) {
        for (Guest g : guests) {
            if (g.getGuestId().equals(id)) {
                return new ResponseEntity<>(g, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Guest> updateGuest(@PathVariable Long id, @RequestBody Guest updated) {
        for (Guest g : guests) {
            if (g.getGuestId().equals(id)) {
                g.setName(updated.getName());
                g.setPhone(updated.getPhone());
                g.setEmail(updated.getEmail());
                return new ResponseEntity<>(g, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/phone/{phone}")
    public ResponseEntity<?> getGuestsByPhone(@PathVariable String phone) {
        List<Guest> result = new ArrayList<>();
        for (Guest g : guests) {
            if (g.getPhone().equals(phone)) {
                result.add(g);
            }
        }
        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body("No guest found with phone: " + phone);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<List<Guest>> getGuestsByEmail(@PathVariable String email) {
        List<Guest> result = new ArrayList<>();
        for (Guest g : guests) {
            if (g.getEmail().equals(email)) {
                result.add(g);
            }
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}

