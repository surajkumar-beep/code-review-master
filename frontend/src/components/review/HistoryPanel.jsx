import EmptyState from '../common/EmptyState';
import { dateTime } from '../../utils/format';

export default function HistoryPanel({ entries }) {
  const ordered = [...entries].reverse();

  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h3>History</h3>
          <p className="panel-sub">Every change to this review, newest first</p>
        </div>
        <span className="pill-sm">{entries.length} event(s)</span>
      </div>

      {ordered.length ? (
        <ol className="tl">
          {ordered.map((e, i) => (
            <li key={e.id} className="tl-item" style={{ animationDelay: `${i * 0.04}s` }}>
              <span className="tl-rail">
                <span className={`tl-dot ${i === 0 ? 'latest' : ''}`} />
              </span>
              <div className="tl-body">
                <p>{e.summary}</p>
                <small>{e.actorName} · {dateTime(e.at)}</small>
              </div>
            </li>
          ))}
        </ol>
      ) : (
        <EmptyState icon="clock" title="No activity yet" text="Actions on this review will be recorded here." />
      )}
    </section>
  );
}