// Runner mínimo usado SOMENTE para verificação local sem Gradle/Maven (ambiente sem acesso ao Maven Central).
// No projeto real os testes rodam com JUnit via Gradle (`./gradlew test`).
import java.lang.reflect.InvocationTargetException

fun main(args: Array<String>) {
    var pass = 0; var fail = 0
    for (cn in args) {
        val cls = Class.forName(cn)
        val methods = cls.declaredMethods.filter { m -> m.annotations.any { it.annotationClass.java.name == "org.junit.Test" } }.sortedBy { it.name }
        for (m in methods) {
            val inst = cls.getDeclaredConstructor().newInstance()
            val started = System.nanoTime()
            try {
                m.invoke(inst); pass++
                println("PASS  ${cls.simpleName}.${m.name}  (${(System.nanoTime() - started) / 1_000_000} ms)")
            } catch (e: InvocationTargetException) {
                fail++
                println("FAIL  ${cls.simpleName}.${m.name}\n      ${e.targetException}")
            }
        }
    }
    println("\nTotal: ${pass + fail}  Passaram: $pass  Falharam: $fail")
    if (fail > 0) System.exit(1)
}
