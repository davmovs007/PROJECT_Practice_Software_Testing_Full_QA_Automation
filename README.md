# Practice Software Testing — QA Automation Framework

Production-style Java 17 QA automation framework for [Practice Software Testing / Toolshop](https://practicesoftwaretesting.com/) and its [Toolshop API v5 Swagger documentation](https://api.practicesoftwaretesting.com/api/documentation).

The framework is intentionally data-isolated: tests generate unique users and work only with their own carts, favourites, messages and invoices. It does not contain real credentials, tokens or an administrator account.

## Project overview

The project covers UI, functional, API, integration, smoke, regression, sanity, positive, negative, boundary-value, equivalence-partitioning, E2E, responsive, cross-browser, accessibility, baseline security and performance checks. UI tests use the public Angular Toolshop application; API tests use the documented public API.

| Area | Technology |
|---|---|
| Language/build | Java 17, Maven |
| UI | Selenium WebDriver 4.54, Selenium Manager, Page Object Model |
| API | Rest Assured, Jackson, JSON Schema Validator |
| Test runner/assertions | TestNG, AssertJ |
| Reporting | Allure TestNG, Allure Rest Assured |
| Diagnostics | SLF4J + Log4j2, screenshots, DOM, URL, browser logs |
| Data | Datafaker, JSON, properties, TestNG DataProviders, Apache POI helper |
| Accessibility | axe-core Selenium |
| CI | GitHub Actions smoke workflow |

## Research baseline (verified 2026-12-04)

The UI identifies itself as **Practice Software Testing — Toolshop v5.0**. Its public sitemap exposes `/`, `/contact`, and `/privacy`; the application navigation additionally exposes category, product, rentals, comparison, authentication, checkout and account routes. Protected account routes are deliberately tested without guessing that unauthenticated access is allowed.

Swagger identifies the API as **Toolshop API 5.0.0** (OpenAPI 3.2.0). The live specification contains **88 operations** and **33 component schemas**: 81 operations using GET/POST/PUT/PATCH/DELETE and 7 documented HTTP QUERY operations. The endpoint and schema tables below include all methods declared by the live specification.

## Architecture

```text
src/main/java/framework
├── api
│   ├── clients/          Rest Assured clients grouped by API domain
│   ├── models/request/   inline request bodies and payment/address details
│   ├── models/response/  inline response envelopes
│   ├── models/schemas/   one Java class per Swagger component schema (33)
│   └── specifications/   request specifications, auth, Allure REST filter
├── assertions/           reusable API/UI assertion helpers
├── components/           Header, filter sidebar, product card, pagination, footer
├── config/               typed configuration and property precedence
├── constants/            API paths, UI routes, viewports, sorting, payment methods
├── driver/               local/remote/BrowserStack WebDriver lifecycle
├── listeners/            TestNG logging and failure evidence capture
├── pages/                page objects; locators stay in page/component classes
└── utils/                data, JSON, timing, Allure attachments and known-issue evidence

src/test/java/tests
├── api/                  authentication, catalog, category, brand, cart, invoice, payment, other
├── ui/                   smoke, authentication, catalog, search, cart, checkout, profile, negative
├── integration/          UI/API consistency
├── e2e/                  customer journeys
├── accessibility/        axe-core checks
├── responsive/           desktop/laptop/tablet/mobile checks
├── crossbrowser/         Chrome, Firefox, Edge data-driven check
├── security/             safe input/auth/IDOR/header probes
├── performance/          API and UI SLA measurements (not load tests)
└── base/                 TestNG setup and shared API/UI test fixtures

src/test/resources
├── suites/               full, smoke, regression, api, ui, negative, e2e and specialised TestNG XMLs
├── schemas/              executable JSON schemas for implemented response assertions
├── testdata/             external JSON test data
└── config.properties     environment, browser and SLA defaults
```

`BasePage` centralises `click`, `type`, `getText`, `isDisplayed`, explicit/fluent waits, scrolling, select controls, attributes and document-ready waiting. It contains no `Thread.sleep`. `DriverFactory` supports Chrome, Firefox, Edge, Safari, Selenium Grid and BrowserStack only when the required external configuration is supplied.

## Test strategy

| Item | Decision |
|---|---|
| Scope | Public Toolshop UI and all Swagger v5 operations represented by clients; public test environment only. |
| Objectives | Detect broken customer flows, invalid input handling, contract regressions, auth failures, accessibility blockers and latency regressions. |
| Approach | Risk-based: smoke first, then API/UI regression, isolated data setup, contract/schema assertions and UI/API comparisons. |
| Environment | `https://practicesoftwaretesting.com`, `https://api.practicesoftwaretesting.com`, Java 17+, headless Chrome by default. |
| Entry criteria | Site/API reachable, Maven dependencies resolvable, a supported browser available. |
| Exit criteria | Selected suite completes; failures have Allure evidence; only confirmed defects are entered as known issues. |
| Risks | Shared public sandbox data changes; changing catalogue data; rate limiting; privileged Swagger operations have no safe admin credentials. |
| Limitations | No destructive/load/security attacks. Positive administrator-only operations are not faked: clients exist, while those cases remain planned until a dedicated disposable admin tenant is supplied. |

### Test types and groups

`smoke`, `regression`, `sanity`, `functional`, `negative`, `positive`, `api`, `ui`, `integration`, `e2e`, `security`, `accessibility`, `performance`, plus `bva`, `ep`, `responsive` and `crossbrowser` are used in TestNG annotations. Smoke excludes full purchase E2E and invoice creation; it remains fast and safe enough for push/PR CI.

TestNG suite/class/method lifecycle hooks, data providers, XML parameters, listeners, groups and parallel execution are configured. `dependsOnMethods` is intentionally not used: tests provision their own data and must remain independently runnable so failures do not cascade or become order-dependent. Multi-step user journeys are modelled as single E2E tests.

The performance tests measure individual page/API timings against configured thresholds. The supplied `toolshop_load_test.jmx` is only a JMeter starting point; no timing check is labelled as load testing.

## Complete test cases

### Conventions

Every case below has the required fields. The table is a reusable case inventory: **Actual Result** points to the Allure execution evidence and the per-run status is recorded in the execution report, not hard-coded here. The validation snapshot below records the latest suite totals and confirmed external defects. Automated cases have an Allure `@Description` with the same ID. `DP` means a TestNG DataProvider runs each listed representative partition independently.

| Test Case ID | Test Case Title | Test Type | Priority | Preconditions | Test Data | Test Steps | Expected Result | Actual Result | Status | Automation Status |
|---|---|---|---|---|---|---|---|---|---|---|
| TC-UI-001 | Home catalogue loads | Smoke, positive | Critical | Site available | None | Open `/` | Banner, filters and cards are visible | Run-time evidence | Not Run | Automated |
| TC-UI-002 | Product detail opens | Smoke, positive | Critical | In-stock item exists | First in-stock product | Open card | Name, positive price and Add to Cart are available | Run-time evidence | Not Run | Automated |
| TC-UI-003 | Existing product search | Smoke, functional | High | Home open | `Pliers` | Search | Matching results and search caption appear | Run-time evidence | Not Run | Automated |
| TC-UI-004 | Add item and open cart | Smoke, functional | Critical | In-stock item exists | First in-stock product | Add item; open cart | Badge becomes 1 and selected item is in cart | Run-time evidence | Not Run | Automated |
| TC-UI-005 | Main navigation | Smoke, sanity | Critical | Home open | None | Visit category, login, register, contact | Each target URL is reached | Run-time evidence | Not Run | Automated |
| TC-UI-006 | Empty/non-empty category state | Smoke, resilience | High | Home open | `hand-tools` | Navigate through header | Cards are shown or the explicit `category-empty` state is shown | Run-time evidence | Not Run | Automated |
| TC-UI-007 | Valid login and logout | Positive, authentication | Critical | Isolated registered user | Valid user | Login; logout | Account/user menu appears; session clears on logout | Run-time evidence | Not Run | Automated |
| TC-UI-008 | Wrong password login | Negative | High | Login page | Registered email + wrong password | Submit login | Visible error; URL/session unchanged | Run-time evidence | Not Run | Automated |
| TC-UI-009 | Unknown-email login | Negative | High | Login page | Unique unregistered email | Submit login | Authentication error is visible | Run-time evidence | Not Run | Automated |
| TC-UI-010 | Blank login validation | Negative, validation | High | Login page | Empty fields | Submit form | Required field errors are visible | Run-time evidence | Not Run | Automated |
| TC-UI-011 | Forgot-password request | Functional | Medium | Login page | Registered email | Open/reset form; submit | Confirmation alert is visible | Run-time evidence | Not Run | Automated |
| TC-UI-012 | Valid registration | Positive, smoke | Critical | Register page | Faker user | Submit valid form | Redirect to login succeeds | Run-time evidence | Not Run | Automated |
| TC-UI-013 | Duplicate registration | Negative | High | Existing user | Existing email | Submit registration | Duplicate/validation error appears | Run-time evidence | Not Run | Automated |
| TC-UI-014 | Blank registration validation | Negative | High | Register page | Empty form | Submit form | Required field errors are visible | Run-time evidence | Not Run | Automated |
| TC-UI-015 | Invalid-email partitions | Negative, EP | High | Register page | DP: malformed emails | Submit each form | Invalid email is rejected without account creation | Run-time evidence | Not Run | Automated |
| TC-UI-016 | Invalid password boundaries | Negative, BVA/EP | High | Register page | DP: short/invalid passwords | Submit each form | Password-policy error is visible | Run-time evidence | Not Run | Automated |
| TC-UI-017 | Price sorting | Functional | High | Catalogue loaded | Price ascending/descending | Select sort | Returned card prices are ordered correctly | Run-time evidence | Not Run | Automated |
| TC-UI-018 | Name sorting | Functional | Medium | Catalogue loaded | Name A–Z/Z–A | Select sort | Returned card names are ordered correctly | Run-time evidence | Not Run | Automated |
| TC-UI-019 | Pagination | Functional | Medium | Catalogue loaded | Page 2, when exposed | Navigate to page 2 when available | Page changes and product set updates; a one-page catalogue has no page-2 control | Page indicator changes to 2, but the same nine products remain visible in the verified run | Not Run | Automated |
| TC-UI-020 | Brand filter | Functional | High | Catalogue loaded | Existing brand | Apply checkbox | All visible cards match selected brand | Run-time evidence | Not Run | Automated |
| TC-UI-021 | Eco-friendly filter | Functional | Medium | Catalogue loaded | Eco filter | Apply checkbox | Visible products are eco-friendly | Run-time evidence | Not Run | Automated |
| TC-UI-022 | Pliers category | Functional | High | Category is available | `pliers` (leaf category with products in live API data) | Open category | Category title and product cards load | See the clean UI suite's Allure result; this check passed in the latest run | Not Run | Automated |
| TC-UI-023 | Rentals | Functional | Medium | Rentals route available | None | Open rentals | Rental items are rendered | Run-time evidence | Not Run | Automated |
| TC-UI-024 | Product comparison | Functional | Medium | At least two products | Two distinct products | Add both; open comparison | Comparison table includes both products or the explicit empty state is rendered | Run-time evidence | Not Run | Automated |
| TC-UI-025 | Existing search | Positive, EP | High | Home open | DP existing terms | Search each | Matching product names are returned | Run-time evidence | Not Run | Automated |
| TC-UI-026 | Non-existing search | Negative, EP | Medium | Home open | Unique nonsense text | Search | Explicit no-results state is shown | Run-time evidence | Not Run | Automated |
| TC-UI-027 | Reset search | Functional | Medium | Search applied | Existing term | Clear/reset search | Full catalogue returns | Run-time evidence | Not Run | Automated |
| TC-UI-028 | Long search boundary | BVA | Medium | Home open | 256-character text | Submit search | Query is retained by the field and the page remains usable; no undocumented result is assumed | Run-time evidence | Not Run | Automated |
| TC-UI-029 | Cart quantity and total | Positive | High | In-stock item exists | Quantity 2 | Add; change qty | Item quantity and total recalculate | Run-time evidence | Not Run | Automated |
| TC-UI-030 | Remove cart item | Functional | High | Cart has item | First cart line | Remove item | Empty-cart state appears | Run-time evidence | Not Run | Automated |
| TC-UI-031 | Empty-cart checkout | Negative | High | Empty cart | None | Open checkout | Progression to order is unavailable | Run-time evidence | Not Run | Automated |
| TC-UI-032 | Minimum quantity boundary | BVA | Medium | Product detail open | Quantity 1 | Try decrement | Quantity remains at allowed minimum | Run-time evidence | Not Run | Automated |
| TC-UI-033 | Authenticated COD checkout | E2E, positive | Critical | Isolated account/cart | Valid address, COD | Checkout all steps | Invoice/confirmation is created | Run-time evidence | Not Run | Automated |
| TC-UI-034 | Guest card checkout | E2E, positive | Critical | Cart has item | Valid guest/card data | Checkout all steps | Invoice/confirmation is created | Run-time evidence | Not Run | Automated |
| TC-UI-035 | Checkout sign-in error | Negative | High | Checkout step 2 | Invalid credentials | Sign in | Error displayed; checkout not authenticated | Run-time evidence | Not Run | Automated |
| TC-UI-036 | Profile update | Functional | High | Signed-in isolated user | Changed profile data | Update profile | Persisted fields match input | Run-time evidence | Not Run | Automated |
| TC-UI-037 | Favourite lifecycle | Functional | Medium | Signed-in isolated user | First product | Add, verify, remove | Favourite is added then removed | Run-time evidence | Not Run | Automated |
| TC-UI-038 | Valid contact | Positive | Medium | Contact page | Faker message | Submit form | Confirmation alert appears | Run-time evidence | Not Run | Automated |
| TC-UI-039 | Blank contact | Negative | Medium | Contact page | Empty form | Submit form | Required field messages appear | Run-time evidence | Not Run | Automated |
| TC-UI-040 | Unauthenticated protected-route content | Security, negative | High | Logged out | `/account` and account subroutes | Navigate directly to each route | No account content is rendered; public UI may retain the requested URL or route to login | Run-time evidence | Not Run | Automated |

| Test Case ID | Test Case Title | Test Type | Priority | Preconditions | Test Data | Test Steps | Expected Result | Actual Result | Status | Automation Status |
|---|---|---|---|---|---|---|---|---|---|---|
| TC-API-001–013 | Registration, login, me, refresh, logout, reset and password change | API; positive/negative/BVA | Critical–Medium | API reachable | Isolated Faker users; valid/invalid credentials | Call corresponding `/users/*` operation | Documented success/error code, headers, JSON fields and state transition | Run-time evidence | Not Run | Automated; DP variants are independent |
| TC-API-014–017 | Own-user read/patch and user authorisation | API, security | High | Isolated authenticated user | Own/invalid token | Call `/users`, `/users/{id}` | Own profile works; list/unauth access is rejected | Run-time evidence | Not Run | Automated |
| TC-API-018–019 | TOTP setup/invalid verification | API | Medium | Isolated authenticated user | Invalid six-digit code | Setup then verify | Setup returns data; invalid code returns 400 | Run-time evidence | Not Run | Automated |
| TC-API-020–029 | Products list/detail/search/filter/sort/related/delete auth | API; positive/negative | High | Public catalogue reachable | Existing ID, invalid ID, filter/sort values | Call `/products*` | Contract, pagination and business filters match request; bad ID/token is rejected | Run-time evidence | Not Run | Automated |
| TC-API-030–033 | Product specs and images | API | Medium | Existing product | Product/spec IDs | Call specs/image operations | Read contracts are valid; unauthenticated spec write is rejected | Run-time evidence | Not Run | Automated |
| TC-API-034–039 | Categories tree/list/search and validation/auth | API | High | API reachable | Existing/invalid category data | Call `/categories*` | Trees/search work; invalid create/auth delete produces safe error | Run-time evidence | Not Run | Automated |
| TC-API-040–045 | Brands list/detail/search and validation/auth | API | High | API reachable | Existing/invalid brand data | Call `/brands*` | Read/search works; invalid create/auth delete produces safe error | Run-time evidence | Not Run | Automated |
| TC-API-046–048 | Cart CRUD and invalid quantity | API, BVA | Critical | In-stock product exists | Qty 2, 4, -1 | Create/add/read/update/delete cart | Full own-cart lifecycle works; invalid quantity rejected | Run-time evidence | Not Run | Automated |
| TC-API-049–052 | Auth/guest invoices and access/invalid cart | API | Critical | Cart/user as required | Valid and invalid cart IDs | Create/read invoice operations | Valid invoice is retrievable; no token/bad cart fails safely | Run-time evidence | Not Run | Automated |
| TC-API-053–056 | Payment variants and gift-card input boundaries | API, positive, BVA | High | API reachable | Five documented methods; boundary strings | Call `/payment/check` | Documented methods respond successfully; gift-card fields are strings without documented length/pattern rules | Run-time evidence | Not Run | Automated |
| TC-API-057–058 | Auth and guest billing-address partitions | API, BVA | High | Cart with product | DP missing/invalid billing fields | Create invoice | Validation outcome and known defect evidence are asserted | Run-time evidence | Not Run | Automated |
| TC-API-065–068 | Guest/auth contact messages and validation/auth | API | Medium | API reachable | Valid/empty message | Call `/messages` | Message flow works; empty/unauth request is rejected | Run-time evidence | Not Run | Automated |
| TC-API-069–070 | Favourite lifecycle and unauth access | API | Medium | Isolated authenticated user | Existing product | Add/list/get/delete favourite | Own favourite lifecycle works; guest is rejected | Run-time evidence | Not Run | Automated |
| TC-API-071–074 | Postcode, SSE and report authentication | API | Medium | API reachable | NL postcode, invalid query, stream options | Call endpoint | Contract/content type is valid; reports demand auth | Run-time evidence | Not Run | Automated |
| TC-API-075 | Brand search via QUERY | API, positive | Medium | API reachable | `{"q":"Forge"}` | Send QUERY `/brands/search` | 200 JSON array | Not Run | Not Run | Automated |
| TC-API-076 | Category tree via QUERY | API, positive | Medium | API reachable | `{"by_category_slug":"hand-tools"}` | Send QUERY `/categories/tree` | 200 JSON array | Not Run | Not Run | Automated |
| TC-API-077 | Category search via QUERY | API, positive | Medium | API reachable | `{"q":"tools"}` | Send QUERY `/categories/search` | 200 JSON array | Not Run | Not Run | Automated |
| TC-API-078 | Authenticated invoice search via QUERY | API, positive | Medium | Isolated registered user | Query with no expected match | Send QUERY `/invoices/search` with bearer token | 200 JSON response for the caller's invoice search | Not Run | Not Run | Automated |
| TC-API-079 | Product filtering via QUERY | API, positive | High | API reachable | `{"sort":"price,asc","page":"1"}` | Send QUERY `/products` | 200 JSON response with product data | Not Run | Not Run | Automated |
| TC-API-080 | Product search via QUERY | API, positive | High | API reachable | `{"q":"Pliers","page":"1"}` | Send QUERY `/products/search` | 200 JSON response with matching product data | Not Run | Not Run | Automated |
| TC-API-081 | Unauthenticated user search via QUERY | API, negative, security | High | No token | `{"q":"Jane"}` | Send QUERY `/users/search` | 401 Unauthorized | Not Run | Not Run | Automated |
| TC-API-082 | Unauthenticated invoice search via QUERY | API, negative, security | High | No token | `{"q":"INV"}` | Send QUERY `/invoices/search` | 401 Unauthorized | Not Run | Not Run | Automated |
| TC-INT-001–005 | Product/search/category/user/order UI/API consistency | Integration | High | UI/API reachable | Isolated user/order where required | Compare UI with endpoint response | Displayed entity values agree with API source | Run-time evidence | Not Run | Automated |
| TC-E2E-001–003 | Purchase; registration/account; browse/filter/sort | E2E | Critical–Medium | Site reachable | Isolated user + product | Complete named journey | Final cart/order/profile/product state matches journey | Run-time evidence | Not Run | Automated |
| TC-SEC-001–006 | SQLi, forged JWT, IDOR, error leakage and XSS | Security, negative | Critical–High | Public sandbox only | Non-destructive payloads | Submit payload/request | Input is safely handled; no access, alert or stack trace leak | Run-time evidence | Not Run | Automated |
| TC-ACC-001 | axe WCAG critical scan | Accessibility | High | Browser available | `/`, auth, contact/catalog routes | Run axe scan per DP route | No critical axe violations | Run-time evidence | Not Run | Automated |
| TC-RESP-001–002 | Catalogue/login desktop through mobile | Responsive | High | Browser available | 1920×1080, 1366×768, 768×1024, 390×844 | Resize; inspect layout/navigation | No unintended horizontal overflow; controls remain usable | Run-time evidence | Not Run | Automated |
| TC-CB-001 | Cross-browser catalogue | Cross-browser | High | Chrome/Firefox/Edge installed | Browser DP | Open home/catalog | Core catalogue renders in each selected browser | Run-time evidence | Not Run | Automated |
| TC-PERF-001–002 | API and UI timing | Performance | Medium | Service reachable | Configured SLA | Measure calls/page navigation | Each measured result meets configured threshold | Run-time evidence | Not Run | Automated |
| TC-MAN-001 | Keyboard-only checkout | Accessibility manual | High | Cart with item | Keyboard | Tab/Shift+Tab/Enter through checkout | Focus order, visibility and activation are usable | Run-time evidence | Not Run | Manual |
| TC-MAN-002 | Screen-reader semantic review | Accessibility manual | Medium | Browser + screen reader | NVDA/VoiceOver | Navigate heading/forms/cart | Announced names, labels and status messages are meaningful | Run-time evidence | Not Run | Manual |
| TC-MAN-003 | Visual contrast review | Accessibility manual | Medium | Target devices | Browser zoom/themes | Inspect text and controls | Contrast/zoom behavior meets agreed WCAG target | Run-time evidence | Not Run | Manual |
| TC-MAN-004 | Email reset delivery | Integration manual | Medium | Controlled mailbox | Registered test email | Request password reset | Mail content, expiry and reset link work; no personal data exposed | Run-time evidence | Not Run | Manual |
| TC-MAN-005 | Real payment-provider integration | Integration manual | Critical | Approved payment sandbox | Provider test account | Complete provider transaction | Provider contract and reconciliation are correct | Run-time evidence | Not Run | Manual |
| TC-MAN-006 | Administrator CRUD approval | Security/manual | Critical | Disposable admin tenant | Admin credentials | Create/update/delete admin resources | Role permissions and cleanup meet policy | Run-time evidence | Not Run | Planned — authority required |

## API documentation coverage

`Automated` means at least the documented positive or negative behaviour is executed. `Partial` means the client is implemented but a safe positive privileged mutation is intentionally not claimed without administrator credentials. The rows are the current Swagger paths and methods.

| Method | Endpoint | Description | Positive Tests | Negative Tests | Automation Status |
|---|---|---|---|---|---|
| GET/POST | `/brands` | List/create brands | GET TC-API-040 | Invalid create TC-API-044 | Partial |
| GET/PUT/PATCH/DELETE | `/brands/{brandId}` | Brand by id | GET TC-API-041 | 404/delete auth TC-API-042/045 | Partial |
| GET | `/brands/search` | Brand search | TC-API-043 | — | Automated |
| QUERY | `/brands/search` | Brand search with JSON criteria | TC-API-075 | — | Automated |
| POST | `/carts` | Create cart | TC-API-046 | — | Automated |
| POST | `/carts/{id}` | Add cart item | TC-API-046 | TC-API-048 | Automated |
| GET/DELETE | `/carts/{cartId}` | Read/delete cart | TC-API-046 | TC-API-047 | Automated |
| PUT | `/carts/{cartId}/product/quantity` | Change quantity | TC-API-046 | TC-API-048 | Automated |
| DELETE | `/carts/{cartId}/product/{productId}` | Remove cart item | TC-API-046 | — | Automated |
| GET | `/categories/tree` | Category tree | TC-API-034 | — | Automated |
| QUERY | `/categories/tree` | Category tree with JSON criteria | TC-API-076 | — | Automated |
| GET | `/categories/tree/{categoryId}` | Category tree node | TC-API-036 | — | Automated |
| GET/POST | `/categories` | List/create categories | TC-API-035 | TC-API-038 | Partial |
| GET | `/categories/search` | Category search | TC-API-037 | — | Automated |
| QUERY | `/categories/search` | Category search with JSON criteria | TC-API-077 | — | Automated |
| PUT/PATCH/DELETE | `/categories/{categoryId}` | Category mutation | — | Delete auth TC-API-039 | Partial |
| GET/POST | `/messages` | List/send contacts | TC-API-065/066 | TC-API-067/068 | Partial |
| GET | `/messages/{messageId}` | Message detail | — | — | Planned |
| POST | `/messages/{messageId}/attach-file` | Attach contact file | — | — | Planned |
| POST | `/messages/{messageId}/reply` | Reply to message | — | — | Planned |
| PUT | `/messages/{messageId}/status` | Set message status | — | — | Planned |
| GET/POST | `/favorites` | List/add favourite | TC-API-069 | TC-API-070 | Automated |
| GET/DELETE | `/favorites/{favoriteId}` | Read/delete favourite | TC-API-069 | — | Automated |
| GET | `/images` | List images | TC-API-033 | — | Automated |
| GET/POST | `/invoices` | List/create invoice | TC-API-049 | TC-API-051/052/057 | Partial |
| POST | `/invoices/guest` | Create guest invoice | TC-API-050 | TC-API-058 | Automated |
| GET/PUT/PATCH | `/invoices/{invoiceId}` | Invoice detail/mutation | GET TC-API-049 | — | Partial |
| PUT | `/invoices/{invoiceId}/status` | Set invoice status | — | — | Planned |
| GET | `/invoices/{invoice_number}/download-pdf` | Download PDF | — | — | Planned |
| GET | `/invoices/{invoice_number}/download-pdf-status` | PDF status | TC-API-049 | — | Automated |
| GET | `/invoices/search` | Invoice search | — | — | Planned |
| QUERY | `/invoices/search` | Invoice search with JSON criteria | TC-API-078 | TC-API-082 | Automated |
| POST | `/payment/check` | Validate payment details | TC-API-053 | TC-API-054–056 | Automated |
| GET | `/postcode-lookup` | Address lookup | TC-API-071 | TC-API-072 | Automated |
| GET/POST | `/products` | List/create products | TC-API-020,026–028 | — | Partial |
| QUERY | `/products` | Filter products with JSON criteria | TC-API-079 | — | Automated |
| GET/PUT/PATCH/DELETE | `/products/{productId}` | Product detail/mutation | TC-API-021 | TC-API-022/029 | Partial |
| GET | `/products/{productId}/related` | Related products | TC-API-023 | — | Automated |
| GET | `/products/search` | Product search | TC-API-024 | TC-API-025 | Automated |
| QUERY | `/products/search` | Product search with JSON criteria | TC-API-080 | — | Automated |
| GET/POST | `/products/{productId}/specs` | Product specs | TC-API-030 | TC-API-032 | Partial |
| GET/PUT/DELETE | `/products/{productId}/specs/{specId}` | Product spec detail/mutation | — | — | Planned |
| GET | `/product-specs/names` | Distinct spec names | TC-API-031 | — | Automated |
| GET | `/reports/total-sales-per-country` | Sales by country | — | TC-API-074 | Partial |
| GET | `/reports/top10-purchased-products` | Top purchased products | — | TC-API-074 | Partial |
| GET | `/reports/top10-best-selling-categories` | Top selling categories | — | TC-API-074 | Partial |
| GET | `/reports/total-sales-of-years` | Sales by years | — | TC-API-074 | Partial |
| GET | `/reports/average-sales-per-month` | Monthly average | — | TC-API-074 | Partial |
| GET | `/reports/average-sales-per-week` | Weekly average | — | TC-API-074 | Partial |
| GET | `/reports/customers-by-country` | Customers by country | — | TC-API-074 | Partial |
| GET | `/sales-stream` | SSE sales feed | TC-API-073 | — | Automated |
| POST | `/totp/setup` | Set up TOTP | TC-API-018 | — | Automated |
| POST | `/totp/verify` | Verify TOTP | — | TC-API-019 | Automated |
| GET | `/users` | List users | — | TC-API-016 | Partial |
| POST | `/users/register` | Register user | TC-API-001 | TC-API-002/003/003E | Automated |
| POST | `/users/login` | Login | TC-API-004 | TC-API-005–007 | Automated |
| POST | `/users/forgot-password` | Request reset | TC-API-012 | — | Automated |
| POST | `/users/change-password` | Change password | TC-API-013 | — | Automated |
| GET | `/users/me` | Current user | TC-API-008 | TC-API-009 | Automated |
| GET | `/users/logout` | Logout | TC-API-011 | — | Automated |
| GET | `/users/refresh` | Refresh token | TC-API-010 | — | Automated |
| GET/PUT/PATCH/DELETE | `/users/{userId}` | User by id/mutation | TC-API-014/015 | TC-API-017 | Partial |
| GET | `/users/search` | User search | — | — | Planned |
| QUERY | `/users/search` | User search with JSON criteria | — | TC-API-081 | Automated (auth rejection) |

### Swagger schema ↔ Java model coverage

All 33 Swagger component schemas are implemented as separate classes in `framework.api.models.schemas`. `AddressRequest`, `AddressResponse` and `PaymentDetails` model documented inline objects and polymorphic payment payloads; they are not counted as invented Swagger components.

| Swagger Schema | Java Class | Fields Covered | Status |
|---|---|---|---|
| BankTransferDetails | `BankTransferDetails` | bank_name, account_name, account_number | Implemented |
| BrandRequest | `BrandRequest` | name, slug | Implemented |
| BrandResponse | `BrandResponse` | id, name, slug | Implemented |
| BuyNowPayLaterDetails | `BuyNowPayLaterDetails` | monthly_installments | Implemented |
| CartItemResponse | `CartItemResponse` | id | Implemented |
| CartResponse | `CartResponse` | id | Implemented |
| CashOnDeliveryDetails | `CashOnDeliveryDetails` | empty object | Implemented |
| CategoryRequest | `CategoryRequest` | name, slug, parent_id | Implemented |
| CategoryResponse | `CategoryResponse` | id, parent_id, name, slug, sub_categories | Implemented |
| CategoryTreeResponse | `CategoryTreeResponse` | id, parent_id, name, slug, sub_categories | Implemented |
| ContactReplyResponse | `ContactReplyResponse` | message, id, created_at, user | Implemented |
| ContactRequest | `ContactRequest` | name, email, subject, message | Implemented |
| ContactRequestAuthenticated | `ContactRequestAuthenticated` | name, subject, message | Implemented |
| ContactResponse | `ContactResponse` | name, email, subject, message, status, id, created_at | Implemented |
| ContactResponseAuthenticated | `ContactResponseAuthenticated` | ContactResponse + user_id | Implemented |
| ContactResponseFull | `ContactResponseFull` | ContactResponseAuthenticated + user, replies | Implemented |
| CreditCardDetails | `CreditCardDetails` | credit_card_number, expiration_date, cvv, card_holder_name | Implemented |
| DownloadResponse | `DownloadResponse` | id, name, type, status, filename | Implemented |
| FavoriteRequest | `FavoriteRequest` | product_id | Implemented |
| FavoriteResponse | `FavoriteResponse` | product_id, user_id, id | Implemented |
| FavoriteWithProductResponse | `FavoriteWithProductResponse` | FavoriteResponse + product | Implemented |
| GiftCardDetails | `GiftCardDetails` | gift_card_number, validation_code | Implemented |
| ImageResponse | `ImageResponse` | by_name, by_url, source_name, source_url, file_name, title, id | Implemented |
| InvoiceLineResponse | `InvoiceLineResponse` | id, invoice_id, product_id, amounts, quantity, product | Implemented |
| InvoiceRequest | `InvoiceRequest` | billing fields, payment_method, payment_details, cart_id | Implemented |
| InvoiceResponse | `InvoiceResponse` | id/user/date/number/billing/amounts/status/lines/created_at | Implemented |
| PaymentRequest | `PaymentRequest` | payment_method, payment_details | Implemented |
| ProductRequest | `ProductRequest` | name, description, price, category/brand/image, flags, co2 | Implemented |
| ProductResponse | `ProductResponse` | id/name/description/price/flags/co2/brand/category/image | Implemented |
| ProductSpecRequest | `ProductSpecRequest` | product_id, spec_name, spec_value, spec_unit | Implemented |
| ProductSpecResponse | `ProductSpecResponse` | id, product_id, spec_name, spec_value, spec_unit | Implemented |
| UserRequest | `UserRequest` | first/last name, address, phone, dob, password, email | Implemented |
| UserResponse | `UserResponse` | identity/address/contact/provider/TOTP/status/audit fields | Implemented |

## Running tests

Use JDK 17 or later and Maven 3.9+.

```bash
mvn clean test
mvn clean test -DsuiteXmlFile=src/test/resources/suites/smoke.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/regression.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/api.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/ui.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/negative.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/e2e.xml
```

Useful overrides:

```bash
mvn clean test -DsuiteXmlFile=src/test/resources/suites/ui.xml -Dbrowser=firefox -Dheadless=false
mvn clean test -DsuiteXmlFile=src/test/resources/suites/crossbrowser.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/accessibility.xml
mvn clean test -DsuiteXmlFile=src/test/resources/suites/performance.xml
```

The suite path is intentionally explicit: Maven's `suiteXmlFile` property defaults to `src/test/resources/suites/testng.xml` in `pom.xml`.

## Allure and diagnostics

Install the Allure command-line tool using your operating system's package manager. After any Maven execution:

```bash
mvn allure:report
allure open target/allure-report
# or: allure serve target/allure-results
```

On UI failures the listener attaches a PNG screenshot, current URL, page source, browser console log when supported, and stack trace. REST Assured attaches requests and responses through `AllureRestAssured`. Execution logs are written to `target/logs/test-execution.log`.

## Coverage baseline

This table is intentionally not an execution report. Counts/results are generated by TestNG/Allure at run time; recording them here would quickly become false.

| Module | Total Test Cases | Automated | Manual | Passed | Failed | Blocked | Coverage |
|---|---:|---:|---:|---:|---:|---:|---:|
| UI/customer flows | 40 | 40 | 0 | Not Run | Not Run | Not Run | Baseline inventory |
| API contract/behaviour | 74+ including DataProviders | 74+ | 0 | Not Run | Not Run | Not Run | Partial; privileged positive mutations pending |
| Integration | 5 | 5 | 0 | Not Run | Not Run | Not Run | Implemented journeys |
| E2E | 3 | 3 | 0 | Not Run | Not Run | Not Run | Implemented journeys |
| Security | 6 | 6 | 1 | Not Run | Not Run | Not Run | Safe baseline only |
| Accessibility | 1 route-template/DP | 1 | 3 | Not Run | Not Run | Not Run | Automated axe + manual review |
| Responsive/cross-browser | 3 templates/DP | 3 | 0 | Not Run | Not Run | Not Run | Browser availability dependent |
| Performance | 2 | 2 | 0 | Not Run | Not Run | Not Run | SLA checks, not load testing |

### Latest validation snapshot

| Run | Result | Notes |
|---|---:|---|
| Maven compile | Pass | Java 17 compilation succeeded. |
| API suite | 105/105 passed | Includes the 7 Swagger QUERY operations; 105 executions include data-driven cases. |
| Smoke suite | 17/17 passed | Includes UI and API smoke cases. |
| UI suite | 55/66 passed in the latest clean full run | Eleven failures: axe violation, unchanged products after selecting page 2, malformed-email validation, six UI setup calls received API 500 instead of expected 201, and two cart cases could not find the navigation cart control after setup failed. The remote service was intermittently unavailable; see Surefire/Allure evidence. |

The UI inventory status column is not an assertion that the above run passed; use the timestamped Surefire/Allure results for per-test outcomes.

## Known issues and environment limitations

Only issues supported by the live specification or a reproduced UI audit are listed. API probes use isolated test data; the accessibility finding is in the public application and cannot be fixed in this framework repository.

| Bug ID | Title | Steps to Reproduce | Expected Result | Actual Result | Severity | Priority | Status |
|---|---|---|---|---|---|---|---|
| BUG-API-001 | Unknown payment method accepted | POST `/payment/check` with `payment_method=crypto-coin` | 4xx validation response | Current probe records successful payment response | Medium | High | Confirmed by tagged probe |
| BUG-API-002 | Malformed email can be registered | POST `/users/register` with a non-email address | Validation error and no account creation | API probe records HTTP 201 and a created user | High | High | Confirmed by tagged probe |
| BUG-API-004 | Required billing values accepted in selected cases | Create auth/guest invoice without state or postal code | 4xx validation response | Current probe records a created invoice | High | High | Confirmed by tagged probe |
| BUG-UI-001 | Unlabeled button on authentication forms | Open `/auth/login` or `/auth/register`; run axe-core | Every button has an accessible name (WCAG 4.1.2) | Axe reports a critical `button-name` violation for an empty `.btn-outline-secondary` button | High | High | Reproduced 2026-12-04; external application |
| BUG-UI-002 | Pagination changes indicator without changing products | Open `/`; select page 2 | Page 2 displays a different product set | Page indicator changes to 2, but the same nine products remain visible | Medium | High | Reproduced 2026-12-04; external application |

The public catalogue is mutable. A category may validly show no products; tests assert a deterministic product-or-explicit-empty state instead of inventing an availability guarantee.

## CI/CD

[`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs the smoke suite on `push` and `pull_request` for `main`/`master`, uses JDK 17 and headless Chrome, and uploads Allure results, report output and logs regardless of the test result.
