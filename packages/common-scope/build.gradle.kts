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
    api(project(":packages:common-crud"))
    api("org.springframework.boot:spring-boot-starter-data-jpa")
}
