import { useEffect, useRef, useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { sendChat } from '../../api/reviews';
import Icon from '../common/Icon';
import EmptyState from '../common/EmptyState';
import { dateTime } from '../../utils/format';

const highlight = (text) =>
  text.split(/(@[A-Za-z0-9._-]+)/g).map((part, i) =>
    part.startsWith('@') ? <mark key={i}>{part}</mark> : <span key={i}>{part}</span>
  );

export default function ChatPanel({ reviewId, messages, userId }) {
  const queryClient = useQueryClient();
  const [text, setText] = useState('');
  const logRef = useRef(null);

  useEffect(() => {
    if (logRef.current) logRef.current.scrollTop = logRef.current.scrollHeight;
  }, [messages.length]);

  const send = useMutation({
    mutationFn: () => sendChat(reviewId, text.trim()),
    onSuccess: () => {
      setText('');
      queryClient.invalidateQueries({ queryKey: ['chat', String(reviewId)] });
    },
  });

  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h3>Team chat</h3>
          <p className="panel-sub">Mention someone with @ and the part of their email before the @</p>
        </div>
      </div>

      <div className="chat-log" ref={logRef}>
        {messages.map((m) => (
          <div key={m.id} className={`chat-bubble ${m.authorId === userId ? 'mine' : ''}`}>
            <strong>{m.authorName}</strong>
            <small>{dateTime(m.createdAt)}</small>
            <p>{highlight(m.body)}</p>
          </div>
        ))}
        {!messages.length && <EmptyState icon="message" title="No messages yet" text="Start the conversation with your team." />}
      </div>

      <form className="chat-form" onSubmit={(e) => { e.preventDefault(); if (text.trim()) send.mutate(); }}>
        <input value={text} onChange={(e) => setText(e.target.value)} placeholder="Type a message" maxLength={1000} />
        <button className="btn" type="submit" disabled={!text.trim() || send.isPending}>
          <Icon name="arrowRight" size={16} /> Send
        </button>
      </form>
      {send.error && <p className="error">{send.error.message}</p>}
    </section>
  );
}