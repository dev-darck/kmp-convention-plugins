androidApp {
    features {
        logger()
    }
    android {
        namespace = "com.example.android"
        applicationId = "com.example.android"
        flavors {
            dimension("distribution")
            flavor("internal") {
                applicationIdSuffix = ".internal"
            }
            flavor("store")
        }
        lint {
            // Keep detector workarounds at module level instead of hardcoding them in the convention.
            disable("NullSafeMutableLiveData", "FlowOperatorInvokedInComposition")
        }
    }

    dependencies {
        projects.core.greeting.api.implementation
        projects.core.greeting.impl.implementation
        lib.androidx.activity.compose.implementation
    }
}
