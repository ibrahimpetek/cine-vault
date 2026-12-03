import { Badge, Card } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import { findStatus } from '../constants';

const POSTER_RATIO = { aspectRatio: '2 / 3' };

export default function LibraryItemCard({ item }) {
  const { movie } = item;
  const status = findStatus(item.status);
  const year = movie.releaseDate ? movie.releaseDate.slice(0, 4) : null;

  const content = (
    <>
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
        <Card.Title className="h6 mb-1">{movie.title}</Card.Title>
        <div className="small text-muted mb-2">{year || '—'}</div>
        <div className="d-flex flex-wrap gap-1 mb-2">
          <Badge bg={status.variant}>{status.label}</Badge>
          {typeof item.myRating === 'number' && <Badge bg="primary">Puanım ★ {item.myRating}</Badge>}
        </div>
        {item.review && <Card.Text className="small text-muted review-snippet mb-0">{item.review}</Card.Text>}
      </Card.Body>
    </>
  );

  return (
    <Card className={`h-100 shadow-sm ${movie.tmdbId ? 'movie-card' : ''}`}>
      {movie.tmdbId ? (
        <Link to={`/film/${movie.tmdbId}`} className="text-decoration-none text-reset d-flex flex-column h-100">
          {content}
        </Link>
      ) : (
        <div className="d-flex flex-column h-100">{content}</div>
      )}
    </Card>
  );
}