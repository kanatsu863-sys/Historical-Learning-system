package com.example.historicallearning.service;

import com.example.historicallearning.dao.MediaResourceRepository;
import com.example.historicallearning.model.MediaResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MediaResourceService {

    @Autowired
    private MediaResourceRepository mediaResourceRepository;

    private final String uploadDir = System.getProperty("user.dir").replace("\\", "/").replace("/backend", "") + "/uploads/";

    public MediaResource createMediaResource(MediaResource mediaResource, MultipartFile file, MultipartFile cover) throws Exception {
        // 确保上传目录存在
        ensureUploadDirExists();

        // 处理文件上传
        if (file != null && !file.isEmpty()) {
            String fileName = UUID.randomUUID().toString() + getFileExtension(file.getOriginalFilename());
            String filePath = "media/" + fileName;
            File dest = new File(uploadDir + filePath);
            dest.getParentFile().mkdirs();
            file.transferTo(dest);
            mediaResource.setFileUrl("/uploads/" + filePath);
        }

        // 处理封面图片上传
        if (cover != null && !cover.isEmpty()) {
            String coverName = UUID.randomUUID().toString() + getFileExtension(cover.getOriginalFilename());
            String coverPath = "covers/" + coverName;
            File dest = new File(uploadDir + coverPath);
            dest.getParentFile().mkdirs();
            cover.transferTo(dest);
            mediaResource.setCoverUrl("/uploads/" + coverPath);
        }

        // 保存媒体资源
        return mediaResourceRepository.save(mediaResource);
    }

    public MediaResource updateMediaResource(MediaResource mediaResource, MultipartFile file, MultipartFile cover) throws Exception {
        // 确保上传目录存在
        ensureUploadDirExists();

        // 处理文件上传
        if (file != null && !file.isEmpty()) {
            String fileName = UUID.randomUUID().toString() + getFileExtension(file.getOriginalFilename());
            String filePath = "media/" + fileName;
            File dest = new File(uploadDir + filePath);
            dest.getParentFile().mkdirs();
            file.transferTo(dest);
            mediaResource.setFileUrl("/uploads/" + filePath);
        }

        // 处理封面图片上传
        if (cover != null && !cover.isEmpty()) {
            String coverName = UUID.randomUUID().toString() + getFileExtension(cover.getOriginalFilename());
            String coverPath = "covers/" + coverName;
            File dest = new File(uploadDir + coverPath);
            dest.getParentFile().mkdirs();
            cover.transferTo(dest);
            mediaResource.setCoverUrl("/uploads/" + coverPath);
        }

        // 保存媒体资源
        return mediaResourceRepository.save(mediaResource);
    }

    public void deleteMediaResource(Long id) {
        mediaResourceRepository.deleteById(id);
    }

    public Optional<MediaResource> getMediaResourceById(Long id) {
        Optional<MediaResource> mediaResource = mediaResourceRepository.findById(id);
        mediaResource.ifPresent(media -> {
            if (media.getViews() == null) {
                media.setViews(0L);
            }
            media.setViews(media.getViews() + 1);
            mediaResourceRepository.save(media);
        });
        return mediaResource;
    }

    public Optional<MediaResource> findMediaResourceById(Long id) {
        return mediaResourceRepository.findById(id);
    }

    public List<MediaResource> getAllMediaResources() {
        return mediaResourceRepository.findAll();
    }

    public List<MediaResource> getMediaResourcesByType(String mediaType) {
        return mediaResourceRepository.findByMediaType(mediaType);
    }

    public List<MediaResource> getMediaResourcesByCategory(String category) {
        return mediaResourceRepository.findByCategory(category);
    }

    public List<MediaResource> getMediaResourcesByPeriod(String period) {
        return mediaResourceRepository.findByPeriod(period);
    }

    public List<MediaResource> searchByKeyword(String keyword) {
        return mediaResourceRepository.searchByKeyword(keyword);
    }

    private void ensureUploadDirExists() {
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    public void incrementLikeCount(Long id) {
        Optional<MediaResource> opt = mediaResourceRepository.findById(id);
        if (opt.isPresent()) {
            MediaResource media = opt.get();
            media.setLikeCount(media.getLikeCount() != null ? media.getLikeCount() + 1 : 1L);
            mediaResourceRepository.save(media);
        }
    }

    public void decrementLikeCount(Long id) {
        Optional<MediaResource> opt = mediaResourceRepository.findById(id);
        if (opt.isPresent()) {
            MediaResource media = opt.get();
            if (media.getLikeCount() != null && media.getLikeCount() > 0) {
                media.setLikeCount(media.getLikeCount() - 1);
                mediaResourceRepository.save(media);
            }
        }
    }

    public void incrementFavoriteCount(Long id) {
        Optional<MediaResource> opt = mediaResourceRepository.findById(id);
        if (opt.isPresent()) {
            MediaResource media = opt.get();
            media.setFavoriteCount(media.getFavoriteCount() != null ? media.getFavoriteCount() + 1 : 1L);
            mediaResourceRepository.save(media);
        }
    }

    public void decrementFavoriteCount(Long id) {
        Optional<MediaResource> opt = mediaResourceRepository.findById(id);
        if (opt.isPresent()) {
            MediaResource media = opt.get();
            if (media.getFavoriteCount() != null && media.getFavoriteCount() > 0) {
                media.setFavoriteCount(media.getFavoriteCount() - 1);
                mediaResourceRepository.save(media);
            }
        }
    }
}
