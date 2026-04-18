moduleImpl {
    module {
        features {
            logger()
            tests { unit() }
        }
    }
    dependencies {
        projects.core.greeting.api.commonImpl
    }
}
