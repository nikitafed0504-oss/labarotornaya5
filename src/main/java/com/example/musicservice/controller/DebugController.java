package com.example.musicservice.controller;

import com.example.musicservice.model.*;
import com.example.musicservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@Slf4j
public class DebugController {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final TrackRepository trackRepository;
    private final UserRepository userRepository;
    private final PlaylistRepository playlistRepository;

    @GetMapping("/api/debug/database")
    public Map<String, Object> debugDatabase() {
        log.info("Debug database endpoint called");

        Map<String, Object> result = new HashMap<>();

        // Проверяем все таблицы
        result.put("artists", artistRepository.count());
        result.put("albums", albumRepository.count());
        result.put("tracks", trackRepository.count());
        result.put("users", userRepository.count());
        result.put("playlists", playlistRepository.count());

        log.info("Database debug result: {}", result);
        return result;
    }

    @GetMapping("/api/debug/artists")
    public Map<String, Object> debugArtists() {
        log.info("Debug artists endpoint called");

        var artists = artistRepository.findAll().stream()
                .map(artist -> Map.of(
                        "id", artist.getId(),
                        "name", artist.getName(),
                        "genre", artist.getGenre(),
                        "trackCount", artist.getTracks().size()
                ))
                .collect(Collectors.toList());

        return Map.of(
                "totalArtists", artists.size(),
                "artists", artists
        );
    }

    @GetMapping("/api/debug/test")
    public Map<String, String> debugTest() {
        return Map.of("message", "Debug controller is working!");
    }
}