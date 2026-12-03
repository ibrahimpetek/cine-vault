import { useState } from 'react';
import { Alert, Button, Card, Col, Container, Form, Row, Spinner } from 'react-bootstrap';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { authApi } from '../api/authApi';

export default function ResetPasswordPage() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const [form, setForm] = useState({
    token: searchParams.get('kod') || '',
    newPassword: '',
    confirm: '',
  });
  const [error, setError] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);

  function handleChange(event) {
    setForm({ ...form, [event.target.name]: event.target.value });
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError(null);

    if (form.newPassword !== form.confirm) {
      setFieldErrors({ confirm: 'Şifreler eşleşmiyor' });
      return;
    }

    setFieldErrors({});
    setSubmitting(true);
    try {
      await authApi.resetPassword(form.token.trim(), form.newPassword);
      navigate('/giris', {
        replace: true,
        state: { message: 'Şifren değiştirildi. Yeni şifrenle giriş yapabilirsin.' },
      });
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
              <h2 className="h4 mb-4">Şifreyi sıfırla</h2>
              {error && <Alert variant="danger">{error}</Alert>}
              <Form onSubmit={handleSubmit} noValidate>
                <Form.Group className="mb-3" controlId="token">
                  <Form.Label>Sıfırlama kodu</Form.Label>
                  <Form.Control
                    name="token"
                    value={form.token}
                    onChange={handleChange}
                    isInvalid={Boolean(fieldErrors.token)}
                    autoComplete="off"
                    autoFocus={!form.token}
                  />
                  <Form.Control.Feedback type="invalid">{fieldErrors.token}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="mb-3" controlId="newPassword">
                  <Form.Label>Yeni şifre</Form.Label>
                  <Form.Control
                    type="password"
                    name="newPassword"
                    value={form.newPassword}
                    onChange={handleChange}
                    isInvalid={Boolean(fieldErrors.newPassword)}
                    autoComplete="new-password"
                  />
                  <Form.Text muted>En az 8 karakter</Form.Text>
                  <Form.Control.Feedback type="invalid">{fieldErrors.newPassword}</Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="mb-4" controlId="confirm">
                  <Form.Label>Yeni şifre tekrar</Form.Label>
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
                  {submitting ? <Spinner size="sm" animation="border" /> : 'Şifreyi değiştir'}
                </Button>
              </Form>
              <p className="text-center text-muted mt-4 mb-0">
                Kodun yok mu? <Link to="/sifremi-unuttum">Yeni kod iste</Link>
              </p>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </Container>
  );
}