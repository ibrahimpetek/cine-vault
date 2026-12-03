import { useState } from 'react';
import { Alert, Button, Card, Col, Container, Form, Row, Spinner } from 'react-bootstrap';
import { Link, Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function LoginPage() {
  const { login, isAuthenticated } = useAuth();
  const location = useLocation();
  const redirectTo = location.state?.from?.pathname || '/';
  const notice = location.state?.message;

  const [form, setForm] = useState({ identifier: '', password: '' });
  const [error, setError] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);

  if (isAuthenticated) {
    return <Navigate to={redirectTo} replace />;
  }

  function handleChange(event) {
    setForm({ ...form, [event.target.name]: event.target.value });
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError(null);
    setFieldErrors({});
    setSubmitting(true);
    try {
      await login(form.identifier.trim(), form.password);
    } catch (err) {
      setError(err.message);
      setFieldErrors(err.fieldErrors || {});
      setSubmitting(false);
    }
  }

  return (
    <Container className="py-5">
      <Row className="justify-content-center">
        <Col md={7} lg={5}>
          <Card className="shadow-sm">
            <Card.Body className="p-4">
              <h2 className="h4 mb-4">Giriş yap</h2>
              {notice && !error && <Alert variant="success">{notice}</Alert>}
              {error && <Alert variant="danger">{error}</Alert>}
              <Form onSubmit={handleSubmit} noValidate>
                <Form.Group className="mb-3" controlId="identifier">
                  <Form.Label>Kullanıcı adı veya e-posta</Form.Label>
                  <Form.Control
                    name="identifier"
                    value={form.identifier}
                    onChange={handleChange}
                    isInvalid={Boolean(fieldErrors.identifier)}
                    autoComplete="username"
                    autoFocus
                  />
                  <Form.Control.Feedback type="invalid">{fieldErrors.identifier}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="mb-2" controlId="password">
                  <Form.Label>Şifre</Form.Label>
                  <Form.Control
                    type="password"
                    name="password"
                    value={form.password}
                    onChange={handleChange}
                    isInvalid={Boolean(fieldErrors.password)}
                    autoComplete="current-password"
                  />
                  <Form.Control.Feedback type="invalid">{fieldErrors.password}</Form.Control.Feedback>
                </Form.Group>
                <div className="text-end mb-4">
                  <Link to="/sifremi-unuttum" className="small">
                    Şifremi unuttum
                  </Link>
                </div>
                <Button type="submit" className="w-100" disabled={submitting}>
                  {submitting ? <Spinner size="sm" animation="border" /> : 'Giriş yap'}
                </Button>
              </Form>
              <p className="text-center text-muted mt-4 mb-0">
                Hesabın yok mu? <Link to="/kayit">Kayıt ol</Link>
              </p>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </Container>
  );
}