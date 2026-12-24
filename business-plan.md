# Eligo: An Aging-Friendly Activity and Social Platform

**Business Plan | Version 1.0 | December 2026**

> Planning document for a course-project MVP. Market figures and financial projections below are estimates drawn from the cited sources and project assumptions; they should be independently validated before being used for investment or operating decisions.

## Contents

1. Executive Summary
2. Market Analysis
3. Product and Solution
4. Competitive Landscape
5. Business Model
6. Technology and Delivery
7. Go-to-Market and Operations
8. Financial Outlook
9. Risks and Mitigations
10. Team
11. Appendices

## 1. Executive Summary

### 1.1 What Eligo is

Eligo (from "Elder + Go") is an activity-first social platform for adults aged 55 and above. It connects people with nearby community activities and helps them move from discovering an activity to joining it and building lasting social connections. The product is designed around the journey: **browse on a phone - go out - meet people - become companions**.

Eligo is not intended to be another general-purpose messaging or short-video app with a larger-font mode. Its central experience is finding and taking part in an offline activity.

### 1.2 The problem and the response

| User problem | Current challenge | Eligo response |
| --- | --- | --- |
| Social isolation | Project research cited an estimate that 73% of adults aged 60 and above live alone or are empty nesters. | Make nearby groups and activities easier to discover. |
| Digital barriers | Project research cited an estimate that only 24.7% of middle-aged and older adults can independently use social apps. Small text, dense menus, multi-step forms, and unclear feedback add friction. | Use readable layouts, clear actions, fewer steps, and confirmation after important actions. |
| Safety concerns | Families may worry about unfamiliar organizers, venues, or meeting arrangements. | Provide activity and organizer information; plan future safety and family-support features. |
| Fragmented local information | Activities are often shared through parks, community noticeboards, and scattered chat groups. | Bring activity discovery, details, registration, and participant connections into one flow. |

### 1.3 Project status

The December 2026 course submission brings together:

- A native Android client with 17 screens, built with Kotlin and Jetpack Compose.
- A uni-app H5 client with 18 pages, including a backend-free mock build.
- A Spring Boot and Kotlin backend with 22 API controllers under `/api/v1`.
- MySQL 8.4, Redis 7.2, Flyway migrations V1 to V22, and Docker Compose deployment.
- 42 manual test cases, 18 prototype assertions, and a user study with 10 older adults.
- Phase presentations, an English Software Design Document, a prototype, test evidence, a phase 2 demo video, and a debug APK.

This is a demonstrable course-project MVP, not a production-ready public service. Some planned capabilities, including SOS support and a full map-based discovery experience, remain future work.

## 2. Market Analysis

### 2.1 Opportunity

China's aging population and increasing use of smartphones create an opportunity for products that connect older adults with useful local services and in-person communities. Eligo focuses on the gap between knowing that activities exist and being able to find, understand, and join them.

The following figures are planning references from the cited publications. Their definitions and dates vary and should be checked against the original sources before external use.

| Indicator | Planning reference | Source cited in project research |
| --- | ---: | --- |
| Population aged 60 and above in China | Approximately 280 million at the end of 2023 | National Bureau of Statistics of China |
| Share of the total population aged 60 and above | Approximately 19.8% | National Bureau of Statistics of China |
| Internet users aged 60 and above | Approximately 140 million | CNNIC |
| Estimated older-adult internet penetration | Approximately 25%, compared with approximately 73% overall | CNNIC, 2023 |
| Illustrative 2035 population estimate aged 60 and above | Approximately 400 million | United Nations projection cited by the project |

### 2.2 Policy context

National and local initiatives have emphasized accessible digital services, aging-friendly technology, and community-based elder care. Examples identified during project research include:

- China's 14th Five-Year Plan for National Aging Development and Elderly Care Service System Planning.
- The Ministry of Industry and Information Technology initiative on aging-friendly and accessible internet applications.
- Civil affairs guidance encouraging mutual-support services for older adults.
- Local silver-economy programs and community-based service pilots.

These policies provide context for the problem space; they do not imply endorsement or funding for Eligo.

### 2.3 Target users

**Primary users: adults aged 55 to 75**

| Dimension | Working assumption |
| --- | --- |
| Location | Urban neighborhoods with active parks, community centers, and interest groups. |
| Interests | Dance, Tai Chi, calligraphy, choir, board games, walking, music, and photography. |
| Devices | Primarily Android phones, often with larger screens. |
| Digital habits | Many users are familiar with basic messaging and voice messages but may find complex workflows difficult. |
| Need | Find trustworthy nearby activities and people with shared interests. |
| Willingness to pay | Expected to be limited for general app access, with more potential for well-organized, safe, paid activities. |

**Secondary users** include family members who help with digital tasks, community workers, activity organizers, and staff at senior-learning organizations.

### 2.4 Addressable market assumptions

The following are early planning estimates, not measured market results:

| Segment | Illustrative size | Assumption |
| --- | ---: | --- |
| Total addressable market (TAM) | 140 million | Smartphone internet users aged 60 and above in China, using the project research estimate. |
| Serviceable available market (SAM) | 30 million | Urban users who can use basic social applications and have access to local activities. |
| Serviceable obtainable market (SOM) | 150,000 in three years | Three pilot cities with an assumed 50,000 active users each. |

## 3. Product and Solution

### 3.1 Value proposition

> **Eligo helps adults aged 55 and above find simple, local, and social ways to take part in offline activities.**

The product starts with an activity rather than an endless feed. A user can discover an activity, review its details, register, and then use posts, chat, and follow relationships to remain connected.

### 3.2 Core product areas

| Product area | User value | Current project status |
| --- | --- | --- |
| Activity discovery | Browse nearby activities, categories, and details; the original product plan uses a 3 km discovery radius. | Implemented in the clients; the map experience remains limited. |
| Community feed | Browse recommended or followed posts, interact with posts, and open linked activity details. | Implemented. |
| Chat | View conversations and use social communication flows. | Implemented; real-time messaging is not part of the current release. |
| Friends and follows | Discover people and maintain social relationships. | Implemented. |
| Personal area | Manage profile, favorites, participations, and account settings. | Implemented. |
| Emergency assistance | Connect a user with family or local helpers in an emergency. | Planned; not part of the current release. |

### 3.3 Aging-friendly design principles

- **Readable content:** prioritize clear typography and spacing; the design target is body text of at least 18 sp.
- **Comfortable touch targets:** target at least 48 by 48 dp for interactive controls and 72 dp for key actions.
- **Contrast:** target a contrast ratio of at least 4.5:1 for text and background combinations, subject to accessibility review.
- **Fewer steps:** keep the four primary sections easy to identify and main task paths to three levels or fewer.
- **Visible feedback:** make loading, completion, and error states understandable.
- **Mistake prevention:** confirm consequential actions and avoid ambiguous controls.
- **Voice as an option:** voice input is limited to speech-to-text in the current release; it is not required for core flows.

### 3.4 Example activity scenarios

The project seed data includes a varied set of demonstration activities:

1. Morning Tai Chi in Lianhuashan.
2. Evening square dancing at Nanshan Park.
3. An introductory calligraphy class.
4. A weekly choir rehearsal.
5. A 42-form Tai Chi sword class.
6. A weekend Mahjong social.
7. A group walk at East Lake Park.
8. A Peking opera enthusiasts' gathering.
9. An introductory Go class.
10. A traditional wellness talk.

These are sample scenarios for demonstrating the product, not claims of live events or confirmed organizers.

## 4. Competitive Landscape

### 4.1 Alternatives

Users currently find activities and social contact through general messaging apps, short-video platforms, interest-specific communities, local associations, and event-discovery services. The following comparison is an initial project analysis rather than a current, independently verified competitor audit.

| Alternative | Strength | Opportunity for Eligo |
| --- | --- | --- |
| WeChat, including its elder mode | Familiar communication and existing social circles. | Make activity discovery easier than searching across group chats. |
| Douyin, including its elder-oriented experience | Broad short-video content and creator communities. | Help users move from online browsing to an in-person activity. |
| Meipian | A community oriented toward content creation by middle-aged and older adults. | Connect content and interests to local activities. |
| Tangdou | A strong focus on square-dance content and instruction. | Support multiple interests and local groups in one activity-first flow. |
| Elder-care and family-monitoring apps | Useful family-oriented tools. | Combine practical activity discovery with social connection. |
| Meetup and Eventbrite | Established international event-discovery and registration patterns. | Adapt discovery and interaction to local communities and aging-friendly needs. |

These comparisons describe broad product categories, not a current feature-by-feature audit of individual competitors.

### 4.2 Differentiation

Eligo's intended differentiation is the connection between **local activity discovery and social participation**. Its design emphasizes accessible interaction and a path from browsing to attending, rather than optimizing only for content consumption or messaging volume.

Trust, organizer verification, family support, and emergency assistance are important future opportunities; they must not be presented as complete capabilities until implemented and evaluated.

## 5. Business Model

### 5.1 Potential revenue streams

The project explores a mix of user, organization, and partner offerings:

| Segment | Potential offering |
| --- | --- |
| Business-to-consumer (B2C) | Optional paid activity registration, ticketing, and premium services. |
| Business-to-business (B2B) | Subscription tools for communities, senior-learning organizations, and activity organizers. |
| Partnerships | Local merchants, insurance providers, and community service programs, subject to appropriate agreements and safeguards. |

Any paid service would need transparent pricing, accessible refund and support processes, and careful handling of older users' data.

The initial planning mix allocated approximately 40% of revenue to B2C activity fees and ticketing, 50% to B2B community and senior-learning subscriptions, and 10% to partnerships and other value-added services. This is a hypothesis, not a forecast based on current customers.

### 5.2 Illustrative rollout assumptions

| Phase | Indicative period | Focus | Example planning target |
| --- | --- | --- | --- |
| 1. Community pilot | Months 0 to 6 | Free core experience and neighborhood operations. | Earlier planning targets proposed 100,000 downloads, 10,000 daily active users, and 100 active organizers; these require validation. |
| 2. Activity transactions | Months 6 to 12 | Test paid registration for suitable activities. | Explore an 8% service fee, CNY 500,000 monthly gross merchandise value, and CNY 40,000 monthly service revenue. |
| 3. Organization services | Months 12 to 24 | Pilot subscription tools with community partners. | Test a proposed CNY 999 monthly subscription, with earlier targets of 50 organizations and CNY 50,000 monthly revenue. |
| 4. Partnerships | Months 24 to 36 | Explore appropriate local service partnerships. | Expand only after validating safety, demand, and unit economics; the original planning model proposed CNY 10 million in annual revenue. |

Targets are hypotheses for planning, not committed outcomes.

## 6. Technology and Delivery

### 6.1 Architecture

| Layer | Current implementation |
| --- | --- |
| Native Android | Kotlin, Jetpack Compose, and Material 3. |
| H5 client | Vue 3 and uni-app, built with Vite; includes an explicit mock-data build mode. |
| Backend API | Spring Boot with Kotlin, exposing versioned `/api/v1` endpoints. |
| Data services | MySQL 8.4, Redis 7.2, and Flyway database migrations. |
| Deployment | Docker Compose for the backend and web services. |
| Android API level | Minimum API 24; target API 34. |
| Android networking and image libraries | Retrofit 2.11, OkHttp 4.12, Moshi 1.15, and Coil 2.7. |
| Android UI dependencies | AndroidX Compose BOM 2024.06 and Material 3. |

### 6.2 Engineering approach

- Keep client and server communication aligned through the API contract and OpenAPI documentation.
- Use separate data and repository layers in the Android client.
- Keep H5 mock data explicit so a disconnected demonstration is not confused with live API behavior.
- Use database migrations and repeatable seed data to support consistent development and review.
- Exclude local credentials, build output, and machine-specific IDE configuration from the public repository.

### 6.3 Verification evidence

The course submission records 42 manual test cases, 18 prototype assertions, a four-defect fix-and-retest cycle, compatibility checks across 55 device or test environments, and interviews with 10 older adults aged 60 to 78. The backend project documentation also reports a 713-test suite. These results are project evidence for the stated versions and environments; they are not a guarantee of production reliability.

## 7. Go-to-Market and Operations

### 7.1 Pilot approach

1. Select one or two neighborhoods with active community groups and accessible venues.
2. Work with local organizers to publish accurate activity details and schedules.
3. Help participants and family members learn the core discovery and registration flow.
4. Gather feedback from older adults and organizers, then improve usability and trust signals.
5. Expand only after the pilot demonstrates repeat participation and a reliable supply of activities.

### 7.2 Potential acquisition channels

- Community centers, parks, and neighborhood associations.
- Senior-learning organizations and interest groups.
- Referrals from family members and existing participants.
- Local events and partnerships with community service providers.
- Online content that clearly explains how an activity works and who organizes it.

### 7.3 Metrics to validate

| Area | Example metric |
| --- | --- |
| Discovery | Share of users who find an activity relevant to their interests and location. |
| Activation | Completion rate for viewing details and registering for an activity. |
| Participation | Attendance and repeat participation, where measurable and consented to. |
| Usability | Task completion, assistance required, and user-reported confidence. |
| Trust and safety | Reports, response time, organizer quality, and resolved issues. |
| Sustainability | Organizer retention, activity supply, operating cost, and revenue per active user. |

The earlier working targets, such as a CNY 15 acquisition cost, 40% next-day retention, 20% seven-day retention, 12% monthly retention, and CNY 2 monthly revenue per user after the second phase, are hypotheses and require real pilot data.

### 7.4 Safety and privacy principles

- Make organizer, venue, time, and participation information clear before registration.
- Collect only the personal data needed for a defined feature.
- Use clear consent and accessible privacy explanations.
- Provide reporting and support routes and define how incidents are handled.
- Treat emergency assistance, identity verification, and family linking as unshipped until implemented, tested, and reviewed.

The original product plan also proposed organizer verification, family-linked SOS support, age-appropriate registration controls, and moderation of sensitive content. These are future safeguards, not claims about features delivered in this repository.

## 8. Financial Outlook

### 8.1 Illustrative startup budget

The following figures are an early planning model, not an approved budget:

| Cost area | Estimate | Share |
| --- | ---: | ---: |
| Product, engineering, and operations staffing for 12 months | CNY 600,000 | 60% |
| Cloud services, object storage, and delivery | CNY 80,000 | 8% |
| Community pilots and early activities | CNY 150,000 | 15% |
| Legal, finance, and tools | CNY 70,000 | 7% |
| Contingency | CNY 100,000 | 10% |
| **Total** | **CNY 1,000,000** | **100%** |

### 8.2 Illustrative three-year projection

| Year | Revenue | Costs | Profit / (loss) |
| --- | ---: | ---: | ---: |
| 1 | CNY 0 | CNY 800,000 | (CNY 800,000) |
| 2 | CNY 800,000 | CNY 1,200,000 | (CNY 400,000) |
| 3 | CNY 3,000,000 | CNY 1,800,000 | CNY 1,200,000 |

These projections are illustrative and are not based on validated sales, signed partnerships, or audited costs.

### 8.3 Unit-economics hypotheses

The initial planning model assumes annual revenue per user of CNY 12, an acquisition cost of CNY 15, and a lifetime value near CNY 60. These assumptions are not validated; retention, conversion, support costs, and activity economics must be measured before relying on them.

## 9. Risks and Mitigations

| Risk | Potential impact | Mitigation |
| --- | --- | --- |
| Difficult onboarding | Users may abandon the app before finding an activity. | Test with older adults, reduce steps, and provide clear feedback and assistance options. |
| Insufficient local activity supply | Discovery may feel empty or irrelevant. | Pilot in a small area and recruit reliable community organizers before expanding. |
| Safety incident or misleading listing | Users may lose trust or face harm. | Establish organizer processes, reporting, moderation, and incident-response ownership before wider rollout. |
| Privacy or security failure | Sensitive user information could be exposed or misused. | Minimize collection, protect credentials, review access controls, and follow applicable privacy requirements. |
| Low willingness to pay | Revenue may not cover operating costs. | Validate paid registration and organization subscriptions through small, transparent pilots. |
| Larger platforms add similar features | General platforms may compete for attention. | Focus on local activity workflows, accessibility, and community partnerships. |
| Product claims exceed implementation | Users may rely on features that are not available. | Clearly label planned capabilities and keep public documentation synchronized with releases. |

## 10. Team

The course project is delivered by a four-person team:

| Workstream | Responsibility |
| --- | --- |
| Product and team coordination | Product positioning, user experience, H5, testing, user research, and project archive. |
| Backend services | API implementation, authentication, business logic, and file workflows. |
| Data and deployment | Database, migrations, seed data, and deployment configuration. |
| Android client | Native application screens, Android integration, and client-side data flows. |

The project is guided by instructor Yang Cao as part of Mobile Intelligent Application Development, Fall 2026.

## 11. Appendices

### A. Repository deliverables

- `app/`: native Android application.
- `h5/`: uni-app H5 client.
- `backend/`: Kotlin backend, API documentation, migrations, tests, and deployment files.
- `release/`: course debug APK.
- `ppt/`: stage presentations and screenshots.
- `docs/`: Software Design Document, proposal, prototype, demo video, and test evidence.

See the [README](README.md) for setup instructions and links to the submitted materials.

### B. Key technology versions

| Component | Version or configuration |
| --- | --- |
| Android Kotlin plugin | 2.0.21 |
| Android Gradle Plugin | 8.5.2 |
| Android Gradle wrapper | 8.14 |
| Backend Kotlin | 2.1.21 |
| Backend Spring Boot | 4.1.0 |
| Java runtime target | 17 |
| MySQL | 8.4 |
| Redis | 7.2 |
| Android SDK | Compile / target 34; minimum 24 |

### C. Example API checks recorded during MVP validation

The project recorded successful responses for these representative endpoints:

```text
GET /api/v1/feed/recommended
GET /api/v1/chat/conversations
GET /api/v1/users/me/friends
GET /api/v1/activities?limit=3
GET /api/v1/users/me/profile
GET /api/v1/users/me/favorite-activities
GET /api/v1/users/me/participations
```

The original test notes recorded four recommended-feed items, four conversations, two friends, three activities, a profile response, a favorites response, and six participations for the demonstration dataset.

For endpoint definitions and request/response shapes, see `backend/docs/api/openapi.yaml`.

### D. References used in project research

- National Bureau of Statistics of China, population statistics for 2023.
- China Internet Network Information Center (CNNIC), statistical reports on internet use, including the 52nd report.
- Ministry of Civil Affairs, older-adult services and mutual-support guidance.
- Ministry of Industry and Information Technology, aging-friendly and accessibility initiatives.
- United Nations population projections cited in the project's market research.

All market sizing, competitor descriptions, costs, and revenue targets in this document are hypotheses for a course project and should be independently verified.
