#requires -Version 7.0

[CmdletBinding()]
param(
    [string]$Group = "27",
    [ValidatePattern("^\d+$")]
    [string]$StudentId = "202434072046",
    [string]$StudentName = "赵轩",
    [string]$AppName = "SymCats",
    [string]$AndroidSource = (Split-Path -Parent $PSScriptRoot),
    [string]$BackendSource = (
        Join-Path (
            Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
        ) "SymCats-Backend\symcats"
    ),
    [string]$OutputDirectory = (
        Join-Path (Split-Path -Parent $PSScriptRoot) "deliverables"
    ),
    [switch]$Force
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Get-FullPath {
    param([Parameter(Mandatory)][string]$Value)

    if ([IO.Path]::IsPathRooted($Value)) {
        return [IO.Path]::GetFullPath($Value)
    }
    return [IO.Path]::GetFullPath((Join-Path (Get-Location).Path $Value))
}

function Assert-PathInside {
    param(
        [Parameter(Mandatory)][string]$ChildPath,
        [Parameter(Mandatory)][string]$ParentPath
    )

    $child = [IO.Path]::GetFullPath($ChildPath).TrimEnd(
        [IO.Path]::DirectorySeparatorChar,
        [IO.Path]::AltDirectorySeparatorChar
    )
    $parent = [IO.Path]::GetFullPath($ParentPath).TrimEnd(
        [IO.Path]::DirectorySeparatorChar,
        [IO.Path]::AltDirectorySeparatorChar
    )
    $separator = [IO.Path]::DirectorySeparatorChar
    if (
        $child -ne $parent -and
        -not $child.StartsWith(
            "$parent$separator",
            [StringComparison]::OrdinalIgnoreCase
        )
    ) {
        throw "Refusing to operate outside the expected directory: $child"
    }
}

function ConvertTo-SafeArchivePart {
    param(
        [Parameter(Mandatory)][string]$Value,
        [Parameter(Mandatory)][string]$Label
    )

    $safe = ($Value.Trim() -replace "\s+", "") -replace '[<>:"/\\|?*\x00-\x1F]', "_"
    $safe = $safe.TrimEnd(".", " ")
    if ([string]::IsNullOrWhiteSpace($safe)) {
        throw "$Label cannot be empty after filename normalization."
    }
    return $safe
}

function Write-Utf8File {
    param(
        [Parameter(Mandatory)][string]$Path,
        [Parameter(Mandatory)][string]$Content
    )

    $parent = Split-Path -Parent $Path
    if (-not [string]::IsNullOrWhiteSpace($parent)) {
        [void](New-Item -ItemType Directory -Path $parent -Force)
    }
    $encoding = [Text.UTF8Encoding]::new($false)
    [IO.File]::WriteAllText($Path, $Content, $encoding)
}

function Update-TextFile {
    param(
        [Parameter(Mandatory)][string]$Path,
        [Parameter(Mandatory)][scriptblock]$Transform
    )

    $content = [IO.File]::ReadAllText($Path)
    $updated = & $Transform $content
    if ($updated -eq $content) {
        return
    }
    Write-Utf8File -Path $Path -Content $updated
}

function Copy-FilteredTree {
    param(
        [Parameter(Mandatory)][string]$Source,
        [Parameter(Mandatory)][string]$Destination,
        [string[]]$SpecificExclusions = @()
    )

    $sourceFull = Get-FullPath $Source
    $destinationFull = Get-FullPath $Destination
    if (-not (Test-Path -LiteralPath $sourceFull -PathType Container)) {
        throw "Source directory does not exist: $sourceFull"
    }

    $excludedDirectoryNames = [Collections.Generic.HashSet[string]]::new(
        [StringComparer]::OrdinalIgnoreCase
    )
    foreach ($name in @(
        ".git",
        ".gradle",
        ".idea",
        ".kotlin",
        ".presentation-build",
        ".vscode",
        "build",
        "captures",
        "commits",
        "deliverables",
        "dist",
        "docs",
        "logs",
        "node_modules",
        "out",
        "presentations",
        "target",
        "uploads"
    )) {
        [void]$excludedDirectoryNames.Add($name)
    }

    $excludedFileNames = [Collections.Generic.HashSet[string]]::new(
        [StringComparer]::OrdinalIgnoreCase
    )
    foreach ($name in @(
        ".DS_Store",
        "HELP.md",
        "Thumbs.db",
        "local.properties"
    )) {
        [void]$excludedFileNames.Add($name)
    }

    $excludedFilePatterns = @(
        "^\.env$",
        "^\.env\..+$",
        "^.+\.iml$",
        "^.+\.log$",
        "^.+\.tmp$",
        "^.+\.zip$",
        "^.+\.apk$",
        "^.+\.aab$",
        "^.+\.jks$",
        "^.+\.keystore$",
        "^.+\.p12$",
        "^.+\.pem$",
        "^.+\.key$"
    )

    $specificExclusionSet = [Collections.Generic.HashSet[string]]::new(
        [StringComparer]::OrdinalIgnoreCase
    )
    foreach ($path in $SpecificExclusions) {
        [void]$specificExclusionSet.Add($path.Replace("\", "/").TrimStart("/"))
    }

    [void](New-Item -ItemType Directory -Path $destinationFull -Force)
    foreach ($file in Get-ChildItem -LiteralPath $sourceFull -Recurse -File -Force) {
        $relative = [IO.Path]::GetRelativePath($sourceFull, $file.FullName).Replace("\", "/")
        if ($specificExclusionSet.Contains($relative)) {
            continue
        }

        $segments = @($relative -split "/")
        $directorySegments = if ($segments.Count -gt 1) {
            @($segments[0..($segments.Count - 2)])
        } else {
            @()
        }
        if ($directorySegments.Where({ $excludedDirectoryNames.Contains($_) }).Count -gt 0) {
            continue
        }

        if ($excludedFileNames.Contains($file.Name)) {
            continue
        }
        if ($excludedFilePatterns.Where({ $file.Name -match $_ }).Count -gt 0) {
            continue
        }

        $target = Join-Path $destinationFull $relative
        $targetParent = Split-Path -Parent $target
        [void](New-Item -ItemType Directory -Path $targetParent -Force)
        Copy-Item -LiteralPath $file.FullName -Destination $target
    }
}

function Set-OfficialGradleWrapper {
    param(
        [Parameter(Mandatory)][string]$ProjectRoot,
        [Parameter(Mandatory)][string]$Version
    )

    $wrapperPath = Join-Path $ProjectRoot "gradle\wrapper\gradle-wrapper.properties"
    if (-not (Test-Path -LiteralPath $wrapperPath -PathType Leaf)) {
        throw "Gradle wrapper properties are missing: $wrapperPath"
    }

    Update-TextFile -Path $wrapperPath -Transform {
        param($content)

        $officialUrl = "https\://services.gradle.org/distributions/gradle-$Version-bin.zip"
        $updated = [regex]::Replace(
            $content,
            "(?m)^distributionUrl=.*$",
            "distributionUrl=$officialUrl"
        )
        if ($updated -notmatch [regex]::Escape($officialUrl)) {
            throw "Failed to set the official Gradle distribution URL in $wrapperPath"
        }
        return $updated
    }
}

$rootReadme = @'
# SymCats 项目源码包

本压缩包只保留可导入、可构建、可运行所需的源码、配置、SQL、README 和必要资源，不包含 Git 历史、依赖缓存、构建产物、IDE 配置、本地数据库配置或演示截图归档。

## 目录结构

```text
symcats/
├─ symcats-android-client/   Android 客户端
├─ symcats-backend/          Spring Boot 后端
├─ docs/                     公共文档与数据库脚本
└─ README.md                 项目总说明
```

## Android 客户端

环境要求：

- JDK 25
- Android Studio
- Android SDK 37
- Android 模拟器或 API 25 以上真机

导入方式：

1. 在 Android Studio 中打开 `symcats-android-client`。
2. 配置 Android SDK，并让 IDE 生成本地 `local.properties`。
3. 启动 `symcats-backend` 后运行 `app` 配置。

命令行构建：

```powershell
Set-Location .\symcats-android-client
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

模拟器默认通过 `http://10.0.2.2:8080/api/v1/` 访问宿主机后端。

## Spring Boot 后端

环境要求：

- JDK 25
- MySQL 8.0 及以上
- PowerShell 7

首次运行前设置数据库和 JWT 环境变量：

```powershell
$env:SYMCATS_DB_URL = "jdbc:mysql://localhost:3306/pet_adoption"
$env:SYMCATS_DB_USERNAME = "your_mysql_user"
$env:SYMCATS_DB_PASSWORD = "your_mysql_password"
$env:SYMCATS_DB_INIT_MODE = "always"
$env:SYMCATS_JWT_SECRET = "replace-with-at-least-32-random-bytes"

Set-Location .\symcats-backend
.\scripts\start-backend.ps1
```

或直接运行：

```powershell
Set-Location .\symcats-backend
.\gradlew.bat bootRun
```

服务默认监听 `0.0.0.0:8080`，接口基地址为 `http://localhost:8080/api/v1`。

## 公共文档

| 文档 | 内容 |
| --- | --- |
| `docs/api-reference.md` | RESTful 接口、参数、响应和错误码 |
| `docs/database-schema.sql` | MySQL 8 建表、索引和约束 |
| `docs/database-er-diagram.md` | 实体关系、基数和关键约束说明 |
| `docs/ai-conversation-log.md` | AI 对话、真实提示词与迭代修改记录 |
| `docs/ui-preview.png` | 移动端界面设计参考 |

完整字段和限制以公共文档及子工程 README 为准。

## 验证

后端测试：

```powershell
Set-Location .\symcats-backend
.\gradlew.bat test
```

Android 构建与测试：

```powershell
Set-Location .\symcats-android-client
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

压缩包中的 Gradle Wrapper 已改为官方发行地址。首次构建需要联网下载 Gradle 9.5.1 和项目依赖。

## 安全说明

- 本包不包含真实数据库密码、JWT 生产密钥或上传目录。
- 课程演示账号仅用于本地环境，公开部署前必须修改或删除。
- 生产环境必须启用 HTTPS、使用随机 JWT 密钥，并限制上传文件类型和访问权限。
'@

$docsReadme = @'
# SymCats 公共文档

本目录只保留 Android 客户端与后端共同依赖的必要文档：

- `api-reference.md`：RESTful API 契约。
- `database-schema.sql`：MySQL 8 数据库结构，作为公共数据库脚本。
- `database-er-diagram.md`：数据库实体关系与关键约束。
- `ai-conversation-log.md`：AI 对话、真实提示词与迭代修改记录。
- `ui-preview.png`：移动端界面设计参考。

后端运行时还会使用 `symcats-backend/src/main/resources/schema.sql`、`data.sql` 和 `reset-schema.sql`；这些文件属于应用运行资源，由 Spring Boot 直接加载。
'@

$groupPart = ConvertTo-SafeArchivePart -Value $Group -Label "Group"
$studentIdPart = ConvertTo-SafeArchivePart -Value $StudentId -Label "StudentId"
$studentNamePart = ConvertTo-SafeArchivePart -Value $StudentName -Label "StudentName"
$appNamePart = ConvertTo-SafeArchivePart -Value $AppName -Label "AppName"

$androidPath = Get-FullPath $AndroidSource
$backendPath = Get-FullPath $BackendSource
$outputPath = Get-FullPath $OutputDirectory

foreach ($required in @(
    @{ Path = $androidPath; Type = "android project"; Kind = "Container" },
    @{ Path = $backendPath; Type = "backend project"; Kind = "Container" }
)) {
    if (-not (Test-Path -LiteralPath $required.Path -PathType $required.Kind)) {
        throw "The $($required.Type) path is missing: $($required.Path)"
    }
}

foreach ($requiredFile in @(
    @{ Root = $androidPath; Relative = "settings.gradle.kts" },
    @{ Root = $androidPath; Relative = "build.gradle.kts" },
    @{ Root = $androidPath; Relative = "app\build.gradle.kts" },
    @{ Root = $androidPath; Relative = "gradlew.bat" },
    @{ Root = $androidPath; Relative = "gradle\wrapper\gradle-wrapper.jar" },
    @{ Root = $androidPath; Relative = "README.md" },
    @{ Root = $backendPath; Relative = "settings.gradle.kts" },
    @{ Root = $backendPath; Relative = "build.gradle.kts" },
    @{ Root = $backendPath; Relative = "gradlew.bat" },
    @{ Root = $backendPath; Relative = "gradle\wrapper\gradle-wrapper.jar" },
    @{ Root = $backendPath; Relative = "README.md" }
)) {
    $requiredPath = Join-Path $requiredFile.Root $requiredFile.Relative
    if (-not (Test-Path -LiteralPath $requiredPath -PathType Leaf)) {
        throw "Required project file is missing: $requiredPath"
    }
}

[void](New-Item -ItemType Directory -Path $outputPath -Force)
$archiveName = "$groupPart-$studentIdPart-$studentNamePart-$appNamePart-code.zip"
$archivePath = Join-Path $outputPath $archiveName
$reportPath = Join-Path $outputPath (
    "$groupPart-$studentIdPart-$studentNamePart-$appNamePart-code-packaging-report.txt"
)

Assert-PathInside -ChildPath $archivePath -ParentPath $outputPath
Assert-PathInside -ChildPath $reportPath -ParentPath $outputPath

if ((Test-Path -LiteralPath $archivePath) -and -not $Force) {
    throw "Archive already exists. Use -Force to replace it: $archivePath"
}
if ((Test-Path -LiteralPath $reportPath) -and -not $Force) {
    throw "Packaging report already exists. Use -Force to replace it: $reportPath"
}

$tempRoot = [IO.Path]::GetFullPath([IO.Path]::GetTempPath())
$stagingRoot = Join-Path $tempRoot ("symcats-package-" + [Guid]::NewGuid().ToString("N"))
$extractRoot = Join-Path $tempRoot ("symcats-verify-" + [Guid]::NewGuid().ToString("N"))
$packageRoot = Join-Path $stagingRoot "archive-root"
$symcatsRoot = Join-Path $packageRoot "symcats"
$androidDest = Join-Path $symcatsRoot "symcats-android-client"
$backendDest = Join-Path $symcatsRoot "symcats-backend"
$docsDest = Join-Path $symcatsRoot "docs"

try {
    [void](New-Item -ItemType Directory -Path $androidDest -Force)
    [void](New-Item -ItemType Directory -Path $backendDest -Force)
    [void](New-Item -ItemType Directory -Path $docsDest -Force)

    Copy-FilteredTree `
        -Source $androidPath `
        -Destination $androidDest `
        -SpecificExclusions @(
            "tools/package-project.ps1"
        )

    Copy-FilteredTree `
        -Source $backendPath `
        -Destination $backendDest `
        -SpecificExclusions @(
            "scripts/export-source.ps1"
        )

    Set-OfficialGradleWrapper -ProjectRoot $androidDest -Version "9.5.1"
    Set-OfficialGradleWrapper -ProjectRoot $backendDest -Version "9.5.1"

    $productionDataSql = Join-Path $backendDest "src\main\resources\data.sql"
    $testDataSql = Join-Path $backendDest "src\test\resources\data-test.sql"
    $testApplicationConfig = Join-Path $backendDest "src\test\resources\application-test.yml"
    if (-not (Test-Path -LiteralPath $productionDataSql -PathType Leaf)) {
        throw "Backend data.sql is missing from the staged package."
    }
    $dataSqlContent = [IO.File]::ReadAllText($productionDataSql)
    $dataTestContent = [regex]::Replace(
        $dataSqlContent,
        "(?m)^\s*USE\s+pet_adoption\s*;\s*\r?\n?",
        ""
    )
    if ($dataTestContent -match "(?im)^\s*USE\s+") {
        throw "Failed to remove MySQL-only USE statements from the staged H2 test data."
    }
    $dataTestContent = @"
-- H2 test copy generated from src/main/resources/data.sql.
-- MySQL-only USE statements are removed for portable backend tests.

$dataTestContent
"@
    Write-Utf8File -Path $testDataSql -Content $dataTestContent
    Update-TextFile -Path $testApplicationConfig -Transform {
        param($content)
        return $content.Replace(
            "data-locations: classpath:data.sql",
            "data-locations: classpath:data-test.sql"
        )
    }

    $documentSources = @{
        "api-reference.md" = Join-Path $backendPath "docs\宠物领养平台-RESTful接口文档.md"
        "database-schema.sql" = Join-Path $backendPath "docs\schema.sql"
        "database-er-diagram.md" = Join-Path $backendPath "docs\database-er-diagram.md"
        "ai-conversation-log.md" = Join-Path $androidPath "docs\SymCats-AI对话整理.md"
        "ui-preview.png" = Join-Path $backendPath "docs\pet-adoption-mobile-ui.png"
    }
    foreach ($entry in $documentSources.GetEnumerator()) {
        if (-not (Test-Path -LiteralPath $entry.Value -PathType Leaf)) {
            throw "Required common document is missing: $($entry.Value)"
        }
        Copy-Item -LiteralPath $entry.Value -Destination (Join-Path $docsDest $entry.Key)
    }

    Write-Utf8File -Path (Join-Path $docsDest "README.md") -Content $docsReadme
    Write-Utf8File -Path (Join-Path $symcatsRoot "README.md") -Content $rootReadme
    Write-Utf8File -Path (Join-Path $symcatsRoot ".gitignore") -Content @'
.gradle/
.idea/
.kotlin/
build/
out/
dist/
node_modules/
uploads/
logs/
local.properties
*.iml
*.log
*.zip
.env
.env.*
.DS_Store
Thumbs.db
'@

    $androidReadme = Join-Path $androidDest "README.md"
    Update-TextFile -Path $androidReadme -Transform {
        param($content)

        $updated = $content
        $updated = $updated.Replace(
            "docs/pet-adoption-mobile-ui.png",
            "../docs/ui-preview.png"
        )
        $updated = $updated.Replace(
            "docs/宠物领养平台-RESTful接口文档.md",
            "../docs/api-reference.md"
        )
        $updated = $updated.Replace(
            "../SymCats-Backend/symcats/README.md",
            "../symcats-backend/README.md"
        )
        $updated = $updated.Replace(
            "..\SymCats-Backend\symcats",
            "..\symcats-backend"
        )
        $updated = $updated.Replace("SymCats-Backend", "symcats-backend")
        $updated = $updated.Replace(
            "Set-Location D:\shared\Code\program\SymCats",
            "Set-Location ."
        )
        $updated = $updated.Replace(
            "├─ docs/                 # 设计稿、接口文档和数据库脚本",
            "│  (公共文档位于 ../docs/)"
        )
        $updated = [regex]::Replace(
            $updated,
            '(?m)^> `gradle/wrapper/gradle-wrapper\.properties`.*$',
            "> 压缩包已将 Gradle Wrapper 设置为官方发行地址，首次构建会自动下载 Gradle 9.5.1。"
        )
        if ($updated -cmatch "SymCats-Backend|docs/宠物领养平台-RESTful接口文档\.md|file:///D:/env") {
            throw "The staged Android README still contains a path that is invalid in the unified package."
        }
        return $updated
    }

    $backendReadme = Join-Path $backendDest "README.md"
    Update-TextFile -Path $backendReadme -Transform {
        param($content)

        $projectDocsSection = @"
## 项目文档

| 文档 | 内容 |
| --- | --- |
| [RESTful 接口文档](../docs/api-reference.md) | 完整接口、参数和响应结构 |
| [数据库结构](../docs/database-schema.sql) | MySQL 8 建表、索引和约束 |
| [数据库 ER 图](../docs/database-er-diagram.md) | 实体关系、基数与关键约束 |
| [移动端界面设计](../docs/ui-preview.png) | UI 参考图 |

"@
        $updated = $content.Replace(
            "docs/宠物领养平台-RESTful接口文档.md",
            "../docs/api-reference.md"
        )
        $updated = [regex]::Replace(
            $updated,
            "(?ms)^## 项目文档\s*.*?(?=^## 导出提交包)",
            $projectDocsSection
        )
        $updated = [regex]::Replace(
            $updated,
            "(?ms)^## 导出提交包\s*.*?(?=^## 常见问题)",
            ""
        )
        $updated = $updated.Replace(
            "|   ``-- export-source.ps1           导出纯源码压缩包`r`n",
            ""
        )
        $updated = $updated.Replace(
            "|   ``-- export-source.ps1           导出纯源码压缩包`n",
            ""
        )
        if ($updated -match "docs/宠物领养平台-RESTful接口文档\.md|export-source\.ps1|`docs/` 仅保存开发资料，不进入纯代码提交压缩包") {
            throw "The staged backend README still contains removed package-only content."
        }
        return $updated
    }

    $erDoc = Join-Path $docsDest "database-er-diagram.md"
    Update-TextFile -Path $erDoc -Transform {
        param($content)
        return $content.Replace("./schema.sql", "./database-schema.sql")
    }

    $requiredStagedFiles = @(
        "README.md",
        ".gitignore",
        "symcats-android-client\README.md",
        "symcats-android-client\settings.gradle.kts",
        "symcats-android-client\app\build.gradle.kts",
        "symcats-backend\README.md",
        "symcats-backend\settings.gradle.kts",
        "symcats-backend\src\main\resources\application.yml",
        "symcats-backend\src\main\resources\schema.sql",
        "symcats-backend\src\main\resources\data.sql",
        "symcats-backend\src\test\resources\data-test.sql",
        "docs\README.md",
        "docs\api-reference.md",
        "docs\database-schema.sql",
        "docs\database-er-diagram.md",
        "docs\ai-conversation-log.md",
        "docs\ui-preview.png"
    )
    foreach ($relative in $requiredStagedFiles) {
        $candidate = Join-Path $symcatsRoot $relative
        if (-not (Test-Path -LiteralPath $candidate -PathType Leaf)) {
            throw "Staged package is missing a required file: $relative"
        }
    }

    $allowedDocs = @(
        "README.md",
        "api-reference.md",
        "database-schema.sql",
        "database-er-diagram.md",
        "ai-conversation-log.md",
        "ui-preview.png"
    )
    $unexpectedDocs = Get-ChildItem -LiteralPath $docsDest -File |
        Where-Object { $_.Name -notin $allowedDocs }
    if ($unexpectedDocs) {
        throw "Unexpected files were copied into the common docs directory: $($unexpectedDocs.Name -join ', ')"
    }

    $forbiddenStagedPaths = Get-ChildItem -LiteralPath $symcatsRoot -Recurse -File -Force |
        ForEach-Object {
            [IO.Path]::GetRelativePath($symcatsRoot, $_.FullName).Replace("\", "/")
        } |
        Where-Object {
            $segments = @($_ -split "/")
            $directorySegments = if ($segments.Count -gt 1) {
                @($segments[0..($segments.Count - 2)])
            } else {
                @()
            }
            $directorySegments.Where({
                $_ -in @(
                    ".git",
                    ".gradle",
                    ".idea",
                    ".kotlin",
                    "build",
                    "captures",
                    "dist",
                    "logs",
                    "node_modules",
                    "out",
                    "target",
                    "uploads"
                )
            }).Count -gt 0 -or
            $segments[-1] -in @("local.properties", ".DS_Store", "Thumbs.db", "HELP.md")
        }
    if ($forbiddenStagedPaths) {
        throw "Forbidden paths were selected for the package:`n$($forbiddenStagedPaths -join "`n")"
    }

    foreach ($wrapper in @(
        (Join-Path $androidDest "gradle\wrapper\gradle-wrapper.properties"),
        (Join-Path $backendDest "gradle\wrapper\gradle-wrapper.properties")
    )) {
        $wrapperText = [IO.File]::ReadAllText($wrapper)
        if ($wrapperText -notmatch "https\\://services\.gradle\.org/distributions/gradle-9\.5\.1-bin\.zip") {
            throw "Gradle Wrapper was not normalized to the official distribution URL: $wrapper"
        }
    }

    if (Test-Path -LiteralPath $archivePath) {
        Remove-Item -LiteralPath $archivePath -Force
    }
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    [IO.Compression.ZipFile]::CreateFromDirectory(
        $packageRoot,
        $archivePath,
        [IO.Compression.CompressionLevel]::Optimal,
        $false
    )

    $zip = [IO.Compression.ZipFile]::OpenRead($archivePath)
    try {
        $entryNames = @(
            $zip.Entries |
                ForEach-Object { $_.FullName.Replace("\", "/") } |
                Where-Object { -not [string]::IsNullOrWhiteSpace($_) }
        )
    } finally {
        $zip.Dispose()
    }

    if ($entryNames.Where({ -not $_.StartsWith("symcats/", [StringComparison]::Ordinal) }).Count -gt 0) {
        throw "All archive entries must be inside the top-level symcats directory."
    }
    foreach ($requiredEntry in @(
        "symcats/README.md",
        "symcats/symcats-android-client/settings.gradle.kts",
        "symcats/symcats-backend/settings.gradle.kts",
        "symcats/docs/api-reference.md",
        "symcats/docs/database-schema.sql"
    )) {
        if ($requiredEntry -notin $entryNames) {
            throw "Archive entry is missing: $requiredEntry"
        }
    }
    $forbiddenEntries = $entryNames | Where-Object {
        $_ -match "(^|/)(\.git|\.gradle|\.idea|\.kotlin|build|node_modules|uploads|local\.properties)(/|$)" -or
        $_ -match "(^|/)(local\.properties|[^/]+\.iml|[^/]+\.log|[^/]+\.zip)$"
    }
    if ($forbiddenEntries) {
        throw "Archive contains forbidden entries:`n$($forbiddenEntries -join "`n")"
    }

    [void](New-Item -ItemType Directory -Path $extractRoot -Force)
    Expand-Archive -LiteralPath $archivePath -DestinationPath $extractRoot
    foreach ($folder in @(
        "symcats",
        "symcats\symcats-android-client",
        "symcats\symcats-backend",
        "symcats\docs"
    )) {
        if (-not (Test-Path -LiteralPath (Join-Path $extractRoot $folder) -PathType Container)) {
            throw "Verification extraction is missing directory: $folder"
        }
    }

    $packageFiles = Get-ChildItem -LiteralPath $symcatsRoot -Recurse -File -Force
    $packageBytes = ($packageFiles | Measure-Object -Property Length -Sum).Sum
    $archiveHash = (Get-FileHash -LiteralPath $archivePath -Algorithm SHA256).Hash.ToLowerInvariant()
    $archiveSize = (Get-Item -LiteralPath $archivePath).Length

    $reportLines = @(
        "SymCats source package",
        "GeneratedAt=$([DateTimeOffset]::Now.ToString('yyyy-MM-dd HH:mm:ss zzz'))",
        "Archive=$archivePath",
        "ArchiveBytes=$archiveSize",
        "ArchiveSha256=$archiveHash",
        "IncludedFileCount=$($packageFiles.Count)",
        "IncludedSourceBytes=$packageBytes",
        "AndroidSource=$androidPath",
        "BackendSource=$backendPath",
        "TopLevel=symcats",
        "Directories=symcats-android-client,symcats-backend,docs",
        "Verification=zip-entry-scan,extract-and-structure-check,wrapper-url-check,docs-allowlist-check,h2-test-data-check,forbidden-path-scan",
        "Result=PASS"
    )
    [IO.File]::WriteAllLines(
        $reportPath,
        $reportLines,
        [Text.UTF8Encoding]::new($false)
    )

    [pscustomobject]@{
        Archive = $archivePath
        Report = $reportPath
        Sha256 = $archiveHash
        ArchiveBytes = $archiveSize
        FileCount = $packageFiles.Count
        SourceBytes = $packageBytes
        TopLevel = "symcats"
        Verification = "PASS"
    } | Format-List
} finally {
    foreach ($temporaryDirectory in @($stagingRoot, $extractRoot)) {
        if (Test-Path -LiteralPath $temporaryDirectory) {
            $resolved = [IO.Path]::GetFullPath($temporaryDirectory)
            Assert-PathInside -ChildPath $resolved -ParentPath $tempRoot
            Remove-Item -LiteralPath $resolved -Recurse -Force
        }
    }
}

