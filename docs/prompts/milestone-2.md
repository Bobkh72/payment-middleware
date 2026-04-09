# Milestone 2 Prompts

## 2026-03-29 20:30 Asia/Beirut
### Exact Prompt
Before making any code changes, read this reference file first:

- docs/POSLine ISO8583.pdf

Context:
This project is a Java payment middleware that receives ISO8583 messages from POS terminals over TCP.

Goal:
Build a generic ISO8583 parser foundation based on the bank specification in docs/POSLine ISO8583.pdf.

Rules:
- Treat docs/POSLine ISO8583.pdf as the single source of truth for ISO8583 field definitions, lengths, formats, and message structure
- Do NOT use generic ISO8583 assumptions if the bank document defines something differently
- If any field definition is unclear, list the ambiguity explicitly before coding

Task:
1. Analyze docs/POSLine ISO8583.pdf and identify:
   - all field definitions from 1 to 64 that are described in the document
   - for each field: length type, max length, encoding/format, and meaning
   - all MTIs described in the document

2. Then implement a generic ISO8583 parsing framework that can:
   - extract MTI
   - parse primary bitmap
   - determine which fields are present from the bitmap
   - parse field values dynamically based on field definitions loaded from the bank document
   - support fixed, LLVAR, and LLLVAR fields if they exist in the document
   - store parsed data in a generic IsoMessage model

3. Create or update these classes as needed:
   - IsoMessage
   - IsoFieldDefinition
   - IsoFieldDefinitionRegistry
   - BitmapParser
   - IsoParser
   - FieldValueReader

4. Architecture requirements:
   - keep parser generic, not tied only to 0200
   - design it so MTI-specific handlers can be added later
   - separate field definition metadata from parsing logic
   - keep code modular and extensible

5. Constraints:
   - do NOT implement MPGS integration yet
   - do NOT implement TCP flow changes unless required
   - do NOT implement business mapping yet
   - do NOT guess unsupported fields that are not clearly defined in the document

6. Testing:
   - add unit tests for bitmap parsing
   - add unit tests for fixed and variable-length field parsing
   - if possible, add one parser test using a sample message that matches the bank document

Deliver:
- analysis summary of fields and MTIs found in the document
- list of created/updated files
- explanation of parser design
- assumptions and ambiguities
- instructions to run tests

## 2026-03-29 21:00 Asia/Beirut
### Exact Prompt
Before making any code changes, review docs/POSLine ISO8583.pdf.

Context:
We have a TCP server and an ISO8583 parsing framework in progress.
Now we need to generate a valid minimal ISO8583 response for a  request.

Task:
1. From docs/POSLine ISO8583.pdf, identify the minimum required fields for a 0210 response corresponding to a 0200 financial transaction.

2. Implement a response builder that creates a valid 0210 message.

Requirements:
- Set MTI = 0210
- Include at minimum:
  • DE39 (Response Code)
  • DE38 (Authorization Code)
  • DE37 (Retrieval Reference Number)

- Also include any mandatory echoed fields required by the document, such as:
  • DE11 (STAN)
  • DE41 (Terminal ID)
  • DE3 (Processing Code)
  • DE4 (Amount)
  • DE49 (Currency)
  Only include fields that are required by the POSLine document.

3. Build the response using data from the parsed 0200 request where echoing is required.

4. For a successful response:
  - DE39 = "00"
  - DE38 = generate a 6-character authorization code
  - DE37 = generate a 12-character retrieval reference number

5. Create or update classes as needed:
  - IsoResponseBuilder
  - AuthCodeGenerator
  - RetrievalReferenceGenerator

6. Ensure the response is encoded using the same ISO8583 format as the request (based on the document).

Constraints:
- Do NOT implement MPGS integration
- Do NOT modify TCP server logic unless required
- Do NOT guess fields not defined in the document
- Keep implementation minimal and extensible

Testing:
- Add a test that:
  • reads docs/0200.txt
  • parses it
  • builds a 0210 response
  • verifies DE39, DE38, DE37 are present

Deliver:
- list of created/updated files
- explanation of response-building logic
- explanation of required fields from the document
- assumptions (if any)
- instructions to run and test

## 2026-03-29 21:10 Asia/Beirut
### Exact Prompt
we still receive MOCK-RESPONSE-OK for 0200 message
