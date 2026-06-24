import test from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

const srcRoot = resolve(process.cwd(), 'frontend', 'src')

function readSource(relativePath) {
  return readFileSync(resolve(srcRoot, relativePath), 'utf8')
}

test('AccountView routes the My Files entry to beta-my-files', () => {
  const source = readSource('views/beta/AccountView.vue')

  assert.match(source, /router\.push\(\{\s*name:\s*'beta-my-files'\s*\}\)/)
  assert.doesNotMatch(source, /router\.push\(\{\s*name:\s*'beta-account'\s*\}\)/)
})

test('RequirementsView keeps the defects deep-link flow', () => {
  const source = readSource('views/beta/RequirementsView.vue')

  assert.match(source, /function gotoDefectsWithRequirement\(\)\s*\{/)
  assert.doesNotMatch(source, /function gotoDefectsWithRequirement\(\)\s*\{\s*void route\s*\}/s)
  assert.match(source, /name:\s*'beta-defects'/)
  assert.match(source, /return_route:/)
})

test('Sidebar exposes the current beta requirement tool nav items', () => {
  const source = readSource('components/beta/Sidebar.vue')

  assert.match(source, /\{ key: "requirements", label: "需求列表"/)
  assert.match(source, /\{ key: "traceability", label: "需求追溯"/)
  assert.match(source, /\{ key: "defects", label: "缺陷管理"/)
  assert.match(source, /\{ key: "reports", label: "报告"/)
})

test('Dashboard shortcuts no longer navigate to excluded review or invalid tracking pages', () => {
  const heroSource = readSource('components/beta/HeroSection.vue')
  const matrixSource = readSource('components/beta/AvailabilityMatrix.vue')

  assert.doesNotMatch(heroSource, /\$emit\('navigate', 'reviews'\)/)
  assert.doesNotMatch(heroSource, /\$emit\('navigate', 'tracking'\)/)
  assert.match(heroSource, /\$emit\('navigate', 'traceability'\)/)
  assert.doesNotMatch(matrixSource, /\$emit\('navigate', 'reviews'\)/)
})
