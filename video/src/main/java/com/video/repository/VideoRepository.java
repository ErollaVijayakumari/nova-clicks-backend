package com.video.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.video.model.Video;

public interface VideoRepository extends JpaRepository<Video, Long> {
}
