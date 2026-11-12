export default function Pagination({ data, onPage }) {
  return (
    <div className="pagination" aria-label="Pagination">
      <span>
        {data.totalElements} result{data.totalElements === 1 ? '' : 's'} · Page{' '}
        {data.totalPages ? data.page + 1 : 0} of {data.totalPages}
      </span>
      <button disabled={data.page === 0} onClick={() => onPage(data.page - 1)}>
        Previous
      </button>
      <button disabled={data.page + 1 >= data.totalPages} onClick={() => onPage(data.page + 1)}>
        Next
      </button>
    </div>
  )
}
