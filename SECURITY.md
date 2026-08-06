# Security Policy

## Reporting Security Vulnerabilities

We take the security of **My Diary (আমার ডায়েরি)** seriously. Since this is an offline-first personal life book application storing personal reflections and sensitive user memories locally on-device, security and privacy are paramount.

If you discover a security vulnerability or potential data leak:

1. **Do NOT open a public GitHub issue**.
2. Email security details to `security@example.com` or contact project maintainers directly.
3. Include:
   - Type of issue (e.g. key leakage, plaintext export vulnerability, SQL injection in local search).
   - Detailed steps to reproduce.
   - Affected version(s).

## Security Protections

- **Zero Remote Tracking**: All diary entries, signatures, drawings, photos, and voice notes remain on the user's local device in encrypted or secure local storage.
- **Environment Secrets**: API keys (if configured) are loaded via `.env` / BuildConfig and never committed to version control.
- **Keystore Isolation**: Release signing keys are injected dynamically via Base64 environment variables in CI/CD pipelines and deleted immediately after build execution.
