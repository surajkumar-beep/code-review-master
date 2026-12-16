import Icon from '../common/Icon';

const SIGN = { ADDED: '+', REMOVED: '−', CONTEXT: ' ' };

export default function DiffViewer({ files, commentCounts, onSelectLine, target }) {
  if (!files.length) {
    return <p className="muted">No changed files in this pull request.</p>;
  }

  return (
    <div className="diff-list">
      {files.map((file, fi) => (
        <details key={file.filename} className="diff-file" open style={{ animationDelay: `${fi * 0.05}s` }}>
          <summary>
            <span className="diff-name">{file.filename}</span>
            <span className="diff-stats">
              <em className="add">+{file.additions}</em>
              <em className="del">−{file.deletions}</em>
              <span className="pill-sm">{file.status}</span>
            </span>
          </summary>
          <div className="diff-scroll">
            <table className="diff">
              <tbody>
                {file.lines.map((line, i) => {
                  const side = line.type === 'REMOVED' ? 'LEFT' : 'RIGHT';
                  const number = side === 'LEFT' ? line.oldLine : line.newLine;
                  const count = commentCounts[`${file.filename}:${side}:${number}`] || 0;
                  const active = target && target.filePath === file.filename && target.side === side && target.line === number;
                  return (
                    <tr key={i} className={`diff-row ${line.type.toLowerCase()} ${active ? 'active' : ''}`}>
                      <td className="ln">{line.oldLine ?? ''}</td>
                      <td className="ln">{line.newLine ?? ''}</td>
                      <td className="sign">{SIGN[line.type]}</td>
                      <td className="code"><pre>{line.content || ' '}</pre></td>
                      <td className="act">
                        {number != null && (
                          <button
                            type="button"
                            className="comment-btn"
                            onClick={() => onSelectLine({ filePath: file.filename, side, line: number })}
                            aria-label="Comment on this line"
                          >
                            <Icon name="message" size={14} />
                            {count > 0 && <b>{count}</b>}
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </details>
      ))}
    </div>
  );
}