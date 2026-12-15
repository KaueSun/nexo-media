# Mídia de demonstração — licenças e pendências
| Mídia | Origem pretendida | Licença (conforme meu conhecimento) |
|---|---|---|
| Big Buck Bunny (MP4 320p; HLS de teste) | download.blender.org / test-streams.mux.dev | © Blender Foundation, CC BY 3.0 |
| Sintel (trailer 480p) | download.blender.org | © Blender Foundation, CC BY 3.0 |

**Pendências (não verificadas — sem acesso de rede ao autorar):** (1) confirmar que cada URL em `DemoProvider` ainda existe e serve o formato esperado; (2) reler os termos de cada host (em especial o stream HLS de teste do Mux, que é de terceiros); (3) manter a atribuição exibida na tela de detalhes (já implementada). Se alguma URL falhar, o app mostra erro amigável (T10) — substitua por outra mídia aberta e ajuste `DemoProvider.APPROVED_HOSTS`.
