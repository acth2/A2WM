plugins {
    id("java")
}

group = "fr.acth2.updater"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.acth2:a2util-lib:8.12.2")
    implementation("net.java.dev.jna:jna-platform:5.19.1")
    implementation("com.google.code.gson:gson:2.11.0")
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaExec> {
    jvmArgs("-Djava.library.path=/usr/local/lib")
}