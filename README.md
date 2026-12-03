# 🎬 CineVault

TMDB'den film arayıp keşfedebildiğin, izlediğin ve izleyeceğin filmleri **puan ve yorumla** takip ettiğin kişisel film kütüphanesi.

Spring Boot (REST API) + PostgreSQL + React arayüzünden oluşur, hepsi Docker ile tek komutla çalışır.

## Özellikler

- Kayıt, giriş, "şifremi unuttum" ve şifre sıfırlama (JWT ile oturum)
- TMDB'den **popüler filmler**, **film arama** ve **film detayı** (özet, süre, türler, fragman)
- Filmi kütüphaneye ekleme: **İzlenecek / İzleniyor / İzlendi** durumu, 0-10 puan ve yorum
- **Kütüphanem** sayfası: istatistikler, durum sekmeleri, sıralama
- Yönetici (ADMIN) rolü: film ve tür yönetimi için API uçları
- Mobil uyumlu (responsive) arayüz

## Teknolojiler

| Katman | Teknoloji |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring Security + JWT, Spring Data JPA, Gradle |
| Veritabanı | PostgreSQL 16 |
| Frontend | React (create-react-app), React Router 6, Bootstrap 5 + React-Bootstrap |
| Çalıştırma | Docker Compose, nginx (frontend) |
| Dış servis | [TMDB API](https://www.themoviedb.org) |

## Proje yapısı

```
cine-vault/
├── cinevault-be/              # Spring Boot API
│   └── src/main/java/com/cinevault/cinevault_be/
│       ├── client/            # TMDB istemcisi
│       ├── config/            # Ayar sınıfları (JWT, TMDB)
│       ├── controller/        # REST uçları
│       ├── dtos/              # request ve response nesneleri
│       ├── entity/            # Veritabanı tabloları
│       ├── enums/
│       ├── exceptions/        # Özel hatalar ve global hata yönetimi
│       ├── mapper/
│       ├── repository/
│       ├── security/          # JWT, filtreler, güvenlik ayarı
│       └── service/           # İş kuralları
├── cinevault-fe/              # React arayüzü
│   └── src/
│       ├── api/               # Backend istekleri (tek istemci)
│       ├── auth/              # Oturum yönetimi, korumalı rota
│       ├── components/
│       └── pages/
├── docker-compose.yml
└── .env.example
```

## Gereksinimler

- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- Bir TMDB API anahtarı: [themoviedb.org](https://www.themoviedb.org) hesabı aç, **Ayarlar → API** bölümünden **API Key** ya da **API Read Access Token** al (ikisinden biri yeter)

Docker dışında geliştirme yapacaksan ayrıca: JDK 21, Node.js 20 veya üstü.

## Hızlı başlangıç

**1. Ayar dosyasını oluştur**

```powershell
cp .env.example .env
```

**2. `.env` dosyasını düzenle.** En az şunları değiştir:

- `DB_PASSWORD`: veritabanı şifresi
- `JWT_SECRET`: en az 32 karakterlik rastgele bir metin
- `TMDB_API_KEY` veya `TMDB_READ_ACCESS_TOKEN`: TMDB anahtarın

Güçlü bir `JWT_SECRET` üretmek için (PowerShell):

```powershell
$b = New-Object byte[] 48
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
[Convert]::ToBase64String($b)
```

Linux/macOS: `openssl rand -base64 48`

**3. Başlat**

```powershell
docker compose up --build -d
```

İlk derleme birkaç dakika sürer. Sonra:

| Servis | Adres |
| --- | --- |
| Arayüz | http://localhost:3000 |
| API | http://localhost:9090 |

Durumu görmek için `docker compose ps`, backend loglarını görmek için `docker compose logs backend --tail 50`.

**4. Durdurmak için**

```powershell
docker compose down          # veriler kalır
docker compose down -v       # veritabanını da siler, dikkatli kullan
```

## Ayarlar (.env)

| Değişken | Açıklama | Zorunlu |
| --- | --- | --- |
| `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | Veritabanı bilgileri | Evet |
| `DB_PORT` | Veritabanı portu (varsayılan 5432) | Hayır |
| `BACKEND_PORT` | API portu (varsayılan 9090) | Hayır |
| `FRONTEND_PORT` | Arayüz portu (varsayılan 3000) | Hayır |
| `CORS_ALLOWED_ORIGINS` | API'ye istek atabilecek arayüz adresleri (virgülle ayrılır) | Hayır |
| `JWT_SECRET` | Token imzalama anahtarı, **en az 32 karakter**. Yoksa ya da kısaysa uygulama açılmaz | Evet |
| `JWT_EXPIRATION_MS` | Token ömrü, milisaniye (varsayılan 24 saat) | Hayır |
| `TMDB_API_KEY` / `TMDB_READ_ACCESS_TOKEN` | TMDB erişimi, biri yeter. Token varsa o kullanılır | Biri gerekli |
| `TMDB_BASE_URL` | TMDB adresi | Hayır |
| `PUBLIC_API_URL` | Tarayıcının API'ye ulaşacağı adres. Frontend **derlenirken** koda gömülür | Hayır |
| `LOG_RESET_TOKEN` | `true` ise şifre sıfırlama kodu backend loguna yazılır. **Sadece geliştirme** | Hayır |

> `.env` dosyasını asla git'e ekleme. Repoda sadece `.env.example` bulunur.

## Yönetici (ADMIN) yapmak

Yeni kullanıcılar `ROLE_USER` olarak açılır. Film ve tür ekleme/silme uçları sadece yöneticiye açıktır. Bir kullanıcıyı yönetici yapmak için (kullanıcı adını ve `.env`'deki veritabanı bilgilerini kendine göre yaz):

```powershell
docker exec -it cinevault-postgres psql -U <DB_USERNAME> -d <DB_NAME> -c "UPDATE users SET role='ROLE_ADMIN' WHERE username='kullaniciadi';"
```

## Şifre sıfırlama (geliştirme ortamı)

Projede e-posta servisi yok. `.env` içinde `LOG_RESET_TOKEN=true` yaparsan sıfırlama kodu backend loguna yazılır:

```powershell
docker compose logs backend --tail 50 | Select-String "RESET-TOKEN" | Select-Object -Last 1
```

Kodu arayüzdeki "Kodum var" ekranına yapıştır. Kod 30 dakika geçerlidir ve tek kullanımlıktır. Ayarı değiştirdikten sonra `docker compose up -d backend` ile container'ı yeniden oluştur.

## Frontend'i Docker'sız geliştirme

Backend ve veritabanını Docker'da çalıştır, arayüzü yerelde aç:

```powershell
docker compose up -d postgres backend
cd cinevault-fe
npm install --legacy-peer-deps
npm start
```

Docker'daki frontend container'ı da 3000 portunu kullanır, ikisini aynı anda çalıştırma (`docker compose stop frontend`). Arayüz `http://localhost:3000` adresinde açılmalı, çünkü backend'in CORS ayarı varsayılan olarak yalnızca bu adrese izin verir.

## API uçları

Hata cevapları tek biçimdedir: `status`, `error`, `message`, `timestamp`, alan hatalarında `validationErrors`.

**Kimlik doğrulama** (açık uçlar)

| Yöntem | Adres | Açıklama |
| --- | --- | --- |
| POST | `/api/auth/register` | Kayıt (şifre en az 8 karakter) |
| POST | `/api/auth/login` | Giriş, token döner |
| GET | `/api/auth/me` | Giriş yapmış kullanıcı (token gerekir) |
| POST | `/api/auth/forgot-password` | Sıfırlama kodu iste (her zaman aynı cevap) |
| POST | `/api/auth/reset-password` | Kodla yeni şifre belirle |

Token, korumalı isteklerde `Authorization: Bearer <token>` başlığıyla gönderilir.

**TMDB** (giriş gerekir)

| Yöntem | Adres | Açıklama |
| --- | --- | --- |
| GET | `/api/tmdb/search?query=&page=` | Film ara |
| GET | `/api/tmdb/popular?page=` | Popüler filmler |
| GET | `/api/tmdb/movies/{tmdbId}` | Film detayı |

**Kütüphane** (giriş gerekir)

| Yöntem | Adres | Açıklama |
| --- | --- | --- |
| GET | `/api/library?status=` | Kütüphanem (isteğe bağlı durum filtresi: `PLANNED`, `WATCHING`, `WATCHED`) |
| GET | `/api/library/{id}` | Tek kayıt |
| POST | `/api/library/tmdb` | TMDB filmini ekle veya güncelle (`tmdbId`, `status`, `myRating`, `review`) |
| POST | `/api/library` | Yerel filmi ekle veya güncelle (`movieId`, ...) |
| DELETE | `/api/library/{id}` | Kütüphaneden çıkar |

**Yerel filmler ve türler**

| Yöntem | Adres | Açıklama |
| --- | --- | --- |
| GET | `/api/movies`, `/api/movies/{id}` | Liste (isteğe bağlı `?genreId=`) ve tek film. Herkese açık |
| GET | `/api/genres`, `/api/genres/{id}` | Türler. Herkese açık |
| POST, PUT, DELETE | `/api/movies`, `/api/genres` | Sadece **ADMIN** |

## Güvenlik notları

- Parolalar BCrypt ile, şifre sıfırlama kodları SHA-256 hash'i olarak saklanır.
- Giriş, kayıt ve şifre sıfırlama uçlarında IP başına dakikada 10 deneme sınırı vardır (aşılırsa `429`).
- Kimliksiz istek `401`, yetkisiz istek `403` döner. Giriş hatasında hesabın var olup olmadığı belli edilmez.
- TMDB anahtarı yalnızca sunucuda durur, tarayıcıya gitmez.
- Secret'lar için varsayılan değer yoktur. Eksikse uygulama açılmaz.
- Backend ve frontend container'ları root olmayan kullanıcıyla çalışır.
- Frontend'deki `REACT_APP_` değişkenleri tarayıcıda herkese görünür, secret koyma.

## Bilinen sınırlar

- Sadece **filmler** desteklenir, diziler henüz yok.
- E-posta gönderimi yok (şifre sıfırlama kodu geliştirmede loga yazılır).
- Veritabanı şeması `ddl-auto=update` ile yönetilir, migration aracı (Flyway) kullanılmıyor.
- Otomatik test yazılmadı.
- Oturum token'ı tarayıcıda `localStorage`'da tutulur (öğrenme projesi için kabul edilmiş bir tercih).
- `create-react-app` artık bakım almıyor, ileride Vite'a taşınabilir.

## Sık sorunlar

| Belirti | Çözüm |
| --- | --- |
| "Sunucuya ulaşılamadı" | `docker compose ps` ile container'lar `Up` mı bak. Değilse `docker compose up -d`. Sayfayı `http://localhost:3000` ile aç (`127.0.0.1` CORS'a takılır) |
| Kod değiştirdim ama eski davranış sürüyor | Imajı yeniden derle: `docker compose up --build -d` |
| `.env` değiştirdim ama işlemedi | `docker compose up -d` ile container'ı yeniden oluştur |
| Uygulama açılmıyor | `docker compose logs backend`. `JWT_SECRET` boş ya da 32 karakterden kısa olabilir |
| Port zaten kullanımda | `.env` içindeki `*_PORT` değerini değiştir (3000 portunu değiştirirsen `CORS_ALLOWED_ORIGINS`'i de güncelle) |

## TMDB

Bu ürün TMDB API'sini kullanır ancak TMDB tarafından onaylanmamış ya da sertifikalandırılmamıştır.

Bu proje öğrenme amacıyla geliştirilmiştir.
