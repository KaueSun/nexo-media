# Teste no Fire TV Stick 4K Max

## Conferir o aparelho e obter o APK

1. Na TV, abra **Configurações → Meu Fire TV → Sobre**. Registre o nome do modelo, a versão do Fire OS e, em Rede, o IPv4. O modelo esperado no ADB é `AFTKRT`, API 30, conforme a [tabela da Amazon](https://developer.amazon.com/docs/device-specs/identify-fire-tv-devices). O código externo K3R6AT é uma indicação. A versão realmente instalada deve ser lida na TV.
2. No repositório privado, entre em [Actions](https://github.com/KaueSun/nexo-media/actions/workflows/ci.yml) e escolha a execução indicada no README. Em **Artifacts**, baixe `Nexo-Media-debug`. Extraia o APK e `SHA256SUMS` na mesma pasta. Essa é uma compilação de teste sem token.
3. No PC, use as [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools). Ative **Depuração ADB** em Opções do desenvolvedor apenas para o teste, na mesma rede local. Não abra portas no roteador. Aceite a conexão do seu próprio computador no aviso da TV. Se o menu estiver oculto, consulte o [guia da Amazon para ADB](https://developer.amazon.com/docs/fire-tv/connecting-adb-to-device.html).

## Windows

No PowerShell, a partir da raiz do projeto, ajuste o IP e os caminhos. Para consultar o dispositivo sem instalar, use o primeiro comando. O segundo confere o SHA-256, verifica AFTKRT e API 30 e instala o APK com `-r`. O script seleciona somente o IP informado e desconecta ao terminar.

```powershell
.\tools\instalar-fire-tv.ps1 -IP 192.168.1.50 -Adb C:\platform-tools\adb.exe -SomenteVerificar
.\tools\instalar-fire-tv.ps1 -IP 192.168.1.50 -Adb C:\platform-tools\adb.exe -Apk C:\Nexo\Nexo-Media-debug.apk
```

Se a primeira conexão mostrar `unauthorized`, confirme o aviso na TV e repita a consulta. O script não desinstala versões anteriores. O runner pode gerar outra chave de debug em uma execução posterior. Em caso de `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, preserve os dados antes de decidir remover o app anterior.

## ADB manual

Use o endereço real no lugar do exemplo. Os comandos abaixo pressupõem `adb` no PATH e o terminal na pasta do APK.

```text
adb connect 192.168.1.50:5555
adb -s 192.168.1.50:5555 shell getprop ro.product.model
adb -s 192.168.1.50:5555 shell getprop ro.build.version.sdk
adb -s 192.168.1.50:5555 shell getprop ro.build.display.id
adb -s 192.168.1.50:5555 install -r Nexo-Media-debug.apk
adb -s 192.168.1.50:5555 shell am start -W -n br.nexo.media/.MainActivity
adb disconnect 192.168.1.50:5555
```

Desative a depuração ao terminar. `am start -W` mede o lançamento da atividade. Meça separadamente a primeira tela navegável com foco visível.

## Checklist físico

Registre data, modelo, versão do Fire OS, versão do APK, hash e condições de rede. Marque somente itens observados na TV.

- [ ] Home funciona sem navegador e sem credenciais com 12 títulos. Sem internet, mostra o catálogo de demonstração.
- [ ] T08. Com as setas, passe de Big Buck Bunny para Sintel. Abra e volte ao mesmo cartão. Teste também ao fim de um trilho e na fileira de séries.
- [ ] RF07. Maré Vermelha informa indisponibilidade e permite voltar.
- [ ] T07. Abra a busca, use o teclado da TV e altere a consulta rapidamente. Confirme o resultado final e o botão Voltar.
- [ ] T09. Teste MP4 de 10 s, HLS adaptativo e trailer de Sintel. Confira imagem, áudio nas faixas disponíveis, pausa, retomada e avanço quando permitido.
- [ ] T10. Interrompa a conexão durante HLS até esgotar o buffer. Verifique a mensagem e o retorno. Restaure a conexão.
- [ ] T17. Durante a reprodução, pressione Home. Confira silêncio em segundo plano e retorno pausado.
- [ ] RNF03 e RNF05. Em pelo menos 20 tentativas por cenário, registre o tempo até foco utilizável com cache aquecido e da seleção da fonte ao primeiro quadro. Ordene as medidas e registre mediana e p95. Metas de 3 s e 5 s respectivamente.
