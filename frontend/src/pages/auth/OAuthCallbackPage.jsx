import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { TOKEN_KEY } from '../../api/client';

export default function OAuthCallbackPage() {
  const [error, setError] = useState('');

  useEffect(() => {
    const hash = new URLSearchParams(window.location.hash.slice(1));
    const query = new URLSearchParams(window.location.search);
    const token = hash.get('token');

    if (token) {
      localStorage.setItem(TOKEN_KEY, token);
      window.location.replace('/');
      return;
    }
    setError(query.get('error') || 'Sign-in failed. Try again.');
  }, []);

  if (!error) {
    return <p className="muted">Signing you in...</p>;
  }

  return (
    <div className="auth-card">
      <h2>Sign-in failed</h2>
      <p className="error">{error}</p>
      <p className="auth-links">
        <Link to="/login">Back to sign in</Link>
      </p>
    </div>
  );
}