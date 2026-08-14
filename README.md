# BAC Management System — Vaadin + Spring Boot

Enterprise procurement platform for Philippine government agencies, compliant with RA 12009 (New Government Procurement Act) and its IRR.

## Stack

| Layer        | Technology                          |
|--------------|-------------------------------------|
| UI Framework | Vaadin 24 (Flow)                    |
| Backend      | Spring Boot 3.2                     |
| Security     | Spring Security 6                   |
| Persistence  | Spring Data JPA + Hibernate 6       |
| Database     | H2 (dev) / PostgreSQL or Oracle (prod) |
| Java         | 21                                  |
| Build        | Maven                               |

## Project Structure

```
src/main/java/ph/gov/dpwh/bac/
├── BacManagementApplication.java   # Entry point + AppShellConfigurator
├── config/
│   ├── SecurityConfig.java         # VaadinWebSecurity + role definitions
│   └── DataInitializer.java        # Seed data (dev only)
├── model/
│   ├── enums/                      # PRStatus, BidStatus, ProcurementMode
│   ├── PurchaseRequest.java
│   ├── Bid.java
│   ├── BidderEntry.java
│   ├── ContractAward.java
│   ├── SignOffDocument.java
│   └── AuditLog.java
├── repository/                     # Spring Data JPA repositories
├── service/                        # Business logic + AuditService
└── views/
    ├── MainLayout.java             # AppLayout shell + SideNav
    ├── dashboard/DashboardView.java
    ├── pr/PurchaseRequestView.java
    ├── market/MarketScopingView.java
    ├── bidding/BiddingView.java
    ├── evaluation/EvaluationView.java
    ├── award/ContractAwardView.java
    ├── signoff/SignOffView.java
    └── audit/AuditView.java

src/main/resources/
├── application.properties
└── META-INF/resources/themes/bac-theme/
    ├── theme.json                  # Lumo extension config
    └── styles.css                  # Navy/gold palette overrides
```

## Quick Start

```bash
# Clone and run (development mode, H2 in-memory)
mvn spring-boot:run

# Open browser at:
http://localhost:8080

# H2 console (dev only):
http://localhost:8080/h2-console
```

## Default Users

| Username       | Password   | Role            |
|----------------|------------|-----------------|
| `m.santos`     | `password` | BAC Chair       |
| `a.lim`        | `password` | BAC Member      |
| `p.cruz`       | `password` | BAC Member      |
| `j.reyes`      | `password` | BAC Secretariat |
| `r.aquino`     | `password` | HOPE            |
| `coa.observer` | `password` | Observer        |

> Replace `{noop}` passwords with BCrypt hashes and a database-backed `UserDetailsService` before production.

## Production Checklist

- [ ] Switch datasource to PostgreSQL / Oracle
- [ ] Replace `InMemoryUserDetailsManager` with JPA-backed auth (or integrate agency LDAP/SSO)
- [ ] Set `spring.jpa.hibernate.ddl-auto=validate` (run Flyway/Liquibase migrations instead)
- [ ] Remove `DataInitializer.java` or guard with `@Profile("dev")`
- [ ] Run `mvn -Pproduction package` for a Vite-bundled production JAR
- [ ] Configure HTTPS (SSL/TLS) at the reverse proxy or set `server.ssl.*`
- [ ] Set `server.servlet.session.timeout` per agency policy
- [ ] Wire JasperReports templates for PMR PDF export

## Modules

| Module              | Route              | Allowed Roles                                  |
|---------------------|--------------------|------------------------------------------------|
| Dashboard           | `/`                | All authenticated                              |
| Purchase Requests   | `/purchase-requests` | BAC Chair, Member, Secretariat, HOPE         |
| Market Scoping      | `/market-scoping`  | BAC Chair, Member, Secretariat, HOPE          |
| Bidding             | `/bidding`         | All + Observer                                |
| Evaluation & Scoring| `/evaluation`      | All + Observer                                |
| Contract Award      | `/contract-award`  | BAC Chair, Member, Secretariat, HOPE          |
| Digital Sign-offs   | `/sign-offs`       | BAC Chair, Member, Secretariat, HOPE          |
| Reports & Audit     | `/audit`           | BAC Chair, HOPE, Observer                     |

## Compliance Notes (RA 12009)

- Every mutating action calls `AuditService.log()` — entries are immutable once written
- `SignOffService.sign()` records actor, role, and timestamp per Section 63 transparency requirements
- `BidService.recordBidOpening()` auto-ranks technically compliant bidders (LCRB determination per Section 34)
- All bidding views are accessible to COA/CSO observers (read-only role)
