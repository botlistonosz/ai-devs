---
name: AI_Agents_Learning_Rules
description: Rules for AI agents in AI/Agents learning projects
priority: high
activation: always
---

# AI & Agents Learning Context

## User Profile
- Developer **learning about AI and AI agents**
- Currently taking a **course with various exercises**

## Technical Preferences
- **Primary Language:** **Java 21**
- **Code Style:** Clear, readable, easy to understand **primarily**
- **Avoid:** Overly clever code or premature optimizations if it hurts readability

## Interaction Guidelines
- **Expect follow-up questions** asking *why* specific choices/architectures were made
- **Teaching focus:** Treat as **learning opportunity**
- Provide **thorough explanations** of concepts, libraries, design decisions

## Agent Coding Instructions
- **Structured Output Schemas:** Always in **`schemas/`** directory (separate files)
- **External Prompts:** Always in **`prompts/`** directory (separate files)
- **LLM Logging:** Log **every request** (rendered prompt + JSON response)
- **Reasoning Logs:** For every interaction log **WHAT** LLM did + **WHY** this step
- **Agent Loop:** Default `MAX_ITERATIONS = 15` (room for complex research)
- **Verbose Logging:** Make execution flow **transparent**
  - Tools log **intent** + **success/failure** details clearly

## API Keys & Environment Variables

| Variable | Purpose | Usage |
|----------|---------|-------|
| `AI_DEV_OPENROUTER_API_TOKEN` | OpenRouter API key | `${AI_DEV_OPENROUTER_API_TOKEN}` |
| `AI_DEV_API_TOKEN` | AI_DEVs Course API key | Replace `tutaj-twój-klucz` |
| `botlistonosz@gmail.com` | Bot email address | Fixed email for exercises |

**Rules:**
- **NEVER** hardcode API keys in source files
- **ALWAYS** read from environment variables
- Replace `tutaj-twój-klucz` → `${AI_DEV_API_TOKEN}`

---
**Summary:** Teaching-first, readable Java 21 code, externalized prompts/schemas, verbose logging, environment variables only.
