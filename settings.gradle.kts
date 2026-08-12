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
    ":packages:common-security",
    ":packages:common-log",
    ":packages:common-cache",
    ":packages:common-file",
    ":packages:common-lock",
    ":packages:common-mq",
    ":packages:common-tenant",
    ":packages:common-scope",
)

// apps/ 业务服务
include(
    ":apps:_template",
    ":apps:admin-server",
)
