package com.video.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.video.model.Video;
import com.video.repository.VideoRepository;

@Service
public class VideoService {

    @Autowired
    private VideoRepository repo;

    private final String UPLOAD_DIR = "uploads";

    /* ===============================
       GET ALL VIDEOS (Latest First)
    =============================== */
    public List<Video> getAllVideos() {
        List<Video> videos = repo.findAll();
        videos.sort(Comparator.comparing(Video::getId).reversed());
        return videos;
    }

    /* ===============================
       ADD VIDEO
    =============================== */
    public Video addVideo(Video video) {
        video.setActive(true);
        return repo.save(video);
    }

    /* ===============================
       UPDATE VIDEO
    =============================== */
    public Video updateVideo(Long id, Video updatedVideo) {

        Video existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        existing.setTitle(updatedVideo.getTitle());
        existing.setCategory(updatedVideo.getCategory());
        existing.setActive(updatedVideo.isActive());

        // If you added "type" field (FULL / REEL)
        if (updatedVideo.getType() != null) {
            existing.setType(updatedVideo.getType());
        }

        return repo.save(existing);
    }

    /* ===============================
       DELETE VIDEO (DB + FILE)
    =============================== */
    public void deleteVideo(Long id) {

        Video video = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        try {
            Path path = Paths.get(UPLOAD_DIR).resolve(video.getFileName());

            if (Files.exists(path)) {
                Files.delete(path);
            }

        } catch (IOException e) {
            System.out.println("Failed to delete file: " + e.getMessage());
        }

        repo.deleteById(id);
    }
}