package com.example.historicallearning.controller;

import com.example.historicallearning.model.MediaResource;
import com.example.historicallearning.model.User;
import com.example.historicallearning.service.MediaResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/media")
public class MediaController {

    @Autowired
    private MediaResourceService mediaResourceService;

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<MediaResource> createMediaResource(MediaResource mediaResource, 
                                                             @RequestParam(required = false) MultipartFile file, 
                                                             @RequestParam(required = false) MultipartFile cover) throws Exception {
        MediaResource createdMedia = mediaResourceService.createMediaResource(mediaResource, file, cover);
        return new ResponseEntity<>(createdMedia, HttpStatus.CREATED);
    }

    @PostMapping(consumes = {"application/json"})
    public ResponseEntity<MediaResource> createMediaResourceJson(@RequestBody MediaResource mediaResource) throws Exception {
        User uploader = new User();
        uploader.setId(1L);
        mediaResource.setUploader(uploader);
        
        MediaResource createdMedia = mediaResourceService.createMediaResource(mediaResource, null, null);
        return new ResponseEntity<>(createdMedia, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<MediaResource>> getAllMediaResources() {
        List<MediaResource> mediaList = mediaResourceService.getAllMediaResources();
        return new ResponseEntity<>(mediaList, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<MediaResource>> searchMediaResources(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type) {
        List<MediaResource> mediaList;
        if (keyword != null && !keyword.trim().isEmpty()) {
            mediaList = mediaResourceService.searchByKeyword(keyword);
            if (type != null && !type.trim().isEmpty()) {
                mediaList = mediaList.stream()
                        .filter(m -> m.getMediaType() != null && m.getMediaType().equalsIgnoreCase(type))
                        .collect(java.util.stream.Collectors.toList());
            }
        } else if (type != null && !type.trim().isEmpty()) {
            mediaList = mediaResourceService.getMediaResourcesByType(type);
        } else {
            mediaList = mediaResourceService.getAllMediaResources();
        }
        return new ResponseEntity<>(mediaList, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MediaResource> getMediaResourceById(@PathVariable Long id) {
        Optional<MediaResource> mediaResource = mediaResourceService.getMediaResourceById(id);
        return mediaResource.map(ResponseEntity::ok).orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<MediaResource> updateMediaResource(@PathVariable Long id, 
                                                             MediaResource mediaResource, 
                                                             @RequestParam(required = false) MultipartFile file, 
                                                             @RequestParam(required = false) MultipartFile cover) throws Exception {
        Optional<MediaResource> existingMedia = mediaResourceService.getMediaResourceById(id);
        if (existingMedia.isPresent()) {
            mediaResource.setId(id);
            MediaResource updatedMedia = mediaResourceService.updateMediaResource(mediaResource, file, cover);
            return new ResponseEntity<>(updatedMedia, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(value = "/{id}", consumes = {"application/json"})
    public ResponseEntity<MediaResource> updateMediaResourceJson(@PathVariable Long id, @RequestBody MediaResource mediaResource) throws Exception {
        Optional<MediaResource> existingMedia = mediaResourceService.getMediaResourceById(id);
        if (existingMedia.isPresent()) {
            mediaResource.setId(id);
            // 保持原有的上传者信息
            mediaResource.setUploader(existingMedia.get().getUploader());
            MediaResource updatedMedia = mediaResourceService.updateMediaResource(mediaResource, null, null);
            return new ResponseEntity<>(updatedMedia, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMediaResource(@PathVariable Long id) {
        Optional<MediaResource> mediaResource = mediaResourceService.getMediaResourceById(id);
        if (mediaResource.isPresent()) {
            mediaResourceService.deleteMediaResource(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<MediaResource>> getMediaResourcesByType(@PathVariable String type) {
        List<MediaResource> mediaList = mediaResourceService.getMediaResourcesByType(type);
        return new ResponseEntity<>(mediaList, HttpStatus.OK);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<MediaResource>> getMediaResourcesByCategory(@PathVariable String category) {
        List<MediaResource> mediaList = mediaResourceService.getMediaResourcesByCategory(category);
        return new ResponseEntity<>(mediaList, HttpStatus.OK);
    }

    @GetMapping("/period/{period}")
    public ResponseEntity<List<MediaResource>> getMediaResourcesByPeriod(@PathVariable String period) {
        List<MediaResource> mediaList = mediaResourceService.getMediaResourcesByPeriod(period);
        return new ResponseEntity<>(mediaList, HttpStatus.OK);
    }
}