# HYH 手机通讯录

一个基于 Android 的本地通讯录课程作业项目，支持联系人管理、星标分类、搜索筛选以及与系统拨号、短信、邮件、地图等原生能力联动。

## 项目简介

本项目实现了一个可独立运行的手机通讯录应用，重点完成了联系人本地存储、联系人列表展示、联系人详情查看、联系人新增/编辑、星标联系人管理、拼音搜索与首字母搜索、头像选择以及系统原生交互等功能。

项目整体采用较清晰的分层结构：

- 页面层：负责页面展示、事件响应和页面跳转
- 仓储层：统一封装联系人查询、保存、删除和统计等业务逻辑
- 数据访问层：负责 SQLite 数据读写
- 基础能力层：负责日志、崩溃处理、系统 Intent、头像绑定和姓名搜索辅助

## 功能特性

- 联系人列表展示
- 星标联系人筛选
- 联系人新增、编辑、删除
- 联系人详情查看
- 拼音全拼搜索
- 姓名首字母搜索
- 电话、短信、邮件、地图等系统交互
- 联系人头像选择与展示
- 日志记录与全局崩溃处理

## 技术栈

- Android Studio
- Java 17
- Kotlin 插件支持
- Gradle 7.6.4
- Android Gradle Plugin 7.4.2
- SQLite
- ViewBinding
- Material Components
- RecyclerView

## 运行环境

- JDK 17
- Android SDK 33
- minSdk 24
- targetSdk 33

## 运行方式

1. 使用 Android Studio 打开项目根目录
2. 配置本机 Android SDK
3. 等待 Gradle 同步完成
4. 连接模拟器或真机
5. 运行 `app` 模块

如果本地没有 `local.properties`，Android Studio 会根据本机 SDK 自动生成，或可手动配置 SDK 路径。

## 主要页面

- `HYHSplashActivity`：启动页
- `HYHContactListActivity`：主列表页
- `HYHContactDetailActivity`：联系人详情页
- `HYHEditContactActivity`：联系人编辑页
- `HYHFavoritesActivity`：星标联系人页

## 项目结构

```text
app/src/main/java/com/hyanvie/hyhcontacts
├── core
│   ├── HYHAvatarHelper.java
│   ├── HYHCrashHandler.java
│   ├── HYHLog.java
│   ├── HYHNameSearchHelper.java
│   └── HYHSystemIntentHelper.java
├── data
│   ├── HYHContactDao.java
│   ├── HYHContactRepository.java
│   ├── HYHDbContract.java
│   └── HYHDbHelper.java
├── HYHApp.java
├── HYHContact.java
├── HYHContactAdapter.java
├── HYHContactDetailActivity.java
├── HYHContactListActivity.java
├── HYHEditContactActivity.java
├── HYHFavoritesActivity.java
└── HYHSplashActivity.java
```

## 说明

本仓库保留的是可编译运行的课程作业代码，不包含本地构建缓存、报告文档、图片素材和个人环境配置文件。
