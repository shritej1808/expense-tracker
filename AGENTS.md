# Instructions for AI coding assistants

Read the "Project context for AI assistants and new contributors" section of `README.md` before changing anything. It lists the goal, constraints, current state, next steps, key files and conventions.

Rules:
- Never add collection of bank credentials, OTPs, full card numbers or CVVs. No real data or secrets in git.
- Verify with the commands under "Verify your changes" in the README before reporting work as done.
- Parsers are unverified against real alerts. Add redacted real samples to `ParserTest` before trusting them.
