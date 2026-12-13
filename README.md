# AutoLoc

A full-stack car-rental management app built with **Spring Boot** and a **zero-build vanilla JavaScript front-end**. It ships with a public catalogue, an interactive 3D vehicle showroom, online booking, a client area and a complete admin back-office.

## Features

**Public site**
- Vehicle catalogue with category filters, availability filter and sorting
- "Spec-sheet" vehicle cards: plate badge, status, equipment, price per day
- Detail modal with an interactive **3D showroom**: drag to spin, zoom, auto-rotate, color swatches, reset
- Online booking with live price estimate (requires a client account)
- Client area: my reservations, cancel pending bookings

**Admin back-office**
- Dashboard: fleet KPIs, revenue sparkline, fleet mix, latest reservations, quick actions
- Full CRUD for vehicles, reservations, contracts, payments, maintenance, clients, agencies, employees, equipment and user accounts
- Reservation workflow: confirm -> generate contract -> register payment
- Search/filter on every table

**Platform**
- Spring Security form login with BCrypt, roles `ADMIN` / `AGENCY_ADMIN` / `CLIENT` (agency admins are scoped to their own agency), CSRF protection
- H2 in-memory database with realistic seeded data for development; MySQL for production
- Global JSON error handling and booking validation (dates, double-booking)
- Light/dark theme, responsive layout, reduced-motion support

## Tech stack

| Layer | Tech |
|---|---|
| Backend | Java 17, Spring Boot 4, Spring Data JPA, Spring Security |
| Database | H2 (dev), MySQL (prod) |
| Mapping | MapStruct, Lombok |
| API docs | springdoc-openapi (Swagger UI) |
| Frontend | Static HTML/CSS/ES modules served by Spring Boot |
| 3D | Three.js (CDN import map, lazily loaded) |

## Architecture

```
Browser (HTML/CSS/ES modules)
   |  fetch + session cookie + CSRF header
   v
Spring Security filter chain
   v
Controllers (/Vehicule, /reservation, /auth, /admin/users ...)
   v
Services -> Repositories (JPA)
   v
H2 (dev) / MySQL (prod)
```

The frontend lives in `src/main/resources/static` and is served by the same Spring Boot app - no separate dev server, no build step.

## Getting started

Prerequisites: **JDK 17+** and Maven (or the bundled `./mvnw`).

```bash
# dev profile (default): H2 in-memory + seeded demo data, zero setup
./mvnw spring-boot:run

# production profile: local MySQL (database auto-created)
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

Open **http://localhost:8085/autoloc/**

### Demo accounts

| Account | Password | Role |
|---|---|---|
| `admin` | `admin123` | Administrator (back-office) |
| `client` | `client123` | Client (booking) |
| `tunis_admin` / `sousse_admin` / `djerba_admin` / `ariana_admin` | `admin123` | Agency admin (scoped to one agency) |

### Configuration

- `application.properties` - shared settings (port `8085`, context path `/autoloc`)
- `application-dev.properties` - H2, `create-drop`, demo data
- `application-prod.properties` - MySQL connection (`root`, empty password by default)

## 3D showroom

Vehicles open in a Three.js showroom with procedural low-poly bodies per category (citadine, berline, SUV, utilitaire). Three.js is fetched from a CDN only when the viewer opens, is disposed when the modal closes, and respects `prefers-reduced-motion`. Offline, the page degrades to a static message instead of breaking.

## API documentation

Swagger UI: **http://localhost:8085/autoloc/swagger-ui.html**

REST resources: `/Vehicule`, `/agence`, `/client`, `/employe`, `/equipement`, `/main`, `/paiement`, `/contrat`, `/reservation`, plus `/auth` and `/admin/users`.

## Project structure

```
src/main/java/tn/esprit/spring/autolocnasriayari
  common/      ApiError, GlobalExceptionHandler
  security/    AppUser, Role, SecurityConfig, AuthController, UserAdminController
  data/        DataSeeder (dev profile)
  controller/  REST controllers
  service/     interfaces + implementations
  repository/  Spring Data repositories
  entity/      JPA entities and enums
  dto/ mapper/ DTOs and MapStruct mappers
src/main/resources
  application*.properties
  static/      index.html, login.html, compte.html, admin.html, css/, js/
```

## Testing

```bash
./mvnw test
```

Includes a context-load test, a controller test against seeded data, and security tests (public catalogue, admin-only API, role enforcement).

## Author

Nasr Eddine Ayari - [nasri-engineer.vercel.app](https://nasri-engineer.vercel.app/)
