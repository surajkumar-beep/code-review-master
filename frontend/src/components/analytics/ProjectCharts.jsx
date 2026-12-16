import {
  Bar, BarChart, CartesianGrid, Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis,
} from 'recharts';
import { useTheme } from '../../context/ThemeContext';

const SHADES = {
  light: {
    slices: ['#2A2529', 'rgba(42,37,41,0.7)', 'rgba(42,37,41,0.5)', 'rgba(42,37,41,0.32)', 'rgba(42,37,41,0.18)', 'rgba(42,37,41,0.08)'],
    ink: '#2A2529',
    soft: 'rgba(42,37,41,0.4)',
    stroke: '#F3F0E7',
  },
  dark: {
    slices: ['#F3F0E7', 'rgba(243,240,231,0.7)', 'rgba(243,240,231,0.5)', 'rgba(243,240,231,0.32)', 'rgba(243,240,231,0.18)', 'rgba(243,240,231,0.08)'],
    ink: '#F3F0E7',
    soft: 'rgba(243,240,231,0.4)',
    stroke: '#2A2529',
  },
};

export default function ProjectCharts({ stats }) {
  const { theme } = useTheme();
  const colors = SHADES[theme] || SHADES.light;

  const statusData = Object.entries(stats.byStatus || {}).map(([name, value]) => ({ name, value }));
  const activity = stats.reviewerActivity.map((r) => ({
    name: r.fullName,
    decisions: r.decisions,
    comments: r.comments,
  }));

  return (
    <div className="page-stack">
      <div className="charts">
        <div className="card chart-box">
          <h3>Reviews by status</h3>
          {statusData.length ? (
            <ResponsiveContainer width="100%" height={260}>
              <PieChart>
                <Pie
                  data={statusData}
                  dataKey="value"
                  nameKey="name"
                  innerRadius={48}
                  outerRadius={92}
                  paddingAngle={2}
                  stroke={colors.stroke}
                  strokeWidth={2}
                  label
                >
                  {statusData.map((_, i) => (
                    <Cell key={i} fill={colors.slices[i % colors.slices.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          ) : (
            <p className="muted">No reviews yet.</p>
          )}
        </div>

        <div className="card chart-box">
          <h3>Reviewer activity</h3>
          {activity.length ? (
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={activity}>
                <CartesianGrid strokeDasharray="3 3" stroke={colors.soft} vertical={false} />
                <XAxis dataKey="name" />
                <YAxis allowDecimals={false} />
                <Tooltip />
                <Legend />
                <Bar dataKey="decisions" fill={colors.ink} radius={[6, 6, 0, 0]} />
                <Bar dataKey="comments" fill={colors.soft} radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : (
            <p className="muted">No activity yet.</p>
          )}
        </div>
      </div>

      <p className="muted">
        Average completion time:{' '}
        {stats.averageCompletionHours == null ? 'not enough data' : `${stats.averageCompletionHours} hours`}
      </p>
    </div>
  );
}