# ADR-010 — Política de rede do player
**Status:** aceita. `PolicyEnforcingHttp.mediaClient`: (1) `Dns` só resolve hosts aprovados; (2) interceptor de rede reconfere esquema+host a cada salto; (3) `followSslRedirects(false)` impede https→http. Sem `networkSecurityConfig` ⇒ cleartext bloqueado globalmente.
**Risco residual:** hosts em IP literal não passam pelo `Dns`; o TCP connect pode ocorrer antes do interceptor bloquear (nenhuma requisição HTTP é enviada). Cobertura em `PolicyEnforcingHttpTest` (escrito, **não executado**).
