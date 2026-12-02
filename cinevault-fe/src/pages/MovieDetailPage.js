import { useEffect, useState } from 'react';
import { Alert, Badge, Button, Col, Container, Row, Spinner } from 'react-bootstrap';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import { tmdbApi } from '../api/tmdbApi';
import LibraryPanel from '../components/LibraryPanel';

function formatRuntime(minutes) {
  if (!minutes) return null;
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  if (hours === 0) return `${rest} dk`;
  return rest === 0 ? `${hours} sa` : `${hours} sa ${rest} dk`;
}

function formatDate(value) {
  if (!value) return null;
  const [year, month, day] = value.split('-').map(Number);
  if (!year || !month || !day) return value;
  return new Date(year, month - 1, day).toLocaleDateString('tr-TR', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  });
}

export default function MovieDetailPage() {
  const { tmdbId } = useParams();
  const navigate = useNavigate();
  const location = useLocation();

  const [movie, setMovie] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);
    setMovie(null);

    tmdbApi
      .movie(tmdbId)
      .then((data) => {
        if (!cancelled) setMovie(data);
      })
      .catch((err) => {
        if (!cancelled) setError(err);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [tmdbId, reloadKey]);

  function goBack() {
    if (location.key !== 'default') {
      navigate(-1);
    } else {
      navigate('/');
    }
  }

  if (loading) {
    return (
      <div className="text-center py-5">
        <Spinner animation="border" />
      </div>
    );
  }

  if (error) {
    const notFound = error.status === 404;
    return (
      <Container className="py-5">
        <Alert variant={notFound ? 'secondary' : 'danger'}>
          {notFound ? 'Film bulunamadı.' : error.message}
        </Alert>
        <div className="d-flex gap-2">
          <Link to="/" className="btn btn-outline-secondary">
            Ana sayfaya dön
          </Link>
          {!notFound && (
            <Button variant="outline-danger" onClick={() => setReloadKey((key) => key + 1)}>
              Tekrar dene
            </Button>
          )}
        </div>
      </Container>
    );
  }

  const year = movie.releaseDate ? movie.releaseDate.slice(0, 4) : null;
  const runtime = formatRuntime(movie.runtimeMinutes);
  const heroStyle = movie.backdropUrl
    ? {
        backgroundImage: `linear-gradient(rgba(0,0,0,0.65), rgba(0,0,0,0.88)), url("${movie.backdropUrl}")`,
      }
    : undefined;

  return (
    <>
      <div className="movie-hero" style={heroStyle}>
        <Container className="py-4">
          <Button variant="outline-light" size="sm" onClick={goBack}>
            ← Geri
          </Button>

          <Row className="g-4 mt-1 align-items-start">
            <Col xs={7} sm={5} md={4} lg={3} className="mx-auto mx-md-0">
              {movie.posterUrl ? (
                <img
                  src={movie.posterUrl}
                  alt={`${movie.title} afişi`}
                  className="img-fluid rounded shadow"
                />
              ) : (
                <div
                  className="d-flex align-items-center justify-content-center rounded bg-secondary text-white"
                  style={{ aspectRatio: '2 / 3' }}
                >
                  Afiş yok
                </div>
              )}
            </Col>

            <Col md={8} lg={9}>
              <h1 className="h2 mb-1">
                {movie.title} {year && <span className="fw-normal text-white-50">({year})</span>}
              </h1>
              {movie.originalTitle && movie.originalTitle !== movie.title && (
                <div className="text-white-50 small mb-2">{movie.originalTitle}</div>
              )}
              {movie.tagline && <p className="fst-italic text-white-50 mb-3">{movie.tagline}</p>}

              <div className="d-flex flex-wrap align-items-center gap-2 mb-3">
                {movie.voteAverage > 0 && (
                  <Badge bg="warning" text="dark">
                    ★ {movie.voteAverage.toFixed(1)}
                  </Badge>
                )}
                {movie.voteCount > 0 && <span className="small text-white-50">{movie.voteCount} oy</span>}
                {runtime && <span className="small">· {runtime}</span>}
                {movie.releaseDate && <span className="small">· {formatDate(movie.releaseDate)}</span>}
              </div>

              {movie.genres.length > 0 && (
                <div className="d-flex flex-wrap gap-2 mb-3">
                  {movie.genres.map((genre) => (
                    <Badge key={genre} bg="light" text="dark" pill>
                      {genre}
                    </Badge>
                  ))}
                </div>
              )}

              <h2 className="h6 text-uppercase text-white-50">Özet</h2>
              <p className="mb-3">{movie.overview || 'Bu film için Türkçe özet bulunmuyor.'}</p>

              {movie.trailerUrl && (
                <Button
                  as="a"
                  href={movie.trailerUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  variant="danger"
                >
                  ▶ Fragmanı izle
                </Button>
              )}
            </Col>
          </Row>
        </Container>
      </div>

      <Container className="py-4">
        <Row className="justify-content-center">
          <Col md={8} lg={6}>
            <LibraryPanel tmdbId={movie.tmdbId} />
          </Col>
        </Row>
      </Container>
    </>
  );
}