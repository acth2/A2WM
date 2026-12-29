plugins {
    id("java")
}

group = "fr.acth2.a2wm"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.acth2:a2util-lib:8.12.2")
    implementation("net.java.dev.jna:jna-platform:5.19.1")
    implementation("com.google.code.gson:gson:2.11.0")
}

tasks.withType<JavaExec> {
    jvmArgs("-Djava.library.path=/usr/local/lib")
}

tasks.jar {
    archiveFileName.set("a2wm.jar")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest {
        attributes("Main-Class" to "fr.acth2.a2wm.Main")
    }
    from({
        configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) }
    })
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
}

tasks.register<Copy>("syncLib") {
    from(configurations.runtimeClasspath)
    into("lib")
}