import { useState } from 'react';
import { Alert, Button, Card, Col, Container, Form, Row, Spinner } from 'react-bootstrap';
import { Link, Navigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function RegisterPage() {
  const { register, isAuthenticated } = useAuth();

  const [form, setForm] = useState({ username: '', email: '', password: '', confirm: '' });
  const [error, setError] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);

  if (isAuthenticated) {
    return <Navigate to="/" replace />;
  }

  function handleChange(event) {
    setForm({ ...form, [event.target.name]: event.target.value });
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError(null);

    if (form.password !== form.confirm) {
      setFieldErrors({ confirm: 'Şifreler eşleşmiyor' });
      return;
    }

    setFieldErrors({});
    setSubmitting(true);
    try {
      await register(form.username.trim(), form.email.trim(), form.password);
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
              <h2 className="h4 mb-4">Kayıt ol</h2>
              {error && <Alert variant="danger">{error}</Alert>}
              <Form onSubmit={handleSubmit} noValidate>
                <Form.Group className="mb-3" controlId="username">
                  <Form.Label>Kullanıcı adı</Form.Label>
                  <Form.Control
                    name="username"
                    value={form.username}
                    onChange={handleChange}
                    isInvalid={Boolean(fieldErrors.username)}
                    autoComplete="username"
                    autoFocus
                  />
                  <Form.Control.Feedback type="invalid">{fieldErrors.username}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="mb-3" controlId="email">
                  <Form.Label>E-posta</Form.Label>
                  <Form.Control
                    type="email"
                    name="email"
                    value={form.email}
                    onChange={handleChange}
                    isInvalid={Boolean(fieldErrors.email)}
                    autoComplete="email"
                  />
                  <Form.Control.Feedback type="invalid">{fieldErrors.email}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="mb-3" controlId="password">
                  <Form.Label>Şifre</Form.Label>
                  <Form.Control
                    type="password"
                    name="password"
                    value={form.password}
                    onChange={handleChange}
                    isInvalid={Boolean(fieldErrors.password)}
                    autoComplete="new-password"
                  />
                  <Form.Text muted>En az 8 karakter</Form.Text>
                  <Form.Control.Feedback type="invalid">{fieldErrors.password}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="mb-4" controlId="confirm">
                  <Form.Label>Şifre tekrar</Form.Label>
                  <Form.Control
                    type="password"
                    name="confirm"
                    value={form.confirm}
                    onChange={handleChange}
                    isInvalid={Boolean(fieldErrors.confirm)}
                    autoComplete="new-password"
                  />
                  <Form.Control.Feedback type="invalid">{fieldErrors.confirm}</Form.Control.Feedback>
                </Form.Group>
                <Button type="submit" className="w-100" disabled={submitting}>
                  {submitting ? <Spinner size="sm" animation="border" /> : 'Kayıt ol'}
                </Button>
              </Form>
              <p className="text-center text-muted mt-4 mb-0">
                Zaten hesabın var mı? <Link to="/giris">Giriş yap</Link>
              </p>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </Container>
  );
}