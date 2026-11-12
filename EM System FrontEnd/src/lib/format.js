export const formatKwh = (value) =>
  Number(value || 0).toLocaleString('en-ZA', { maximumFractionDigits: 2 })
