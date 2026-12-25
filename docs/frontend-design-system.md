# Frontend design system

One visual language for every screen. New screens are built from these pieces; values are never hard coded in components.

## Foundations

| Area | Source | Rule |
|------|--------|------|
| Color | Material 3 theme with the PRISME overrides (`styles.scss`), system tokens `--mat-sys-*` | Deep indigo on warm neutrals. Only system tokens in components. |
| Status colors | `--status-*` and `--status-*-tint` in `styles/_tokens.scss` | One color per claim status, the same in chips, journey and chart. Reserved for state, never decoration. |
| Typography | Material 3 type scale (`var(--mat-sys-title-medium)` …) | Familjen Grotesk for headings, Hanken Grotesk for text. No custom font sizes. |
| Spacing | `--space-1` … `--space-12` (4 px grid) in `styles/_tokens.scss` | Only spacing tokens for margins, paddings and gaps. |
| Shape | `--radius-sm/md/lg/pill` | Cards `lg`, list items `md`, chips `pill`. |
| Elevation | `--shadow-rest`, `--shadow-raised` | Raised only on hover or for emphasis. |
| Motion | `--motion-short/medium/long`, Material easing curves, `styles/_motion.scss` | Enter animations via classes (`enter-rise`, `enter-scale`, `enter-fade`), staggered with `--stagger-index`. Route changes use the View Transitions API. Everything respects `prefers-reduced-motion`. |
| Brand | `core/layout/prism-logo.ts`, `public/favicon.svg`, Keycloak theme in `infra/keycloak/themes/prisme` | The prism splits light into the status colors. |
| Icons | Material Symbols Outlined | Decorative icons have `aria-hidden="true"`. |

## Building blocks (`src/app/shared/ui`)

| Component | Use |
|-----------|-----|
| `app-page-header` | Title of every page: optional eyebrow, subtitle, actions. |
| `app-section-card` | Container of every page section, with optional icon, title and projected actions. |
| `app-detail-list` / `app-detail-item` | Read only label/value data. |
| `app-kpi-card` | Key figure tiles. |
| `app-status-chip` | Claim status, colored by state, animated while in progress. |
| `app-claim-type-badge` | Claim type with its icon. |
| `app-claim-type-picker` | Visual selection of a claim type, works as a form control. |
| `app-empty-state` | Empty lists and sections. |
| `app-loading-state` | Skeleton placeholder while loading. |
| `money`, `fileSize`, `claimTypeLabel`, `claimStatusLabel`, `roleLabel` pipes | Formatting. |

Components used by only one feature live in that feature's `ui/` folder (for example `claim-table`, `status-journey`, `history-timeline`, `file-dropzone`, `status-chart`).

## Page anatomy

```
app-page-header            what is this page, primary action
.stack                     vertical rhythm of sections (--space-6)
  app-section-card         one topic per card, staggered entrance
    content                forms (.form-row), lists (.grid-auto), detail lists
```

## Accessibility

- Every interactive element is reachable by keyboard and has a visible focus style.
- Status is never shown by color alone (label plus color, icons are supplementary).
- The chart has a text alternative and a data table.
- Live regions announce loading and errors (`role="status"`, assertive snackbar for errors).
