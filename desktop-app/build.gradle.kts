desktopApp {
    application {
        mainClass = "com.example.desktop.MainKt"
    }
    features {
        logger()
        resources()
        tests()
    }
    buildConfig { packageName = "com.example.desktop" }
    dependencies {
        projects.core.greeting.api.jvmImpl
        projects.core.greeting.impl.jvmImpl
    }
}
