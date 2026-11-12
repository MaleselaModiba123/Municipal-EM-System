import test from 'node:test'
import assert from 'node:assert/strict'
import { landingPath, permittedPath } from '../src/routing/paths.js'
const resident = { role: 'RESIDENT' }
const admin = { role: 'ADMIN' }
test('shared login lands each role in its own workspace', () => {
  assert.equal(landingPath(resident), '/resident')
  assert.equal(landingPath(admin), '/municipal')
  assert.equal(permittedPath(null, '/municipal/meters'), '/login')
  assert.equal(permittedPath(null, '/register'), '/register')
})
test('direct links and refresh preserve permitted pages and inventory filters', () => {
  assert.equal(permittedPath(resident, '/resident/usage'), '/resident/usage')
  assert.equal(permittedPath(resident, '/resident/account/'), '/resident/account')
  assert.equal(permittedPath(admin, '/municipal/meters/123'), '/municipal/meters/123')
  assert.equal(permittedPath(admin, '/municipal/meters?zoneId=7'), '/municipal/meters?zoneId=7')
})
test('cross-portal and unknown URLs resolve to the authenticated role home', () => {
  assert.equal(permittedPath(resident, '/municipal/audit'), '/resident')
  assert.equal(permittedPath(admin, '/resident/usage'), '/municipal')
  assert.equal(permittedPath(admin, '/municipal/unknown'), '/municipal')
  assert.equal(permittedPath(resident, '/'), '/resident')
})
