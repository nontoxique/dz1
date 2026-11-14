plugins {
    id("java")
    id("io.qameta.allure") version "4.3.1"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

allure {
    version.set("2.38.1")
    adapter {
        allureJavaVersion.set("3.1.1")
    }
    report {
        dependencies {
            allureRawResultElements(files(layout.buildDirectory.dir("allure-results")))
        }
    }
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:3.26.3")
    implementation("io.rest-assured:rest-assured:6.0.1")
    testImplementation("com.fasterxml.jackson.core:jackson-databind:2.17.2")
    implementation("org.seleniumhq.selenium:selenium-java:4.49.0")
    implementation("com.codeborne:selenide:7.18.2")
    implementation("org.aeonbits.owner:owner:1.0.12")
    implementation(platform("io.qameta.allure:allure-bom:3.1.1"))
    implementation("io.qameta.allure:allure-selenide")
    implementation("io.qameta.allure:allure-rest-assured")
    testImplementation("io.qameta.allure:allure-jupiter")
}
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<JavaExec> {
    jvmArgs("-Dfile.encoding=UTF-8", "-Dconsole.encoding=UTF-8")
}
tasks.withType<JavaExec> {
    jvmArgs(
        "-Dfile.encoding=UTF-8",
        "-Dconsole.encoding=UTF-8",
        "-Dstdout.encoding=UTF-8",
        "-Dstderr.encoding=UTF-8"
    ) }

tasks.test {
    useJUnitPlatform()
}
tasks.register("over") {
    doLast { println("Test run is over") }
}
tasks.register<Test>("allTests") {
    group = "Test"
    testClassesDirs = tasks.test.get().testClassesDirs
    classpath = tasks.test.get().classpath
    useJUnitPlatform {
        includeTags("smoke")
        excludeTags("dz3")
    }
}
tasks.named("over") {
    dependsOn("allTests")
}
tasks.register<Test>("APItests") {
    group = "Test"
    testClassesDirs = tasks.test.get().testClassesDirs
    classpath = tasks.test.get().classpath
    useJUnitPlatform {
        includeTags("APItestdz")
    }
}
tasks.register<Test>("UItests") {
    group = "Test"
    testClassesDirs = tasks.test.get().testClassesDirs
    classpath = tasks.test.get().classpath
    useJUnitPlatform {
        includeTags("UItestdz")
    }
}
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    systemProperty("allure.results.directory", layout.buildDirectory.dir("allure-results").get().asFile.absolutePath)
}
