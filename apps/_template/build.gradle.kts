plugins {
    id("spring-app-conventions")
}

dependencies {
    implementation(project(":packages:common-web"))
    implementation(project(":packages:common-crud"))
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("com.h2database:h2")
}
