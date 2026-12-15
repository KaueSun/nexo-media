# ADR-008 — Versões para o primeiro APK

Em 15/12/2026 mantivemos o wrapper Gradle 8.11.1 e a execução em JDK 17. O JAR foi comparado à [lista oficial de hashes](https://gradle.org/release-checksums/) e o download da distribuição está protegido por `distributionSha256Sum`. O [AGP 8.10.1](https://developer.android.com/build/releases/agp-8-10-0-release-notes) aceita essa combinação e o [plugin Kotlin 2.2.21](https://kotlinlang.org/docs/gradle-configure-project.html) cobre as duas versões em sua matriz. O plugin Compose acompanha Kotlin. Java e Kotlin geram bytecode de nível 17.

Usamos Build Tools 35.0.0, compileSdk e targetSdk 35, minSdk 28. O teste de compatibilidade mira API 30. Os artefatos de UI e reprodução foram alinhados a Compose BOM 2025.05.01, [TV Material 1.0.1](https://developer.android.com/jetpack/androidx/releases/tv#1.0.1) e [Media3 1.7.1](https://developer.android.com/jetpack/androidx/releases/media3#1.7.1). Conferir o catálogo para a lista completa.

O CI usa o SDK da imagem Linux do GitHub e instala a plataforma e as ferramentas pelo sdkmanager. Não requer o pacote obsoleto `tools`. Os resultados ficam no relatório de testes. A instalação em hardware da Amazon continua sendo um aceite independente.
