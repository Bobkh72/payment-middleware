# Payment Middleware Agent Guide

## Project Purpose
This repository contains a Java 21 Maven Spring Boot payment middleware. Its purpose is to receive ISO8583 messages from POS terminals over TCP, process them in milestone-based increments, and eventually map in-scope transaction data to a downstream card-present payment gateway flow.

## Required Reference Documents
Before making design or implementation decisions, read these local references first:

- `docs/POSLine ISO8583.pdf`
- `docs/m_crdprsnt_en-us.pdf`
- `docs/0200.txt`

If a local reference cannot be fully extracted in the current environment, state that limitation clearly and use the best authoritative fallback source without silently guessing.

## Coding Rules
- Keep all production code under `com.middleware.payment`.
- Use Java 21, Maven, and Spring Boot conventions.
- Use SLF4J for logging.
- Keep transport, parsing, mapping, service, and gateway concerns modular and separable.
- Prefer configuration in `application.yml`.
- Do not implement functionality from future milestones early.
- Do not add database usage unless a milestone explicitly requires it.
- Do not introduce MPGS gateway calls until that milestone is requested.
- Do not implement ISO8583 parsing until the milestone explicitly requires parsing.
- Use the bank ISO8583 specification as the source of truth for field layout, bitmap usage, and field encoding.
- Use the MPGS documentation as the source of truth for gateway field mapping.
- When ambiguity exists, document assumptions separately instead of hiding them in code.

## Milestone-Based Workflow
- Work strictly by milestone.
- Keep changes limited to the requested milestone.
- Before coding:
  1. read the relevant local docs
  2. confirm what is in scope
  3. identify assumptions and unresolved ambiguities
- During implementation:
  1. keep the smallest complete slice possible
  2. preserve extensibility for later parsing and mapping layers
  3. avoid premature abstraction unless it clearly supports the next milestone
- After implementation:
  1. validate with Maven where applicable
  2. summarize decisions and assumptions
  3. update project documentation

## Documentation Rule
Documentation must be updated after every significant task.

Significant tasks include:
- new project structure
- milestone completion or transition
- protocol analysis
- mapping decisions
- configuration changes
- new operational behavior

At minimum, review and update:
- `docs/project-brief.md`
- `docs/task-log.md`
- `docs/prompts/<milestone>.md` with the exact prompt used for the completed task

Do not mark a task complete until the required documentation updates are finished.

## Current Milestone
- Milestone 3: MTI-based ISO8583 response handling

Included now:
- Spring Boot application bootstrap
- TCP listener and client handling
- raw payload logging
- file and console logging
- generic ISO8583 message model
- primary bitmap parsing
- field-definition-driven field parsing
- parser unit tests
- MTI-based ISO8583 response dispatching
- minimal success responses for supported POSLine request MTIs
- TCP-layer response routing based on parsed MTI

Out of scope now:
- internal transaction-to-business mapping implementation
- MPGS integration
- persistence
