package com.soundwave.repository;

import com.soundwave.model.Playlist;
import com.soundwave.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    List<Playlist> findByUser(User user);
}
