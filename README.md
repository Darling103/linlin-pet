# 小鲸鱼安卓桌宠

这是一个「悬浮窗」式的安卓桌宠：装好 App 后，点击开启，它就会飘在手机桌面上，
可以拖动、点一下会说话。比桌面小组件更接近电脑上那只的感觉。

## 怎么编译（不用装任何开发工具）

1. 打开 https://github.com 注册一个账号
2. 右上角 + → **New repository**，名字随便填（比如 `linlin-pet`），选 **Public**，点 **Create repository**
3. 在仓库页面点 **uploading an existing file**（或 Add file → Upload files）
4. 把本文件夹里的**所有内容**拖进去（`.github`、`app`、`build.gradle`、`settings.gradle`、`gradle.properties` 都要）
5. 点下面绿色按钮 **Commit changes**
6. 点仓库顶部的 **Actions** 标签 → 左边点 **build-apk** → 等 3~5 分钟变成绿勾
7. 点进那次运行 → 页面最下面 **Artifacts** → 下载 `xiaojingyu-apk.zip`
8. 解压得到 `app-debug.apk`，用微信/QQ 发到手机安装

## 手机上怎么用

1. 安装 APK（小米会提示「未知来源」，允许即可）
2. 打开 App → 点「开启小鲸鱼」
3. 第一次会让你开「显示在其他应用上层」，打开它
4. 回到桌面，它就飘在那儿了

## 关掉它

- App 里点「关闭」
- 或者下拉通知栏，找到「小鲸鱼在你桌面上」，点一下就回到 App
