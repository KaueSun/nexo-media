# ADR-008 — Versões e toolchain (PENDENTE de spike)
**Status:** proposta. `gradle/libs.versions.toml` usa versões que eu conhecia (AGP 8.7.3, Kotlin 2.1.0, Compose BOM 2024.12.01, tv-material 1.0.0, Media3 1.5.1, OkHttp 4.12.0, Coil 2.7.0, Gradle 8.11.1, JDK 17). **Não foram resolvidas no Maven** (sem acesso de rede no ambiente de autoria). O spike F0-03 deve atualizá-las para estáveis atuais e rodar `./gradlew build`.
Verificação local do domínio usou Kotlin 2.5.0 (conda-forge) — o código de domínio é Kotlin padrão e não depende da versão do plugin.
UI usa `androidx.tv:tv-material` (Button/Text/MaterialTheme) + foundation (cartões focáveis próprios), para minimizar APIs experimentais.
