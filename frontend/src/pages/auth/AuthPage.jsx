import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

const COPY = {
  login: {
    eyebrow: 'Welcome back',
    heading: 'Pick up where you left off.',
    body: 'Every comment, decision and conversation on your reviews is exactly where you left it.',
    points: [
      'Line-by-line discussion on every pull request',
      'Live presence and team chat',
      'Automated code analysis and full history',
    ],
  },
  register: {
    eyebrow: 'Join the team',
    heading: 'Start reviewing better code.',
    body: 'Create your account, set up your profile, connect GitHub and bring your team into a project in minutes.',
    points: [
      'Reviewers, deadlines and decisions in one place',
      'Attachments, suggestions and smart notifications',
      'A dashboard that shows what needs your attention',
    ],
  },
};

function Field({ label, action, onChange, ...props }) {
  return (
    <label className="field">
      <span className="field-label">{label}</span>
      <span className={`field-control ${action ? 'has-action' : ''}`}>
        <input {...props} onChange={(e) => onChange(e.target.value)} />
        {action}
      </span>
    </label>
  );
}

function LoginForm({ onSwitch }) {
  const { signIn } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      await signIn(email.trim(), password);
      navigate('/');
    } catch (err) {
      setError(err.message);
      setLoading(false);
    }
  };

  return (
    <form className="auth-form" onSubmit={submit}>
      <div>
        <h2>Sign in</h2>
        <span className="underline" />
      </div>
      <Field label="Email" type="email" autoComplete="email" value={email} onChange={setEmail} required />
      <Field
        label="Password"
        type={showPassword ? 'text' : 'password'}
        autoComplete="current-password"
        value={password}
        onChange={setPassword}
        required
        action={
          <button type="button" className="field-action" onClick={() => setShowPassword((v) => !v)}>
            {showPassword ? 'Hide' : 'Show'}
          </button>
        }
      />
      <div className="auth-row">
        <Link className="auth-link" to="/forgot-password">Forgot password?</Link>
      </div>
      {error && <p className="error">{error}</p>}
      <button className="btn-primary" type="submit" disabled={loading}>
        {loading ? <span className="spinner" /> : 'Sign in'}
      </button>
      <p className="switch-row">
        New to Code Master?{' '}
        <button type="button" className="switch-link" onClick={onSwitch}>Create an account</button>
      </p>
    </form>
  );
}

function RegisterForm({ onSwitch }) {
  const { signUp } = useAuth();
  const navigate = useNavigate();
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      await signUp(fullName.trim(), email.trim(), password);
      navigate('/');
    } catch (err) {
      setError(err.message);
      setLoading(false);
    }
  };

  return (
    <form className="auth-form" onSubmit={submit}>
      <div>
        <h2>Create account</h2>
        <span className="underline" />
      </div>
      <Field label="Full name" maxLength={100} value={fullName} onChange={setFullName} required />
      <Field label="Email" type="email" autoComplete="email" value={email} onChange={setEmail} required />
      <Field
        label="Password (8+ characters)"
        type={showPassword ? 'text' : 'password'}
        minLength={8}
        maxLength={72}
        autoComplete="new-password"
        value={password}
        onChange={setPassword}
        required
        action={
          <button type="button" className="field-action" onClick={() => setShowPassword((v) => !v)}>
            {showPassword ? 'Hide' : 'Show'}
          </button>
        }
      />
      {error && <p className="error">{error}</p>}
      <button className="btn-primary" type="submit" disabled={loading}>
        {loading ? <span className="spinner" /> : 'Create account'}
      </button>
      <p className="switch-row">
        Already have an account?{' '}
        <button type="button" className="switch-link" onClick={onSwitch}>Sign in</button>
      </p>
    </form>
  );
}

export default function AuthPage({ initialMode = 'login' }) {
  const [mode, setMode] = useState(initialMode);
  const isRegister = mode === 'register';
  const copy = COPY[mode];

  const switchTo = (next) => {
    setMode(next);
    window.history.replaceState(null, '', next === 'register' ? '/register' : '/login');
  };

  return (
    <div className="auth-page">
      <div className={`auth-stage ${isRegister ? 'is-register' : ''}`}>
        <section className="auth-pane auth-form-pane">
          <div key={mode} className="auth-content">
            {isRegister ? (
              <RegisterForm onSwitch={() => switchTo('login')} />
            ) : (
              <LoginForm onSwitch={() => switchTo('register')} />
            )}
          </div>
        </section>

        <section className="auth-pane auth-brand-pane">
          <span className="glass-orb a" />
          <span className="glass-orb b" />
          <div key={mode} className="brand-content">
            <p className="eyebrow">{copy.eyebrow}</p>
            <h1 className="brand-title">Code <em>Master</em></h1>
            <h2 className="brand-heading">{copy.heading}</h2>
            <p className="brand-body">{copy.body}</p>
            <ul className="brand-points">
              {copy.points.map((point) => (
                <li key={point}>{point}</li>
              ))}
            </ul>
          </div>
        </section>
      </div>
    </div>
  );
}