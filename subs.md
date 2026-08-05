# Subscription Plans Across The Current Codebase

This file collects the current subscription/pricing definitions that are spread across the project. The goal is to make it easier to design one final database-backed catalog for the four intended plans:

- Free
- Basic
- Agency
- Enterprise

## Big Picture

There are currently several different sources for plan names, prices, credits, limits, and features.

The `subscriptionplans` MongoDB collection exists, but current code search did not find active usage of that collection. The app currently uses hardcoded plan definitions in frontend and backend files, plus the `subscriptions` collection for each user/workspace active plan.

## Database Collections

### `subscriptionplans`

Seen in MongoDB Compass. This appears to be a plan catalog collection, but it is not currently wired into the app code.

Current documents visible in Compass:

| name | displayName | description | sortOrder | isActive |
| --- | --- | --- | --- | --- |
| `Free` | `Free Plan` | `Perfect for getting started with basic course creation and learning` | 1 | true |
| `Pro` | `Pro Plan` | `Ideal for professional educators and small organizations` | 2 | true |
| `Advanced` | `Advanced Plan` | `For large organizations requiring enterprise features and unlimited ac...` | 3 | true |

Visible object fields:

- `price`
- `features`
- `credits`

Important note: no `SubscriptionPlan` model or query for `subscriptionplans` was found in the current code search.

### `subscriptions`

Model: `src/models/subscriptionsModel.js`

This collection is actively used. It stores the actual active plan/credits for users or workspaces.

Current schema:

```js
{
  userId: String,
  workspaceId: String | null,
  plan: enum ['free', 'pro', 'advanced', 'enterprise'],
  status: enum ['active', 'cancelled', 'expired', 'trialing'],
  billingInterval: enum ['month', 'year'],
  subscribedAt: Date,
  expiresAt: Date,
  autoRenew: Boolean,
  maxOwnedChannels: Number,
  maxReferenceChannels: Number,
  usage: Number,
  credits: Number,
  creditsExpireAt: Date,
  lastCreditsResetAt: Date,
  stripeCustomerId: String,
  stripeSubscriptionId: String
}
```

Important note: if final plan keys become `free`, `basic`, `agency`, `enterprise`, this enum will need to support `basic` and `agency`. Existing `pro` and `advanced` records should probably remain supported as aliases during migration.

## Frontend Sources

### `frontend/src/constants/subscriptionPlans.ts`

This is the main shared frontend plan catalog used by the landing pricing and subscription manager.

Current plans:

#### Free

```ts
{
  key: 'free',
  name: 'Free',
  monthlyPrice: 0,
  yearlyPrice: 0,
  credits: 100,
  maxOwned: 2,
  maxRef: 2,
  description: 'Get started tracking your channels',
  iconKey: 'zap',
  cta: 'Start free',
  features: [
    '100 credits per month',
    '2 owned channels',
    '2 reference channels',
    'Basic analytics',
    'Content Hub',
    'Manual Channel Scan',
    'Auto-updates' excluded,
    'PDF reports' excluded,
    'Priority support' excluded
  ]
}
```

#### Pro

```ts
{
  key: 'pro',
  name: 'Pro',
  monthlyPrice: 15,
  yearlyPrice: 150,
  credits: 400,
  maxOwned: 5,
  maxRef: 5,
  description: 'For serious creators focused on growth',
  iconKey: 'star',
  cta: 'Upgrade to Pro',
  highlighted: true,
  features: [
    '400 credits per month',
    '5 owned channels',
    '5 reference channels',
    'Advanced analytics',
    'Auto-updates',
    'Content Hub',
    'Email support',
    'PDF reports' excluded,
    'Priority support' excluded
  ]
}
```

#### Advanced

```ts
{
  key: 'advanced',
  name: 'Advanced',
  monthlyPrice: 50,
  yearlyPrice: 500,
  credits: 1000,
  maxOwned: 10,
  maxRef: 10,
  description: 'Full power for intense growth needs',
  iconKey: 'crown',
  cta: 'Get Advanced',
  features: [
    '1000 credits per month',
    '10 owned channels',
    '10 reference channels',
    'Full analytics suite',
    'Auto-updates',
    'Content Hub',
    'Priority support',
    'PDF reports',
    'API access'
  ]
}
```

#### Enterprise

```ts
{
  key: 'enterprise',
  name: 'Enterprise',
  monthlyPrice: null,
  yearlyPrice: null,
  credits: 'Unlimited',
  maxOwned: 'Unlimited',
  maxRef: 'Unlimited',
  description: 'Custom solution for agencies',
  iconKey: 'building',
  cta: 'Contact Sales',
  features: [
    'Unlimited credits',
    'Unlimited channels',
    'Auto-updates',
    'Full analytics suite',
    'White-label option',
    'Dedicated account manager',
    '24/7 support',
    'Custom integrations',
    'Strategy calls'
  ]
}
```

Upgrade/alias logic in the same file:

```ts
UPGRADE_TIER_ORDER = ['free', 'basic', 'pro', 'advanced', 'enterprise']

PLAN_KEY_ALIASES = {
  creator: 'free',
  agency: 'advanced',
  company: 'advanced'
}

TIER_DISPLAY_NAME = {
  free: 'Free',
  basic: 'Basic',
  pro: 'Pro',
  advanced: 'Advanced',
  enterprise: 'Enterprise'
}
```

### `frontend/src/components/landing/LandingPricing.tsx`

The landing pricing section imports `SUBSCRIPTION_PLANS` from `frontend/src/constants/subscriptionPlans.ts`.

It also defines separate marketing outcome text:

#### free

- Grow Faster With AI-Powered SEO
- Track Your Creator Journey
- Creator Business Score™
- Understand Who Watches You
- 100 credits per month
- 2 content profiles

#### basic

- Grow Faster With AI-Powered SEO
- Protect Your Creator Business
- AI Monetization Tracking
- Become Sponsor Ready with AI
- 400 credits per month
- 5 content profiles
- Auto-updates

#### agency

- Complete AI Creator Intelligence
- Protect Your Creator Business
- AI Content Valuation Reports
- AI Audience Intelligence
- 1000 credits per month
- 10 content profiles
- PDF reports & API access

#### enterprise

- Full AI due diligence for agencies
- Protect Your Creator Business
- White-label creator infrastructure
- Unlimited profiles & credits
- Dedicated account manager
- Custom integrations

Important mismatch: this file has `basic` and `agency` outcome blocks, but the imported catalog still uses `pro` and `advanced`, so those `basic` and `agency` blocks will not match until plan keys are changed.

### `frontend/src/components/Dashboard/Pricing.tsx`

This is an older/duplicate hardcoded dashboard pricing page.

Current local plan array:

| key | name | monthly | yearly | credits | owned | reference | cta |
| --- | --- | ---: | ---: | --- | --- | --- | --- |
| `free` | Free | 0 | 0 | 50 | 2 | 2 | Start for Free |
| `pro` | Pro | 15 | 150 | 400 | 5 | 5 | Upgrade to Pro |
| `advanced` | Advanced | 50 | 500 | 1000 | 10 | 10 | Get Advanced |
| `enterprise` | Enterprise | Custom | Custom | Unlimited | Unlimited | Unlimited | Contact Sales |

Feature highlights:

- Free: 50 credits/month, 2 owned channels, 2 reference channels, basic analytics, manual channel updates, Content Hub
- Pro: 400 credits/month, 5 owned channels, 5 reference channels, advanced analytics, auto-updates, Content Hub, email support
- Advanced: 1000 credits/month, 10 owned channels, 10 reference channels, full analytics suite, auto-updates, Content Hub, priority support, PDF reports, API access
- Enterprise: unlimited credits/channels, auto-updates, full analytics suite, white-label option, dedicated account manager, 24/7 support, custom integrations, strategy calls

Important note: current route search did not show this page registered in `DashboardWrapper`, so it may be legacy/dead UI, but it is still a source of duplicated pricing data.

### `frontend/src/components/SubscriptionManager.tsx`

This page imports and maps `SUBSCRIPTION_PLANS`.

It does not define a separate main catalog, but it does define behavior:

- Free CTA becomes `Current / Downgrade`
- Enterprise opens contact form
- Non-free/non-enterprise plans call `/api/subscriptions/stripe/checkout-session`
- Sends `planId: planKey`
- Sends `billingInterval: month/year`

Current default selected fallback still falls back to `pro`.

### `frontend/src/components/BillingOverviewTab.tsx`

This file hardcodes plan labels and visible prices:

```ts
labels = {
  free: 'Free',
  pro: 'Pro',
  advanced: 'Advanced',
  enterprise: 'Enterprise'
}

prices = {
  free: '$0',
  pro: '$15',
  advanced: '$50',
  enterprise: 'Custom'
}
```

### `frontend/src/utils/workspacePermissions.ts`

This is feature-gating plan logic.

Plan type:

```ts
'free' | 'creator' | 'basic' | 'pro' | 'agency' | 'advanced' | 'enterprise'
```

Plan rank:

```ts
{
  free: 0,
  creator: 0,
  basic: 1,
  pro: 2,
  agency: 3,
  advanced: 3,
  enterprise: 4
}
```

Feature minimum plans:

```ts
{
  analyse: 'pro',
  analytics: 'pro',
  goals: 'pro',
  comparison: 'pro',
  'content-hub': 'pro',
  thumbnail: 'pro',
  integrations: 'pro',
  reports: 'pro',
  team: 'pro',
  teams: 'pro',
  approvals: 'pro',
  audit_logs: 'advanced',
  roles: 'advanced',
  white_label: 'advanced',
  sso: 'enterprise'
}
```

Aliases:

```ts
{
  creator: 'free',
  agency: 'advanced',
  company: 'advanced'
}
```

Important mismatch: `agency` is currently normalized to `advanced` in this file.

## Backend Sources

### `src/controllers/stripeController.js`

This is the Stripe checkout/backend trusted plan catalog.

Current `SUBSCRIPTION_PLANS`:

| key | name | monthly | yearly | credits | owned | reference |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| `free` | Free Plan | 0 | 0 | 50 | 2 | 2 |
| `pro` | Pro Plan | 15 | 150 | 400 | 5 | 5 |
| `advanced` | Advanced Plan | 50 | 500 | 1000 | 10 | 10 |
| `enterprise` | Enterprise Plan | Custom | Custom | -1 | -1 | -1 |

Features:

- Free: 50 credits/month, 2 owned channels, 2 reference channels, manual channel updates, basic analytics
- Pro: 400 credits/month, 5 channels, auto-updates, advanced analytics, email support, Content Hub access
- Advanced: 1000 credits/month, 10 channels, auto-updates, full analytics suite, priority support, PDF reports, API access
- Enterprise: unlimited credits, unlimited channels, auto-updates, white-label option, dedicated account manager, 24/7 support, custom integrations

Checkout restrictions:

```js
free and enterprise are not valid for Stripe checkout
```

Checkout currently uses dynamic Stripe `price_data` from this object instead of stored Stripe price IDs.

Webhook stores:

```js
Subscription.plan = planId.toLowerCase()
Subscription.credits = plan.credits
Subscription.maxOwnedChannels = plan.maxOwnedChannels
Subscription.maxReferenceChannels = plan.maxReferenceChannels
Subscription.features = plan.features
User.credits = plan.credits
User.userPlan = planId.toLowerCase()
```

### `src/routes/subscriptionRoutes.js`

This route has another separate hardcoded plan catalog at `GET /api/subscriptions/plans`.

Current plans:

| key | name | price | credits | maxChannels |
| --- | --- | ---: | ---: | --- |
| `free` | Free Plan | 0 | 10 | 1 |
| `basic` | Basic Plan | 9.99 | 100 | 3 |
| `pro` | Pro Plan | 29.99 | 500 | 10 |
| `enterprise` | Enterprise Plan | 99.99 | 2000 | -1 |

Features:

- Free: Basic Analytics, Email Support, 1 Channel
- Basic: Basic Analytics, Email Support, 3 Channels
- Pro: Advanced Analytics, Priority Support, 10 Channels, Custom Reports
- Enterprise: Full Analytics Suite, 24/7 Support, Unlimited Channels, API Access, Custom Integrations

Other hardcoded routes:

```js
POST /api/subscriptions/upgrade-pro
plan: 'pro'
credits: 500
maxChannels: 10
features: ['Advanced Analytics', 'Priority Support', '10 Channels', 'Custom Reports']

POST /api/subscriptions/downgrade-free
plan: 'free'
credits: 10
maxChannels: 1
features: ['Basic Features', '1 Channel', 'Limited Analytics']
```

Important mismatch: this file has different pricing/credits than `stripeController.js` and frontend constants.

### `src/config/plans.js`

Workspace/member/channel limits and plan rank.

Current limits:

| key | workspaces | members | channels |
| --- | ---: | ---: | ---: |
| `free` | 2 | 1 | 5 |
| `creator` | 2 | 1 | 5 |
| `basic` | 2 | 1 | 5 |
| `pro` | 2 | 5 | 20 |
| `advanced` | 5 | 25 | 100 |
| `agency` | 5 | 25 | 100 |
| `enterprise` | unlimited | unlimited | unlimited |

Normalization:

```js
advanced -> agency
creator -> free
company -> agency
```

Plan rank:

```js
{
  free: 0,
  creator: 0,
  basic: 1,
  pro: 2,
  agency: 3,
  advanced: 3,
  enterprise: 4
}
```

Important mismatch: backend config normalizes `advanced` to `agency`, while frontend workspace permissions normalize `agency` to `advanced`.

### `src/services/creditService.js`

Credit service has another local subscription plan config for monthly credit allowance repair/balance calculations.

Current `SUBSCRIPTION_PLANS`:

| key | name | monthlyCredits | maxChannels | features |
| --- | --- | ---: | --- | --- |
| `free` | Free | 50 | 2 | Basic Analytics, Limited AI Features |
| `Pro` | Pro | 500 | 5 | Full Analytics, AI Optimization, Export Reports |
| `Advanced` | Advanced | 2000 | unlimited | Everything, Priority Support, Custom AI Models |

Unlimited logic:

```js
UNLIMITED = -1
UNLIMITED_PLANS = ['enterprise']
```

Important mismatch:

- Uses uppercase keys `Pro` and `Advanced`
- Credit amounts do not match frontend or Stripe controller
- Does not define `basic` or `agency`

### `src/services/subscriptionPlanService.js`

This service does not define pricing, but it resolves the effective plan from user/workspace subscriptions and user fields.

Uses `highestPlan` from `src/config/plans.js`.

Sources considered:

- `userSub.plan`
- `wsSub.plan`
- `user.userPlan`
- `user.plan`

### `src/utils/nicheSchedule.js`

Plan behavior for auto niche scan/report intervals.

Free plans:

```js
FREE_PLANS = ['free', 'basic', 'creator']
```

Behavior:

- Free/basic/creator: auto scan/report disabled
- `pro`: scan every 6 hours, report every 7 days
- all other paid plans: scan every 1 hour, report every 1 day

### `src/services/nicheScheduler.js`

Paid subscriptions queried for scheduled niche work:

```js
PAID_SUBSCRIPTION_PLANS = ['pro', 'advanced', 'enterprise']
```

Important mismatch: does not include `agency`.

### `src/controllers/adminController.js`

Admin revenue/MRR calculation hardcodes plan prices:

```js
PLAN_MONTHLY_USD = {
  free: 0,
  pro: 15,
  advanced: 50,
  enterprise: 0
}

PLAN_YEARLY_USD = {
  free: 0,
  pro: 150,
  advanced: 500,
  enterprise: 0
}
```

Important mismatch: does not include `basic` or `agency`.

### `src/models/workspaceModel.js`

Workspace plan enum:

```js
['creator', 'pro', 'agency', 'enterprise']
```

Important mismatch: no `free`, `basic`, or `advanced` in workspace plans.

### `src/models/aiUsageModel.js`

AI usage subscription plan enum:

```js
['free', 'Pro', 'Advanced']
```

Important mismatch:

- Uppercase `Pro`, `Advanced`
- No `basic`, `agency`, or `enterprise`

## Credit Pack Pricing

These are one-time credit packages, not subscription plans. They should be kept separate from the subscription catalog.

### `frontend/src/components/Credits.tsx`

Frontend credit packages:

| id | name | credits | bonus | price |
| --- | --- | ---: | ---: | ---: |
| 1 | Starter Pack | 100 | 0 | 9.99 |
| 2 | Growth Pack | 500 | 50 | 39.99 |
| 3 | Pro Pack | 1000 | 150 | 69.99 |
| 4 | Enterprise Pack | 2500 | 500 | 149.99 |

### `src/routes/creditRoutes.js`

Backend credit packages:

| id | name | credits | bonus | price |
| --- | --- | ---: | ---: | ---: |
| 1 | Starter Pack | 100 | 0 | 9.99 |
| 2 | Growth Pack | 500 | 50 | 39.99 |
| 3 | Pro Pack | 1000 | 150 | 69.99 |
| 4 | Enterprise Pack | 2500 | 500 | 149.99 |

These two currently match.

## User-Facing Upgrade Text Still Referencing Old Plans

Known examples:

- `Upgrade to Pro`
- `Get Advanced`
- `Upgrade to Pro or Enterprise`
- `Advanced Plan`
- `Pro Plan`

Examples found in:

- `frontend/src/constants/subscriptionPlans.ts`
- `frontend/src/components/Dashboard/Pricing.tsx`
- `frontend/src/components/SubscriptionModal.tsx`
- `frontend/src/components/BillingOverviewTab.tsx`
- `src/services/monetizationService.js`
- `src/services/audienceIntelligenceService.js`
- `frontend/src/utils/channelMonetization.ts`

## Main Mismatches To Resolve

### Plan Names

Current names across app:

- Free
- Creator
- Basic
- Pro
- Advanced
- Agency
- Enterprise
- Company alias

Desired final names:

- Free
- Basic
- Agency
- Enterprise

### Plan Keys

Suggested final stable keys:

```txt
free
basic
agency
enterprise
```

Suggested temporary aliases:

```txt
creator -> free
pro -> basic
advanced -> agency
company -> agency
```

### Pricing Conflicts

| Source | Free | Pro/Basic | Advanced/Agency | Enterprise |
| --- | ---: | ---: | ---: | --- |
| frontend constants | 0 / 100 credits | 15 / 400 credits | 50 / 1000 credits | Custom / Unlimited |
| dashboard old pricing | 0 / 50 credits | 15 / 400 credits | 50 / 1000 credits | Custom / Unlimited |
| stripe controller | 0 / 50 credits | 15 / 400 credits | 50 / 1000 credits | Custom / Unlimited |
| subscription routes | 0 / 10 credits | 29.99 / 500 credits (`pro`) | none as agency | 99.99 / 2000 credits |
| credit service | 0 / 50 credits | Pro / 500 credits | Advanced / 2000 credits | enterprise unlimited only |

### Feature Gate Conflicts

Frontend workspace gating uses:

- Pro for many paid features
- Advanced for audit logs, roles, white label
- Enterprise for SSO

Backend workspace limits use:

- Basic as rank 1
- Pro as rank 2
- Agency/Advanced as rank 3
- Enterprise as rank 4

### Model Enum Conflicts

`subscriptionsModel` currently only accepts:

```txt
free, pro, advanced, enterprise
```

`workspaceModel` currently only accepts:

```txt
creator, pro, agency, enterprise
```

`aiUsageModel` currently only accepts:

```txt
free, Pro, Advanced
```

## Recommended Final Database Plan Shape

When creating the real `subscriptionplans` documents, consider using fields like:

```js
{
  key: 'basic',
  displayName: 'Basic',
  description: '...',
  isActive: true,
  sortOrder: 2,
  highlighted: true,
  price: {
    monthly: 15,
    yearly: 150,
    currency: 'usd',
    stripeMonthlyPriceId: null,
    stripeYearlyPriceId: null
  },
  credits: {
    monthly: 400,
    unlimited: false
  },
  limits: {
    ownedChannels: 5,
    referenceChannels: 5,
    workspaces: 2,
    members: 5,
    channels: 20
  },
  features: [
    { label: '400 credits per month', included: true },
    { label: '5 owned channels', included: true }
  ],
  marketingOutcomes: [
    'Grow Faster With AI-Powered SEO'
  ],
  aliases: ['pro']
}
```

For existing data safety, `subscriptions` should probably store both:

```js
{
  planId: ObjectId('...'),
  plan: 'basic',
  planSnapshot: {
    displayName: 'Basic',
    monthlyPrice: 15,
    yearlyPrice: 150,
    monthlyCredits: 400,
    limits: {}
  }
}
```

This lets the app read the current catalog while preserving what the user actually bought at the time.
