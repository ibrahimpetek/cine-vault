import { useEffect, useState } from 'react';
import { Alert, Badge, Button, Card, Form, Spinner } from 'react-bootstrap';
import { libraryApi } from '../api/libraryApi';
import { WATCH_STATUSES, findStatus } from '../constants';

const EMPTY_FORM = { status: 'PLANNED', rating: '', review: '' };
const MAX_REVIEW = 2000;

function toForm(item) {
  if (!item) return EMPTY_FORM;
  return {
    status: item.status,
    rating: item.myRating === null || item.myRating === undefined ? '' : String(item.myRating),
    review: item.review || '',
  };
}

export default function LibraryPanel({ tmdbId }) {
  const [item, setItem] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(null);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setLoadError(null);

    libraryApi
      .list()
      .then((items) => {
        if (cancelled) return;
        const found = items.find((entry) => entry.movie?.tmdbId === tmdbId) || null;
        setItem(found);
        setForm(toForm(found));
      })
      .catch((err) => {
        if (!cancelled) setLoadError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [tmdbId, reloadKey]);

  function handleChange(event) {
    const { name, value } = event.target;
    setForm((previous) => ({ ...previous, [name]: value }));
  }

  async function handleSave(event) {
    event.preventDefault();
    setMessage(null);

    let rating = null;
    if (form.rating !== '') {
      rating = Number(form.rating);
      if (Number.isNaN(rating) || rating < 0 || rating > 10) {
        setFieldErrors({ myRating: 'Puan 0 ile 10 arasında olmalı' });
        return;
      }
    }

    setFieldErrors({});
    setSaving(true);
    try {
      const wasInLibrary = Boolean(item);
      const saved = await libraryApi.saveTmdb({
        tmdbId,
        status: form.status,
        myRating: rating,
        review: form.review.trim() || null,
      });
      setItem(saved);
      setForm(toForm(saved));
      setMessage({ variant: 'success', text: wasInLibrary ? 'Kayıt güncellendi' : 'Kütüphaneye eklendi' });
    } catch (err) {
      setFieldErrors(err.fieldErrors || {});
      setMessage({ variant: 'danger', text: err.message });
    } finally {
      setSaving(false);
    }
  }

  async function handleRemove() {
    if (!item || !window.confirm('Bu filmi kütüphaneden çıkarmak istiyor musun?')) {
      return;
    }

    setMessage(null);
    setSaving(true);
    try {
      await libraryApi.remove(item.id);
      setItem(null);
      setForm(EMPTY_FORM);
      setFieldErrors({});
      setMessage({ variant: 'success', text: 'Kütüphaneden çıkarıldı' });
    } catch (err) {
      setMessage({ variant: 'danger', text: err.message });
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return (
      <div className="text-center py-4">
        <Spinner animation="border" />
      </div>
    );
  }

  if (loadError) {
    return (
      <Alert variant="danger" className="d-flex justify-content-between align-items-center">
        <span>{loadError}</span>
        <Button variant="outline-danger" size="sm" onClick={() => setReloadKey((key) => key + 1)}>
          Tekrar dene
        </Button>
      </Alert>
    );
  }

  const current = item ? findStatus(item.status) : null;

  return (
    <Card className="shadow-sm">
      <Card.Header className="d-flex justify-content-between align-items-center">
        <span className="fw-semibold">Kütüphanem</span>
        {current ? <Badge bg={current.variant}>{current.label}</Badge> : <Badge bg="light" text="dark">Kütüphanede değil</Badge>}
      </Card.Header>
      <Card.Body>
        {message && (
          <Alert variant={message.variant} dismissible onClose={() => setMessage(null)}>
            {message.text}
          </Alert>
        )}

        <Form onSubmit={handleSave} noValidate>
          <Form.Group className="mb-3" controlId="library-status">
            <Form.Label>Durum</Form.Label>
            <Form.Select
              name="status"
              value={form.status}
              onChange={handleChange}
              isInvalid={Boolean(fieldErrors.status)}
            >
              {WATCH_STATUSES.map((status) => (
                <option key={status.value} value={status.value}>
                  {status.label}
                </option>
              ))}
            </Form.Select>
            <Form.Control.Feedback type="invalid">{fieldErrors.status}</Form.Control.Feedback>
          </Form.Group>

          <Form.Group className="mb-3" controlId="library-rating">
            <Form.Label>Puanım (0-10)</Form.Label>
            <Form.Control
              type="number"
              name="rating"
              min="0"
              max="10"
              step="0.5"
              value={form.rating}
              onChange={handleChange}
              isInvalid={Boolean(fieldErrors.myRating)}
              placeholder="İsteğe bağlı"
            />
            <Form.Control.Feedback type="invalid">{fieldErrors.myRating}</Form.Control.Feedback>
          </Form.Group>

          <Form.Group className="mb-3" controlId="library-review">
            <Form.Label>Yorumum</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              name="review"
              maxLength={MAX_REVIEW}
              value={form.review}
              onChange={handleChange}
              isInvalid={Boolean(fieldErrors.review)}
              placeholder="İsteğe bağlı"
            />
            <div className="d-flex justify-content-between">
              <Form.Control.Feedback type="invalid" className="d-block">
                {fieldErrors.review}
              </Form.Control.Feedback>
              <Form.Text muted className="ms-auto">
                {form.review.length}/{MAX_REVIEW}
              </Form.Text>
            </div>
          </Form.Group>

          <div className="d-flex flex-wrap gap-2">
            <Button type="submit" disabled={saving}>
              {saving ? <Spinner size="sm" animation="border" /> : item ? 'Güncelle' : 'Kütüphaneye ekle'}
            </Button>
            {item && (
              <Button variant="outline-danger" onClick={handleRemove} disabled={saving}>
                Kütüphaneden çıkar
              </Button>
            )}
          </div>
        </Form>
      </Card.Body>
    </Card>
  );
}