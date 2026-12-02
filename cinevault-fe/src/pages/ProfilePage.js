import { Card, Col, Container, Row } from 'react-bootstrap';
import { useAuth } from '../auth/AuthContext';

export default function ProfilePage() {
  const { user } = useAuth();

  return (
    <Container className="py-5">
      <Row className="justify-content-center">
        <Col md={8} lg={6}>
          <Card className="shadow-sm">
            <Card.Body className="p-4">
              <h2 className="h4 mb-4">Profil</h2>
              <dl className="row mb-0">
                <dt className="col-sm-4">Kullanıcı adı</dt>
                <dd className="col-sm-8">{user.username}</dd>
                <dt className="col-sm-4">E-posta</dt>
                <dd className="col-sm-8">{user.email}</dd>
                <dt className="col-sm-4">Rol</dt>
                <dd className="col-sm-8 mb-0">{user.role === 'ROLE_ADMIN' ? 'Yönetici' : 'Kullanıcı'}</dd>
              </dl>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </Container>
  );
}