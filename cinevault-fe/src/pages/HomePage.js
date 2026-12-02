import { useCallback, useEffect, useRef, useState } from 'react';
import { Alert, Button, Col, Container, Form, InputGroup, Row, Spinner } from 'react-bootstrap';
import { Link, useSearchParams } from 'react-router-dom';
import { tmdbApi } from '../api/tmdbApi';
import { useAuth } from '../auth/AuthContext';
import MovieCard from '../components/MovieCard';

const MAX_PAGE = 500;

export default function HomePage() {
  const { isAuthenticated, loading: authLoading, user } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  const query = (searchParams.get('q') || '').trim();

  const [text, setText] = useState(query);
  const [movies, setMovies] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalResults, setTotalResults] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const requestId = useRef(0);

  useEffect(() => {
    setText(query);
  }, [query]);

  const load = useCallback(
    async (pageToLoad, append) => {
      const id = ++requestId.current;
      setLoading(true);
      setError(null);
      try {
        const data = query
          ? await tmdbApi.search(query, pageToLoad)
          : await tmdbApi.popular(pageToLoad);
        if (id !== requestId.current) return;

        setMovies((previous) => {
          if (!append) return data.results;
          const seen = new Set(previous.map((movie) => movie.tmdbId));
          return [...previous, ...data.results.filter((movie) => !seen.has(movie.tmdbId))];
        });
        setPage(data.page);
        setTotalPages(data.totalPages);
        setTotalResults(data.totalResults);
      } catch (err) {
        if (id !== requestId.current) return;
        setError(err.message);
      } finally {
        if (id === requestId.current) setLoading(false);
      }
    },
    [query]
  );

  useEffect(() => {
    if (!isAuthenticated) return;
    setMovies([]);
    setPage(0);
    setTotalPages(0);
    setTotalResults(0);
    load(1, false);
  }, [isAuthenticated, load]);

  function handleSubmit(event) {
    event.preventDefault();
    const trimmed = text.trim();
    setSearchParams(trimmed ? { q: trimmed } : {});
  }

  function handleClear() {
    setText('');
    setSearchParams({});
  }

  function handleRetry() {
    if (movies.length === 0) {
      load(1, false);
    } else {
      load(page + 1, true);
    }
  }

  if (authLoading) {
    return (
      <div className="text-center py-5">
        <Spinner animation="border" />
      </div>
    );
  }

  if (!isAuthenticated) {
    return (
      <Container className="py-5">
        <h1 className="mb-3">CineVault</h1>
        <Alert variant="info">
          Filmleri keşfetmek ve kütüphaneni oluşturmak için <Link to="/giris">giriş yap</Link> ya da{' '}
          <Link to="/kayit">kayıt ol</Link>.
        </Alert>
      </Container>
    );
  }

  const hasMore = page > 0 && page < Math.min(totalPages, MAX_PAGE);
  const title = query ? `“${query}” için sonuçlar` : 'Popüler filmler';

  return (
    <Container className="py-4">
      <Row className="align-items-center g-3 mb-4">
        <Col md={6}>
          <h1 className="h3 mb-0">{title}</h1>
          {query && !loading && !error && (
            <div className="text-muted small">{totalResults} sonuç</div>
          )}
          {!query && <div className="text-muted small">Hoş geldin, {user.username}</div>}
        </Col>
        <Col md={6}>
          <Form onSubmit={handleSubmit} role="search">
            <InputGroup>
              <Form.Control
                type="search"
                placeholder="Film ara…"
                aria-label="Film ara"
                value={text}
                maxLength={100}
                onChange={(event) => setText(event.target.value)}
              />
              {query && (
                <Button variant="outline-secondary" onClick={handleClear}>
                  Temizle
                </Button>
              )}
              <Button type="submit">Ara</Button>
            </InputGroup>
          </Form>
        </Col>
      </Row>

      {error && (
        <Alert variant="danger" className="d-flex justify-content-between align-items-center">
          <span>{error}</span>
          <Button variant="outline-danger" size="sm" onClick={handleRetry}>
            Tekrar dene
          </Button>
        </Alert>
      )}

      {!error && !loading && movies.length === 0 && page > 0 && (
        <Alert variant="secondary">Sonuç bulunamadı. Farklı bir arama deneyebilirsin.</Alert>
      )}

      <Row xs={2} md={3} lg={4} xl={5} className="g-3">
        {movies.map((movie) => (
          <Col key={movie.tmdbId}>
            <MovieCard movie={movie} />
          </Col>
        ))}
      </Row>

      {loading && (
        <div className="text-center py-4">
          <Spinner animation="border" />
        </div>
      )}

      {!loading && !error && hasMore && (
        <div className="text-center py-4">
          <Button variant="outline-primary" onClick={() => load(page + 1, true)}>
            Daha fazla yükle
          </Button>
        </div>
      )}
    </Container>
  );
}