# Portal design and interaction guide

Updated 5 November 2026 following the request to blend the original system layout with the supplied energy-dashboard references, with light blue as the main system color.

## Visual direction

The original system contributes the practical statistics-first layout, explicit meter/account information, resident bottom navigation, municipal sidebar, tables and forms. The references initially contributed rounded cards and energy graphics. The current portals retain restrained panels, clear numerical hierarchy and one interactive resident consumption chart. The dashboards no longer lead with a large house illustration or liquid-filled gauge.

The shared palette uses light-blue surfaces and selections, blue chart lines, white cards, a pale page background and dark blue text. Both portals now use understated separators, flat white panels and 8px panel corners. Municipal navigation uses a white sidebar with a light-blue active link, while the resident portal retains its full-width bottom navigation. Secondary colors distinguish alert/status categories rather than define the theme.

## Resident portal

- **Overview:** a compact four-value strip shows consumption, the weighted daily average, the all-time cumulative meter counter and alerts to acknowledge. The period selector changes the first two figures and chart between 7 days, 30 days and all recorded intervals. Missing measurements display a dash rather than an apparent measured zero.
- **Main workspace:** one line/bar consumption chart sits beside a small meter panel and recent-alert list on desktop. The duplicate usage distribution ring, interval-share bar, separate alert-count panel and decorative meter illustration have been removed.
- **Meter details:** the actual meter number, status and last-reading date remain visible. A native disclosure expands the property reference and exact timestamp. Reading-history and Account links preserve access to the existing workflows.
- **Unassigned accounts:** pending, rejected and absent meter links receive appropriate guidance. The chart displays a neutral empty state and no invented consumption. Pending residents can inspect their request in Account.
- **Usage:** uses the same summary strip, a date editor revealed by Change dates, the interactive chart, monthly breakdown and full cumulative reading history. The date form reads submitted FormData, retains invalid selections for correction and supports All time. Monthly details and reading history remain expandable, with exact dates and values intact.
- **Alerts:** plain panels and text tabs replace the oversized icon blocks and promotional empty-state copy. Acknowledgment and municipal review remain distinct. Existing acknowledgment controls, filters and municipal feedback are retained.
- **Account:** a plain identity section, profile form and meter/request panel replace the decorative avatar, illustration and privacy card. Profile/password fields, meter-link submissions, review feedback and sign-out retain their existing behavior. Optional password fields were not populated during verification.
- **Navigation and styling:** smaller headings, quiet blue accents, flat 8px panels, 6px controls and the existing full-width resident bottom navigation. On phones, summary values form two columns, the main sections stack at full width and account/date inputs retain 16px text.

## Municipal portal

The simplified municipal workspace prioritises a small number of operational decisions rather than repeating the same numbers in multiple charts.

- **Summary:** one compact strip shows residents, meters, pending approvals and open alerts. Assignment counts sit below the meter total. The relevant figures link to inventory, approvals and the alert section.
- **Consumption:** one area table combines exact kWh, current meter counts and restrained blue bars. Header controls sort by energy or meter count, with `aria-sort` indicating the order. Clicking an area opens its filtered inventory. The previous distribution ring, separate ranked list, assignment gauge and duplicate consumption panel are removed from this page.
- **Dates:** the applied period remains visible. Change dates expands the From/To form, which pre-fills the applied dates. Apply validates chronology, reads the actual submitted form values and closes the editor. This month restores the default report. Inventory and queues remain current rather than changing with the consumption dates.
- **Meter attention:** three concise links expose faulty meters, stale active readings and active meters without readings. The wording retains the distinction between missing data and a confirmed power outage.
- **Alerts:** collapsed rows show type and date. Expanding a row exposes the full message, resident acknowledgment when applicable, a meter link and the existing resolution form. Four rows appear initially; Show all reveals the remaining returned alerts. The API's latest-20 limit is disclosed when relevant. No alert resolution behavior or API changed.
- **Shell:** white sidebar, light-blue current page, smaller typography and a quiet staff header. Removed promotional copy, the extra portal badge, avatar and active-link dot. Other municipal forms and panels use the same restrained border/radius treatment.
- **Phone:** navigation scrolls within its strip; summary becomes two columns, report and queues stack, and district subtitles are omitted from the area table to preserve room for exact values. Native disclosure controls and the existing keyboard focus outlines remain available.

Municipal styles remain scoped to its shell and `ops-` classes. The subsequent resident revision uses `.resident-app` and `resident-` classes, keeping the two layouts independent.

## Data meaning and accessibility

The UI displays stored backend data. It does not invent solar yield, battery state, live power, voltage or connectivity to imitate the references. Consumption charts show interval kWh, not instantaneous kW. Daily averages use the total number of measured days, not an average of interval averages. Date filtering includes complete intervals only; missing days and partial intervals are not estimated. Monthly groups use the interval end month and expose the original dates.

Resident charts show up to 14 recent intervals; full history remains available in the usage tables. Arrow keys, Home and End inspect chart points, and line/bar controls expose selection state. Summary values are static rather than animated. Existing focus outlines, reduced-motion handling and accessible control names remain available. The chart uses flat light-blue fills rather than gradients.

## Implementation map

| Location under `EM System FrontEnd/src` | Responsibility |
| --- | --- |
| `index.css` | Shared palette, cards, forms, navigation and responsive layouts |
| `components/energy/Icon.jsx` | Local SVG icon set |
| `components/energy/EnergyUI.jsx` | Brand, metric cards, headings, controls, animated numbers, gauge and distribution ring |
| `components/energy/ConsumptionChart.jsx` | Interactive SVG line/bar chart |
| `components/energy/EnergyScene.jsx` | Retained schematic asset, no longer displayed on resident screens |
| `components/ResidentSummary.jsx` | Compact resident summary strip shared by Overview and Usage |
| `services/energy.js` | Municipality dates, interval filtering, weighted summaries and grouping |
| `pages/Home.jsx`, `Usage.jsx`, `Alerts.jsx`, `Account.jsx` | Resident screens |
| `pages/municipal/Overview.jsx` | Municipal dashboard |
| `components/Layout.jsx`, `BottomNav.jsx`, `MunicipalLayout.jsx` | Portal shells and navigation |

No additional chart/icon runtime dependency was introduced. This design work does not change backend APIs, MySQL configuration, user roles, meter assignments or database schema.

## Verification

Completed against the local application on 5 November 2026:

- Frontend lint and production build passed.
- All 13 frontend tests passed, including six energy calculation tests for municipality timezone, complete-interval filtering, weighted averages, empty data, monthly grouping and distribution totals.
- Browser checks used seeded synthetic resident/staff accounts on the existing MySQL application. Resident 3 displayed 80 kWh, an average of 26.67 kWh/day and a 1,380 kWh cumulative counter. Keyboard selection showed the 2 November interval as 35 kWh; the monthly expansion showed 20, 35 and 25 kWh.
- Municipal summary displayed 7 residents, 11 meters, 1 pending request, 4 open alerts and 284 kWh. The area switch changed the comparison from energy to meter counts correctly.
- Phone viewport: 390 × 844. Both dashboards and the inventory page had a 390px document width with no page-level horizontal overflow. Inventory tables retain their own horizontal scrolling. Desktop dashboard layout was checked at 1280 × 900. Temporary viewport overrides were reset afterward.
- Verification did not save profiles, change credentials, review requests, resolve alerts or alter assignments. Normal test-account sign-in/out was used.

Final blue-theme captures: [resident desktop](screenshots/blue-resident-desktop.png), [resident phone](screenshots/blue-resident-mobile.png), [municipal desktop](screenshots/blue-municipal-desktop.png), [municipal phone](screenshots/blue-municipal-mobile.png). Files beginning `redesign-` show the superseded first iteration.

To repeat automated checks from the repository root:

```sh
npm --prefix 'EM System FrontEnd' test
npm --prefix 'EM System FrontEnd' run lint
npm --prefix 'EM System FrontEnd' run build
git diff --check
```

## Municipal simplification verification — 5 November 2026

Frontend lint, production build, all 13 existing tests and whitespace checks passed. Browser checks on the existing MySQL presentation accounts covered October date filtering (7,721.23 kWh), invalid date ordering, resetting to November (976.13 kWh), sorting by meter count and consumption, expanding all alerts and an inspection review form, the faulty-inventory link and the alert shortcut. No approval, profile, meter status or resolution was submitted.

Checked desktop at 1280 × 900 and phone at 390 × 844. Both document widths matched their viewports. The phone date form also stayed within the page. Reset the temporary viewport override after verification. Current captures: [desktop](screenshots/clean-municipal-desktop.png) and [phone](screenshots/clean-municipal-mobile.png). Earlier `blue-` and `presentation-` municipal captures record the previous layout.

## Resident simplification verification — 5 November 2026

Frontend lint, production build, all 13 existing tests and whitespace checks passed. Browser verification used only fictional presentation accounts. Zanele Dlamini's period selector showed 84.41 kWh over the last 7 days, 298.85 kWh over the last 30 days and 839.27 kWh all time. The cumulative counter remained 6,012.54 kWh. Switching to Bars and pressing ArrowLeft selected 3 November at 37.37 kWh. Meter details revealed the actual property reference and timestamp.

October filtering showed 292.08 kWh, the expanded monthly table contained 31 intervals and the expanded reading history retained all 91 readings. Invalid date order reported the chronology error, and All time reset the filter. The acknowledged-alert filter showed the neutral empty state. Account profile/meter fields and request feedback remained accessible.

The pending resident Sibusiso Zulu saw pending approval guidance, no assigned meter, a neutral empty chart and dashes for unavailable consumption/counter values. The Account page retained the pending request and did not offer a duplicate request form. No profile/password save, meter claim or alert acknowledgment was submitted. No database/schema or backend behavior changed.

Desktop was checked at 1280 × 900 and phone at 390 × 844. Overview, Usage date editor and Account fit without page-level horizontal overflow. Both stacked phone side panels were verified at the full 358px content width. Temporary viewport overrides were reset. Current captures: [resident desktop](screenshots/clean-resident-desktop.png) and [resident phone](screenshots/clean-resident-mobile.png). Earlier resident captures document previous iterations.
