export default function DataState({ loading, error, onRetry }) {
  if (loading)
    return (
      <div className="data-state" role="status">
        <span className="data-loader" /> Loading your data…
      </div>
    )
  if (error)
    return (
      <div className="data-error" role="alert">
        <p className="form-error">{error}</p>
        <button onClick={onRetry}>Try again</button>
      </div>
    )
  return null
}
