import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { resetPassword } from '../../api/auth';
import Modal from '../../components/common/Modal';
import { PASSWORD_RULE, isStrongPassword } from '../../utils/password';

export default function ResetPasswordPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState(location.state?.email || '');
  const [otp, setOtp] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [popup, setPopup] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [done, setDone] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    if (!isStrongPassword(newPassword)) {
      setPopup(PASSWORD_RULE);
      return;
    }
    setLoading(true);
    try {
      await resetPassword(email.trim(), otp.trim(), newPassword);
      setDone(true);
      setTimeout(() => navigate('/login'), 1500);
    } catch (err) {
      setError(err.message);
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h2>Reset password</h2>
        {done ? (
          <p>Password updated. Redirecting to login...</p>
        ) : (
          <form onSubmit={handleSubmit}>
            <label>
              Email
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
            </label>
            <label>
              6-digit OTP
              <input
                inputMode="numeric"
                autoComplete="one-time-code"
                maxLength={6}
                value={otp}
                onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))}
                required
              />
            </label>
            <label>
              New password
              <span className="field-control has-action">
                <input
                  type={showPassword ? 'text' : 'password'}
                  maxLength={72}
                  autoComplete="new-password"
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                  required
                />
                <button type="button" className="field-action" onClick={() => setShowPassword((v) => !v)}>
                  {showPassword ? 'Hide' : 'Show'}
                </button>
              </span>
            </label>
            {error && <p className="error">{error}</p>}
            <button className="button" type="submit" disabled={loading || otp.length !== 6}>
              {loading ? 'Saving...' : 'Reset password'}
            </button>
          </form>
        )}
        <p className="auth-links">
          <Link to="/login">Back to login</Link>
        </p>
      </div>

      <Modal open={!!popup} onClose={() => setPopup('')} title="Weak password">
        <p className="alert-text">{popup}</p>
        <div className="row end modal-actions">
          <button type="button" className="btn" onClick={() => setPopup('')}>Got it</button>
        </div>
      </Modal>
    </div>
  );
}