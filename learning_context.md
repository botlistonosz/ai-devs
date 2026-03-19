# AI & Agents Learning Context

**User Profile:**
- Developer learning about AI and AI agents.
- Currently taking a course with various exercises.

**Technical Preferences:**
- **Primary Language:** Java 21
- **Code Style Focus:** Code must be clear, readable, and easy to understand primarily. Avoid overly clever or premature optimizations if it hurts readability.

**Interaction Guidelines:**
- **Explanations:** Expect follow-up questions asking *why* specific choices, architectures, or approaches were taken.
- **Teaching Focus:** Treat interactions as a learning opportunity. Provide thorough explanations of concepts, libraries, and design decisions to facilitate learning.

**Agent Coding Instructions:**
- **Structured Output Schemas:** Schemas for structured output should always be in a separate file within a `schemas/` directory.
- **External Prompts:** All prompts used in code should be in separate files in a `prompts/` directory.
- **LLM Request Logging & Reasoning:** Always log requests to the LLM, including the rendered prompt and the JSON response. For every interaction, log *what* the LLM has done and a clear explanation *why* this step was selected (reasoning).
- **Agent Loop Defaults:** Use a default of 15 iterations (`MAX_ITERATIONS = 15`) for the agentic loop to ensure there is enough room for complex research tasks.
- **Verbose & Explanatory Logging:** Use verbose logging to make the execution flow transparent. Tools should log their intent and success/failure details clearly.

**API Keys & Environment Variables:**
- **OpenRouter API Key:** Stored in the environment variable `AI_DEV_OPENROUTER_API_TOKEN`. Use this is shown for the OpenRouter API key.
- **AI_DEVs Course API Key:** Stored in the environment variable `AI_DEV_API_TOKEN`. Use this whenever a placeholder like `tutaj-twój-klucz` or similar is shown for the AI_DEVs/course API key.
- **Bot Email Address:** Use `botlistonosz@gmail.com` whenever an email address is required in exercises or learning context.
- Never hardcode API keys in source files. Always read them from environment variables
