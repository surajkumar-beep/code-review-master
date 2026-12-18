import { useEffect, useRef, useState } from 'react';
import { Client } from '@stomp/stompjs';
import { TOKEN_KEY } from '../api/client';

const WS_URL = `${import.meta.env.VITE_API_URL.replace(/^http/, 'ws')}/ws`;
const HEARTBEAT_MS = 5000;

export function useReviewRealtime(reviewId, onEvent) {
  const [presence, setPresence] = useState([]);
  const [connected, setConnected] = useState(false);
  const handler = useRef(onEvent);
  handler.current = onEvent;

  useEffect(() => {
    let heartbeat = null;

    const stop = () => {
      clearInterval(heartbeat);
      setConnected(false);
      setPresence([]);
    };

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
        const join = () =>
          client.publish({ destination: `/app/review-requests/${reviewId}/join`, body: '' });
        join();
        heartbeat = setInterval(join, HEARTBEAT_MS);
      },
      onDisconnect: stop,
      onStompError: stop,
      onWebSocketClose: stop,
    });

    client.activate();

    return () => {
      clearInterval(heartbeat);
      if (client.connected) {
        client.publish({ destination: `/app/review-requests/${reviewId}/leave`, body: '' });
      }
      client.deactivate();
      setPresence([]);
    };
  }, [reviewId]);

  return { presence, connected };
}