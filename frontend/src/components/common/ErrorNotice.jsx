import { useEffect, useState } from 'react';

export default function ErrorNotice({ error, duration = 4000 }) {
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    if (!error) return undefined;
    setVisible(true);
    const timer = setTimeout(() => setVisible(false), duration);
    return () => clearTimeout(timer);
  }, [error, duration]);

  if (!error || !visible) return null;

  return (
    <p className="error-notice" role="alert">
      {error.message}
    </p>
  );
}