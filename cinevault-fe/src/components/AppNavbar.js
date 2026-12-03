import { Button, Container, Nav, Navbar } from 'react-bootstrap';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function AppNavbar() {
  const { user, isAuthenticated, loading, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/');
  }

  return (
    <Navbar bg="dark" data-bs-theme="dark" expand="md" collapseOnSelect sticky="top">
      <Container>
        <Navbar.Brand as={Link} to="/">
          🎬 CineVault
        </Navbar.Brand>
        <Navbar.Toggle aria-controls="main-nav" />
        <Navbar.Collapse id="main-nav">
          <Nav className="me-auto">
            <Nav.Link as={NavLink} to="/" end>
              Keşfet
            </Nav.Link>
            {isAuthenticated && (
              <Nav.Link as={NavLink} to="/profil">
                Kütüphanem
              </Nav.Link>
            )}
          </Nav>
          <Nav className="align-items-md-center gap-md-2">
            {loading ? null : isAuthenticated ? (
              <>
                <Navbar.Text className="me-md-2">{user.username}</Navbar.Text>
                <Button variant="outline-light" size="sm" onClick={handleLogout}>
                  Çıkış
                </Button>
              </>
            ) : (
              <>
                <Nav.Link as={NavLink} to="/giris">
                  Giriş
                </Nav.Link>
                <Nav.Link as={NavLink} to="/kayit">
                  Kayıt ol
                </Nav.Link>
              </>
            )}
          </Nav>
        </Navbar.Collapse>
      </Container>
    </Navbar>
  );
}