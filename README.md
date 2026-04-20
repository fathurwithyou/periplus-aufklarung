# periplus-aufklarung

Selenium + TestNG automation for the Periplus web shop (https://www.periplus.com/).

## Requirements

- JDK 21 (Gradle toolchain will download one if you don't have it)
- Google Chrome (Selenium Manager pulls the matching chromedriver automatically)

## Setup

1. Clone the repo.
2. Register a Periplus account at https://www.periplus.com/account/Register -- the cart test needs a real login.

## Run

```bash
./gradlew :lib:test \
  -Pperiplus.email=<your-periplus-email> \
  -Pperiplus.password=<your-periplus-password>
```

Optional flags:

| Flag | Default | Purpose |
|------|---------|---------|
| `-Pperiplus.headless=true` | `false` | Run Chrome without opening a window |
| `-Pperiplus.browser=firefox` | `chrome` | Use Firefox or Edge instead |
| `-Pperiplus.searchKeyword="…"` | `Atomic Habits` | Product to search for |

Credentials are never read from source — they come from `-P` flags (forwarded to system properties) or from editing `lib/src/test/resources/config.properties` locally.

## Reports & artifacts

- HTML test report: `lib/build/reports/tests/test/index.html`
- Failure screenshots: `lib/build/screenshots/`

## Where things live

```
docs/test-cases/shopping-cart-test-cases.md   manual test cases (2.1)
lib/src/test/java/com/periplus/qa/            Page Objects + driver + tests
lib/src/test/resources/                       config.properties, testng.xml
```
