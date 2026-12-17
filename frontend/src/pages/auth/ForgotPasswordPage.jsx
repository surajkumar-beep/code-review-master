import { useState } from 'react';
import { Link } from 'react-router-dom';
import { forgotPassword } from '../../api/auth';

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

    const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    setMessage('');
    try {
      await forgotPassword(email.trim());
      setMessage('If the email exists, a reset token has been sent. Check your inbox.');
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="auth-card">
      <h2>Forgot password</h2>
      <form onSubmit={handleSubmit}>
        <label>
          Email
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        </label>
        {message && <p className="ok-note">{message}</p>}
        {error && <p className="error">{error}</p>}
        <button className="button" type="submit">Send reset token</button>
      </form>
      <p className="auth-links">
        <Link to="/reset-password">I have a reset token</Link> · <Link to="/login">Back to login</Link>
      </p>
    </div>
  );
}