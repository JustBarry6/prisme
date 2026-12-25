# ADR-0004: AI assistant behind a port, Spring AI with Ollama, human in the loop

- Status: Accepted
- Date: 2026-11-27

## Context

Handlers spend time reading claims and attachments. A language model can summarize a claim, extract key fields (incident date, amount, damage) and suggest a category. Insurance data is sensitive, model answers can be wrong, and a decision about a claim must stay with a human (also a regulatory expectation, e.g. the EU AI Act for decisions affecting people).

## Decision

- The assistant module defines a **port** `ClaimAnalyzer`; the use cases do not know which library or provider answers. The adapter `SpringAiClaimAnalyzer` uses **Spring AI** with structured output (`responseEntity(AnalysisResult.class)`), so the answer is parsed into a typed record instead of free text.
- **Ollama** runs the model locally by default: no claim data leaves the infrastructure. The provider is chosen by configuration and the Spring AI starter on the classpath (Ollama, OpenAI, Azure OpenAI, ...); switching provider does not touch the use cases. This is the **Strategy / Adapter** pattern: `ChatModel` is the strategy, our port isolates the domain from it.
- Analyses run **asynchronously**: the request returns `202 Accepted` with a `PENDING` analysis, the model call happens outside any database transaction, the UI polls. At most one pending analysis per claim (enforced by a partial unique index).
- **Human in the loop:** results are suggestions. Only when the handler accepts (and possibly corrects) the category is it written to the claim (`ClaimCategorization`). Dismissed and accepted suggestions are kept for traceability, including the model name.
- **Prompt injection mitigation:** the system prompt lives in a reviewed resource file; claim data and document texts are passed as delimited data and the model is told to treat them as data. The model has no tools and cannot change anything.
- Only PDF text is sent (PDFBox, size limited); images are not sent to the model in this version.

## Consequences

- The assistant can be tested without a model (the port is mocked); the integration of the real model is a thin adapter.
- Local models are slower; the asynchronous design keeps the UI responsive.
- Model quality differs between providers; storing the model name per analysis makes results comparable.

## Alternatives considered

- **Calling a cloud LLM API directly over HTTP:** more code, no structured output support, provider lock-in.
- **Synchronous analysis:** simple, but blocks a request thread (and possibly a DB connection) for tens of seconds.
- **Letting the model set the category automatically:** rejected, decisions stay with the handler.
