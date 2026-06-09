package com.soundwave;

import com.soundwave.model.Song;
import com.soundwave.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SongRepository songRepository;

    @Override
    public void run(String... args) {
        if (songRepository.count() > 0) return;

        songRepository.saveAll(List.of(
            Song.builder().title("Beat It").artist("Michael Jackson")
                .filename("Michael_Jackson_-_Beat_It.mp3").build(),
            Song.builder().title("It's My Life").artist("Bon Jovi")
                .filename("Bon_Jovi_-_It_s_My_Life.mp3").build(),
            Song.builder().title("Sweet Child O' Mine").artist("Guns N' Roses")
                .filename("Guns_N_Roses_-_Sweet_Child_O_Mine.mp3").build(),
            Song.builder().title("Toxicity").artist("System Of A Down")
                .filename("System_Of_A_Down_-_Toxicity.mp3").build(),
            Song.builder().title("Rock With You").artist("Michael Jackson")
                .filename("Michael_Jackson_-_Rock_With_You.mp3").build()
        ));
        System.out.println("✓ 5 canciones cargadas correctamente");
    }
}
