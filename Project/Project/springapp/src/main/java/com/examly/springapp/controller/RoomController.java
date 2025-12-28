package com.examly.springapp.controller;

import com.examly.springapp.model.Room;
import com.examly.springapp.model.RoomCategory;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final List<Room> rooms = new ArrayList<>();
    private long idCounter = 1;
    
    // Reference to categories from RoomCategoryController
    private static final List<RoomCategory> categories = new ArrayList<>();
    
    // Static method to add category (called from RoomCategoryController)
    public static void addCategory(RoomCategory category) {
        categories.add(category);
    }
    
    // Static method to update category (called from RoomCategoryController)
    public static void updateCategory(Long id, RoomCategory updated) {
        for (RoomCategory c : categories) {
            if (c.getId().equals(id)) {
                c.setCategoryName(updated.getCategoryName());
                break;
            }
        }
    }
    
    private RoomCategory findCategoryById(Long categoryId) {
        for (RoomCategory c : categories) {
            if (c.getId().equals(categoryId)) {
                return c;
            }
        }
        return null;
    }

    @PostMapping
    public ResponseEntity<Room> addRoom(@RequestBody Room room) {
        room.setRoomId(idCounter++);
        
        // If room has a category with ID, find the full category
        if (room.getRoomCategory() != null && room.getRoomCategory().getCategoryId() != null) {
            RoomCategory fullCategory = findCategoryById(room.getRoomCategory().getCategoryId());
            if (fullCategory != null) {
                room.setRoomCategory(fullCategory);
            }
        }
        
        rooms.add(room);
        return new ResponseEntity<>(room, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Room>> getAllRooms() {
        return new ResponseEntity<>(rooms, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Room> getRoomById(@PathVariable Long id) {
        for (Room r : rooms) {
            if (r.getRoomId().equals(id)) {
                return new ResponseEntity<>(r, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Room> updateRoom(@PathVariable Long id, @RequestBody Room updated) {
        for (Room r : rooms) {
            if (r.getRoomId().equals(id)) {
                r.setRoomNumber(updated.getRoomNumber());
                r.setPricePerNight(updated.getPricePerNight());
                r.setAvailable(updated.isAvailable());
                
                // Handle category update
                if (updated.getRoomCategory() != null && updated.getRoomCategory().getCategoryId() != null) {
                    RoomCategory fullCategory = findCategoryById(updated.getRoomCategory().getCategoryId());
                    if (fullCategory != null) {
                        r.setRoomCategory(fullCategory);
                    }
                }
                
                return new ResponseEntity<>(r, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/category/{categoryName}")
    public ResponseEntity<List<Room>> getRoomsByCategoryName(@PathVariable String categoryName) {
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (r.getRoomCategory() != null && 
                r.getRoomCategory().getCategoryName() != null &&
                r.getRoomCategory().getCategoryName().equals(categoryName)) {
                result.add(r);
            }
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/number/{roomNumber}")
    public ResponseEntity<?> getRoomsByNumber(@PathVariable String roomNumber) {
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (r.getRoomNumber().equals(roomNumber)) {
                result.add(r);
            }
        }
        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No room found with number: " + roomNumber);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}

