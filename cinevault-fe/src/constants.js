export const WATCH_STATUSES = [
  { value: 'PLANNED', label: 'İzlenecek', variant: 'secondary' },
  { value: 'WATCHING', label: 'İzleniyor', variant: 'primary' },
  { value: 'WATCHED', label: 'İzlendi', variant: 'success' },
];

export function findStatus(value) {
  return (
    WATCH_STATUSES.find((status) => status.value === value) || {
      value,
      label: value,
      variant: 'secondary',
    }
  );
}