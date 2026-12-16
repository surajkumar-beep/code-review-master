const LABELS = {
  OPEN: 'Open',
  CHANGES_REQUESTED: 'Changes requested',
  REJECTED: 'Rejected',
  APPROVED: 'Approved',
  MERGED: 'Merged',
  CLOSED: 'Closed',
};

export default function StatusBadge({ status }) {
  if (!status) return null;
  return (
    <span className={`status status-${status.toLowerCase()}`}>
      <i />
      {LABELS[status] || status}
    </span>
  );
}