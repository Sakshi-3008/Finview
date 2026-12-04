export const formatMoney = (value) => {
  if (value === null || value === undefined || isNaN(value)) return '—';
  return `₹${Number(value).toFixed(2)} Cr`;
};

export const formatPercent = (value) => {
  if (value === null || value === undefined || isNaN(value)) return '—';
  return `${Number(value).toFixed(1)}%`;
};
