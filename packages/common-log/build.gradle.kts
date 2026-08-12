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

    compileOnly("org.springframework.boot:spring-boot-autoconfigure")
}
