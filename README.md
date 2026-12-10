# SymCats Android

SymCats 是一个使用 Kotlin 与 Jetpack Compose 开发的宠物领养移动端应用。项目面向游客、普通用户和平台管理员，覆盖宠物浏览与搜索、领养申请、公告、在线咨询、个人资料及管理后台等业务流程。

客户端采用单 Activity、Compose、MVVM 和 Repository 架构，通过 Retrofit 对接 `SymCats-Backend` 提供的 `/api/v1` REST API。

> 当前仓库是 Android 客户端，后端未包含在本仓库中。

## 界面预览

![SymCats 移动端界面设计稿](docs/pet-adoption-mobile-ui.png)

> `docs` 目录在当前 `.gitignore` 中被排除。公开分发项目时，应单独确认预览图片和接口文档是否纳入版本控制。

## 功能概览

### 游客

- 浏览首页推荐宠物和待领养宠物。
- 按分类筛选宠物。
- 按名称或品种进行服务端关键字搜索。
- 查看宠物详情和真实上传图片。
- 浏览公告列表、置顶公告和公告详情。
- 浏览公开问答。
- 阅读用户协议和隐私政策。
- 进入登录、注册或游客浏览流程。

### 普通用户

- 注册、登录和有效会话自动恢复。
- 编辑昵称、手机号、邮箱、性别和个人简介。
- 上传、预览和更换头像。
- 提交领养申请并填写居住情况、家庭意见、养宠经验、照护计划和紧急预案。
- 查看申请详情、审核状态和审核备注。
- 取消待审核领养申请。
- 创建公开或私密咨询。
- 查看自己的咨询、管理员回复并继续追问。
- 修改登录密码。
- 配置本机通知偏好。
- 退出登录。

### 管理员

- 查看管理数据概览和待处理申请。
- 审核领养申请，支持自定义拒绝原因。
- 新建、编辑、发布、下线、换图和删除宠物。
- 新建、编辑、发布、下线公告，支持公告封面和置顶设置。
- 创建、编辑、排序、启用、停用和删除宠物分类。
- 查看全部咨询、回复咨询并关闭咨询。
- 查看用户列表，启用或禁用普通用户。
- 查看公开数据回退结果和统一的接口错误提示。

## 主要页面

| 页面 | 说明 |
| --- | --- |
| 首页 | 推荐宠物、分类、搜索入口和平台动态 |
| 宠物 | 服务端搜索、分类筛选和分页加载 |
| 宠物详情 | 图片预览、基础信息、健康信息、咨询和领养入口 |
| 申请 | 当前用户的领养申请列表 |
| 申请详情 | 完整申请材料、审核结果和取消操作 |
| 公告 | 置顶与普通公告列表 |
| 公告详情 | 发布时间、摘要和完整正文 |
| 我的咨询 | 当前用户的咨询列表和新建入口 |
| 发起咨询 | 分类、可见范围、主题和正文 |
| 公开问答 | 已回复公开咨询列表和只读详情 |
| 个人中心 | 用户资料、申请、咨询、公告和设置入口 |
| 管理工作台 | 宠物、分类、审核、公告、咨询和用户管理 |

## 技术栈

| 分类 | 技术 |
| --- | --- |
| 语言 | Kotlin 2.4 |
| UI | Jetpack Compose、Material 3 |
| 状态管理 | ViewModel、StateFlow、Coroutines |
| 网络 | Retrofit 2、OkHttp、Gson |
| 图片加载 | Coil 3 |
| 本地存储 | SharedPreferences |
| 图片选择 | Activity Result API |
| 构建 | Gradle 9.5.1、Android Gradle Plugin 9.3.3 |
| 测试 | JUnit 4、Compose UI Test、Espresso |

Android 配置：

| 项目 | 值 |
| --- | --- |
| 应用 ID | `com.sympsel.symcats` |
| `minSdk` | 25 |
| `targetSdk` | 37 |
| `compileSdk` | 37 |
| Java 兼容级别 | Java 11 |

## 项目结构

```text
SymCats/
├─ app/src/main/java/com/sympsel/symcats/
│  ├─ activity/          # 登录、注册和主界面 Activity
│  ├─ data/local/        # 会话、登录事件和通知偏好
│  ├─ data/remote/       # Retrofit API、OkHttp 和 Mediatype 配置
│  ├─ data/repository/   # 数据请求与 Result 封装
│  ├─ model/             # 数据模型和业务枚举
│  ├─ ui/component/      # 通用 Compose 组件
│  ├─ ui/navigation/     # 底部导航与二级页面路由
│  ├─ ui/presentation/   # 日期、图片 URL 等展示转换
│  ├─ ui/screen/         # 登录、首页、宠物、申请、咨询和管理页面
│  ├─ validation/        # 表单校验
│  └─ viewmodel/         # 登录、注册和主业务状态
├─ app/src/test/         # JVM 单元测试
├─ app/src/androidTest/  # Android 仪器测试
├─ docs/                 # 设计稿、接口文档和数据库脚本
├─ tools/                # 应用图标生成脚本
├─ icon.png              # 应用图标源图
└─ README.md
```

## 架构说明

### 页面导航

项目使用单 Activity 和状态驱动导航：

- 底部导航管理首页、宠物、申请、公告和我的五个一级页面。
- `OverlayScreen` 管理宠物详情、公告详情、申请详情、咨询和管理后台等二级页面。
- `rememberSaveable` 保存当前标签、二级页面和选中数据 ID。
- `BackHandler` 处理系统返回键和页面返回链路。

### 数据流

```text
Compose Screen
      |
      v
MainViewModel / LoginViewModel
      |
      v
Repository
      |
      v
Retrofit + OkHttp
      |
      v
SymCats Backend REST API
```

- Repository 将 Retrofit 响应转换为 `Result<T>`。
- ViewModel 统一维护加载、提交、上传、错误和成功状态。
- 私有接口会自动附带 `Authorization: Bearer <token>`。
- 非登录接口收到 `401` 时会清除本地会话，并切回登录页。

## 后端依赖

后端项目默认地址：

```text
http://localhost:8080/api/v1/
```

Android 模拟器访问宿主机需要使用：

```text
http://10.0.2.2:8080/api/v1/
```

启动后端：

```powershell
Set-Location ..\SymCats-Backend\symcats
.\scripts\start-backend.ps1
```

后端详细配置见：

- [后端 README](../SymCats-Backend/symcats/README.md)
- [RESTful 接口文档](docs/宠物领养平台-RESTful接口文档.md)

检查服务是否可用：

```powershell
Invoke-RestMethod "http://localhost:8080/api/v1/pets?page=1&size=1"
```

## 环境要求

- Windows 10/11，推荐使用 PowerShell 7。
- JDK 25。
- Android Studio 或 Android SDK，需包含 API 37。
- Android 模拟器或 API 25 以上真机。
- 可运行的 SymCats 后端服务。
- 首次构建需要可用的 Gradle 9.5.1 发行包。
- 更新图标时需要 `ffmpeg` 位于 `PATH`。

> `gradle/wrapper/gradle-wrapper.properties` 当前使用本地文件地址 `file:///D:/env/gradle-9.5.1-bin.zip`。如果该文件不存在，请将 `distributionUrl` 改为 Gradle 官方发行地址，或在本机对应路径准备 Gradle 9.5.1。

## 快速开始

### 1. 配置 Android SDK

确认项目根目录的 `local.properties` 包含正确 SDK 路径：

```properties
sdk.dir=D\:\\path\\to\\Android\\SDK
```

在 Windows 中，反斜杠需要转义。

### 2. 配置 JDK

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
```

也可使用 JDK 25。若用户目录下的 JDK 受权限限制，优先尝试 Android Studio 自带的 JBR。

### 3. 启动后端

```powershell
Set-Location ..\SymCats-Backend\symcats
.\scripts\start-backend.ps1
```

### 4. 构建客户端

```powershell
Set-Location D:\shared\Code\program\SymCats
.\gradlew.bat :app:assembleDebug
```

APK 输出位置：

```text
app/build/outputs/apk/debug/app-debug.apk
```

### 5. 安装到设备

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

如果 APK 签名与设备上已有版本不一致，需要先卸载旧版本，或使用同一调试签名重新构建。卸载应用会清除本地登录态和设置。

## API 地址配置

Debug 构建在未显式配置主机时会自动选择：

- USB 真机：`127.0.0.1:8080`，通过 `adb reverse` 转发到开发电脑。
- Android 模拟器：`10.0.2.2:8080`，直接映射到宿主机。

USB 真机联调推荐使用一键脚本：

```powershell
.\scripts\run-usb-device.ps1
```

脚本会建立 `tcp:8080 -> tcp:8080` 的 USB 反向端口、构建 Debug APK、安装并启动应用。也可手工执行：

```powershell
adb -s <设备序列号> reverse tcp:8080 tcp:8080
.\gradlew.bat :app:assembleDebug -PsymcatsBackendHost=127.0.0.1
adb -s <设备序列号> install -r app\build\outputs\apk\debug\app-debug.apk
```

如需通过局域网直连，显式传入电脑的局域网 IP：

通过 Gradle 属性覆盖后端主机：

```powershell
.\gradlew.bat :app:assembleDebug -PsymcatsBackendHost=192.168.1.10
```

或通过环境变量：

```powershell
$env:SYMCATS_BACKEND_HOST = "192.168.1.10"
.\gradlew.bat :app:assembleDebug
```

真机联调要求：

- USB 联调时设备已授权 USB 调试；局域网联调时手机和电脑处于同一局域网。
- 后端监听 `0.0.0.0:8080`。
- 不得在真机使用模拟器专用地址 `10.0.2.2`。
- 局域网联调应使用电脑局域网 IP，而不是手机自己的 `localhost`。
- Android 系统允许应用访问本地网络。
- 防火墙允许访问 8080 端口。

## 演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 普通用户 | `petlover` | `Pet@123456` |
| 管理员 | `admin` | `Admin@123456` |

普通用户也可使用手机号 `13800138000` 或邮箱 `petlover@example.com` 登录。

> 演示账号仅用于本地开发。部署到公开环境前必须修改密码，并关闭或删除初始化测试账号。

## 图片上传

客户端通过 `POST /files/images` 上传图片：

- 支持 JPG、JPEG、PNG 和 WEBP。
- 单张图片最大 5 MB。
- 头像使用 `purpose=AVATAR`。
- 宠物图片使用 `purpose=PET`。
- 公告封面使用 `purpose=ANNOUNCEMENT`。

后端返回 `/uploads/...` 相对地址，客户端会根据 API 主机自动转换为完整图片地址。图片加载失败时：

- 宠物图片回退到代码绘制的宠物插画。
- 用户头像回退到昵称首字。

## 应用图标

源图为根目录的 `icon.png`。

重新生成图标：

```powershell
pwsh -NoProfile -File tools/update-app-icon.ps1 `
  -SourcePath ".\icon.png" `
  -OutputFormat png
```

支持的输出格式：

```text
png | jpg | webp
```

脚本会生成：

- `mdpi` 到 `xxxhdpi` 普通启动图标。
- 圆形启动图标。
- Adaptive Icon 前景图。
- 登录页使用的 `app_icon`。

## 测试

运行 JVM 单元测试：

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

运行 Android 仪器测试：

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

当前单元测试覆盖：

- 登录仓库响应解析与错误处理。
- 本地会话有效期。
- 媒体 URL 解析。
- 领养申请表单校验。

当前验证结果：

- `compileDebugKotlin` 通过。
- `assembleDebug` 通过。
- 14 个 JVM 单元测试通过。
- 已在模拟器验证登录守卫、用户协议、图片上传/预览、咨询创建、申请详情和管理端关键页面。

## 常见问题

### 无法连接后端

检查：

```powershell
Invoke-RestMethod "http://localhost:8080/api/v1/pets?page=1&size=1"
```

- 模拟器应使用 `10.0.2.2`。
- 真机应使用电脑局域网 IP。
- 后端必须运行在 8080 端口。
- 检查 Windows 防火墙与本地网络权限。

### 登录后立即回到登录页

- 检查后端是否返回有效 Token。
- 检查 Token 是否过期。
- 检查系统时间是否准确。
- 查看 Logcat 中的 `401` 请求。

### 图片上传失败

- 检查格式是否为 JPG、PNG 或 WEBP。
- 检查图片是否超过 5 MB。
- 检查后端 `uploads` 目录是否可写。
- 检查 `/uploads/**` 静态资源映射是否正常。

### 管理端或公开问答显示服务内部错误

这类错误通常来自后端接口，而不是 Android 页面。请检查：

- 后端控制台异常日志。
- 数据库初始化数据。
- 对应列表查询接口是否可用。
- 响应中的 `traceId`。

客户端会通过 Snackbar 展示错误，并对部分公开数据提供回退展示。

### Gradle 无法启动

- 确认 `JAVA_HOME` 指向真实存在的 JDK。
- 使用 Android Studio JBR。
- 检查 Gradle 9.5.1 本地发行包是否存在。
- 检查 `local.properties` 中的 Android SDK 路径。

### 安装时报签名不一致

不同环境可能使用不同的 `debug.keystore`。可执行：

```powershell
adb uninstall com.sympsel.symcats
adb install app\build\outputs\apk\debug\app-debug.apk
```

此操作会清除应用本地会话和设置。

## 已知限制

- 后端不在当前仓库中，需单独启动。
- 公开宠物搜索已支持服务端分页，部分管理列表仍按单次最多 100 条加载。
- 通知设置当前为本地提醒偏好，尚未接入 FCM 或系统推送。
- 开发环境使用 HTTP 和模拟 JWT，不适合直接部署到公网。
- Android UI 自动化测试覆盖仍较少，关键流程目前以手工回归为主。

## 安全说明

- 不得在公开仓库或生产环境保留演示密码。
- 生产环境必须启用 HTTPS。
- 后端必须执行真实的 Token 签名校验和角色授权。
- 上传目录需要限制文件类型、文件大小和访问权限。
- 手机号、邮箱、审核备注等个人信息不得写入无脱敏日志。

## License

本项目使用 [MIT License](LICENSE)。
