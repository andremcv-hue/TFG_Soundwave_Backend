package com.soundwave.controller;

import com.soundwave.model.Song;
import com.soundwave.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SongController {

    private final SongRepository songRepository;

    @Value("${audio.upload.dir}")
    private String uploadDir;

    @GetMapping("/songs")
    public List<Song> getSongs() { return songRepository.findAll(); }

    @GetMapping("/songs/search")
    public List<Song> search(@RequestParam String q) {
        return songRepository.findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCase(q, q);
    }

    @PostMapping("/songs")
    public ResponseEntity<Song> upload(
            @RequestParam String title,
            @RequestParam String artist,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) MultipartFile cover) throws IOException {

        Path dir = Paths.get(uploadDir);
        if (!Files.exists(dir)) Files.createDirectories(dir);

        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Files.copy(file.getInputStream(), dir.resolve(filename));

        String coverUrl = null;
        if (cover != null && !cover.isEmpty()) {
            String coverName = UUID.randomUUID() + "_" + cover.getOriginalFilename();
            Files.copy(cover.getInputStream(), dir.resolve(coverName));
            coverUrl = "api/covers/" + coverName;
        }

        Song song = songRepository.save(Song.builder()
                .title(title).artist(artist)
                .filename(filename).coverUrl(coverUrl).build());
        return ResponseEntity.ok(song);
    }

    @GetMapping("/stream/{id}")
    public ResponseEntity<byte[]> stream(
            @PathVariable Long id,
            @RequestHeader(value = "Range", required = false) String rangeHeader) throws IOException {

        Song song = songRepository.findById(id).orElse(null);
        if (song == null) return ResponseEntity.notFound().build();

        Path path = Paths.get(uploadDir, song.getFilename());
        long fileSize = Files.size(path);

        if (rangeHeader == null) {
            return ResponseEntity.ok()
                    .contentType(MediaType.valueOf("audio/mpeg"))
                    .contentLength(fileSize)
                    .body(Files.readAllBytes(path));
        }

        String[] parts = rangeHeader.replace("bytes=", "").split("-");
        long start = Long.parseLong(parts[0]);
        long end = parts.length > 1 && !parts[1].isEmpty()
                ? Long.parseLong(parts[1])
                : Math.min(start + 1024 * 1024, fileSize - 1);
        long length = end - start + 1;

        byte[] data = new byte[(int) length];
        try (InputStream is = Files.newInputStream(path)) {
            is.skip(start);
            is.read(data);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Range", "bytes " + start + "-" + end + "/" + fileSize);
        headers.add("Accept-Ranges", "bytes");
        headers.setContentType(MediaType.valueOf("audio/mpeg"));
        headers.setContentLength(length);

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).headers(headers).body(data);
    }

    @GetMapping("/covers/{filename}")
    public ResponseEntity<Resource> cover(@PathVariable String filename) throws MalformedURLException {
        Path path = Paths.get(uploadDir, filename);
        Resource resource = new UrlResource(path.toUri());
        if (!resource.exists()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(resource);
    }
}
