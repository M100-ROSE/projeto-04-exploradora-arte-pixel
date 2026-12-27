// Build raiz do projeto (Gradle Kotlin DSL).
// O build.gradle.kts antigo na raiz estava em sintaxe Groovy e foi substituído por este arquivo;
// a configuração do módulo Android fica em app/build.gradle.kts.
plugins {
    id("com.android.application") version "8.2.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
}
