# SPEC: v2.4 3D One-Tap Placement UX Standardization & Cloud Deployment Pipeline

## Problem Statement

Users trying to place their wish stones previously experienced significant manipulation fatigue and disorientation when attempting to drag stones across 3D perspective space. The touch and mouse drag gestures clashed with the 360° camera orbit controls, frequently causing misplaced stones, perspective distortion, or accidental camera whipping. Furthermore, a temporary 2D cairn fallback introduced dual-mode rendering complexity, code bloat, and conflicting interaction expectations. From an operations standpoint, the lack of a standardized single-instance deployment pipeline made external testing and verification difficult without expensive multi-cluster infrastructure.

## Solution

1. **One-Tap Apex Placement (`소원 돌 올리기`)**: A peaceful, single-touch interaction where tapping the primary action button computes the optimal 3D summit position above the cairn's existing stones and physically settles the pebble into place. This eliminates tedious manual alignment and avoids gesture collision with the camera.
2. **360° Free Orbit Exploration**: Post-placement and idle states allow fluid camera rotation, dolly zoom, and right-click panning, letting users admire their stone in the Zen garden without the anxiety of dropping it.
3. **Purge of 2D Legacy Branches**: Complete removal of interactive 2D pointer drag listeners, temporary 2D stage areas, and dual-mode rendering toggles, establishing a unified Three.js 3D viewport.
4. **Decoupled Cloud Deployment Architecture**:
   - **Frontend**: Exported as an optimized static SPA bundle deployed to Vercel global CDN with zero-config HTTPS and dynamic backend URL routing.
   - **Backend**: Containerized Spring Boot 3.3 MSA services, Kafka, Redis, and MySQL orchestrated via a single-instance Docker Compose configuration for lightweight hosting on AWS Lightsail.

## User Stories

1. As a person making a wish on mobile, I want to tap a single prominent "소원 돌 올리기" button, so that my pebble settles naturally onto the cairn summit without frustrating touch-drag errors.
2. As a visitor in the Zen garden, I want to freely rotate the 360° camera around the stone tower, so that I can peacefully appreciate my stone and read surrounding wishes from any angle.
3. As a user who dislikes my assigned stone, I want to tap "🎲 다른 돌 찾아보기" before placing, so that I can reroll natural river pebble shapes and mineral colors until I find the one that resonates with me.
4. As a user exploring wishes on desktop, I want to use right-click drag to pan the camera and scroll wheel to zoom, so that I can inspect details of individual wishes comfortably.
5. As an anonymous user, I want my identity concealed on public towers while still displaying my heartfelt message and glowing cheer effects, so that I can express vulnerability safely.
6. As a dedicated user placing multiple wishes, I want the system to handle daily quota smoothly and maintain uninterrupted access, so that my healing flow is never blocked by sudden session halts.
7. As a mobile web user, I want the application to load instantly over global CDN without unnecessary legacy 2D assets, so that I experience minimal latency and smooth 60fps rendering.
8. As a community member, I want to send cheer sparks to other people's wishes, so that I can silently offer warmth and encouragement to strangers.
9. As a developer/operator, I want the frontend to read its backend Gateway URL from an environment variable, so that preview and production deployments connect to the appropriate API server automatically.
10. As a developer/operator, I want the entire backend suite (5 microservices, Kafka, Redis, MySQL) to run reliably via a single Docker Compose command, so that server hosting costs remain minimal during the validation phase.
11. As a QA engineer, I want the automated test suite to run rapidly against high-level application seams, so that code changes can be deployed with 100% confidence.

## Implementation Decisions

### Modules & Architecture
- **Interactive Stacking Controller & Presentation**:
  - The placement screen standardizes on a single primary action flow: calculating the grounded apex drop pose and invoking the drop lifecycle.
  - The 3D tower viewport removes all 2D interactive pointer drag handlers, drag state refs, and temporary 2D drag stage containers.
  - The 3D tower component fixes its default render mode to 3D, keeping a clean fallback for headless testing environments.
- **Dependency Injection & Gateway Routing**:
  - The client composition root dynamically resolves the backend Gateway base URL from the public environment variable `EXPO_PUBLIC_API_URL` with a fallback to local gateway port 8080.
- **Static Hosting & SPA Routing**:
  - A static hosting configuration defines URL rewrite rules redirecting all incoming paths to `index.html` for client-side routing, alongside HTTP security headers (`nosniff`, `DENY` framing, XSS protection).
- **Backend Containerization & Single-Host Compose**:
  - Each microservice (Gateway, User Auth, Wish Tower, Interaction, Group) packages a lightweight JRE 21 Alpine container with constrained heap sizes (`-Xms128m -Xmx256m`).
  - A production compose file coordinates service dependencies, health checks against MySQL, internal Kafka KRaft networking, and port exposures.

## Testing Decisions

### Test Quality Philosophy
Tests must strictly verify observable system behavior and user contracts rather than internal component implementation details or transient React state. High-level seams ensure tests remain resilient against UI refactoring while strictly guaranteeing zero regressions.

### Modules Tested
- **Placement Flow & State Machine**: Verified through the high-level Stacking Controller and screen contract tests (ensuring one-tap placement, drop pose calculation, auto-framing camera distance, and quota protection).
- **Static AST & Contract Guarantees**: Verified via source contract audits confirming the absolute elimination of obsolete 2D drag handlers and UI clutter.
- **Integration & Resilience**: Verified through the end-to-end user journey tests (495 baseline + v2/v2.4 suites totaling 616 passing tests).

### Prior Art
- `src/__tests__/pebble-reroll.test.ts`
- `src/__tests__/drop-guide-darkmode-cluster.test.ts`
- `src/__tests__/e2e-stone-stacking-3d-v2.test.ts`

## Testing Seams

- **Primary Seam**: **`StackStoneController` & Screen Route Boundary** (`/stack/place`).
  - This single high-level seam controls the initiation of placement, auto-pose resolution, drop state transitions, and quota tracking. Testing at this seam guarantees that the entire stacking journey behaves correctly from the user's perspective.
- **Secondary Seam**: **MSA Gateway REST Contract Boundary** (`/api/v1/*`).
  - Validates authentication token propagation, wish creation, and tower state serialization.

## Out of Scope

- Implementation of v3 multi-ritual mechanics (coin toss pond, shooting stars, sky lanterns, wish tree).
- Multi-node Kubernetes clustering and AWS EKS infrastructure.
- iOS App Store and Google Play Store binary submission pipelines (EAS native application builds).
- Real-time multi-user WebSocket cursor synchronizations.

## Further Notes

- The entire client test suite (616 tests) and TypeScript typecheck (0 errors) are completely verified in the local workspace.
- The web production build (`expo export -p web`) exports into `dist/` cleanly without bundle warnings.
