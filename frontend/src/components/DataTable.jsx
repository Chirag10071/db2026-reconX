// Compound <DataTable> with Header / Body / Pagination subcomponents.
import React, { createContext, useContext, useMemo, useState } from 'react';

// Internal context for the compound DataTable
const DataTableContext = createContext(null);

export default function DataTable({ children, initialSort = null, initialPage = 0, pageSize = 10, onSortChange }) {
  // Internal state when parent does not control sorting/pagination
  const [sortKey, setSortKey] = useState(initialSort);
  const [sortDir, setSortDir] = useState('ascending');
  const [page, setPage] = useState(initialPage);

  const value = useMemo(() => ({
    sortKey,
    sortDir,
    setSortKey,
    setSortDir,
    page,
    setPage,
    pageSize,
    onSortChange,
  }), [sortKey, sortDir, page, pageSize, onSortChange]);

  return (
    <DataTableContext.Provider value={value}>
      <div className="data-table">{children}</div>
    </DataTableContext.Provider>
  );
}

DataTable.Header = function Header({ columns }) {
  const ctx = useContext(DataTableContext);
  if (!ctx) throw new Error('DataTable.Header must be used within a DataTable');

  const { sortKey, sortDir, setSortKey, setSortDir, onSortChange } = ctx;

  function handleClick(key) {
    // If parent provided an onSortChange prop, prefer it; otherwise manage internal state
    if (onSortChange) {
      onSortChange(key);
      return;
    }
    if (sortKey === key) {
      setSortDir((d) => (d === 'ascending' ? 'descending' : 'ascending'));
    } else {
      setSortKey(key);
      setSortDir('ascending');
    }
  }

  return (
    <div className="data-table__header" role="row">
      {columns.map((c) => (
        <button
          key={c.key}
          type="button"
          aria-sort={sortKey === c.key ? sortDir : undefined}
          className={`data-table__th data-table__th--${sortKey === c.key ? 'active' : 'idle'}`}
          onClick={() => handleClick(c.key)}
        >
          {c.label}
        </button>
      ))}
    </div>
  );
};

DataTable.Body = function Body({ rows = [], render }) {
  const ctx = useContext(DataTableContext);
  if (!ctx) throw new Error('DataTable.Body must be used within a DataTable');

  // Rendering responsibility left to caller; DataTable provides sort/page setters
  return (
    <div className="data-table__body">
      {rows.map((row, i) => (
        <div key={row.id ?? i} className="data-table__row" role="row">
          {render(row)}
        </div>
      ))}
    </div>
  );
};

DataTable.Pagination = function Pagination({ page, totalPages, onChange }) {
  const ctx = useContext(DataTableContext);
  if (!ctx) throw new Error('DataTable.Pagination must be used within a DataTable');

  // Use controlled props if provided, otherwise use context internal state
  const curPage = page != null ? page : ctx.page;
  const handleChange = onChange || ctx.setPage;

  return (
    <nav className="data-table__pagination" aria-label="Pagination">
      <button
        type="button"
        disabled={curPage === 0}
        onClick={() => handleChange(curPage - 1)}
      >
        ‹
      </button>
      <span>{curPage + 1} / {totalPages}</span>
      <button
        type="button"
        disabled={curPage >= totalPages - 1}
        onClick={() => handleChange(curPage + 1)}
      >
        ›
      </button>
    </nav>
  );
};
