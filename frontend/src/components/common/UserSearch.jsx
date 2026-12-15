import { useEffect, useRef, useState } from 'react';
import { searchUsers } from '../../api/users';
import { initials } from '../../utils/format';
import Icon from './Icon';

export default function UserSearch({ onSelect, excludeIds = [], placeholder = 'Type a name or email', autoFocus = false }) {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [error, setError] = useState('');
  const boxRef = useRef(null);
  const term = query.trim();

  useEffect(() => {
    if (term.length < 2) {
      setResults([]);
      setLoading(false);
      return undefined;
    }
    let cancelled = false;
    setLoading(true);
    const timer = setTimeout(() => {
      searchUsers(term)
        .then((users) => {
          if (!cancelled) {
            setResults(users.filter((u) => !excludeIds.includes(u.id)));
            setError('');
          }
        })
        .catch((e) => {
          if (!cancelled) setError(e.message);
        })
        .finally(() => {
          if (!cancelled) setLoading(false);
        });
    }, 250);
    return () => {
      cancelled = true;
      clearTimeout(timer);
    };
  }, [term]);

  useEffect(() => {
    const onDown = (event) => {
      if (boxRef.current && !boxRef.current.contains(event.target)) setOpen(false);
    };
    document.addEventListener('mousedown', onDown);
    return () => document.removeEventListener('mousedown', onDown);
  }, []);

  const choose = (user) => {
    onSelect(user);
    setQuery(user.fullName);
    setOpen(false);
  };

  return (
    <div className="user-search" ref={boxRef}>
      <Icon name="search" size={16} className="user-search-icon" />
      <input
        value={query}
        placeholder={placeholder}
        autoFocus={autoFocus}
        onChange={(e) => {
          setQuery(e.target.value);
          setOpen(true);
        }}
        onFocus={() => setOpen(true)}
      />
      {term.length === 1 && <p className="hint">Type at least 2 letters to search</p>}
      {open && term.length >= 2 && (
        <div className="user-search-menu">
          {loading && <div className="menu-row muted">Searching…</div>}
          {!loading && error && <div className="menu-row muted">{error}</div>}
          {!loading && !error && results.length === 0 && <div className="menu-row muted">No users found</div>}
          {!loading &&
            results.map((u, i) => (
              <button
                type="button"
                key={u.id}
                className="menu-row"
                style={{ animationDelay: `${i * 0.04}s` }}
                onClick={() => choose(u)}
              >
                <span className="mini-avatar">{initials(u.fullName)}</span>
                <span className="menu-text">
                  <strong>{u.fullName}</strong>
                  <small>{u.email}</small>
                </span>
                <span className="role-pill">{u.globalRole}</span>
              </button>
            ))}
        </div>
      )}
    </div>
  );
}