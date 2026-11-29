# WhosePack背包玩法

提供查看、随机化和争夺玩家背包的玩法机制。

## 功能

- 背包查看界面
- 随机背包与处罚
- 服务端数据管理

## 运行环境

- 模组 ID `whosepack`
- Minecraft `1.21.1`，Fabric，具体依赖见 `fabric.mod.json` 和构建文件。
- 使用 JDK 21 或构建配置指定的 Java 版本。

## 使用方法

源码注册的指令节点包括 `whosepack`、`start`、`stop`、`status`、`force`、`diag`、`debug`、`on`、`off`。在聊天栏输入根指令后按 Tab 查看参数补全，权限限制由服务端检查。

## 构建

在 `.` 目录执行。

```powershell
.\gradlew.bat build
```

构建产物位于该目录的 `build/libs`。选择普通模组 JAR 安装，源码 JAR 用于阅读。需要对应版本的 Fabric Loader、Fabric API 及声明的其他前置。

## 代码阅读

- `src/main/java` 存放实现，客户端、命令、网络和玩法逻辑按包组织。
- `src/main/resources` 存放模组元数据、Mixin、语言与素材。
- `gradle.properties` 和 `build.gradle` 声明版本与依赖。

## 发布快照与许可

本仓库整理自地图开发工作区，记录于 2026-11-29。源码快照可能与造图端当前安装版本存在差异，未在此次归档中重新构建或逐项验收。

现有 LICENSE、素材署名与第三方许可文件均沿用。未单独声明授权的代码或素材，使用前需联系对应权利人。
