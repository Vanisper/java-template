rootProject.name = "java-template"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

// packages/ 基础库
include(
    ":packages:common-core",
    ":packages:common-web",
    ":packages:common-crud",
)

// apps/ 业务服务
include(
    ":apps:_template",
)
