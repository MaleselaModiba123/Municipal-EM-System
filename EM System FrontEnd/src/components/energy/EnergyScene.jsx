import { useId } from 'react'

/** A schematic of recorded meter data, rather than a physical or live power simulation. */
export default function EnergyScene() {
  const id = useId().replace(/:/g, '')
  return (
    <svg
      className="energy-scene meter-schematic"
      viewBox="0 0 560 240"
      fill="none"
      aria-hidden="true"
    >
      <defs>
        <linearGradient id={id} x1="0" x2="1">
          <stop stopColor="#eef7ff" />
          <stop offset="1" stopColor="#dceeff" />
        </linearGradient>
      </defs>
      <rect x="16" y="18" width="528" height="202" rx="22" fill={`url(#${id})`} />
      <path
        d="M84 154v-47l34-25 34 25v47H84zm25 0v-30h19v30M76 110l42-32 42 32"
        stroke="#719ac2"
        strokeWidth="2.5"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <rect
        x="237"
        y="61"
        width="87"
        height="115"
        rx="13"
        fill="white"
        stroke="#98c4e7"
        strokeWidth="2"
      />
      <rect x="251" y="79" width="59" height="41" rx="5" fill="#e7f5ff" />
      <path
        d="m258 104 9-10 10 6 10-13 15 8"
        stroke="#4a9bda"
        strokeWidth="2.5"
        strokeLinecap="round"
      />
      <circle cx="262" cy="143" r="4" fill="#88bde6" />
      <path d="M278 143h20" stroke="#aacce6" strokeWidth="3" strokeLinecap="round" />
      <path
        d="M420 158V75h50v83M431 89h7m14 0h7m-28 17h7m14 0h7m-28 17h7m14 0h7m-25 35v-18h12v18"
        stroke="#719ac2"
        strokeWidth="2.5"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <path d="M155 127h82m87 0h96" stroke="#bcdaee" strokeWidth="3" strokeLinecap="round" />
      <path
        className="data-orbit"
        d="M155 127h82m87 0h96"
        stroke="#5aa8df"
        strokeWidth="2.5"
        strokeLinecap="round"
      />
      <circle cx="186" cy="127" r="5" fill="#78b8e7" stroke="white" strokeWidth="2" />
      <circle cx="377" cy="127" r="5" fill="#78b8e7" stroke="white" strokeWidth="2" />
      <text x="118" y="191" textAnchor="middle" fill="#567797" fontSize="12" fontFamily="inherit">
        Household
      </text>
      <text x="280" y="202" textAnchor="middle" fill="#567797" fontSize="12" fontFamily="inherit">
        Smart meter
      </text>
      <text x="445" y="191" textAnchor="middle" fill="#567797" fontSize="12" fontFamily="inherit">
        Municipality
      </text>
    </svg>
  )
}
