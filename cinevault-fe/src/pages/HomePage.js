import { Alert, Container } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function HomePage() {
  const { user, isAuthenticated } = useAuth();

  return (
    <Container className="py-5">
      <h1 className="mb-3">CineVault</h1>
      {isAuthenticated ? (
        <Alert variant="success">Hoş geldin, {user.username}!</Alert>
      ) : (
        <Alert variant="info">
          Filmleri keşfetmek ve kütüphaneni oluşturmak için <Link to="/giris">giriş yap</Link> ya da{' '}
          <Link to="/kayit">kayıt ol</Link>.
        </Alert>
      )}
      <p className="text-muted">Popüler filmler ve arama bir sonraki adımda eklenecek.</p>
    </Container>
  );
}