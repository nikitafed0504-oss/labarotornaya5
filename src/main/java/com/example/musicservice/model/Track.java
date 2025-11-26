package com.example.musicservice.model;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
@Entity
@Table(name = "tracks")
public class Track {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer duration;

    @ManyToOne
    @JoinColumn(name = "artist_id", nullable = false)
    @JsonBackReference("artist-tracks")
    private Artist artist;

    @ManyToOne
    @JoinColumn(name = "album_id")
    @JsonBackReference("album-tracks")
    private Album album;
}