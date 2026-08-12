plugins {
    id("library-conventions")
    id("io.spring.dependency-management")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:4.1.0")
    }
}

dependencies {
    api(project(":packages:common-web"))
    api("org.springframework.boot:spring-boot-starter-aspectj")
    api("com.github.ben-manes.caffeine:caffeine")

    compileOnly("org.springframework.boot:spring-boot-autoconfigure")
}
