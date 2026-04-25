package com.example.historicallearning.controller;

import com.example.historicallearning.model.Literature;
import com.example.historicallearning.model.User;
import com.example.historicallearning.service.LiteratureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/literature")
public class LiteratureController {

    @Autowired
    private LiteratureService literatureService;

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<Literature> createLiterature(Literature literature, @RequestParam(required = false) MultipartFile file) throws Exception {
        Literature createdLiterature = literatureService.createLiterature(literature, file);
        return new ResponseEntity<>(createdLiterature, HttpStatus.CREATED);
    }

    @PostMapping(consumes = {"application/json"})
    public ResponseEntity<Literature> createLiteratureJson(@RequestBody Literature literature) throws Exception {
        // 设置默认的上传者ID为1
        User uploader = new User();
        uploader.setId(1L);
        literature.setUploader(uploader);
        
        Literature createdLiterature = literatureService.createLiterature(literature, null);
        return new ResponseEntity<>(createdLiterature, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Literature>> getAllLiterature() {
        List<Literature> literatureList = literatureService.getAllLiteratures();
        return new ResponseEntity<>(literatureList, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Literature>> searchLiterature(@RequestParam String keyword) {
        List<Literature> literatureList = literatureService.searchLiteratures(keyword);
        return new ResponseEntity<>(literatureList, HttpStatus.OK);
    }

    @GetMapping("/period/{period}")
    public ResponseEntity<List<Literature>> getLiteratureByPeriod(@PathVariable String period) {
        List<Literature> literatureList = literatureService.getLiteraturesByPeriod(period);
        return new ResponseEntity<>(literatureList, HttpStatus.OK);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Literature>> getLiteratureByCategory(@PathVariable String category) {
        List<Literature> literatureList = literatureService.getLiteraturesByCategory(category);
        return new ResponseEntity<>(literatureList, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Literature> getLiteratureById(@PathVariable Long id) {
        Optional<Literature> literature = literatureService.getLiteratureById(id);
        return literature.map(ResponseEntity::ok).orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<Literature> updateLiterature(@PathVariable Long id, Literature literature, @RequestParam(required = false) MultipartFile file) throws Exception {
        Optional<Literature> existingLiterature = literatureService.findLiteratureById(id);
        if (existingLiterature.isPresent()) {
            literature.setId(id);
            literature.setViews(existingLiterature.get().getViews());
            literature.setUploader(existingLiterature.get().getUploader());
            Literature updatedLiterature = literatureService.updateLiterature(literature, file);
            return new ResponseEntity<>(updatedLiterature, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(value = "/{id}", consumes = {"application/json"})
    public ResponseEntity<Literature> updateLiteratureJson(@PathVariable Long id, @RequestBody Literature literature) throws Exception {
        Optional<Literature> existingLiterature = literatureService.findLiteratureById(id);
        if (existingLiterature.isPresent()) {
            literature.setId(id);
            literature.setViews(existingLiterature.get().getViews());
            literature.setUploader(existingLiterature.get().getUploader());
            Literature updatedLiterature = literatureService.updateLiterature(literature, null);
            return new ResponseEntity<>(updatedLiterature, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLiterature(@PathVariable Long id) {
        Optional<Literature> literature = literatureService.findLiteratureById(id);
        if (literature.isPresent()) {
            literatureService.deleteLiterature(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
