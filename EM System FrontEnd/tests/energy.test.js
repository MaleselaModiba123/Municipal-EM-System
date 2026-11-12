import test from 'node:test'
import assert from 'node:assert/strict'
import {
  distributionItems,
  intervalSummary,
  monthlyIntervals,
  selectIntervals,
  shiftDay,
  todayInMunicipality,
} from '../src/lib/energy.js'
const interval = (id, start, end, value) => ({
  usageId: id,
  period: { startDate: start, endDate: end },
  usageKwh: value,
})
test('periods use Johannesburg calendar dates rather than browser timezone', () => {
  assert.equal(todayInMunicipality(new Date('2026-11-04T23:30:00Z')), '2026-11-05')
  assert.equal(shiftDay('2024-02-28', 2), '2024-03-01')
})
test('recent periods include only complete intervals and exclude future consumption', () => {
  const records = [
    interval(1, '2026-10-29', '2026-11-01', 10),
    interval(2, '2026-11-01', '2026-11-02', 20),
    interval(3, '2026-11-05', '2026-11-06', 30),
  ]
  assert.deepEqual(
    selectIntervals(records, '7', '2026-11-05').map((r) => r.usageId),
    [2],
  )
  assert.equal(selectIntervals(records, 'all').length, 3)
})
test('average weights measured days instead of averaging interval totals', () => {
  const records = [
    interval(1, '2026-10-31', '2026-11-02', 30),
    interval(2, '2026-11-03', '2026-11-03', 20),
  ]
  const summary = intervalSummary(records)
  assert.equal(summary.total, 50)
  assert.equal(summary.days, 4)
  assert.equal(summary.average, 12.5)
  assert.equal(summary.latest.usageId, 2)
})
test('empty histories remain empty without inventing readings or consumption', () => {
  assert.deepEqual(intervalSummary([]), { total: 0, days: 0, average: 0, latest: null })
  assert.deepEqual(distributionItems([]), [])
  assert.deepEqual(monthlyIntervals([]), [])
})
test('monthly grouping preserves entire intervals and identifies their end month', () => {
  const records = [
    interval(1, '2026-10-30', '2026-11-01', 20),
    interval(2, '2026-10-01', '2026-10-01', 5),
  ]
  const groups = monthlyIntervals(records)
  assert.deepEqual(
    groups.map((group) => [group.key, group.value]),
    [
      ['2026-11', 20],
      ['2026-10', 5],
    ],
  )
  assert.equal(groups[0].records[0].period.startDate, '2026-10-30')
})
test('distribution groups older intervals without dropping their contribution', () => {
  const records = Array.from({ length: 12 }, (_, i) =>
    interval(i + 1, '2026-11-01', '2026-11-01', i + 1),
  )
  const items = distributionItems(records)
  assert.equal(items.length, 5)
  assert.equal(items[0].label, 'Earlier intervals')
  assert.equal(
    items.reduce((sum, item) => sum + item.value, 0),
    78,
  )
})
