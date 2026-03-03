package com.video.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.video.model.Video;
import com.video.service.VideoService;

@RestController
@RequestMapping("/videos")
@CrossOrigin(origins = "*")
public class VideoController {

    @Autowired
    private VideoService service;

    private final String uploadDir = "uploads/";

    /* ================= GET ALL VIDEOS ================= */

    @GetMapping
    public List<Video> getVideos() {
        return service.getAllVideos();
    }

    /* ================= UPLOAD VIDEO ================= */

    @PostMapping("/upload")
    public Video uploadVideo(
            @RequestParam("title") String title,
            @RequestParam("category") String category,
            @RequestParam("type") String type,
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

        Path path = Paths.get(uploadDir).resolve(fileName);
        Files.createDirectories(path.getParent());
        Files.write(path, file.getBytes());

        Video video = new Video();
        video.setTitle(title);
        video.setCategory(category);
        video.setType(type);
        video.setFileName(fileName);
        video.setActive(true);

        return service.addVideo(video);
    }

    /* ================= PROFESSIONAL STREAMING ================= */

    @GetMapping("/stream/{fileName}")
    public ResponseEntity<Resource> streamVideo(
            @PathVariable String fileName,
            @RequestHeader(value = "Range", required = false) String rangeHeader
    ) throws IOException {

        Path path = Paths.get(uploadDir).resolve(fileName);
        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        long fileSize = Files.size(path);

        // If no range header → send full video
        if (rangeHeader == null) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, "video/mp4")
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(fileSize))
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .body(resource);
        }

        // Parse range header
        String[] ranges = rangeHeader.replace("bytes=", "").split("-");
        long start = Long.parseLong(ranges[0]);
        long end = ranges.length > 1 && !ranges[1].isEmpty()
                ? Long.parseLong(ranges[1])
                : fileSize - 1;

        long contentLength = end - start + 1;

        return ResponseEntity.status(206)
                .header(HttpHeaders.CONTENT_TYPE, "video/mp4")
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                .header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileSize)
                .body(resource);
    }

    /* ================= DELETE VIDEO ================= */

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteVideo(@PathVariable Long id) {
        service.deleteVideo(id);
        return ResponseEntity.ok("Video deleted successfully");
    }
}