
# 开发规范指南
为保证代码质量、可维护性、安全性与可扩展性，请在开发过程中严格遵循以下规范。

## 一、项目基本信息

- **操作系统版本**：Windows 10
- **工作区路径**：E:\IdeaProjects\price-calculation-platform
- **代码作者**：Administrator

## 二、技术栈要求

- **语言版本**：Java 1.8.0_152
- **构建工具**：Maven
- **核心依赖**：
  - `spring-boot-starter-web` (version 2.5.15)
  - `spring-boot-starter-security` (version 2.5.15)
  - `spring-boot-starter-data-redis` (version 2.5.15)
  - `spring-boot-starter-validation` (version 2.5.15)
  - `lombok` (version 1.18.24)
  - `druid-spring-boot-starter` (version 1.2.23)
  - `mybatis-plus-boot-starter` (version 3.5.3.1)
  - `pagehelper-spring-boot-starter` (version 1.4.7)
  - `fastjson2` (version 2.0.53)
  - `easyexcel` (version 3.2.1)
  - `springdoc-openapi-webmvc-core` (version 1.6.15)
  - `springdoc-openapi-javadoc` (version 1.6.15)
  - `quartz` (version 2.3.2)
  - `redisson-spring-boot-starter` (version 3.20.1)
  - `sa-token-spring-boot-starter` (version 1.34.0)
  - `sa-token-jwt` (version 1.34.0)
  - `dynamic-datasource-spring-boot-starter` (version 3.5.2)
  - `aviator` (version 5.3.1)
  - `spring-cloud-starter-openfeign` (version 3.0.2)
  - `mysql-connector-java` (version 8.0.33)
  - `ojdbc8` (version 19.8.0.0)
  - `kaptcha` (version 2.3.3)
  - `oshi-core` (version 6.6.5)
  - `commons-io` (version 2.13.0)
  - `poi-ooxml` (version 4.1.2)
  - `jjwt` (version 0.9.1)
  - `bcprov-jdk15to18` (version 1.72)
  - `transmittable-thread-local` (version 2.14.2)

## 三、目录结构

```
price-calculation-platform
├── doc
├── logs
├── node_modules
├── ruoyi-admin
│   └── src
│       └── main
│           ├── java
│           │   └── com
│           │       └── ruoyi
│           │           └── web
│           │               ├── controller
│           │               │   ├── common
│           │               │   ├── monitor
│           │               │   ├── system
│           │               │   ├── tool
│           │               │   └── workflow
│           │               └── core
│           │                   └── config
│           └── resources
│               ├── i18n
│               ├── META-INF
│               └── mybatis
├── ruoyi-common
│   └── src
│       └── main
│           └── java
│               └── com
│                   └── ruoyi
│                       └── common
│                           ├── annotation
│                           ├── captcha
│                           ├── config
│                           │   └── serializer
│                           ├── constant
│                           ├── convert
│                           ├── core
│                           │   ├── controller
│                           │   ├── domain
│                           │   │   ├── dto
│                           │   │   ├── entity
│                           │   │   └── model
│                           │   ├── mapper
│                           │   ├── page
│                           │   ├── redis
│                           │   ├── service
│                           │   ├── text
│                           │   └── validate
│                           ├── encrypt
│                           │   └── encryptor
│                           ├── enums
│                           ├── excel
│                           ├── exception
│                           │   ├── base
│                           │   ├── file
│                           │   ├── job
│                           │   └── user
│                           ├── filter
│                           ├── helper
│                           ├── mybatis
│                           ├── service
│                           ├── utils
│                           │   ├── bean
│                           │   ├── file
│                           │   ├── html
│                           │   ├── http
│                           │   ├── ip
│                           │   ├── poi
│                           │   ├── reflect
│                           │   ├── sign
│                           │   ├── spring
│                           │   ├── sql
│                           │   └── uuid
│                           └── xss
├── ruoyi-cost-calculation
│   └── src
│       ├── main
│       │   ├── java
│       │   │   └── com
│       │   │       └── ruoyi
│       │   │           ├── approval
│       │   │           │   ├── detail
│       │   │           │   │   ├── controller
│       │   │           │   │   ├── domain
│       │   │           │   │   ├── mapper
│       │   │           │   │   ├── service
│       │   │           │   │   │   └── impl
│       │   │           │   │   └── vo
│       │   │           │   ├── flow
│       │   │           │   │   ├── controller
│       │   │           │   │   ├── domain
│       │   │           │   │   ├── mapper
│       │   │           │   │   └── service
│       │   │           │   │       └── impl
│       │   │           │   ├── instance
│       │   │           │   │   ├── controller
│       │   │           │   │   ├── domain
│       │   │           │   │   ├── mapper
│       │   │           │   │   └── service
│       │   │           │   │       └── impl
│       │   │           │   ├── instances
│       │   │           │   │   ├── controller
│       │   │           │   │   ├── domain
│       │   │           │   │   ├── dto
│       │   │           │   │   ├── mapper
│       │   │           │   │   └── service
│       │   │           │   │       └── impl
│       │   │           │   └── main
│       │   │           │       ├── aspectj
│       │   │           │       ├── controller
│       │   │           │       ├── domain
│       │   │           │       ├── dto
│       │   │           │       ├── mapper
│       │   │           │       ├── service
│       │   │           │       │   └── impl
│       │   │           │       └── vo
│       │   │           ├── common
│       │   │           ├── packprice
│       │   │           │   ├── controller
│       │   │           │   ├── domain
│       │   │           │   ├── mapper
│       │   │           │   └── service
│       │   │           │       └── impl
│       │   │           ├── product
│       │   │           │   ├── controller
│       │   │           │   ├── domain
│       │   │           │   ├── mapper
│       │   │           │   └── service
│       │   │           │       └── impl
│       │   │           ├── productinfo
│       │   │           │   ├── controller
│       │   │           │   ├── domain
│       │   │           │   ├── mapper
│       │   │           │   └── service
│       │   │           │       └── impl
│       │   │           ├── resultprice
│       │   │           │   ├── controller
│       │   │           │   ├── domain
│       │   │           │   ├── mapper
│       │   │           │   └── service
│       │   │           │       └── impl
│       │   │           └── utils
│       │   └── resources
│       │       └── mapper
│       │           ├── approval
│       │           │   ├── detail
│       │           │   ├── flow
│       │           │   ├── instance
│       │           │   ├── instances
│       │           │   └── main
│       │           └── cost
│       └── test
│           └── java
├── ruoyi-flowable
│   └── src
│       └── main
│           └── java
│               └── com
│                   └── ruoyi
│                       └── flowable
│                           ├── common
│                           │   ├── constant
│                           │   └── enums
│                           ├── config
│                           ├── core
│                           │   └── domain
│                           ├── factory
│                           ├── flow
│                           ├── listener
│                           └── utils
├── ruoyi-framework
│   └── src
│       └── main
│           └── java
│               └── com
│                   └── ruoyi
│                       └── framework
│                           ├── aspectj
│                           ├── config
│                           │   └── properties
│                           ├── datasource
│                           ├── handler
│                           ├── interceptor
│                           │   └── impl
│                           ├── manager
│                           │   └── factory
│                           ├── security
│                           │   ├── context
│                           │   ├── filter
│                           │   └── handle
│                           └── web
│                               ├── domain
│                               │   └── server
│                               ├── exception
│                               └── service
├── ruoyi-generator
│   └── src
│       └── main
│           ├── java
│           │   └── com
│           │       └── ruoyi
│           │           └── generator
│           │               ├── config
│           │               ├── controller
│           │               ├── domain
│           │               ├── mapper
│           │               ├── service
│           │               └── util
│           └── resources
│               ├── mapper
│               │   └── generator
│               └── vm
│                   ├── java
│                   ├── js
│                   ├── sql
│                   ├── vue
│                   │   └── v3
│                   └── xml
├── ruoyi-price-calculation
│   └── src
│       └── main
│           ├── java
│           │   └── com
│           │       └── ruoyi
│           │           ├── api
│           │           │   ├── control
│           │           │   └── feishu
│           │           ├── approvallog
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── bipcustomer
│           │           │   ├── controller
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── contractfile
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── feishu
│           │           │   ├── config
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   │   └── messageEntity
│           │           │   ├── dto
│           │           │   ├── enums
│           │           │   ├── exception
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── grossmarginrule
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── materialarchive
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── dto
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── mechanismdata
│           │           │   └── main
│           │           │       ├── controller
│           │           │       └── service
│           │           │           └── impl
│           │           ├── org
│           │           │   ├── feishudept
│           │           │   │   ├── controller
│           │           │   │   ├── domain
│           │           │   │   ├── mapper
│           │           │   │   └── service
│           │           │   │       └── impl
│           │           │   └── feishuemployee
│           │           │       ├── domain
│           │           │       └── mapper
│           │           ├── pricecontract
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── dto
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── pricecontractfreegift
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── pricecontractgrandson
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── dto
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── pricecontractson
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── pricecontrolrule
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── pricegrossprotect
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── pricemechanismfillingmain
│           │           │   ├── controller
│           │           │   ├── domain
│           │           │   ├── dto
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── task
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           ├── test
│           │           └── untils
│           │               ├── mapper
│           │               └── service
│           │                   └── impl
│           └── resources
│               └── mapper
├── ruoyi-quartz
│   └── src
│       └── main
│           ├── java
│           │   └── com
│           │       └── ruoyi
│           │           └── quartz
│           │               ├── config
│           │               ├── controller
│           │               ├── domain
│           │               ├── mapper
│           │               ├── service
│           │               │   └── impl
│           │               ├── task
│           │               └── util
│           └── resources
│               └── mapper
│                   └── quartz
├── ruoyi-system
│   └── src
│       └── main
│           ├── java
│           │   └── com
│           │       └── ruoyi
│           │           ├── system
│           │           │   ├── domain
│           │           │   │   └── vo
│           │           │   ├── mapper
│           │           │   └── service
│           │           │       └── impl
│           │           └── workflow
│           │               ├── domain
│           │               │   ├── bo
│           │               │   ├── dto
│           │               │   └── vo
│           │               ├── handler
│           │               ├── mapper
│           │               └── service
│           │                   └── impl
│           └── resources
│               └── mapper
│                   ├── system
│                   └── workflow
├── ruoyi-ui
│   ├── html
│   ├── node_modules
│   │   ├── @antfu
│   │   │   └── utils
│   │   ├── @antv
│   │   │   └── hierarchy
│   │   │       ├── assets
│   │   │       └── src
│   │   │           └── layout
│   │   ├── @babel
│   │   │   ├── helper-string-parser
│   │   │   ├── helper-validator-identifier
│   │   │   ├── parser
│   │   │   │   └── typings
│   │   │   └── types
│   │   ├── @bpmn-io
│   │   │   └── diagram-js-ui
│   │   ├── @ctrl
│   │   │   └── tinycolor
│   │   ├── @element-plus
│   │   │   └── icons-vue
│   │   ├── @esbuild
│   │   │   └── win32-x64
│   │   ├── @floating-ui
│   │   │   ├── core
│   │   │   ├── dom
│   │   │   └── utils
│   │   │       └── dom
│   │   ├── @isaacs
│   │   │   └── cliui
│   │   ├── @jridgewell
│   │   │   └── sourcemap-codec
│   │   ├── @logicflow
│   │   │   ├── core
│   │   │   │   ├── __tests__
│   │   │   │   │   ├── algorithm
│   │   │   │   │   ├── bugs
│   │   │   │   │   ├── event
│   │   │   │   │   ├── history
│   │   │   │   │   ├── model
│   │   │   │   │   │   ├── edge
│   │   │   │   │   │   └── node
│   │   │   │   │   ├── style
│   │   │   │   │   ├── tool
│   │   │   │   │   ├── util
│   │   │   │   │   └── view
│   │   │   │   │       ├── behavior
│   │   │   │   │       ├── edge
│   │   │   │   │       ├── node
│   │   │   │   │       ├── overlay
│   │   │   │   │       ├── shape
│   │   │   │   │       └── text
│   │   │   │   └── src
│   │   │   │       ├── algorithm
│   │   │   │       ├── common
│   │   │   │       ├── constant
│   │   │   │       ├── event
│   │   │   │       ├── history
│   │   │   │       ├── keyboard
│   │   │   │       ├── model
│   │   │   │       │   ├── edge
│   │   │   │       │   └── node
│   │   │   │       ├── style
│   │   │   │       ├── tool
│   │   │   │       ├── util
│   │   │   │       └── view
│   │   │   │           ├── behavior
│   │   │   │           ├── edge
│   │   │   │           ├── node
│   │   │   │           ├── overlay
│   │   │   │           ├── shape
│   │   │   │           └── text
│   │   │   └── extension
│   │   │       ├── __test__
│   │   │       ├── es
│   │   │       │   ├── bpmn
│   │   │       │   │   ├── events
│   │   │       │   │   ├── flow
│   │   │       │   │   ├── gateways
│   │   │       │   │   └── tasks
│   │   │       │   ├── bpmn-adapter
│   │   │       │   ├── bpmn-elements
│   │   │       │   │   └── presets
│   │   │       │   │       ├── Event
│   │   │       │   │       ├── Flow
│   │   │       │   │       ├── Gateway
│   │   │       │   │       ├── Pool
│   │   │       │   │       └── Task
│   │   │       │   ├── bpmn-elements-adapter
│   │   │       │   ├── components
│   │   │       │   │   ├── context-menu
│   │   │       │   │   ├── control
│   │   │       │   │   ├── dnd-panel
│   │   │       │   │   ├── highlight
│   │   │       │   │   ├── menu
│   │   │       │   │   ├── mini-map
│   │   │       │   │   └── selection-select
│   │   │       │   ├── dynamic-group
│   │   │       │   ├── insert-node-in-polyline
│   │   │       │   ├── materials
│   │   │       │   │   ├── curved-edge
│   │   │       │   │   │   └── __test__
│   │   │       │   │   ├── group
│   │   │       │   │   └── node-selection
│   │   │       │   ├── mindmap
│   │   │       │   ├── NodeResize
│   │   │       │   │   ├── BasicShape
│   │   │       │   │   ├── control
│   │   │       │   │   └── node
│   │   │       │   ├── rect-label-node
│   │   │       │   ├── style
│   │   │       │   ├── tools
│   │   │       │   │   ├── auto-layout
│   │   │       │   │   ├── flow-path
│   │   │       │   │   ├── label
│   │   │       │   │   ├── proximity-connect
│   │   │       │   │   └── snapshot
│   │   │       │   └── turbo-adapter
│   │   │       └── src
│   │   │           ├── bpmn
│   │   │           │   ├── events
│   │   │           │   ├── flow
│   │   │           │   ├── gateways
│   │   │           │   └── tasks
│   │   │           ├── bpmn-adapter
│   │   │           ├── bpmn-elements
│   │   │           │   ├── __tests__
│   │   │           │   └── presets
│   │   │           │       ├── Event
│   │   │           │       ├── Flow
│   │   │           │       ├── Gateway
│   │   │           │       ├── Pool
│   │   │           │       └── Task
│   │   │           ├── bpmn-elements-adapter
│   │   │           │   └── __tests__
│   │   │           ├── components
│   │   │           │   ├── context-menu
│   │   │           │   ├── control
│   │   │           │   ├── dnd-panel
│   │   │           │   ├── highlight
│   │   │           │   ├── menu
│   │   │           │   ├── mini-map
│   │   │           │   └── selection-select
│   │   │           ├── dynamic-group
│   │   │           ├── insert-node-in-polyline
│   │   │           ├── materials
│   │   │           │   ├── curved-edge
│   │   │           │   │   └── __test__
│   │   │           │   ├── group
│   │   │           │   └── node-selection
│   │   │           ├── mindmap
│   │   │           ├── NodeResize
│   │   │           │   ├── BasicShape
│   │   │           │   ├── control
│   │   │           │   └── node
│   │   │           ├── rect-label-node
│   │   │           ├── style
│   │   │           ├── tools
│   │   │           │   ├── auto-layout
│   │   │           │   ├── flow-path
│   │   │           │   ├── label
│   │   │           │   ├── proximity-connect
│   │   │           │   └── snapshot
│   │   │           └── turbo-adapter
│   │   ├── @nodelib
│   │   │   ├── fs.scandir
│   │   │   ├── fs.stat
│   │   │   └── fs.walk
│   │   ├── @one-ini
│   │   │   └── wasm
│   │   ├── @pkgjs
│   │   │   └── parseargs
│   │   │       ├── examples
│   │   │       └── internal
│   │   ├── @popperjs
│   │   │   └── core
│   │   ├── @rollup
│   │   │   ├── pluginutils
│   │   │   │   ├── node_modules
│   │   │   │   │   └── picomatch
│   │   │   │   └── types
│   │   │   └── rollup-win32-x64-msvc
│   │   ├── @sphinxxxx
│   │   │   └── color-conversion
│   │   │       └── src
│   │   ├── @trysound
│   │   │   └── sax
│   │   ├── @types
│   │   │   ├── estree
│   │   │   ├── lodash
│   │   │   │   ├── common
│   │   │   │   └── fp
│   │   │   ├── lodash-es
│   │   │   ├── node
│   │   │   │   ├── assert
│   │   │   │   ├── compatibility
│   │   │   │   ├── dns
│   │   │   │   ├── fs
│   │   │   │   ├── readline
│   │   │   │   ├── stream
│   │   │   │   ├── timers
│   │   │   │   └── ts5.6
│   │   │   ├── svgo
│   │   │   └── web-bluetooth
│   │   ├── @vant
│   │   │   ├── icons
│   │   │   │   └── src
│   │   │   ├── popperjs
│   │   │   └── use
│   │   ├── @vitejs
│   │   │   └── plugin-vue
│   │   ├── @vue
│   │   │   ├── compiler-core
│   │   │   ├── compiler-dom
│   │   │   ├── compiler-sfc
│   │   │   ├── compiler-ssr
│   │   │   ├── devtools-api
│   │   │   ├── reactivity
│   │   │   │   └── node_modules
│   │   │   │       └── @vue
│   │   │   │           └── shared
│   │   │   ├── runtime-core
│   │   │   │   └── node_modules
│   │   │   │       └── @vue
│   │   │   │           └── shared
│   │   │   ├── runtime-dom
│   │   │   │   └── node_modules
│   │   │   │       └── @vue
│   │   │   │           └── shared
│   │   │   ├── server-renderer
│   │   │   │   └── node_modules
│   │   │   │       └── @vue
│   │   │   │           ├── compiler-core
│   │   │   │           ├── compiler-dom
│   │   │   │           ├── compiler-ssr
│   │   │   │           └── shared
│   │   │   └── shared
│   │   ├── @vue-flow
│   │   │   └── core
│   │   ├── @vue-office
│   │   │   ├── docx
│   │   │   ├── excel
│   │   │   └── pdf
│   │   ├── @vueup
│   │   │   └── vue-quill
│   │   ├── @vueuse
│   │   │   ├── core
│   │   │   │   └── node_modules
│   │   │   ├── metadata
│   │   │   └── shared
│   │   │       └── node_modules
│   │   ├── abbrev
│   │   ├── acorn
│   │   ├── ansi-regex
│   │   ├── ansi-styles
│   │   ├── anymatch
│   │   ├── arr-diff
│   │   ├── arr-flatten
│   │   ├── arr-union
│   │   ├── array-buffer-byte-length
│   │   │   └── test
│   │   ├── array-unique
│   │   ├── arraybuffer.prototype.slice
│   │   │   └── test
│   │   ├── assign-symbols
│   │   ├── async-function
│   │   │   └── test
│   │   ├── async-validator
│   │   │   ├── dist-node
│   │   │   ├── dist-types
│   │   │   │   ├── rule
│   │   │   │   └── validator
│   │   │   └── dist-web
│   │   ├── asynckit
│   │   ├── atob
│   │   ├── available-typed-arrays
│   │   │   └── test
│   │   ├── axios
│   │   ├── balanced-match
│   │   ├── base
│   │   │   └── node_modules
│   │   │       └── isobject
│   │   ├── big.js
│   │   ├── binary-extensions
│   │   ├── bluebird
│   │   │   └── js
│   │   │       ├── browser
│   │   │       └── release
│   │   ├── boolbase
│   │   ├── bpmn-js
│   │   │   └── test
│   │   │       ├── helper
│   │   │       ├── matchers
│   │   │       └── util
│   │   │           └── custom-rules
│   │   ├── bpmn-js-token-simulation
│   │   │   └── assets
│   │   │       └── css
│   │   ├── bpmn-moddle
│   │   │   └── resources
│   │   │       ├── bpmn
│   │   │       │   ├── json
│   │   │       │   └── xsd
│   │   │       └── bpmn-io
│   │   │           └── json
│   │   ├── brace-expansion
│   │   ├── braces
│   │   ├── cache-base
│   │   │   └── node_modules
│   │   │       ├── define-property
│   │   │       ├── is-descriptor
│   │   │       │   └── test
│   │   │       └── isobject
│   │   ├── call-bind
│   │   │   └── test
│   │   ├── call-bind-apply-helpers
│   │   │   └── test
│   │   ├── call-bound
│   │   │   └── test
│   │   ├── chalk
│   │   │   └── source
│   │   ├── chokidar
│   │   │   └── types
│   │   ├── class-utils
│   │   │   └── node_modules
│   │   │       ├── define-property
│   │   │       ├── is-descriptor
│   │   │       │   └── test
│   │   │       └── isobject
│   │   ├── classnames
│   │   ├── clipboard
│   │   │   ├── demo
│   │   │   ├── src
│   │   │   │   ├── actions
│   │   │   │   └── common
│   │   │   └── test
│   │   │       ├── actions
│   │   │       └── common
│   │   ├── clone
│   │   ├── clsx
│   │   ├── collection-visit
│   │   ├── color-convert
│   │   ├── color-name
│   │   ├── combined-stream
│   │   ├── commander
│   │   │   └── typings
│   │   ├── component-emitter
│   │   ├── component-event
│   │   │   └── test
│   │   ├── confbox
│   │   ├── config-chain
│   │   ├── copy-descriptor
│   │   ├── cors
│   │   ├── cross-spawn
│   │   ├── css-select
│   │   │   └── node_modules
│   │   │       ├── dom-serializer
│   │   │       ├── domelementtype
│   │   │       ├── domhandler
│   │   │       ├── domutils
│   │   │       └── entities
│   │   ├── css-tree
│   │   │   └── data
│   │   ├── css-what
│   │   ├── csso
│   │   ├── csstype
│   │   ├── d3-color
│   │   │   └── src
│   │   ├── d3-dispatch
│   │   │   └── src
│   │   ├── d3-drag
│   │   │   └── src
│   │   ├── d3-ease
│   │   │   └── src
│   │   ├── d3-interpolate
│   │   │   └── src
│   │   │       └── transform
│   │   ├── d3-selection
│   │   │   └── src
│   │   │       └── selection
│   │   ├── d3-timer
│   │   │   └── src
│   │   ├── d3-transition
│   │   │   └── src
│   │   │       ├── selection
│   │   │       └── transition
│   │   ├── d3-zoom
│   │   │   └── src
│   │   ├── data-view-buffer
│   │   │   └── test
│   │   ├── data-view-byte-length
│   │   │   └── test
│   │   ├── data-view-byte-offset
│   │   │   └── test
│   │   ├── dayjs
│   │   │   ├── esm
│   │   │   │   ├── locale
│   │   │   │   └── plugin
│   │   │   │       ├── advancedFormat
│   │   │   │       ├── arraySupport
│   │   │   │       ├── badMutable
│   │   │   │       ├── bigIntSupport
│   │   │   │       ├── buddhistEra
│   │   │   │       ├── calendar
│   │   │   │       ├── customParseFormat
│   │   │   │       ├── dayOfYear
│   │   │   │       ├── devHelper
│   │   │   │       ├── duration
│   │   │   │       ├── isBetween
│   │   │   │       ├── isLeapYear
│   │   │   │       ├── isMoment
│   │   │   │       ├── isoWeek
│   │   │   │       ├── isoWeeksInYear
│   │   │   │       ├── isSameOrAfter
│   │   │   │       ├── isSameOrBefore
│   │   │   │       ├── isToday
│   │   │   │       ├── isTomorrow
│   │   │   │       ├── isYesterday
│   │   │   │       ├── localeData
│   │   │   │       ├── localizedFormat
│   │   │   │       ├── minMax
│   │   │   │       ├── negativeYear
│   │   │   │       ├── objectSupport
│   │   │   │       ├── pluralGetSet
│   │   │   │       ├── preParsePostFormat
│   │   │   │       ├── quarterOfYear
│   │   │   │       ├── relativeTime
│   │   │   │       └── timezone
│   │   │   └── toArray
```

## 四、分层架构规范

| 层级        | 职责说明                         | 开发约束与注意事项                                               |
|-------------|----------------------------------|----------------------------------------------------------------|
| **Controller** | 处理 HTTP 请求与响应，定义 API 接口 | 不得直接访问数据库，必须通过 Service 层调用                  |
| **Service**    | 实现业务逻辑、事务管理与数据校验   | 必须通过 Repository 层访问数据库；返回 DTO 而非 Entity（除非必要） |
| **Repository** | 数据库访问与持久化操作             | 继承 `JpaRepository`；使用 `@EntityGraph` 避免 N+1 查询问题     |
| **Entity**     | 映射数据库表结构                   | 不得直接返回给前端（需转换为 DTO）；包名统一为 `entity`         |

### 接口与实现分离

- 所有接口实现类需放在接口所在包下的 `impl` 子包中。

## 五、安全与性能规范

### 输入校验

- 使用 `@Valid` 与 JSR-303 校验注解（如 `@NotBlank`, `@Size` 等）
  - 注意：Spring Boot 2.5.x 中校验注解位于 `javax.validation.constraints.*`

- 禁止手动拼接 SQL 字符串，防止 SQL 注入攻击。

### 事务管理

- `@Transactional` 注解仅用于 **Service 层**方法。
- 避免在循环中频繁提交事务，影响性能。

## 六、代码风格规范

### 命名规范

| 类型       | 命名方式             | 示例                  |
|------------|----------------------|-----------------------|
| 类名       | UpperCamelCase       | `UserServiceImpl`     |
| 方法/变量  | lowerCamelCase       | `saveUser()`          |
| 常量       | UPPER_SNAKE_CASE     | `MAX_LOGIN_ATTEMPTS`  |

### 注释规范

- 所有类、方法、字段需添加 **Javadoc** 注释。

### 类型命名规范（阿里巴巴风格）

| 后缀 | 用途说明                     | 示例         |
|------|------------------------------|--------------|
| DTO  | 数据传输对象                 | `UserDTO`    |
| DO   | 数据库实体对象               | `UserDO`     |
| BO   | 业务逻辑封装对象             | `UserBO`     |
| VO   | 视图展示对象                 | `UserVO`     |
| Query| 查询参数封装对象             | `UserQuery`  |

### 实体类简化工具

- 使用 Lombok 注解替代手动编写 getter/setter/构造方法：
  - `@Data`
  - `@NoArgsConstructor`
  - `@AllArgsConstructor`

## 七、扩展性与日志规范

### 接口优先原则

- 所有业务逻辑通过接口定义（如 `UserService`），具体实现放在 `impl` 包中（如 `UserServiceImpl`）。

### 日志记录

- 使用 `@Slf4j` 注解代替 `System.out.println`

## 八、编码原则总结

| 原则       | 说明                                       |
|------------|--------------------------------------------|
| **SOLID**  | 高内聚、低耦合，增强可维护性与可扩展性     |
| **DRY**    | 避免重复代码，提高复用性                   |
| **KISS**   | 保持代码简洁易懂                           |
| **YAGNI**  | 不实现当前不需要的功能                     |
| **OWASP**  | 防范常见安全漏洞，如 SQL 注入、XSS 等      |

## 九、其他通用规则

- 使用 `fastjson2` 作为 JSON 解析器，避免使用 `jackson-databind`。
- 使用 `MyBatis-Plus` 进行数据库操作，避免直接使用 `MyBatis`。
- 使用 `Redisson` 进行 Redis 操作，避免直接使用 `Jedis` 或 `Lettuce`。
- 使用 `Sa-Token` 进行权限认证，避免直接使用 `Spring Security`。
- 使用 `PageHelper` 进行分页处理，避免手动编写分页逻辑。
- 使用 `Quartz` 进行定时任务管理，避免使用其他定时任务框架。
- 使用 `EasyExcel` 进行 Excel 文件读写操作，避免使用 `Apache POI`。
- 使用 `Hutool` 工具包进行常用操作，避免重复造轮子。
- 使用 `Aviator` 进行脚本引擎操作，避免使用其他脚本引擎。
- 使用 `Feign` 进行 HTTP 客户端操作，避免使用其他 HTTP 客户端框架。
- 使用 `XSS` 过滤器防止跨站脚本攻击。
- 使用 `Token` 进行会话管理，避免直接使用 `Session`。
- 使用 `Druid` 数据库连接池，避免使用其他数据库连接池。
- 使用 `MyBatis` 的 `@EntityGraph` 和 `@Cacheable` 注解优化数据库查询性能。
- 使用 `Spring Cloud` 的 `OpenFeign` 进行微服务之间的通信。
- 使用 `Maven` 进行项目的构建和依赖管理。
- 使用 `Maven Compiler Plugin` 配置 Java 版本为 1.8。
- 使用 `Maven War Plugin` 打包 WAR 文件。
- 使用 `Maven Surefire Plugin` 进行单元测试。
- 使用 `Maven Javadoc Plugin` 生成 Javadoc 文档。
- 使用 `Maven Dependency Plugin` 管理依赖关系。
- 使用 `Maven Assembly Plugin` 打包项目到单个可执行文件。
- 使用 `Maven Shade Plugin` 打包项目并重命名依赖。
- 使用 `Maven Resources Plugin` 复制资源文件。
- 使用 `Maven Deploy Plugin` 部署项目到远程仓库。
- 使用 `Maven Install Plugin` 安装项目到本地仓库。
- 使用 `Maven Clean Plugin` 清理项目构建目录。
- 使用 `Maven Source Plugin` 打包源代码。
- 使用 `Maven Gpg Plugin` 对发布包进行签名。
- 使用 `Maven Jarsigner Plugin` 对发布包进行签名。
- 使用 `Maven Help Plugin` 查看项目的帮助信息。
- 使用 `Maven Site Plugin` 生成项目站点。
- 使用 `Maven Project Info Reports Plugin` 生成项目报告。
- 使用 `Maven Checkstyle Plugin` 进行代码检查。
- 使用 `Maven PMD Plugin` 进行代码静态分析。
- 使用 `Maven FindBugs Plugin` 进行代码静态分析。
- 使用 `Maven SonarQube Scanner Plugin` 进行代码质量管理。
- 使用 `Maven Jacoco Plugin` 进行代码覆盖率统计。
- 使用 `Maven Enforcer Plugin` 强制执行某些规则。
- 使用 `Maven Versions Plugin` 管理项目的版本。
- 使用 `Maven Release Plugin` 发布项目。
- 使用 `Maven Appassembler Plugin` 生成应用程序启动脚本。
- 使用 `Maven Archetype Plugin` 创建项目模板。
- 使用 `Maven Shade Plugin` 打包项目并重命名依赖。
- 使用 `Maven Dependency Plugin` 管理依赖关系。
- 使用 `Maven Assembly Plugin` 打包项目到单个可执行文件。
- 使用 `Maven War Plugin` 打包 WAR 文件。
- 使用 `Maven Surefire Plugin` 进行单元测试。
- 使用 `Maven Javadoc Plugin` 生成 Javadoc 文档。
- 使用 `Maven Resources Plugin` 复制资源文件。
- 使用 `Maven Deploy Plugin` 部署项目到远程仓库。
- 使用 `Maven Install Plugin` 安装项目到本地仓库。
- 使用 `Maven Clean Plugin` 清理项目构建目录。
- 使用 `Maven Source Plugin` 打包源代码。
- 使用 `Maven Gpg Plugin` 对发布包进行签名。
- 使用 `Maven Jarsigner Plugin` 对发布包进行签名。
- 使用 `Maven Help Plugin` 查看项目的帮助信息。
- 使用 `Maven Site Plugin` 生成项目站点。
- 使用 `Maven Project Info Reports Plugin` 生成项目报告。
- 使用 `Maven Checkstyle Plugin` 进行代码检查。
- 使用 `Maven PMD Plugin` 进行代码静态分析。
- 使用 `Maven FindBugs Plugin` 进行代码静态分析。
- 使用 `Maven SonarQube Scanner Plugin` 进行代码质量管理。
- 使用 `Maven Jacoco Plugin` 进行代码覆盖率统计。
- 使用 `Maven Enforcer Plugin` 强制执行某些规则。
- 使用 `Maven Versions Plugin` 管理项目的版本。
- 使用 `Maven Release Plugin` 发布项目。
- 使用 `Maven Appassembler Plugin` 生成应用程序启动脚本。
- 使用 `Maven Archetype Plugin` 创建项目模板。
- 使用 `Maven Shade Plugin` 打包项目并重命名依赖。
- 使用 `Maven Dependency Plugin` 管理依赖关系。
- 使用 `Maven Assembly Plugin` 打包项目到单个可执行文件。
- 使用 `Maven War Plugin` 打包 WAR 文件。
- 使用 `Maven Surefire Plugin` 进行单元测试。
- 使用 `Maven Javadoc Plugin` 生成 Javadoc 文档。
- 使用 `Maven Resources Plugin` 复制资源文件。
- 使用 `Maven Deploy Plugin` 部署项目到远程仓库。
- 使用 `Maven Install Plugin` 安装项目到本地仓库。
- 使用 `Maven Clean Plugin` 清理项目构建目录。
- 使用 `Maven Source Plugin` 打包源代码。
- 使用 `Maven Gpg Plugin` 对发布包进行签名。
- 使用 `Maven Jarsigner Plugin` 对发布包进行签名。
- 使用 `Maven Help Plugin` 查看项目的帮助信息。
- 使用 `Maven Site Plugin` 生成项目站点。
- 使用 `Maven Project Info Reports Plugin` 生成项目报告。
- 使用 `Maven Checkstyle Plugin` 进行代码检查。
- 使用 `Maven PMD Plugin` 进行代码静态分析。
- 使用 `Maven FindBugs Plugin` 进行代码静态分析。
- 使用 `Maven SonarQube Scanner Plugin` 进行代码质量管理。
- 使用 `Maven Jacoco Plugin` 进行代码覆盖率统计。
- 使用 `Maven Enforcer Plugin` 强制执行某些规则。
- 使用 `Maven Versions Plugin` 管理项目的版本。
- 使用 `Maven Release Plugin` 发布项目。
- 使用 `Maven Appassembler Plugin` 生成应用程序启动脚本。
- 使用 `Maven Archetype Plugin` 创建项目模板。
