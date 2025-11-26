package com.example.musicservice.controller;


import com.example.musicservice.model.Album;
import com.example.musicservice.model.Playlist;
import com.example.musicservice.model.Track;
import com.example.musicservice.service.MusicStreamingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/music")
@RequiredArgsConstructor
public class MusicStreamingController {
    private final MusicStreamingService musicStreamingService;

    @PostMapping("/albums/with-tracks")
    public ResponseEntity<Album> createAlbumWithTracks(
            @RequestBody AlbumWithTracksRequest request) {
        try {
            Album album = musicStreamingService.createAlbumWithTracks(request.album(), request.tracks());
            return new ResponseEntity<>(album, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/tracks/genre/{genre}")
    public List<Track> getTracksByGenre(@PathVariable String genre) {
        return musicStreamingService.findTracksByArtistGenre(genre);
    }

    @GetMapping("/users/{userId}/statistics")
    public ResponseEntity<MusicStreamingService.UserStatistics> getUserStatistics(@PathVariable Long userId) {
        try {
            MusicStreamingService.UserStatistics statistics = musicStreamingService.getUserStatistics(userId);
            return new ResponseEntity<>(statistics, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/playlists/{playlistId}/copy")
    public ResponseEntity<Playlist> copyPlaylist(
            @PathVariable Long playlistId,
            @RequestBody CopyPlaylistRequest request) {
        try {
            Playlist newPlaylist = musicStreamingService.copyPlaylist(
                    playlistId, request.newPlaylistName(), request.targetUserId());
            return new ResponseEntity<>(newPlaylist, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/users/{userId}/recommendations")
    public List<Track> getRecommendedTracks(@PathVariable Long userId) {
        return musicStreamingService.getRecommendedTracks(userId);
    }

    public record AlbumWithTracksRequest(Album album, List<Track> tracks) {}
    public record CopyPlaylistRequest(String newPlaylistName, Long targetUserId) {}
}