
plugins {
    kotlin("jvm") version "2.4.0"
    id("io.github.octavius-framework.i18n")
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.octavius-framework:i18n-core:2.1.0")
    testImplementation(kotlin("test"))
}

octaviusI18n {
    generators {
        create("main") {
            targetPackage = "com.example.i18n"
            objectName = "Tr"
        }
        create("camp") {
            sourceProject = project(":camp")
            targetPackage = "com.example.camp.i18n"
            objectName = "CampTr"
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
