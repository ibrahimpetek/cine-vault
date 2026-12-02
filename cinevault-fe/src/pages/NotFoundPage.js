import { Container } from 'react-bootstrap';
import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <Container className="py-5 text-center">
      <h1 className="display-4">404</h1>
      <p className="text-muted">Aradığın sayfa bulunamadı.</p>
      <Link to="/">Ana sayfaya dön</Link>
    </Container>
  );
}