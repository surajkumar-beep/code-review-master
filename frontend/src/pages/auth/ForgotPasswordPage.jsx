import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { forgotPassword } from '../../api/auth';
import Modal from '../../components/common/Modal';

export default function ForgotPasswordPage() {
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [sent, setSent] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      await forgotPassword(email.trim());
      setSent(true);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const goToReset = () => {
    navigate('/reset-password', { state: { email: email.trim() } });
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h2>Forgot password</h2>
        <form onSubmit={handleSubmit}>
          <label>
            Email
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </label>
          {error && <p className="error">{error}</p>}
          <button className="button" type="submit" disabled={loading}>
            {loading ? 'Sending...' : 'Send OTP'}
          </button>
        </form>
        <p className="auth-links">
          <Link to="/login">Back to login</Link>
        </p>
      </div>

      <Modal open={sent} onClose={goToReset} title="OTP sent">
        <p className="alert-text">
          If this email has a Code Master account, a 6-digit OTP has been sent to it. Enter it on the next page.
        </p>
        <div className="row end modal-actions">
          <button type="button" className="btn" onClick={goToReset}>Continue</button>
        </div>
      </Modal>
    </div>
  );
}