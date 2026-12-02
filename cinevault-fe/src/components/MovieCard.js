import { Badge, Card } from 'react-bootstrap';
import { Link } from 'react-router-dom';

const POSTER_RATIO = { aspectRatio: '2 / 3' };

export default function MovieCard({ movie }) {
  const year = movie.releaseDate ? movie.releaseDate.slice(0, 4) : null;

  return (
    <Card className="h-100 shadow-sm movie-card">
      <Link to={`/film/${movie.tmdbId}`} className="text-decoration-none text-reset d-flex flex-column h-100">
        {movie.posterUrl ? (
          <Card.Img
            variant="top"
            src={movie.posterUrl}
            alt={`${movie.title} afişi`}
            loading="lazy"
            style={{ ...POSTER_RATIO, objectFit: 'cover' }}
          />
        ) : (
          <div
            className="d-flex align-items-center justify-content-center bg-secondary-subtle text-muted"
            style={POSTER_RATIO}
          >
            Afiş yok
          </div>
        )}
        <Card.Body className="d-flex flex-column">
          <Card.Title className="h6 mb-2">{movie.title}</Card.Title>
          <div className="mt-auto d-flex justify-content-between align-items-center small text-muted">
            <span>{year || '—'}</span>
            {movie.voteAverage > 0 && (
              <Badge bg="warning" text="dark">
                ★ {movie.voteAverage.toFixed(1)}
              </Badge>
            )}
          </div>
        </Card.Body>
      </Link>
    </Card>
  );
}