# Progress log & session handoff

Read this first when resuming work. Update it at the end of every session (newest entry on top).

## Current state (2026-12-11)
- **Pushed, PR not opened yet: `feat/android-web-parity`: Android matches the web's everyday actions.** A method-aware
  comparison of the API calls the web screens make against the app's found 9 gaps, now added: policy
  cancel, policy number, expected commission (view and set), mark premium passed on, void a policy payment,
  commission receipts list and void, payment receipt PDF, full client ID, subscription payment history.
  `make android-check` green (55 unit tests, `ParityTest` new). All 9 tried on the emulator against the local
  stack (test agency "Parity Test Agency", parity.test@example.com, local only). Testing also found and fixed:
  adding a policy by hand failed because the form never asked for the class of insurance; class chips now use
  the pack's names (Motor PSV, WIBA) in the calculator too.
- Web-only on purpose: designs/branding, insurers and products, items, numbering, tax, Excel import, sign-up
  and onboarding (the app opens the web). Households, branches, client contacts, audit log and message
  templates exist in the API but neither client uses them.
- JDK 17 is installed with Homebrew: `export JAVA_HOME=/opt/homebrew/opt/openjdk@17` before `make android-check`.

## Earlier (2026-12-10)
- **In review: BrokerOS wordmark links to the landing page** on `feat/wordmark-home-link`: auth layout (all
  account pages) and the onboarding side panel (`/welcome`, since `/` loops a signed-in user back to onboarding).
  `HomeLink` in `components/brand/home-link.tsx`; E2E in `e2e/tests/landing.spec.ts`.
- Local dev stack was wiped (`down -v`) and rebuilt fresh on 2026-12-10 for owner testing before production.

## Earlier (2026-10-21)
- **In review: trial-only pricing** on `feat/trial-only-pricing`: Free plan removed, 14-day trial, then
  read-only until paid (migration 0015); founding discount monthly only. API, web, landing page, Android,
  help and docs updated.
- **In review: public landing page** on `feat/landing-page`: `/` shows it to signed-out visitors (proxy
  rewrite to `/welcome`), signed-in users still get the dashboard. Research, plan and motion budget in
  `docs/LANDING_PAGE.md`; E2E in `e2e/tests/landing.spec.ts`.
- **Merged:** document design gallery, the Android app (A1–A5, direct downloads, offline use, notifications,
  two-factor and M-Pesa setup). `main` was at 9f9a64e before this branch.
- **Landing follow-ups:** real testimonials and agent count once founding members exist; the root layout's
  client providers (React Query, toasts) ship about 240 KB of gzipped JS to the landing page too; moving them
  into the app layouts would make the public pages lighter.
- **Android next:** push notifications through FCM, when a Firebase project exists.
- **Waiting on the owner:**
  - a card for the Oracle VM, then deployment; the Android app is downloaded from `https://app.<domain>/download`;
  - the application ID and product name (D7), a privacy policy (D5), tax adviser sign-off (D4);
  - a Play Console account (later).

## Earlier (2026-10-16)
- **In review: in-app Help & guide** on `feat/help-centre` (`/help`, `components/help/`).

## Earlier state (2026-10-09)
- **Done: R2.5 plans and subscriptions** (PR #8, merged).
- **Done: R2.6 production setup** on `feat/r2-6-production`:
  - files: `compose.prod.yaml`, `deploy/`, runbook `docs/runbooks/deploy-vm.md`, ADR-0020 amendment;
  - rehearsed locally on ARM64.
- **Waiting on the owner:**
  - an Oracle Cloud account (needs a card) and an Ampere A1 VM;
  - Brevo SMTP login and key, and a verified sender.
  - Then follow the runbook (sections 1–4). The test domain is `<ip>.sslip.io`.
- **Next:** R2.5b (referrals, renewal reminders, receipts for our own billing).

## Earlier state (2026-10-08)
- **Done:**
  - R0 (M0–M2, W1);
  - **R1.1 agent CRM**, committed on `feat/r1-clients-leads`.
- **Done: R1.4 policy book & renewals** on `feat/r1-4-policies` (stacked on R1.3, not merged):
  - module `app/modules/policies` (README), migration 0007, ADR-0019;
  - web: `/policies`, `/policies/new` (from a quote, by hand, or as a renewal), `/policies/[id]`, `/renewals`;
    renewal mode in the new-quote form; client Policies tab; dashboard stats.
- **Done: R1.5 commission, book import, dashboard v2** on `feat/r1-5-commission` (stacked, not merged):
  - modules `app/modules/commissions` and `app/modules/imports` (READMEs), `app/calc/commission.py`;
  - migration 0008;
  - web: `/commission`, `/policies/import`, the commission panel on policies, the home "This year" section.
- **R1 (agent MVP) is complete.** Repo: https://github.com/kimutaiwycliff/insurance-quotation. `main` is
  protected (all CI jobs required, linear history); work goes through pull requests.
- **Done: R2.1 invoicing core** (PR #2, merged).
- **Done: R2.2** (PR #3, merged).
- **Done: R2.3 M-Pesa Daraja** (PR #6). Paystack is on hold.
- **In review: R2.4 optional eTIMS** on `feat/r2-4-etims-optional`.
- **Next:** R2.5 plans and billing (prices approved), R2.6 production (VM; a free test setup on Oracle Always
  Free or Neon + Render was discussed on 2026-10-09; the owner chooses).
- **Done: R1.2** (insurers, premium engine, KE pack pending sign-off, calculator) on `feat/r1-2-insurers-calc`
  (stacked, not merged, no remote). The notes below describe what it contains.
  - Backend done and tested, not yet committed at the time of writing:
    - `app/calc/pack.py` (pack model) and `app/calc/premium.py` (pure engine);
    - `app/jurisdictions/` (YAML packs `ke/2026.1` *pending sign-off*, `generic/2026.1`, loader);
    - golden scenarios `tests/golden/ke_premium.yaml` (14, hand-calculated, awaiting D4);
    - `app/modules/insurers` (insurers, products, `/jurisdiction-pack`, `/premium/calculate`,
      `/premium/compare`; commission hidden without `commission:read:*`);
    - migration 0005.
  - Web: Settings → Insurers & products, Premium calculator (Playwright journey green).
- **Done: R1.3 insurance quotes** on `feat/r1-3-quotes` (stacked, not merged). Built as planned:
  - **Backend** `app/modules/quotes`: Quote (client, class, risk snapshot, status draft|sent|accepted|declined|
    withdrawn, valid_until, number allocated on first send) and QuoteOption (product snapshot, breakdown
    JSON, client_total, internal commission JSON, position, recommended).
    - Create and recalculate via `insurers.service.calculate_product`.
    - Send: number, comparison PDF (DocumentView gets `options`), public link scopes view+accept, emailed.
      Register public target "quote" with html, download and choices.
    - Public accept and decline by option *position* (no ids), with acceptance evidence. Notify the owner;
      a linked lead goes to "quoted" on send.
    - Tenant flag `multi_insurer_quotes` (D5).
  - **Web:** quotes list, new quote from the client page, quote detail with send and withdraw; public page
    `/d/[token]` through a `/public-api` proxy (iframe html, download, accept/decline, view beacon).
  - **Test:** commission never appears in public HTML or PDF.
- **Env:** the `cadaster-upload` containers were stopped (with the user's OK) for Docker headroom. Restart:
  `docker start cadaster-upload_postgres cadaster-upload_minio cadaster-upload_redis`.

## Decisions made
| Date | Decision | Where |
|---|---|---|
| 2026-10-19 | Trial-only pricing: no Free plan; 14-day Agency trial, then read-only until paid; founding discount on monthly payments only | ADR-0025 amendment, docs/PRICING.md |
| 2026-10-09 | Test hosting on an Oracle Cloud Always Free ARM VM (same Compose stack as production); Brevo for email; restic backups to Oracle Object Storage | ADR-0020 amendment |
| 2026-10-09 | Plans enforced by the API (402 `plan_feature` / `plan_limit` / `subscription_inactive`); 30-day Agency trial; 7-day grace then read-only; billing by M-Pesa prompt, no auto-renew | ADR-0025 |
| 2026-10-08 | Payments by M-Pesa Daraja only (tenant's own shortcode); cards "coming soon"; Paystack on hold | ADR-0015 |
| 2026-10-08 | eTIMS optional at launch (manual reference); KRA integration later | ADR-0017 |
| 2026-10-08 | Hosting: one VM with Docker Compose (Caddy, off-site backups) | ADR-0020 |
| 2026-10-08 | Prices approved: Free / Agent KES 1,500 / Agency KES 4,500 (5 users) / Business KES 999; 30-day trial; founding 50% off | docs/PRICING.md |
| 2026-10-08 | Excel (.xlsx) imports with openpyxl + defusedxml | ADR-0001 amendment |
| 2026-10-08 | Daraja sandbox credentials: local `.env` (git-ignored) and GitHub Actions secrets `DARAJA_SANDBOX_*`, never in the repo | ADR-0015 |
| 2026-10-08 | R1 delivered in slices R1.1–R1.5; agents see only their own clients, leads and tasks | Plan A1.1, ADR-0007 |
| 2026-10-08 | ID/passport numbers encrypted in the application with keyed-hash lookup | ADR-0018 |
| 2026-10-07 | 2FA is **optional** for all roles (enforcement available through `MFA_ENFORCED_ROLES`, empty by default) | ADR-0007 |
| 2026-10-07 | M1 design: uuid5 tenant ids, per-request membership mirror, agent-first roles | ADR-0003/0006/0007 |
| 2026-10-07 | Target customer is **Kenyan insurance agents** (not brokers); Kenya only for now | Plan Amendment A1, ADR-0002 |
| 2026-10-07 | All plan recommendations approved: re-sequencing, Procrastinate, RustFS, Paystack-first, orval, Radix | ADR-0001/0002/0004/0005 |

## Still open (product owner / professionals)
- D1 legal entity (Kenyan only vs + foreign entity for Stripe/global tier)
- D4 tax adviser sign-off on KE pack values
- D5 lawyer opinion, including: may an agent represent several insurers per class?
- D7 brand, name and domain
- Long-lead applications to start: KRA eTIMS integrator certification, ODPC registration, Paystack, Daraja, Meta (WhatsApp), Africa's Talking, SES.

## Known quirks / gotchas
- Daraja: amounts are whole shillings; STK Query answers 4999 ("still under processing") until the customer
  responds; the sandbox cannot reach a localhost callback, so local prompts complete through the check job
  or the status poll.
- Runtime images apply Debian security updates and drop the package managers (npm/corepack/yarn in the Node
  images, the system pip/ensurepip in the Python image); CI's Trivy scan fails on fixable HIGH/CRITICAL CVEs in
  them. Scan locally: `docker run --rm -v /var/run/docker.sock:/var/run/docker.sock aquasec/trivy:0.70.0 image
  --severity CRITICAL,HIGH --ignore-unfixed <image>`.
- zsh: write `${name}:tag`, not `$name:tag` (`:s` is a zsh modifier), and `set -- $var` does not split words.
- SQLAlchemy 2.1 deprecates `Result.tuples()`, and tests treat warnings as errors: iterate rows directly.
- YAML 1.1: keys like `on`, `yes` and `no` parse as booleans (the pack field is `signed_on`, not `on`).
- Money and rates never accept JSON numbers: `AmountStr`/`RateStr` carry `NoFloat` (422 on floats).
- Pydantic `StringConstraints(to_upper=True, pattern=...)` checks the pattern *before* upper-casing; patterns
  must accept both cases.
- Scope helpers use a TypeVarTuple (`def _scoped[*Ts](stmt: Select[*Ts], ...)`) so aggregate selects type-check.
- Web: never use `crypto.randomUUID()` (missing on plain-HTTP origins such as http://web:3000 in E2E); use
  `randomId()`.
- Web: next-intl messages use ICU, so escape literal braces with apostrophes (`'{YYYY}'`).
- Web: axe cannot scan sandboxed iframes; the E2E helper excludes `iframe[sandbox]`.
- shadcn CLI once rewrote the `cn` import to an npm package named `cn` and installed it. Check `package.json`
  after running `shadcn add`.
- Docker Desktop disk: prune old build cache (`docker builder prune --filter until=72h`) if builds hit ENOSPC.
- aiobotocore: iterate the `StreamingBody` wrapper (`body.iter_chunks`), not the value returned by
  `async with body as x` (that is the raw aiohttp response).
- Email: build messages with `email.policy.SMTP` and `max_line_length=998`, so long List-Unsubscribe URLs are not
  folded or encoded.
- Integration test clients get a random client IP (per-IP rate limits would otherwise collide across tests).
- Local Postgres host port is **55432** (5432 is used by a Postgres already installed on the dev machine).
- Docker image sets `PYTHONPATH=/app` (needed by the `procrastinate` CLI).
- The test environment uses `READINESS_TIMEOUT_SECONDS=5` (cold connections under 8 xdist workers).
- RustFS runs as uid 10001 (tmpfs mounts in tests set uid/gid).
- Upgrading Procrastinate requires a new Alembic revision with its migration SQL (ADR-0004).
- `.claude/settings.local.json` sets `ECC_GATEGUARD=off` (local only, git-ignored).
- CI has not run on GitHub yet: no remote is configured.
- Auth service uses **pnpm 11** (`packageManager`), which refuses packages younger than 1 day
  (`minimumReleaseAge`). Run installs with `CI=true` in scripts (no TTY). esbuild builds are disabled in
  `apps/auth/pnpm-workspace.yaml`.
- Better Auth's `signJWT` sets `iat` only if the payload has it; the API requires `iat`.
- Enabling 2FA rotates the Better Auth session (new `set-auth-token`).
- The `.test` TLD is rejected by `EmailStr`: use `example.com` in tests.
- `db.tenant_scope`/`session_scope` are async **context managers**. They used to be generators, and a
  `return` inside `async for` silently rolled the transaction back.

## Session log
### 2026-10-21: trial-only pricing
Owner decided: no free tier, a 14-day trial only, founding discount not combined with yearly. Unpaid
tenants are plan `trial`; after the trial they keep the Agency features for reading but cannot write or
invite. Old Free tenants with an ended trial got a fresh 14 days in migration 0015.

### 2026-10-19: landing page
Researched 2026 landing trends (product-in-the-hero, restrained motion, CSS scroll-driven animation) and built `/` for visitors: hero demo of a WhatsApp quote being accepted and stamped, the sales sequence, renewals board, commission slip, documents, Android, Business plan, pricing with yearly switch and founding offer, questions. Lighthouse mobile: accessibility 100, best practices 100.

### 2026-10-08: public repo and CI
- Repo: https://github.com/kimutaiwycliff/insurance-quotation (public, `main` = M0..R1.5, fast-forwarded).
- First CI run failed on the image scan (base-image CVEs); fixed by hardening the runtime images.
### 2026-10-08: R1.5
- Commission (expected vs received, WHT, certificates), CSV book import with preview, dashboard v2.
- Fixed: activation evidence pack reference; renewal commission rate on renewal quotes.
### 2026-10-08: R1.3 and R1.4
- R1.3 quotes committed (API, web, docs).
- R1.4:
  - policy book with the "no premium, no cover" gate, recorded payments and the r.42 remittance task;
  - renewal board and the daily reminder job;
  - browser journeys: quote → policy, and the renewal board.
### 2026-10-08: R1.1
- Agent CRM backend (clients, households, contacts, activities, leads, tasks, dashboard, migration 0004,
  PII crypto, phone normalisation) and screens (clients, client 360°, leads board, tasks, dashboard).
### 2026-10-07: W1
- Built the web app (auth, onboarding, shell, settings, branding preview), the BFF, the orval client, Vitest/MSW
  tests and the Playwright and axe golden path. Fixed along the way: creating an organization did not set it
  active; `randomUUID` on insecure origins; Sonner toast contrast; axe hanging on sandboxed iframes.
### 2026-10-07: M2
- Made 2FA optional (ADR-0007) and committed M1 in 3 commits. Built M2: documents, rendering and templates,
  public links, email, notifications, migration 0003, ADR-0014/0023/0024, template guide and PDF runbook.
### 2026-10-07: M1
- Built the auth service, API auth/tenancy/RLS, permissions, audit, idempotency, concurrency, rate limiting,
  events, money, numbering, the E2E suite, ADRs and runbooks. Bugs found by tests and fixed: generator-based
  transaction scopes rolling back; ON CONFLICT target missing a second unique index; Luhn mod N with an odd
  alphabet.
### 2026-10-06 → 2026-10-07: review, plan, M0
- Reviewed `PROJECT_SPEC.md` with four research passes, then wrote `docs/SPEC_REVIEW.md` and `docs/IMPLEMENTATION_PLAN.md`.
- Moved the spec to `docs/PROJECT_SPEC.md` with an amendment banner.
- Built M0 and verified it with `make check`, `make test` (twice), `make audit` and `make up` (all 9 services healthy).
