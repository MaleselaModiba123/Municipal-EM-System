const paths = {
  bolt: 'm13 2-9 12h7l-1 8L21 9h-8l1-7',
  home: 'M3 10.5 12 3l9 7.5M5.5 9.5V21h13V9.5M10 21v-7h4v7',
  grid: 'M5 3h14v18H5zM9 7h1m4 0h1M9 11h1m4 0h1M9 15h1m4 0h1M10 21v-3h4v3',
  meter: 'M5 3h14v18H5zM8 7h8v6H8zm1 10h.01M13 17h2',
  chart: 'M3 3v18h18M6 15l5-6 4 3 5-7',
  bell: 'M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9M10 21h4',
  user: 'M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0',
  refresh: 'M20 7v5h-5M4 17v-5h5M6.1 7a7 7 0 0 1 11.6-1L20 9M4 15l2.3 3A7 7 0 0 0 18 17',
  arrow: 'M5 12h14m-5-5 5 5-5 5',
  chevron: 'm9 5 7 7-7 7',
  back: 'm14 5-7 7 7 7',
  check: 'm5 12 4 4L19 6',
  shield: 'M12 3 4 6v6c0 5 8 9 8 9s8-4 8-9V6l-8-3m-4 9 3 3 5-6',
  clock: 'M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0M12 7v5l3 2',
  settings: 'M4 7h16M4 17h16M8 4v6m8 4v6',
  logout: 'M9 4H4v16h5m6-13 5 5-5 5m-6-5h11',
  calendar: 'M4 5h16v16H4zM8 3v4m8-4v4M4 10h16',
  list: 'M9 6h12M9 12h12M9 18h12M3 6h.01M3 12h.01M3 18h.01',
}
export default function Icon({ name = 'bolt', size = 20, className = '', ...props }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.7"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
      className={`ui-icon ${className}`}
      {...props}
    >
      <path d={paths[name] || paths.bolt} />
    </svg>
  )
}
