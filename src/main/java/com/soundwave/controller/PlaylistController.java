package com.soundwave.controller;

import com.soundwave.model.Playlist;
import com.soundwave.model.Song;
import com.soundwave.model.User;
import com.soundwave.repository.PlaylistRepository;
import com.soundwave.repository.SongRepository;
import com.soundwave.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;
    private final UserRepository userRepository;

    @GetMapping
    public List<Playlist> getPlaylists(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return playlistRepository.findByUser(user);
    }

    @PostMapping
    public ResponseEntity<Playlist> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String name) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(playlistRepository.save(
                Playlist.builder().name(name).user(user).build()));
    }

    @PostMapping("/{pid}/songs/{sid}")
    public ResponseEntity<Playlist> addSong(@PathVariable Long pid, @PathVariable Long sid) {
        Playlist playlist = playlistRepository.findById(pid).orElse(null);
        Song song = songRepository.findById(sid).orElse(null);
        if (playlist == null || song == null) return ResponseEntity.notFound().build();
        playlist.getSongs().add(song);
        return ResponseEntity.ok(playlistRepository.save(playlist));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!playlistRepository.existsById(id)) return ResponseEntity.notFound().build();
        playlistRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
