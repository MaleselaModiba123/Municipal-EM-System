export function todayInMunicipality(now = new Date()) {
  const parts = new Intl.DateTimeFormat('en', {
    timeZone: 'Africa/Johannesburg',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).formatToParts(now)
  const value = (key) => parts.find((part) => part.type === key).value
  return `${value('year')}-${value('month')}-${value('day')}`
}
export function shiftDay(day, amount) {
  const date = new Date(`${day}T12:00:00Z`)
  date.setUTCDate(date.getUTCDate() + amount)
  return date.toISOString().slice(0, 10)
}
export function selectIntervals(records = [], range = 'all', end = todayInMunicipality()) {
  const start = range === 'all' ? null : shiftDay(end, -(Number(range) - 1))
  return records
    .filter(
      (record) =>
        record.period?.startDate &&
        record.period?.endDate &&
        (!start || (record.period.startDate >= start && record.period.endDate <= end)),
    )
    .toSorted((a, b) => a.period.endDate.localeCompare(b.period.endDate) || a.usageId - b.usageId)
}
export function intervalSummary(records = []) {
  let total = 0,
    days = 0
  records.forEach((record) => {
    const value = Number(record.usageKwh)
    const length =
      Math.round(
        (Date.parse(record.period.endDate) - Date.parse(record.period.startDate)) / 86400000,
      ) + 1
    if (Number.isFinite(value) && value >= 0 && length > 0) {
      total += value
      days += length
    }
  })
  return { total, days, average: days ? total / days : 0, latest: records.at(-1) || null }
}
export function shortDate(day, options = {}) {
  return day
    ? new Intl.DateTimeFormat('en-ZA', {
        day: 'numeric',
        month: 'short',
        timeZone: 'UTC',
        ...options,
      }).format(new Date(`${day.slice(0, 10)}T12:00:00Z`))
    : 'Awaiting reading'
}
export function monthlyIntervals(records = []) {
  const groups = new Map()
  records.forEach((record) => {
    const key = record.period.endDate.slice(0, 7)
    if (!groups.has(key))
      groups.set(key, {
        key,
        label: shortDate(`${key}-01`, { day: undefined, month: 'long', year: 'numeric' }),
        value: 0,
        records: [],
      })
    const group = groups.get(key)
    group.value += Number(record.usageKwh)
    group.records.push(record)
  })
  return [...groups.values()].toSorted((a, b) => b.key.localeCompare(a.key))
}
export function distributionItems(records = [], maximum = 5) {
  if (records.length <= maximum)
    return records.map((record) => ({
      id: String(record.usageId),
      label: shortDate(record.period.endDate),
      value: record.usageKwh,
    }))
  const earlier = records.slice(0, -(maximum - 1))
  return [
    {
      id: 'earlier',
      label: 'Earlier intervals',
      value: earlier.reduce((sum, record) => sum + record.usageKwh, 0),
    },
    ...distributionItems(records.slice(-(maximum - 1)), maximum),
  ]
}
