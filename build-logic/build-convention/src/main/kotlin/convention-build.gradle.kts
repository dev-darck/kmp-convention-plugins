import io.github.kmpconventions.buildconvention.configureRootVersioning

configureRootVersioning()

val enforceDetektOnCheck = providers
    .gradleProperty("convention.detekt.enforceOnCheck")
    .orNull
    ?.toBooleanStrictOrNull()
    ?: true

subprojects {
    version = rootProject.version
    pluginManager.apply("convention-project-dsl")

    if (enforceDetektOnCheck) {
        tasks.matching { it.name == "check" }.configureEach {
            dependsOn(tasks.matching { it.name == "detekt" })
        }
    }
}
