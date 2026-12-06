plugins {
    java
    application
    id("me.champeau.jmh") version "0.7.2"
}

group = "dijkstra"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
    options.encoding = "UTF-8"
}

application {
    mainClass.set("dijkstra.Main")
}

tasks.test {
    useJUnitPlatform()
}

jmh {
    warmupIterations.set(2)
    iterations.set(5)
    fork.set(1)
    timeUnit.set("ms")
    resultFormat.set("CSV") // build/results/jmh/results.csv
    jvmArgs.set(listOf("-Xmx2g")) // the 1M-node graphs need some room
}
