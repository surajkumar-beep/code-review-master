import { useEffect, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { getPictureBlob } from '../../api/users';

export default function ProfilePicture({ userId, fullName, size = 96 }) {
  const { data: blob } = useQuery({
    queryKey: ['picture', userId],
    queryFn: () => getPictureBlob(userId),
    retry: false,
    staleTime: 5 * 60 * 1000,
  });

  const [src, setSrc] = useState(null);

  useEffect(() => {
    if (!blob) {
      setSrc(null);
      return undefined;
    }
    const url = URL.createObjectURL(blob);
    setSrc(url);
    return () => URL.revokeObjectURL(url);
  }, [blob]);

  const initials = (fullName || '?')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0].toUpperCase())
    .join('');

  const style = { width: size, height: size };

  if (src) {
    return <img src={src} alt={fullName} className="avatar" style={style} />;
  }
  return (
    <div className="avatar avatar-fallback" style={style}>
      {initials}
    </div>
  );
}