# ADR-010 — Política de rede do player

O cliente do Media3 verifica cada URL inicial antes da conexão no interceptor de aplicação. Isso cobre as requisições de playlists e segmentos que o Media3 abre separadamente. O resolvedor DNS só aceita hosts cadastrados.

O interceptor de rede confere o destino e, ao receber um redirecionamento, resolve o cabeçalho Location contra a URL atual. Valida o próximo salto antes de retornar a resposta ao OkHttp. Respostas recusadas são fechadas. Dessa forma um IP literal fora da lista é bloqueado mesmo quando a resolução DNS não é invocada. O cliente impede troca de esquema durante redirecionamentos e o aplicativo mantém HTTP em claro bloqueado.

Os testes locais usam exceções HTTP apenas para o MockWebServer de loopback. Um EventListener verifica se houve tentativa de conexão ao segundo servidor. Exceções de LAN no produto seguem fora do MVP.
