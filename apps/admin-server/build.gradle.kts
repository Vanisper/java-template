plugins {
    id("spring-app-conventions")
}

dependencies {
    implementation(project(":packages:common-web"))
    implementation(project(":packages:common-crud"))
    implementation(project(":packages:common-security"))
    implementation(project(":packages:common-log"))
    implementation(project(":packages:common-cache"))
    implementation(project(":packages:common-file"))
    implementation(project(":packages:common-lock"))
    implementation(project(":packages:common-mq"))
    implementation(project(":packages:common-tenant"))
    implementation(project(":packages:biz-scope"))
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-persistence")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("com.h2database:h2")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
}
