import CountUp from './CountUp';
import Icon from './Icon';

export default function KpiCard({ label, value, suffix = '', hint, icon = 'dashboard', index = 0 }) {
  const isNumber = typeof value === 'number';

  return (
    <div className="kpi-card" style={{ animationDelay: `${index * 0.08}s` }}>
      <div className="kpi-top">
        <span className="kpi-icon">
          <Icon name={icon} size={17} />
        </span>
        <span>{label}</span>
      </div>
      <div className="kpi-value">
        {isNumber ? (
          <>
            <CountUp value={value} />
            {suffix}
          </>
        ) : (
          value ?? '—'
        )}
      </div>
      {hint && <p className="kpi-hint">{hint}</p>}
    </div>
  );
}