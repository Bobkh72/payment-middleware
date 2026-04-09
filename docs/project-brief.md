# Project Brief

## Project Objective
Build a POS payment middleware that accepts ISO8583 messages over TCP, processes them through a modular Java/Spring Boot service, and prepares those messages for later mapping to a card-present payment gateway integration.

## Current Milestone
Milestone 3: MTI-based ISO8583 response handling

Current status:
- Maven Spring Boot project initialized
- TCP server listens on port `5555`
- multiple clients are handled concurrently
- application logs are written to console and file
- application technical logs now use dedicated Logback appenders and continue writing to `logs/payment-middleware.log`
- ISO8583 transaction flow logs now write POS-style multiline request/response dumps to `logs/transactions.log`
- transaction log output includes frame hex, length, TPDU, MTI, bitmap, and decoded data element breakdown for both inbound and outbound ISO messages
- transaction log formatting masks PAN and Track 2 and redacts PIN block if present
- generic ISO8583 parser foundation added
- parser supports MTI extraction, primary bitmap parsing, and metadata-driven field decoding
- unit tests cover bitmap parsing, fixed fields, LLVAR/LLLVAR parsing, and a synthetic POSLine `0200` sample
- minimal POSLine `0210` response builder added
- response encoding now supports building application data and TCP-framed ISO8583 responses from parsed requests
- TCP handler now returns a framed ISO8583 `0210` response for valid framed `0200` requests instead of always returning the mock plain-text response
- generic MTI-based response dispatcher added
- supported request MTIs now route to their corresponding POSLine response MTIs
- TCP flow now returns real ISO8583 responses for supported parsed request MTIs, not only `0200`
- TCP flow now supports an ASCII-hex compatibility mode for test terminals/tools that send POSLine frames as hex text instead of raw binary
- POSLine TCP message length is now handled as BCD-decimal in both request parsing and response framing, matching the sample `0200` traffic

## Scope
### In Scope
- Java 21 Maven Spring Boot application setup
- TCP server infrastructure
- socket-level request handling
- configuration via `application.yml`
- operational logging
- generic ISO8583 parsing foundation based on the POSLine bank specification
- documentation and analysis artifacts

### Out of Scope
- MTI-specific business processing
- real transaction business models and mapping
- MPGS request execution
- database or persistent storage
- reconciliation, settlement, reversals, and transaction lifecycle management
- production security hardening beyond baseline structure

## Architecture
Current repository structure:

- `src/main/java/com/middleware/payment`
  - application bootstrap
- `src/main/java/com/middleware/payment/config`
  - typed configuration, including transaction logging settings
- `src/main/java/com/middleware/payment/logging`
  - transaction logging context, masking, and POS-style request/response transaction dump formatting
- `src/main/java/com/middleware/payment/tcp`
  - TCP server and client handler with ISO8583 request/response wiring
- `src/main/java/com/middleware/payment/iso8583`
  - generic ISO8583 model, registry, bitmap parser, field reader, field writer, response builder, dispatcher, and MTI handlers
- `src/main/java/com/middleware/payment/util`
  - utility helpers
- `src/main/resources`
  - runtime configuration and Logback appenders
- `docs`
  - project documentation and reference material

Target architecture direction for later milestones:
- transport layer
- ISO8583 parser/decoder layer
- internal request model layer
- mapping layer
- gateway client layer

## Next Milestone
Milestone 4 should add explicit internal transaction models and message-purpose-aware business flows on top of the MTI dispatcher, while reducing the remaining mock fallback behavior for unsupported request shapes.
