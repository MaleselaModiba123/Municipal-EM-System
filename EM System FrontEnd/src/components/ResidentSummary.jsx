export default function ResidentSummary({ items, label = 'Usage summary' }) {
  return (
    <section className="resident-summary" aria-label={label}>
      {items.map((item) => {
        const content = (
          <>
            <span>{item.label}</span>
            <strong>
              {item.value}
              {item.unit && <small>{item.unit}</small>}
            </strong>
            <span className="resident-stat-note">{item.note}</span>
          </>
        )
        return item.onClick ? (
          <button key={item.label} type="button" className="resident-stat" onClick={item.onClick}>
            {content}
          </button>
        ) : (
          <div key={item.label} className="resident-stat">
            {content}
          </div>
        )
      })}
    </section>
  )
}
