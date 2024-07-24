import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
    java
    id("org.springframework.boot") version "3.3.2"         // helps to manage Spring Boot dependencies, package and run
    id("io.spring.dependency-management") version "1.1.6"  // control the versions of dependencies
}

group = "der.eingeweihte"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
        sourceCompatibility = JavaVersion.VERSION_17
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

extra["springShellVersion"] = "3.3.1"

dependencies {
    implementation("org.springframework.shell:spring-shell-starter")
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.shell:spring-shell-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyManagement {
    imports {
        mavenBom(
            "org.springframework.shell:spring-shell-dependencies:${property("springShellVersion")}"
        )
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
    jvmArgs = listOf("-Xshare:off")  // Suppress OpenJDK warn while running 'Task :testClasses':
                                     //     Sharing is only supported for bootloader classes
}

springBoot {
    mainClass.set("der.eingeweihte.studentslist.App")
}

tasks.named<BootJar>("bootJar") {
    destinationDirectory.set(file(getLayout().buildDirectory.dir("artifacts")))
    archiveFileName.set("students-list-${archiveVersion.get()}.${archiveExtension.get()}")
}

tasks.getByName<Jar>("jar") {
    enabled = false
}
