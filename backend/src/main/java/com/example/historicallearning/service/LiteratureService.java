package com.example.historicallearning.service;

import com.example.historicallearning.dao.LiteratureRepository;
import com.example.historicallearning.model.Literature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class LiteratureService {

    @Autowired
    private LiteratureRepository literatureRepository;

    public Literature createLiterature(Literature literature, MultipartFile file) throws Exception {
        if (file != null && !file.isEmpty()) {
            String fileUrl = saveFile(file);
            literature.setFileUrl(fileUrl);
        }
        
        literature.setViews(0L);
        
        return literatureRepository.save(literature);
    }

    public Literature updateLiterature(Literature literature, MultipartFile file) throws Exception {
        if (file != null && !file.isEmpty()) {
            String fileUrl = saveFile(file);
            literature.setFileUrl(fileUrl);
        }
        return literatureRepository.save(literature);
    }

    private String saveFile(MultipartFile file) throws IOException {
        String uploadDir = System.getProperty("user.dir").replace("\\", "/").replace("/backend", "") + "/uploads/literature/";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        File dest = new File(uploadDir + fileName);
        file.transferTo(dest);
        return "/uploads/literature/" + fileName;
    }

    public void deleteLiterature(Long id) {
        literatureRepository.deleteById(id);
    }

    public Optional<Literature> getLiteratureById(Long id) {
        Optional<Literature> literature = literatureRepository.findById(id);
        literature.ifPresent(lit -> {
            lit.setViews(lit.getViews() != null ? lit.getViews() + 1 : 1L);
            literatureRepository.save(lit);
        });
        return literature;
    }

    public Optional<Literature> findLiteratureById(Long id) {
        return literatureRepository.findById(id);
    }

    public List<Literature> getAllLiteratures() {
        return literatureRepository.findAll();
    }

    public List<Literature> getLiteraturesByCategory(String category) {
        return literatureRepository.findByCategory(category);
    }

    public List<Literature> getLiteraturesByPeriod(String period) {
        return literatureRepository.findByPeriod(period);
    }
    
    public List<Literature> searchLiteratures(String keyword) {
        return literatureRepository.findByTitleContaining(keyword);
    }

    public void incrementLikeCount(Long id) {
        Optional<Literature> opt = literatureRepository.findById(id);
        if (opt.isPresent()) {
            Literature lit = opt.get();
            lit.setLikeCount(lit.getLikeCount() != null ? lit.getLikeCount() + 1 : 1L);
            literatureRepository.save(lit);
        }
    }

    public void decrementLikeCount(Long id) {
        Optional<Literature> opt = literatureRepository.findById(id);
        if (opt.isPresent()) {
            Literature lit = opt.get();
            if (lit.getLikeCount() != null && lit.getLikeCount() > 0) {
                lit.setLikeCount(lit.getLikeCount() - 1);
                literatureRepository.save(lit);
            }
        }
    }

    public void incrementFavoriteCount(Long id) {
        Optional<Literature> opt = literatureRepository.findById(id);
        if (opt.isPresent()) {
            Literature lit = opt.get();
            lit.setFavoriteCount(lit.getFavoriteCount() != null ? lit.getFavoriteCount() + 1 : 1L);
            literatureRepository.save(lit);
        }
    }

    public void decrementFavoriteCount(Long id) {
        Optional<Literature> opt = literatureRepository.findById(id);
        if (opt.isPresent()) {
            Literature lit = opt.get();
            if (lit.getFavoriteCount() != null && lit.getFavoriteCount() > 0) {
                lit.setFavoriteCount(lit.getFavoriteCount() - 1);
                literatureRepository.save(lit);
            }
        }
    }
}
