-- Очистка таблиц (в обратном порядке из-за foreign keys)
DELETE FROM playlist_tracks;
DELETE FROM playlists;
DELETE FROM user_roles;
DELETE FROM users;
DELETE FROM tracks;
DELETE FROM albums;
DELETE FROM artists;

-- Артисты
INSERT INTO artists (name, genre) VALUES
('The Beatles', 'Rock'),
('Taylor Swift', 'Pop'),
('Miles Davis', 'Jazz'),
('Mozart', 'Classical'),
('Queen', 'Rock');

-- Альбомы
INSERT INTO albums (title, release_year, artist_id) VALUES
('Abbey Road', 1969, 1),
('1989', 2014, 2),
('Kind of Blue', 1959, 3),
('The Magic Flute', 1791, 4),
('A Night at the Opera', 1975, 5);

-- Треки
INSERT INTO tracks (title, duration, artist_id, album_id) VALUES
('Come Together', 259, 1, 1),
('Something', 182, 1, 1),
('Shake It Off', 219, 2, 2),
('Blank Space', 231, 2, 2),
('So What', 562, 3, 3),
('Freddie Freeloader', 589, 3, 3),
('Queen of the Night Aria', 180, 4, 4),
('Der Hölle Rache', 174, 4, 4),
('Bohemian Rhapsody', 354, 5, 5),
('Love of My Life', 221, 5, 5);

-- Пользователи (пароль: 123456)
INSERT INTO users (username, email, password, enabled) VALUES
('admin', 'admin@music.com', '$2a$10$zuGn5uVpMZT92qBARGXR2ON5EeeitFZfEzPojI/v0cWz48ACbbKy6', true),
('artist1', 'artist@music.com', '$2a$10$zuGn5uVpMZT92qBARGXR2ON5EeeitFZfEzPojI/v0cWz48ACbbKy6', true),
('user1', 'user@music.com', '$2a$10$zuGn5uVpMZT92qBARGXR2ON5EeeitFZfEzPojI/v0cWz48ACbbKy6', true);

-- Роли пользователей
INSERT INTO user_roles (user_id, role) VALUES
(1, 'ADMIN'),
(1, 'USER'),
(2, 'ARTIST'),
(2, 'USER'),
(3, 'USER');

-- Плейлисты
INSERT INTO playlists (name, user_id) VALUES
('My Favorites', 3),
('Rock Classics', 3);

-- Треки в плейлистах
INSERT INTO playlist_tracks (playlist_id, track_id, position) VALUES
(1, 1, 0), (1, 3, 1), (1, 9, 2),
(2, 1, 0), (2, 2, 1), (2, 9, 2);