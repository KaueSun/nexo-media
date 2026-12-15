# Mídia de demonstração

O [diagnóstico HTTP do build 2](https://github.com/KaueSun/nexo-media/actions/runs/49509428779) pediu apenas um intervalo de bytes em 15/12/2026. O antigo arquivo `BigBuckBunny_320x180.mp4` da Blender retornou 404. A listagem indicava um ZIP. Os dois endereços alternativos do Google retornaram 403 e foram descartados.

| Oferta | Fonte e crédito | Evidência do servidor |
|---|---|---|
| Big Buck Bunny, trecho MP4 720p de 10 s | [Test Videos, H.264](https://test-videos.co.uk/bigbuckbunny/mp4-h264), © 2008 Blender Foundation, www.bigbuckbunny.org | 206, video/mp4, assinatura ftyp |
| Big Buck Bunny, HLS | [Playlist adaptativa de testes da Mux](https://test-streams.mux.dev/), mesma obra | 206, audio/mpegurl, início #EXTM3U |
| Sintel, trailer 480p | [Diretório da Blender](https://download.blender.org/durian/trailer/), © 2010 Blender Foundation, durian.blender.org | 206, video/mp4, assinatura ftyp |

A [Blender descreve a atribuição para Big Buck Bunny](https://peach.blender.org/about/) e os [termos de Sintel](https://durian.blender.org/about/). As obras usam [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/). Manter os créditos originais nas reproduções integrais. A amostra é um trecho recodificado por terceiros. O aplicativo não embute vídeos, logos ou marcas da Blender.

O uso destes servidores fica restrito aos testes do MVP. Evitar repetição automática e carga excessiva, conforme o [aviso do Test Videos](https://test-videos.co.uk/). Antes de qualquer distribuição, rever a disponibilidade, as condições de hospedagem e a atribuição. O retorno HTTP demonstra acessibilidade a partir do runner naquele instante. Reprodução e decodificação são testadas à parte.
