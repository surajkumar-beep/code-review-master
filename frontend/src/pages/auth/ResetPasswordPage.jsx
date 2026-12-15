import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { resetPassword } from '../../api/auth';

export default function ResetPasswordPage() {
  const navigate = useNavigate();
  const [token, setToken] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [error, setError] = useState('');
  const [done, setDone] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    try {
      await resetPassword(token, newPassword);
      setDone(true);
      setTimeout(() => navigate('/login'), 1500);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="auth-card">
      <h2>Reset password</h2>
      {done ? (
        <p>Password updated. Redirecting to login...</p>
      ) : (
        <form onSubmit={handleSubmit}>
          <label>
            Reset token
            <input value={token} onChange={(e) => setToken(e.target.value)} required />
          </label>
          <label>
            New password (at least 8 characters)
            <input type="password" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} required minLength={8} maxLength={72} />
          </label>
          {error && <p className="error">{error}</p>}
          <button className="button" type="submit">Reset password</button>
        </form>
      )}
      <p className="auth-links">
        <Link to="/login">Back to login</Link>
      </p>
    </div>
  );
}