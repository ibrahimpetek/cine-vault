import { useEffect, useState } from 'react';
import { Alert, Container, Spinner } from 'react-bootstrap';
import { API_URL } from './config';

export default function App() {
  const [state, setState] = useState({ loading: true, error: null, count: 0 });

  useEffect(() => {
    fetch(`${API_URL}/api/movies`)
      .then((res) => {
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        return res.json();
      })
      .then((movies) => setState({ loading: false, error: null, count: movies.length }))
      .catch((err) => setState({ loading: false, error: err.message, count: 0 }));
  }, []);

  return (
    <Container className="py-5">
      <h1 className="mb-4">CineVault</h1>
      {state.loading && <Spinner animation="border" />}
      {!state.loading && !state.error && (
        <Alert variant="success">Backend bağlantısı çalışıyor ({state.count} film)</Alert>
      )}
      {state.error && <Alert variant="danger">Backend'e ulaşılamadı: {state.error}</Alert>}
    </Container>
  );
}