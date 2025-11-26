package com.example.musicservice.service;

import com.example.musicservice.model.*;
import com.example.musicservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MusicStreamingService {
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final TrackRepository trackRepository;
    private final UserRepository userRepository;
    private final PlaylistRepository playlistRepository;
    private final PlaylistTrackRepository playlistTrackRepository;

    @Transactional
    public Album createAlbumWithTracks(Album album, List<Track> tracks) {
        Artist artist = artistRepository.findById(album.getArtist().getId())
                .orElseThrow(() -> new RuntimeException("Artist not found with id: " + album.getArtist().getId()));

        album.setArtist(artist);
        Album savedAlbum = albumRepository.save(album);

        for (Track track : tracks) {
            track.setAlbum(savedAlbum);
            track.setArtist(artist);
            trackRepository.save(track);
        }

        return albumRepository.findById(savedAlbum.getId()).orElseThrow();
    }

    public List<Track> findTracksByArtistGenre(String genre) {
        return trackRepository.findByArtistGenre(genre);
    }

    @Transactional(readOnly = true)
    public UserStatistics getUserStatistics(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int playlistCount = playlistRepository.countByUserId(userId);
        int totalTracksInPlaylists = playlistTrackRepository.countTracksByUserId(userId);
        int totalPlaylistDuration = playlistTrackRepository.sumDurationByUserId(userId);

        return new UserStatistics(user, playlistCount, totalTracksInPlaylists, totalPlaylistDuration);
    }

    @Transactional
    public Playlist copyPlaylist(Long sourcePlaylistId, String newPlaylistName, Long targetUserId) {
        Playlist sourcePlaylist = playlistRepository.findById(sourcePlaylistId)
                .orElseThrow(() -> new RuntimeException("Source playlist not found"));

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("Target user not found"));

        Playlist newPlaylist = new Playlist();
        newPlaylist.setName(newPlaylistName);
        newPlaylist.setUser(targetUser);
        Playlist savedPlaylist = playlistRepository.save(newPlaylist);

        List<PlaylistTrack> sourceTracks = playlistTrackRepository.findByPlaylistIdOrderByPositionAsc(sourcePlaylistId);
        for (int i = 0; i < sourceTracks.size(); i++) {
            PlaylistTrack sourceTrack = sourceTracks.get(i);

            PlaylistTrack newPlaylistTrack = new PlaylistTrack();
            newPlaylistTrack.setPlaylist(savedPlaylist);
            newPlaylistTrack.setTrack(sourceTrack.getTrack());
            newPlaylistTrack.setPosition(i);
            playlistTrackRepository.save(newPlaylistTrack);
        }

        return playlistRepository.findById(savedPlaylist.getId()).orElseThrow();
    }

    @Transactional(readOnly = true)
    public List<Track> getRecommendedTracks(Long userId) {
        return trackRepository.findRecommendedTracksByUserId(userId);
    }

    public record UserStatistics(User user, int playlistCount, int totalTracks, int totalDuration) {}
}