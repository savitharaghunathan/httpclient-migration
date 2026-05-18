# API Hub — HttpClient 4.x Migration Test Application

A Spring Boot web application that aggregates data from multiple REST APIs using Apache HttpClient 4.5.x. This project serves as a **migration test target** for the [Apache HttpComponents Client 5.x migration](https://hc.apache.org/httpcomponents-client-5.6.x/migration-guide/index.html).

Every major HttpClient 4.x API pattern documented in the HC 5.x migration guide is deliberately exercised in this codebase, making it a comprehensive target for automated migration tooling (e.g., Konveyor/Kai).

## Tech Stack

- **Java 11** (source/target compatibility)
- **Spring Boot 2.7.18**
- **Apache HttpClient 4.5.14**
- **Jackson** for JSON processing
- **WireMock 2.35.0** for embedded mock servers
- **JUnit 5** + **Mockito** for testing
- **Maven** build

## Quick Start

### Prerequisites

- Java 11+ (tested with Java 21)
- Maven 3.6+

### Build and Test

```bash
mvn clean verify
```

### Run the Application

```bash
mvn spring-boot:run
```

The application starts on `http://localhost:8080` with an embedded WireMock server on port 9090.

## REST Endpoints

### Weather — `GET /api/weather`

Fetches weather data from [wttr.in](https://wttr.in).

```bash
curl "http://localhost:8080/api/weather?city=London"
curl "http://localhost:8080/api/weather?city=New+York"
```

**HC 4.x patterns:** `ResponseHandler<T>` lambda, `getStatusLine().getStatusCode()`, `entity.getContent()` streaming

### Posts — `GET /api/posts` and `POST /api/posts`

CRUD operations against [JSONPlaceholder](https://jsonplaceholder.typicode.com).

```bash
# Get posts by user
curl "http://localhost:8080/api/posts?userId=1"

# Create a new post
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d '{"title":"Getting Started with Java","body":"This guide covers the basics of Java development."}'
```

**HC 4.x patterns:** `URIBuilder`, `StringEntity` with `ContentType.APPLICATION_JSON`, `EntityUtils.toString()`, `CloseableHttpResponse` manual close

### Echo — `POST /api/echo`

Sends a payload to [httpbin.org](https://httpbin.org) and returns the echoed response.

```bash
curl -X POST http://localhost:8080/api/echo \
  -H "Content-Type: application/json" \
  -d '{"message":"Hello from API Hub","timestamp":1234567890}'
```

**HC 4.x patterns:** `EntityTemplate` with `ContentProducer` streaming callback, `entity.setContentType()`

### Auth — `POST /api/auth/login` and `GET /api/auth/session`

Authenticates against the embedded WireMock server using basic auth and cookies.

```bash
# Login (sets session cookie)
curl -X POST http://localhost:8080/api/auth/login

# Access protected resource
curl http://localhost:8080/api/auth/session
```

**HC 4.x patterns:** `BasicCookieStore`, `BasicCredentialsProvider`, `UsernamePasswordCredentials`, `AuthScope`, `AuthCache`, `BasicScheme` (preemptive auth), `HttpClientContext` per-request configuration

### Aggregate — `GET /api/aggregate`

Calls weather, posts, and echo services concurrently and returns combined results.

```bash
curl "http://localhost:8080/api/aggregate?city=London&userId=1"
```

**HC 4.x patterns:** Thread-safe `CloseableHttpClient` reuse across `ExecutorService` threads

## Project Structure

```
src/main/java/com/example/apihub/
├── ApiHubApplication.java          Spring Boot entry point
├── config/
│   ├── HttpClientConfig.java       Spring wiring for HttpClient beans
│   └── WireMockConfig.java         Embedded WireMock server and stubs
├── http/
│   ├── HttpClientFactory.java      Builds CloseableHttpClient with full config
│   ├── LoggingInterceptor.java     Request/response interceptor
│   ├── CustomRetryHandler.java     HttpRequestRetryHandler implementation
│   └── ConnectionCleanupTask.java  Scheduled connection pool maintenance
├── service/
│   ├── WeatherService.java         Calls wttr.in
│   ├── PostService.java            Calls JSONPlaceholder
│   ├── EchoService.java            Calls httpbin.org
│   ├── AuthService.java            Calls WireMock with auth
│   └── AggregatorService.java      Concurrent aggregation
├── controller/
│   ├── WeatherController.java      GET /api/weather
│   ├── PostController.java         GET/POST /api/posts
│   ├── EchoController.java         POST /api/echo
│   ├── AuthController.java         POST /api/auth/login, GET /api/auth/session
│   └── AggregateController.java    GET /api/aggregate
└── model/
    └── AggregateResponse.java      Aggregate endpoint response DTO
```

## HttpClient 4.x API Coverage

This application exercises **25 distinct HttpClient 4.x API patterns** that require changes when migrating to 5.x. See [docs/MIGRATION_MAPPING.md](docs/MIGRATION_MAPPING.md) for the complete mapping of each 4.x API to its 5.x replacement.

### Summary of covered areas

| Area | HC 4.x APIs Used |
|------|-----------------|
| Connection pooling | `PoolingHttpClientConnectionManager`, `setMaxTotal()`, `setDefaultMaxPerRoute()` |
| SSL/TLS | `SSLConnectionSocketFactory`, `SSLContexts.createSystemDefault()`, TLS version pinning |
| Timeouts | `SocketConfig.setSoTimeout()`, `RequestConfig.setConnectTimeout()`, `RequestConfig.setSocketTimeout()` |
| Connection lifecycle | `setConnectionTimeToLive()`, `closeExpiredConnections()`, `closeIdleConnections()` |
| Cookie management | `CookieSpecs.STANDARD`, `BasicCookieStore` |
| Authentication | `BasicCredentialsProvider`, `AuthScope`, `UsernamePasswordCredentials`, `AuthCache`, `BasicScheme` |
| Per-request context | `HttpClientContext.create()`, `setCookieStore()`, `setCredentialsProvider()`, `setAuthCache()` |
| Interceptors | `addInterceptorLast(HttpRequestInterceptor)`, `addInterceptorLast(HttpResponseInterceptor)` |
| Retry handling | `HttpRequestRetryHandler`, `HttpEntityEnclosingRequest` idempotency check |
| Request building | `HttpGet`, `HttpPost`, `URIBuilder`, `StringEntity`, `EntityTemplate` |
| Response handling | `ResponseHandler<T>` lambda, `getStatusLine().getStatusCode()`, `EntityUtils.toString()` |
| Header access | `getAllHeaders()`, `getRequestLine()` |
| SSL session access | `ManagedHttpClientConnection.getSSLSession()` via `HttpCoreContext.HTTP_CONNECTION` |
| Client lifecycle | `CloseableHttpClient.close()` via Spring `@PreDestroy` |

## Testing

The project includes **46 tests** across three categories:

### Unit Tests — HTTP Infrastructure

- `CustomRetryHandlerTest` — Retry logic for different exception types, idempotency checks, max retry limits
- `LoggingInterceptorTest` — Request/response interceptor processing, header access, status line parsing
- `HttpClientFactoryTest` — Client creation, connection pool configuration, pool statistics

### Unit Tests — Services

- `WeatherServiceTest` — Weather data retrieval, error handling for unknown cities
- `PostServiceTest` — GET with query parameters, POST with JSON body, empty result handling
- `EchoServiceTest` — Streaming entity upload and echo response
- `AuthServiceTest` — Login with basic auth, secure data access with preemptive authentication
- `AggregatorServiceTest` — Concurrent service calls, partial failure handling

### Controller Tests (MockMvc)

- `WeatherControllerTest` — Default city parameter, JSON response, error propagation
- `PostControllerTest` — GET/POST endpoints, default parameters, 201 status on creation
- `EchoControllerTest` — Echo payload, complex payload handling
- `AuthControllerTest` — Login response, secure data access, authentication failure
- `AggregateControllerTest` — Combined results, default parameters, partial results

### Run Tests

```bash
# All tests
mvn test

# Specific test class
mvn test -Dtest=WeatherServiceTest

# Specific test method
mvn test -Dtest=CustomRetryHandlerTest#retryRequest_connectTimeout_returnsTrue
```

## Configuration

All configuration is in `src/main/resources/application.properties`:

| Property | Default | Description |
|----------|---------|-------------|
| `server.port` | 8080 | Application port |
| `apihub.weather.base-url` | `https://wttr.in` | Weather API base URL |
| `apihub.posts.base-url` | `https://jsonplaceholder.typicode.com` | Posts API base URL |
| `apihub.echo.base-url` | `https://httpbin.org` | Echo API base URL |
| `apihub.wiremock.port` | 9090 | Embedded WireMock port |
| `apihub.httpclient.max-total` | 100 | Max total connections in pool |
| `apihub.httpclient.max-per-route` | 20 | Max connections per route |
| `apihub.httpclient.connect-timeout-ms` | 60000 | Connection timeout (ms) |
| `apihub.httpclient.socket-timeout-ms` | 60000 | Socket timeout (ms) |
| `apihub.httpclient.connection-ttl-minutes` | 1 | Connection time-to-live |
| `apihub.httpclient.max-retries` | 3 | Max retry attempts |

## WireMock Stubs

The embedded WireMock server provides three stub endpoints:

| Endpoint | Behavior |
|----------|----------|
| `POST /api/login` | Accepts basic auth (user/pass), returns session cookie |
| `GET /api/secure` | Requires basic auth + session cookie, returns protected data |
| `GET /api/retry` | Fails with 503 twice, succeeds on third attempt (scenario-based) |
