import { useEffect, useRef, useState } from 'react';
import { Client } from '@stomp/stompjs';
import { TOKEN_KEY } from '../api/client';

const WS_URL = `${import.meta.env.VITE_API_URL.replace(/^http/, 'ws')}/ws`;

export function useReviewRealtime(reviewId, onEvent) {
  const [presence, setPresence] = useState([]);
  const [connected, setConnected] = useState(false);
  const handler = useRef(onEvent);
  handler.current = onEvent;

  useEffect(() => {
    const client = new Client({
      brokerURL: WS_URL,
      connectHeaders: { Authorization: `Bearer ${localStorage.getItem(TOKEN_KEY)}` },
      reconnectDelay: 5000,
      onConnect: () => {
        setConnected(true);
        client.subscribe(`/topic/review-requests/${reviewId}`, (message) => {
          const event = JSON.parse(message.body);
          if (event.type === 'PRESENCE') {
            setPresence(event.payload);
          } else {
            handler.current?.(event);
          }
        });
        client.publish({ destination: `/app/review-requests/${reviewId}/join`, body: '' });
      },
      onDisconnect: () => setConnected(false),
      onStompError: () => setConnected(false),
      onWebSocketClose: () => setConnected(false),
    });
    client.activate();
    return () => {
      if (client.connected) {
        client.publish({ destination: `/app/review-requests/${reviewId}/leave`, body: '' });
      }
      client.deactivate();
    };
  }, [reviewId]);

  return { presence, connected };
}