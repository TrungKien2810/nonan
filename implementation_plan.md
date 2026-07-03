# Nonan — Implementation Plan

> **Capture memories. Split expenses.**

---

## Overview

Nonan is a mobile-first full-stack SaaS combining expense sharing (Splitwise), photo memories (Locket), and calendar visualization (Google Calendar). Every expense belongs to a shared **Moment**, turning financial history into a memory journal.

---

## User Review Required

> [!IMPORTANT]
> **Cloud Storage**: Spec lists Cloudinary OR Supabase Storage. **This plan uses Cloudinary** for image hosting (simpler SDK, generous free tier). Confirm or switch.

> [!IMPORTANT]
> **TailwindCSS Version**: Spec says TailwindCSS — this plan uses **Tailwind v4** (CSS-first, no config file, Vite plugin). Confirm.

> [!WARNING]
> **Email Service**: Forgot Password / Email Verification require an email sender. Plan uses **Resend** (or Spring Mail with SMTP). Confirm preferred provider.

> [!IMPORTANT]
> **Monorepo Structure**: Plan uses a single repo with `backend/` and `frontend/` directories. Confirm.

## Design Decisions & Open Questions

> [!NOTE]
> **Payment Flow**: Currently, direct in-app payments (Stripe/VNPay) are NOT required. The priority is manual cash settlements outside the app. The system will track debts and allow users to mark them as "Settled" manually.

1. **Currency**: Single currency (VND) or multi-currency support?
2. **Real-time notifications**: WebSocket (SSE) or polling?
3. **Deployment target**: Self-hosted Docker or cloud (GCP/AWS/Vercel)?

---

## Phase 1 — Software Architecture

### System Architecture

```
┌─────────────┐     ┌──────────────┐     ┌────────────┐
│  React SPA  │────▶│  Spring Boot │────▶│ PostgreSQL │
│  (Vite)     │     │  REST API    │     └────────────┘
└─────────────┘     │              │────▶┌────────────┐
                    │  JWT + OAuth │     │ Cloudinary │
                    └──────────────┘     └────────────┘
```

### Backend Layers (Clean Architecture)

```
Controller → Service → Repository → Database
     ↕            ↕
    DTO        Entity
     ↕
  MapStruct
```

Each feature module contains: `Entity`, `DTO`, `Mapper`, `Service`, `ServiceImpl`, `Repository`, `Controller`, `Validator`.

### Cross-Cutting Concerns
- **GlobalExceptionHandler** — `@RestControllerAdvice`
- **ApiResponse<T>** — Unified response wrapper
- **AuditableEntity** — Base entity with `createdAt`, `updatedAt`
- **JwtAuthFilter** — `OncePerRequestFilter`
- **RateLimitFilter** — Bucket4j
- **CorsConfig** — Per-environment CORS

### Frontend Layers

```
Pages → Features → Shared Components → API Layer → Store
```

Feature-based architecture with co-located components, hooks, types, and API calls.

---

## Phase 2 — Database Design

### Entity Relationship Diagram

```mermaid
erDiagram
    USER {
        uuid id PK
        string avatar_url
        string full_name
        string username UK
        string email UK
        string password
        boolean email_verified
        string provider
        timestamp created_at
    }

    GROUP_TABLE {
        uuid id PK
        string name
        string avatar_url
        string description
        string invite_code UK
        uuid created_by FK
        timestamp created_at
        timestamp updated_at
    }

    GROUP_MEMBER {
        uuid id PK
        uuid group_id FK
        uuid user_id FK
        enum role
        timestamp joined_at
    }

    MOMENT {
        uuid id PK
        uuid group_id FK
        string title
        string description
        string image_url
        string location
        date moment_date
        uuid created_by FK
        timestamp created_at
        timestamp updated_at
    }

    PARTICIPANT {
        uuid id PK
        uuid moment_id FK
        uuid user_id FK
    }

    PAYMENT {
        uuid id PK
        uuid moment_id FK
        uuid user_id FK
        decimal amount
    }

    EXPENSE {
        uuid id PK
        uuid moment_id FK
        enum split_mode
        decimal total_amount
    }

    EXPENSE_SHARE {
        uuid id PK
        uuid expense_id FK
        uuid user_id FK
        decimal amount
        boolean is_custom
    }

    DEBT {
        uuid id PK
        uuid moment_id FK
        uuid from_user FK
        uuid to_user FK
        decimal amount
        boolean settled
        timestamp settled_at
    }

    COMMENT {
        uuid id PK
        uuid moment_id FK
        uuid user_id FK
        text content
        timestamp created_at
        timestamp updated_at
    }

    REACTION {
        uuid id PK
        uuid moment_id FK
        uuid user_id FK
        string emoji
    }

    NOTIFICATION {
        uuid id PK
        uuid user_id FK
        enum type
        string title
        string message
        jsonb metadata
        boolean is_read
        timestamp created_at
    }

    REFRESH_TOKEN {
        uuid id PK
        uuid user_id FK
        string token UK
        timestamp expires_at
        boolean revoked
    }

    USER ||--o{ GROUP_MEMBER : "belongs to"
    USER ||--o{ MOMENT : "creates"
    USER ||--o{ PAYMENT : "pays"
    USER ||--o{ COMMENT : "writes"
    USER ||--o{ REACTION : "reacts"
    USER ||--o{ NOTIFICATION : "receives"
    USER ||--o{ REFRESH_TOKEN : "has"
    GROUP_TABLE ||--o{ GROUP_MEMBER : "has"
    GROUP_TABLE ||--o{ MOMENT : "contains"
    MOMENT ||--o{ PARTICIPANT : "has"
    MOMENT ||--o{ PAYMENT : "has"
    MOMENT ||--|{ EXPENSE : "has"
    MOMENT ||--o{ DEBT : "generates"
    MOMENT ||--o{ COMMENT : "has"
    MOMENT ||--o{ REACTION : "has"
    EXPENSE ||--o{ EXPENSE_SHARE : "splits into"
```

### Key Indexes
- `user(email)`, `user(username)` — unique
- `group_member(group_id, user_id)` — unique composite
- `moment(group_id, moment_date)` — calendar queries
- `debt(from_user, settled)` — outstanding debts
- `notification(user_id, is_read)` — unread count

### Flyway Migrations
```
V1__create_users.sql
V2__create_groups.sql
V3__create_moments.sql
V4__create_expenses.sql
V5__create_social.sql
V6__create_notifications.sql
V7__create_refresh_tokens.sql
```

---

## Phase 3 — Backend Structure

### Project Layout

```
backend/
├── pom.xml
├── Dockerfile
└── src/main/java/com/Nonan/
    ├── NonanApplication.java
    ├── config/
    │   ├── SecurityConfig.java
    │   ├── CorsConfig.java
    │   ├── CloudinaryConfig.java
    │   ├── SwaggerConfig.java
    │   └── JacksonConfig.java
    ├── security/
    │   ├── JwtProvider.java
    │   ├── JwtAuthFilter.java
    │   ├── CustomUserDetailsService.java
    │   ├── OAuth2SuccessHandler.java
    │   └── SecurityUser.java
    ├── common/
    │   ├── ApiResponse.java
    │   ├── PageResponse.java
    │   ├── AuditableEntity.java
    │   ├── GlobalExceptionHandler.java
    │   └── AppConstants.java
    ├── feature/
    │   ├── auth/
    │   │   ├── controller/AuthController.java
    │   │   ├── dto/{LoginRequest,RegisterRequest,AuthResponse,TokenRefreshRequest}.java
    │   │   ├── service/AuthService.java
    │   │   └── service/impl/AuthServiceImpl.java
    │   ├── user/
    │   │   ├── entity/User.java
    │   │   ├── repository/UserRepository.java
    │   │   ├── dto/{UserResponse,UserUpdateRequest,UserStatsResponse}.java
    │   │   ├── mapper/UserMapper.java
    │   │   ├── service/UserService.java
    │   │   ├── service/impl/UserServiceImpl.java
    │   │   └── controller/UserController.java
    │   ├── group/
    │   │   ├── entity/{Group,GroupMember,GroupRole}.java
    │   │   ├── repository/{GroupRepository,GroupMemberRepository}.java
    │   │   ├── dto/{GroupRequest,GroupResponse,InviteResponse}.java
    │   │   ├── mapper/GroupMapper.java
    │   │   ├── service/GroupService.java
    │   │   ├── service/impl/GroupServiceImpl.java
    │   │   └── controller/GroupController.java
    │   ├── moment/
    │   │   ├── entity/{Moment,Participant}.java
    │   │   ├── repository/{MomentRepository,ParticipantRepository}.java
    │   │   ├── dto/{MomentRequest,MomentResponse,MomentDetailResponse}.java
    │   │   ├── mapper/MomentMapper.java
    │   │   ├── service/MomentService.java
    │   │   ├── service/impl/MomentServiceImpl.java
    │   │   └── controller/MomentController.java
    │   ├── expense/
    │   │   ├── entity/{Expense,ExpenseShare,Payment,SplitMode}.java
    │   │   ├── repository/{ExpenseRepository,ExpenseShareRepository,PaymentRepository}.java
    │   │   ├── dto/{ExpenseRequest,ExpenseResponse,PaymentRequest,SplitResult}.java
    │   │   ├── mapper/ExpenseMapper.java
    │   │   ├── service/{ExpenseService,SplitCalculator}.java
    │   │   ├── service/impl/{ExpenseServiceImpl,SplitCalculatorImpl}.java
    │   │   └── controller/ExpenseController.java
    │   ├── debt/
    │   │   ├── entity/Debt.java
    │   │   ├── repository/DebtRepository.java
    │   │   ├── dto/{DebtResponse,DebtSummary,SettleRequest}.java
    │   │   ├── mapper/DebtMapper.java
    │   │   ├── service/{DebtService,DebtOptimizer}.java
    │   │   ├── service/impl/{DebtServiceImpl,DebtOptimizerImpl}.java
    │   │   └── controller/DebtController.java
    │   ├── social/
    │   │   ├── entity/{Comment,Reaction}.java
    │   │   ├── repository/{CommentRepository,ReactionRepository}.java
    │   │   ├── dto/{CommentRequest,CommentResponse,ReactionRequest}.java
    │   │   ├── mapper/SocialMapper.java
    │   │   ├── service/SocialService.java
    │   │   ├── service/impl/SocialServiceImpl.java
    │   │   └── controller/SocialController.java
    │   ├── notification/
    │   │   ├── entity/{Notification,NotificationType}.java
    │   │   ├── repository/NotificationRepository.java
    │   │   ├── dto/NotificationResponse.java
    │   │   ├── service/NotificationService.java
    │   │   ├── service/impl/NotificationServiceImpl.java
    │   │   └── controller/NotificationController.java
    │   ├── search/
    │   │   ├── dto/SearchRequest.java
    │   │   ├── service/SearchService.java
    │   │   └── controller/SearchController.java
    │   └── media/
    │       ├── service/MediaService.java
    │       ├── service/impl/CloudinaryMediaService.java
    │       └── controller/MediaController.java
    └── src/main/resources/
        ├── application.yml
        ├── application-dev.yml
        ├── application-prod.yml
        └── db/migration/
```

---

## Phase 4 — Spring Boot Implementation

### 4.1 Core Algorithms

#### Smart Split Calculator

```
Input: totalAmount, List<CustomShare> customShares, List<UUID> participantIds
Algorithm:
  1. Validate: sum(customShares) <= totalAmount
  2. remaining = totalAmount - sum(customShares)
  3. remainingParticipants = participantIds - customShares.keys
  4. equalShare = remaining / remainingParticipants.size()
  5. Handle rounding: assign remainder cents to first participant
  6. Return Map<UUID, BigDecimal> of all shares
```

#### Debt Optimization (Greedy Algorithm)

```
Input: Map<UUID, BigDecimal> netBalances (positive = receivable, negative = payable)
Algorithm:
  1. Filter out zero balances
  2. Sort: creditors (positive, descending), debtors (negative, ascending)
  3. While both lists non-empty:
     a. Take max creditor and max debtor
     b. transferAmount = min(creditor.amount, abs(debtor.amount))
     c. Create Debt(from=debtor, to=creditor, amount=transferAmount)
     d. Update balances, remove zeros
  4. Return List<Debt>
```

### 4.2 REST API Summary

| Resource | Endpoints |
|----------|-----------|
| **Auth** | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/refresh`, `POST /api/auth/logout`, `POST /api/auth/google`, `POST /api/auth/forgot-password`, `POST /api/auth/reset-password`, `GET /api/auth/verify-email` |
| **Users** | `GET /api/users/me`, `PUT /api/users/me`, `GET /api/users/{id}`, `GET /api/users/me/stats`, `POST /api/users/me/avatar` |
| **Groups** | `GET/POST /api/groups`, `GET/PUT/DELETE /api/groups/{id}`, `POST /api/groups/{id}/invite`, `POST /api/groups/{id}/join`, `DELETE /api/groups/{id}/members/{userId}`, `PUT /api/groups/{id}/members/{userId}/role` |
| **Moments** | `GET/POST /api/groups/{gid}/moments`, `GET/PUT/DELETE /api/moments/{id}`, `GET /api/moments/calendar?from=&to=`, `GET /api/moments/timeline` |
| **Expenses** | `POST /api/moments/{id}/expenses`, `GET /api/moments/{id}/expenses`, `PUT/DELETE /api/expenses/{id}` |
| **Payments** | `POST /api/moments/{id}/payments`, `GET /api/moments/{id}/payments` |
| **Debts** | `GET /api/moments/{id}/debts`, `GET /api/groups/{id}/debts`, `POST /api/debts/{id}/settle`, `GET /api/users/me/debts` |
| **Social** | `GET/POST /api/moments/{id}/comments`, `PUT/DELETE /api/comments/{id}`, `POST/DELETE /api/moments/{id}/reactions` |
| **Notifications** | `GET /api/notifications`, `PUT /api/notifications/{id}/read`, `PUT /api/notifications/read-all` |
| **Search** | `GET /api/search?q=&type=` |
| **Media** | `POST /api/media/upload` |

### 4.3 Security Configuration

- **Public**: `/api/auth/**`, `/swagger-ui/**`, `/v3/api-docs/**`
- **Authenticated**: Everything else
- **Group-scoped**: `@PreAuthorize` checks membership
- **Owner/Admin**: Delete group, manage roles
- JWT stored in `Authorization: Bearer <token>`, refresh token in HTTP-only cookie

### 4.4 Key Dependencies (pom.xml)

| Dependency | Purpose |
|------------|---------|
| spring-boot-starter-web | REST API |
| spring-boot-starter-data-jpa | ORM |
| spring-boot-starter-security | Auth |
| spring-boot-starter-oauth2-client | Google Login |
| spring-boot-starter-validation | Input validation |
| spring-boot-starter-mail | Email sending |
| flyway-core + flyway-database-postgresql | Migrations |
| postgresql | DB driver |
| jjwt-api/impl/jackson | JWT |
| mapstruct + lombok | Mapping + boilerplate |
| cloudinary-http45 | Image upload |
| springdoc-openapi-starter-webmvc-ui | Swagger |
| bucket4j-core | Rate limiting |
| testcontainers-postgresql | Integration tests |

---

## Phase 5 — Frontend Structure

```
frontend/
├── package.json
├── vite.config.ts
├── tsconfig.json
├── Dockerfile
├── index.html
├── components.json          (shadcn/ui)
└── src/
    ├── main.tsx
    ├── App.tsx
    ├── index.css             (Tailwind v4 + design tokens)
    ├── routes/
    │   └── index.tsx         (React Router config)
    ├── layouts/
    │   ├── AuthLayout.tsx
    │   ├── AppLayout.tsx     (with BottomNav)
    │   └── GroupLayout.tsx
    ├── features/
    │   ├── auth/
    │   │   ├── components/{LoginForm,RegisterForm,GoogleButton,ForgotPassword}.tsx
    │   │   ├── hooks/useAuth.ts
    │   │   ├── api/auth.api.ts
    │   │   └── types/auth.types.ts
    │   ├── dashboard/
    │   │   ├── components/{CalendarView,DayCard,WeekView,MonthView,StatsSummary}.tsx
    │   │   ├── hooks/useDashboard.ts
    │   │   └── api/dashboard.api.ts
    │   ├── group/
    │   │   ├── components/{GroupCard,GroupForm,MemberList,InviteDialog,QRCode}.tsx
    │   │   ├── hooks/useGroup.ts
    │   │   ├── api/group.api.ts
    │   │   └── types/group.types.ts
    │   ├── moment/
    │   │   ├── components/{MomentCard,MomentForm,MomentDetail,Timeline,ParticipantPicker,PaymentForm,ExpenseSplitter,DebtSummary,PhotoUpload}.tsx
    │   │   ├── hooks/{useMoment,useExpense}.ts
    │   │   ├── api/moment.api.ts
    │   │   └── types/moment.types.ts
    │   ├── profile/
    │   │   ├── components/{ProfileCard,StatsOverview,EditProfile}.tsx
    │   │   └── hooks/useProfile.ts
    │   ├── notification/
    │   │   ├── components/{NotificationList,NotificationItem}.tsx
    │   │   └── hooks/useNotification.ts
    │   └── search/
    │       ├── components/{SearchBar,SearchResults}.tsx
    │       └── hooks/useSearch.ts
    ├── shared/
    │   ├── components/ui/     (shadcn/ui primitives)
    │   ├── components/{BottomNav,FAB,EmptyState,Avatar,SkeletonCard,ErrorBoundary}.tsx
    │   ├── hooks/{useDebounce,useInfiniteScroll,useMediaQuery}.ts
    │   └── lib/{axios,dayjs,utils}.ts
    ├── store/
    │   ├── authStore.ts       (Zustand)
    │   └── uiStore.ts
    └── types/
        └── api.types.ts       (ApiResponse<T>, PageResponse<T>)
```

---

## Phase 6 — React Implementation

### 6.1 Key Pages & Routes

| Route | Page | Layout |
|-------|------|--------|
| `/login` | Login | AuthLayout |
| `/register` | Register | AuthLayout |
| `/` | Dashboard (Calendar) | AppLayout |
| `/timeline` | Timeline Feed | AppLayout |
| `/groups` | Group List | AppLayout |
| `/groups/:id` | Group Detail | GroupLayout |
| `/groups/:id/moments/new` | Create Moment | AppLayout |
| `/moments/:id` | Moment Detail | AppLayout |
| `/profile` | User Profile | AppLayout |
| `/notifications` | Notifications | AppLayout |
| `/search` | Search | AppLayout |

### 6.2 Design System (CSS Custom Properties)

```css
@theme {
  --color-primary: #4F46E5;
  --color-accent: #22C55E;
  --color-bg: #F8FAFC;
  --color-surface: #FFFFFF;
  --color-text: #0F172A;
  --color-text-muted: #64748B;
  --radius-sm: 0.5rem;
  --radius-md: 0.75rem;
  --radius-lg: 1rem;
  --radius-full: 9999px;
  --font-sans: 'Inter', system-ui, sans-serif;
}
```

Dark mode via `prefers-color-scheme` + Zustand toggle.

### 6.3 Mobile-First UX

- **Bottom Navigation**: Dashboard, Timeline, + (FAB), Groups, Profile
- **FAB**: Floating "+" button to create Moment
- **Pull-to-refresh**: via touch events on timeline
- **Skeleton loading**: Every list/card has skeleton states
- **Framer Motion**: Page transitions, card animations, bottom sheet
- **Optimistic updates**: React Query mutation callbacks

### 6.4 Key Component Interactions

**Create Moment Flow:**
1. Select Group → 2. Title + Description + Photo → 3. Pick Participants → 4. Add Payments (who paid) → 5. Choose Split Mode (Equal / Smart Custom) → 6. Review & Submit

The frontend sends raw data; the **backend calculates all splits and debts**.

---

## Phase 7 — Testing

### Backend Tests

| Layer | Tool | Scope |
|-------|------|-------|
| Unit | JUnit 5 + Mockito | SplitCalculator, DebtOptimizer, Services |
| Integration | Testcontainers + PostgreSQL | Repositories, full API flows |
| Controller | MockMvc | Request/response validation |

**Critical test cases:**
- Smart split with rounding (e.g., 100,000 ÷ 3)
- Smart split with custom amounts exceeding total (→ error)
- Debt optimization with complex multi-payer scenarios
- JWT expiry, refresh flow, invalid tokens
- Group permission checks (member vs admin vs owner)

### Frontend Tests

| Tool | Scope |
|------|-------|
| Vitest | Utility functions, hooks |
| React Testing Library | Component rendering, user interaction |

---

## Phase 8 — Docker

### docker-compose.yml Services

| Service | Image | Port |
|---------|-------|------|
| `postgres` | postgres:16-alpine | 5432 |
| `pgadmin` | dpage/pgadmin4 | 5050 |
| `backend` | Custom (Maven + Java 21) | 8080 |
| `frontend` | Custom (Node + nginx) | 3000 |

### Backend Dockerfile
- Multi-stage: Maven build → JRE 21 slim runtime
- Non-root user, health check

### Frontend Dockerfile
- Multi-stage: Node build → nginx:alpine serve
- Custom nginx.conf for SPA routing

---

## Phase 9 — CI/CD (GitHub Actions)

### Workflow: `.github/workflows/ci.yml`

```
on: push / pull_request

jobs:
  backend:
    - Checkout
    - Setup Java 21
    - Maven test (with Testcontainers)
    - Maven package
    - Docker build + push (on main)

  frontend:
    - Checkout
    - Setup Node 20
    - npm ci
    - ESLint + Prettier check
    - Vitest run
    - npm run build
    - Docker build + push (on main)
```

---

## Phase 10 — Documentation

### README.md Sections
- Overview + Screenshots
- Features list
- Tech Stack table
- Architecture diagram
- Folder structure
- Database ERD
- API documentation link (Swagger)
- Environment variables table
- Docker quick start
- Local development guide
- Deployment guide
- Future improvements

---

## Proposed Execution Order

> [!IMPORTANT]
> This is a large project. Recommended to implement in **3 major milestones**.

### Milestone 1 — Foundation (Phases 1-4 partial)
1. Initialize monorepo (`backend/`, `frontend/`)
2. Backend: Maven project, all dependencies, configs
3. Flyway migrations (all tables)
4. Auth module (register, login, JWT, refresh, Google OAuth)
5. User module (CRUD, profile, avatar)
6. Group module (CRUD, members, roles, invite)
7. Swagger/OpenAPI setup

### Milestone 2 — Core Features (Phase 4 complete + Phase 6 partial)
8. Moment module (CRUD, participants, calendar queries)
9. Payment module
10. Expense module + Smart Split Calculator
11. Debt module + Debt Optimizer
12. Social module (comments, reactions)
13. Notification module
14. Search module
15. Media/Cloudinary module
16. Frontend: project init, Tailwind, shadcn/ui, routing, layouts

### Milestone 3 — Frontend + Polish (Phases 6-10)
17. Auth pages (login, register, forgot password)
18. Dashboard (calendar views)
19. Timeline feed
20. Group pages
21. Moment creation flow + detail page
22. Profile + Statistics
23. Notifications
24. Search
25. Dark mode
26. Testing (backend + frontend)
27. Docker setup
28. CI/CD pipeline
29. README documentation

---

## Verification Plan

### Automated Tests
- `mvn test` — All backend unit + integration tests
- `npm run test` — Frontend component tests
- `docker compose up` — Full stack smoke test

### Manual Verification
- Create account → Create group → Invite member → Create moment → Split expense → Verify debts
- Calendar view shows correct daily summaries
- Mobile responsive at 375px, 390px, 414px widths
- Dark mode toggle works across all pages
- Google OAuth flow end-to-end
