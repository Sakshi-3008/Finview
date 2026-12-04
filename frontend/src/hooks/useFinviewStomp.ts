import { useEffect, useState } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import type { AlertRecord } from '@/types/finview';

export function useFinviewStomp(
  bankId?: string | null,
  onAlert?: (alert: AlertRecord) => void,
) {
  const [connected, setConnected] = useState(false);

  useEffect(() => {
    if (!bankId || bankId === 'PLATFORM_ADMIN') {
      setConnected(false);
      return;
    }

    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      reconnectDelay: 5000,
      debug: () => {},
      onConnect: () => {
        setConnected(true);
        client.subscribe(`/topic/alerts/${bankId}`, (msg) => {
          try {
            const payload = JSON.parse(msg.body) as AlertRecord;
            onAlert?.(payload);
          } catch {
            // ignore malformed frames
          }
        });
      },
      onDisconnect: () => setConnected(false),
      onStompError: () => setConnected(false),
    });

    client.activate();
    return () => {
      client.deactivate();
      setConnected(false);
    };
  }, [bankId, onAlert]);

  return { connected };
}

