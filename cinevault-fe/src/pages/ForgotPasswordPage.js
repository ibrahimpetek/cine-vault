import { useState } from 'react';
import { Alert, Button, Card, Col, Container, Form, Row, Spinner } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import { authApi } from '../api/authApi';

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('');
  const [error, setError] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [sent, setSent] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setError(null);
    setFieldErrors({});
    setSubmitting(true);
    try {
      await authApi.forgotPassword(email.trim());
      setSent(true);
    } catch (err) {
      setError(err.message);
      setFieldErrors(err.fieldErrors || {});
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Container className="py-5">
      <Row className="justify-content-center">
        <Col md={7} lg={5}>
          <Card className="shadow-sm">
            <Card.Body className="p-4">
              <h2 className="h4 mb-4">Şifremi unuttum</h2>

              {sent ? (
                <>
                  <Alert variant="success">
                    E-posta adresin kayıtlıysa şifre sıfırlama kodu gönderildi. Kod 30 dakika geçerlidir.
                  </Alert>
                  <div className="d-grid gap-2">
                    <Link to="/sifre-sifirla" className="btn btn-primary">
                      Kodum var
                    </Link>
                    <Link to="/giris" className="btn btn-outline-secondary">
                      Girişe dön
                    </Link>
                  </div>
                </>
              ) : (
                <>
                  {error && <Alert variant="danger">{error}</Alert>}
                  <p className="text-muted">
                    Hesabına bağlı e-posta adresini yaz, sana bir sıfırlama kodu gönderelim.
                  </p>
                  <Form onSubmit={handleSubmit} noValidate>
                    <Form.Group className="mb-4" controlId="email">
                      <Form.Label>E-posta</Form.Label>
                      <Form.Control
                        type="email"
                        value={email}
                        onChange={(event) => setEmail(event.target.value)}
                        isInvalid={Boolean(fieldErrors.email)}
                        autoComplete="email"
                        autoFocus
                      />
                      <Form.Control.Feedback type="invalid">{fieldErrors.email}</Form.Control.Feedback>
                    </Form.Group>
                    <Button type="submit" className="w-100" disabled={submitting}>
                      {submitting ? <Spinner size="sm" animation="border" /> : 'Kod gönder'}
                    </Button>
                  </Form>
                  <p className="text-center text-muted mt-4 mb-0">
                    <Link to="/giris">Girişe dön</Link>
                  </p>
                </>
              )}
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </Container>
  );
}