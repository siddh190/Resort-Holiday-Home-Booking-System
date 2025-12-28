package com.examly.springapp.controller;

import com.examly.springapp.model.RoomCategory;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/room-categories")
public class RoomCategoryController {

    private final List<RoomCategory> categories = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong(1);

    // CREATE
    @PostMapping
    public ResponseEntity<?> addRoomCategory(@RequestBody(required = false) RoomCategory category) {
        if (category == null || category.getCategoryName() == null) {
            return ResponseEntity.badRequest().build();
        }
        category.setId(counter.getAndIncrement());
        categories.add(category);
        
        // Notify RoomController about the new category
        RoomController.addCategory(category);
        
        return new ResponseEntity<>(category, HttpStatus.CREATED);
    }


    // GET ALL
    @GetMapping
    public ResponseEntity<?> getAllRoomCategories() {
        if (categories.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(categories);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getRoomCategoryById(@PathVariable Long id) {
        for (RoomCategory c : categories) {
            if (c.getId().equals(id)) {
                return ResponseEntity.ok(c);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Room category not found");
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRoomCategory(
            @PathVariable Long id,
            @RequestBody RoomCategory updated) {

        for (RoomCategory c : categories) {
            if (c.getId().equals(id)) {
                c.setCategoryName(updated.getCategoryName());
                
                // Notify RoomController about the category update
                RoomController.updateCategory(id, updated);
                
                return ResponseEntity.ok(c);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Room category not found");
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRoomCategory(@PathVariable Long id) {
        Iterator<RoomCategory> iterator = categories.iterator();
        while (iterator.hasNext()) {
            RoomCategory c = iterator.next();
            if (c.getId().equals(id)) {
                iterator.remove();
                return ResponseEntity.ok().build();
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Room category not found");
    }

    // PAGINATION
    @GetMapping("/page/{page}/{size}")
    public ResponseEntity<Page<RoomCategory>> getRoomCategoriesPage(
            @PathVariable int page,
            @PathVariable int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        int start = Math.min((int) pageable.getOffset(), categories.size());
        int end = Math.min(start + pageable.getPageSize(), categories.size());

        Page<RoomCategory> pageResult =
                new PageImpl<>(categories.subList(start, end), pageable, categories.size());

        return ResponseEntity.ok(pageResult);
    }
}