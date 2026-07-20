# tcp-server-mock
YAML-driven Spring Boot TCP mock server for protocol testing: matches incoming request strings with regex rules, generates template-based responses from captured values and defaults, and falls back to echo when no mock matches.


## What it does

- Binds to a configured host/port (default host is `0.0.0.0`).
- Reads an incoming TCP payload as a string.
- Evaluates configured regex mock rules in order.
- If a rule matches, builds the response from `response-template`.
- If no rule matches, returns the original request only when `echo.enabled=true`.
- If no rule matches and echo is disabled, uses `no-match-template` when configured.

## Template placeholders

Use placeholders in `response-template` and `no-match-template`:

- `${request}`: full consumed request.
- `${match}`: full regex match.
- `${g1}`, `${g2}`, ...: numeric capture groups.
- `${groupName}`: named regex capture groups.
- `${key|defaultValue}`: inline default when key is missing.

Template resolution order:

1. Regex-derived values (`groupName`, `g1`, etc.)
2. Global `tcp-mock.defaults`
3. Rule-level `defaults`
4. Inline placeholder default (`|defaultValue`)

## Run

```bash
mvn spring-boot:run
```

## Quick client script

Use the helper script to send a payload and print the response:

```bash
./scripts/tcp-client.sh [host] [port] [payload] [timeoutSeconds]
```

Examples:

```bash
./scripts/tcp-client.sh 127.0.0.1 1502 PING
./scripts/tcp-client.sh 127.0.0.1 1502 "READ 100 4"
```

## Integration test

The test opens a real socket connection and verifies:

- configured mock match returns configured response
- no match falls back to echo when enabled

Run with:

```bash
mvn test
```

## Configure

See `src/main/resources/application.yml` for a working example.
