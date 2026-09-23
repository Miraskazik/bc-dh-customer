# bc-dh-customer

Business služba **evidence zákazníků** (majitelů psů) systému **Dog Hotel**.
Čisté CRUD se soft delete, žádná Kafka. Implementuje server stub vygenerovaný
z kontraktu [bc-dh-customer-api](https://github.com/Miraskazik/bc-dh-customer-api).

Stack: Java 25 · Spring Boot 4.1.0 · PostgreSQL (Flyway) · Spring Security 7
(OAuth2 resource server, Keycloak JWT) · springdoc · MapStruct + Lombok.

## Architektura (vrstvená)

```
controller/  CustomerApiDelegateImpl (impl generovaného delegate) + GlobalExceptionHandler
service/     CustomerService (business logika, @Transactional)
repository/  CustomerRepository (Spring Data JPA)
domain/      Customer (JPA entita, soft delete přes @SQLRestriction)
mapper/      CustomerApiMapper (entita → generované DTO, MapStruct)
config/      AppConfig (security + Keycloak role converter + springdoc)
```

Generovaný `CustomersApiController` (z artefaktu api) je v podbalíčku
`cz.doghotel.customer.api.server`, takže ho pokryje component scan a deleguje
na `CustomerApiDelegateImpl`.

## Contract-first

API se **nemění zde** — úprava endpointů/DTO jde PR do
[bc-dh-customer-api](https://github.com/Miraskazik/bc-dh-customer-api).
Tady se jen implementuje vygenerované rozhraní.

## Endpointy v1 (`/api/customers`)

CRUD + stránkovaný seznam s hledáním dle jména/telefonu (`page`, `size`, `search`),
`DELETE` = soft delete. Chyby: RFC 9457 ProblemDetail. Auth: Keycloak JWT, role `ADMIN`.
Swagger UI: `/swagger-ui.html`.

## Build

```bash
mvn verify
```

Build potřebuje server stub `cz.doghotel:bc-dh-customer-api:0.1.0`:

- **lokálně:** v repu `bc-dh-customer-api` spusť `mvn install` (dá artefakt do `~/.m2`),
  nebo měj v `~/.m2/settings.xml` server `github` s tokenem (scope `read:packages`);
- **v CI:** `GITHUB_TOKEN` + `setup-java` (server-id `github`) — viz `.github/workflows/build.yml`.

## Konfigurace (env, dev defaulty)

| Proměnná | Default | Popis |
|---|---|---|
| `SERVER_PORT` | `8081` | HTTP port |
| `CUSTOMER_DB_URL` | `jdbc:postgresql://localhost:5433/customer` | PostgreSQL |
| `CUSTOMER_DB_USER` / `CUSTOMER_DB_PASSWORD` | `customer` / `customer` | DB přihlášení |
| `KEYCLOAK_ISSUER_URI` | `http://keycloak:8090/realms/dog-hotel` | JWT issuer |

Lokální běh vyžaduje PostgreSQL a Keycloak — spouští je docker-compose v
[dh-infra](https://github.com/Miraskazik/dh-infra).

## Docker

Multi-stage build; build fáze tahá api artefakt z GitHub Packages přes BuildKit secret:

```bash
docker build --secret id=m2_settings,src=$HOME/.m2/settings.xml -t bc-dh-customer .
```

## CI

- **PR / push do `main`:** `mvn verify` (`.github/workflows/build.yml`).
- **PR review:** `claude.yml` (`@claude` / automaticky) — vyžaduje secret `ANTHROPIC_API_KEY`.
- Každý PR musí projít `mvn verify` před mergem.

## Testy

Jen unit (JUnit5 + Mockito), bez Spring contextu a DB: `CustomerServiceTest`,
`CustomerApiDelegateImplTest`, `CustomerApiMapperTest`.
