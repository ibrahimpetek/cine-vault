import { useEffect, useMemo, useState } from 'react';
import { Alert, Badge, Button, Card, Col, Container, Form, Nav, Row, Spinner } from 'react-bootstrap';
import { Link, useSearchParams } from 'react-router-dom';
import { libraryApi } from '../api/libraryApi';
import { useAuth } from '../auth/AuthContext';
import LibraryItemCard from '../components/LibraryItemCard';
import { WATCH_STATUSES } from '../constants';

const SORTS = [
  { value: 'updated', label: 'Son güncellenen' },
  { value: 'rating', label: 'Puanım (yüksekten düşüğe)' },
  { value: 'title', label: 'Ad (A-Z)' },
];

function timeOf(item) {
  const time = Date.parse(item.updatedAt || item.createdAt || '');
  return Number.isNaN(time) ? 0 : time;
}

function sortItems(items, sort) {
  const copy = [...items];
  if (sort === 'rating') {
    copy.sort((a, b) => (b.myRating ?? -1) - (a.myRating ?? -1));
  } else if (sort === 'title') {
    copy.sort((a, b) => (a.movie?.title || '').localeCompare(b.movie?.title || '', 'tr'));
  } else {
    copy.sort((a, b) => timeOf(b) - timeOf(a));
  }
  return copy;
}

export default function ProfilePage() {
  const { user } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();

  const statusParam = searchParams.get('durum');
  const filter = WATCH_STATUSES.some((status) => status.value === statusParam) ? statusParam : 'ALL';
  const sortParam = searchParams.get('sirala');
  const sort = SORTS.some((option) => option.value === sortParam) ? sortParam : 'updated';

  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);

    libraryApi
      .list()
      .then((data) => {
        if (!cancelled) setItems(data);
      })
      .catch((err) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [reloadKey]);

  const stats = useMemo(() => {
    const counts = { ALL: items.length };
    WATCH_STATUSES.forEach((status) => {
      counts[status.value] = items.filter((item) => item.status === status.value).length;
    });
    const rated = items.filter((item) => typeof item.myRating === 'number');
    const average = rated.length
      ? rated.reduce((sum, item) => sum + item.myRating, 0) / rated.length
      : null;
    return { counts, average };
  }, [items]);

  const visible = useMemo(() => {
    const filtered = filter === 'ALL' ? items : items.filter((item) => item.status === filter);
    return sortItems(filtered, sort);
  }, [items, filter, sort]);

  function updateParam(key, value, defaultValue) {
    const next = new URLSearchParams(searchParams);
    if (value === defaultValue) {
      next.delete(key);
    } else {
      next.set(key, value);
    }
    setSearchParams(next);
  }

  return (
    <Container className="py-4">
      <Card className="shadow-sm mb-4">
        <Card.Body className="d-flex flex-wrap justify-content-between align-items-center gap-2">
          <div>
            <h1 className="h4 mb-1">{user.username}</h1>
            <div className="text-muted small">{user.email}</div>
          </div>
          <Badge bg={user.role === 'ROLE_ADMIN' ? 'danger' : 'secondary'}>
            {user.role === 'ROLE_ADMIN' ? 'Yönetici' : 'Kullanıcı'}
          </Badge>
        </Card.Body>
      </Card>

      {loading && (
        <div className="text-center py-5">
          <Spinner animation="border" />
        </div>
      )}

      {error && (
        <Alert variant="danger" className="d-flex justify-content-between align-items-center">
          <span>{error}</span>
          <Button variant="outline-danger" size="sm" onClick={() => setReloadKey((key) => key + 1)}>
            Tekrar dene
          </Button>
        </Alert>
      )}

      {!loading && !error && (
        <>
          <Row xs={2} md={5} className="g-3 mb-4 text-center">
            <Col>
              <Card className="h-100 shadow-sm">
                <Card.Body className="py-3">
                  <div className="h4 mb-0">{stats.counts.ALL}</div>
                  <div className="small text-muted">Toplam</div>
                </Card.Body>
              </Card>
            </Col>
            {WATCH_STATUSES.map((status) => (
              <Col key={status.value}>
                <Card className="h-100 shadow-sm">
                  <Card.Body className="py-3">
                    <div className="h4 mb-0">{stats.counts[status.value]}</div>
                    <div className="small text-muted">{status.label}</div>
                  </Card.Body>
                </Card>
              </Col>
            ))}
            <Col>
              <Card className="h-100 shadow-sm">
                <Card.Body className="py-3">
                  <div className="h4 mb-0">{stats.average === null ? '—' : `★ ${stats.average.toFixed(1)}`}</div>
                  <div className="small text-muted">Ortalama puanım</div>
                </Card.Body>
              </Card>
            </Col>
          </Row>

          {items.length === 0 ? (
            <Alert variant="secondary">
              Kütüphanen henüz boş. <Link to="/">Keşfet</Link> sayfasından bir film seçip durumunu ve puanını
              ekleyebilirsin.
            </Alert>
          ) : (
            <>
              <Row className="g-3 align-items-center mb-3">
                <Col lg={8}>
                  <Nav variant="pills" className="gap-2 flex-wrap">
                    <Nav.Link active={filter === 'ALL'} onClick={() => updateParam('durum', 'ALL', 'ALL')} href="#">
                      Tümü ({stats.counts.ALL})
                    </Nav.Link>
                    {WATCH_STATUSES.map((status) => (
                      <Nav.Link
                        key={status.value}
                        active={filter === status.value}
                        onClick={() => updateParam('durum', status.value, 'ALL')}
                        href="#"
                      >
                        {status.label} ({stats.counts[status.value]})
                      </Nav.Link>
                    ))}
                  </Nav>
                </Col>
                <Col lg={4}>
                  <Form.Select
                    aria-label="Sıralama"
                    value={sort}
                    onChange={(event) => updateParam('sirala', event.target.value, 'updated')}
                  >
                    {SORTS.map((option) => (
                      <option key={option.value} value={option.value}>
                        {option.label}
                      </option>
                    ))}
                  </Form.Select>
                </Col>
              </Row>

              {visible.length === 0 ? (
                <Alert variant="secondary">Bu durumda henüz film yok.</Alert>
              ) : (
                <Row xs={2} md={3} lg={4} xl={5} className="g-3">
                  {visible.map((item) => (
                    <Col key={item.id}>
                      <LibraryItemCard item={item} />
                    </Col>
                  ))}
                </Row>
              )}
            </>
          )}
        </>
      )}
    </Container>
  );
}