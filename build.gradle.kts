import dev.slne.surf.api.gradle.util.registerRequired

plugins {
    id("dev.slne.surf.api.gradle.paper-plugin")
}

group = "dev.slne.surf.building"
version = findProperty("version") as String

surfPaperPluginApi {
    mainClass("dev.slne.surf.building.PaperMain")
    generateLibraryLoader(false)

    authors.add("red")

    serverDependencies {
        registerRequired("surf-core-paper")
    }
}

dependencies {
    compileOnly(libs.surf.core.api.paper)

    testImplementation(libs.surf.core.i18n)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

sourceSets.test {
    runtimeClasspath += sourceSets.main.get().compileClasspath
}
