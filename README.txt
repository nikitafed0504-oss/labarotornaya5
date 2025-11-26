# Для user1
curl -u user1:123456 http://localhost:9090/api/playlists

# Для artist1
curl -u artist1:123456 http://localhost:9090/api/artists

# Для admin
curl -u admin:123456 http://localhost:9090/api/artists
curl -u admin:123456 http://localhost:9090/api/albums