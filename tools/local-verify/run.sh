#!/usr/bin/env bash
# Compila e roda os testes de domínio/demo SEM Gradle, usando apenas o kotlinc (conda-forge) e as jars que ele traz.
# Uso: KOTLIN_HOME=/caminho/kt/libexec/kotlin tools/local-verify/run.sh [main|test|all]
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
KH="${KOTLIN_HOME:?defina KOTLIN_HOME (diretório que contém bin/ e lib/)}"
LIB="$KH/lib"; OUT="$ROOT/build-local"; mode="${1:-all}"
CP="$LIB/kotlin-stdlib.jar:$LIB/kotlinx-coroutines-core-jvm.jar:$LIB/kotlin-test.jar:$LIB/kotlin-test-junit.jar"
KC="$KH/bin/kotlinc"
rm -rf "$OUT"; mkdir -p "$OUT/main" "$OUT/stubs" "$OUT/test" "$OUT/runner"
echo "== compilando stub JUnit + runner"; "$KC" -nowarn -d "$OUT/stubs" "$ROOT"/tools/local-verify/stubs/org/junit/Test.kt
"$KC" -nowarn -cp "$CP:$OUT/stubs" -d "$OUT/runner" "$ROOT/tools/local-verify/Runner.kt"
echo "== compilando código de produção (core/domain + providers/demo)"
"$KC" -Werror -cp "$CP" -d "$OUT/main" $(find "$ROOT"/core/domain/src/main "$ROOT"/providers/demo/src/main -name '*.kt') 
[ "$mode" = main ] && exit 0
echo "== compilando testes"
"$KC" -nowarn -cp "$CP:$OUT/stubs:$OUT/main" -d "$OUT/test" $(find "$ROOT"/core/domain/src/test "$ROOT"/providers/demo/src/test -name '*.kt')
CLASSES=$(cd "$OUT/test" && grep -rl "" . >/dev/null; find . -name '*Test.class' | sed 's#^\./##; s#\.class$##; s#/#.#g' | sort | tr '\n' ' ')
echo "== executando"
java -cp "$CP:$OUT/stubs:$OUT/main:$OUT/test:$OUT/runner" RunnerKt $CLASSES
