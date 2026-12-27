# GPTQuotaTile · GPT 额度快捷入口

**在 Android 控制中心点一下「GPT 额度」，手机会通过浏览器跳转到 [ChatGPT 官方用量页](https://chatgpt.com/codex/settings/usage)。** 你可以在页面中查看 5 小时和每周剩余额度，以及各自的重置时间。具体内容以账号页面为准。

快捷开关本身不显示实时百分比，也不会在 ChatGPT 聊天界面添加悬浮窗。

## 下载

在本仓库的 **Releases → v1.0 → Assets** 下下载 `GPTQuotaTile.apk`。适用于 Android 7.0 及以上版本。首版已完成模拟测试，尚未经过安卓真机验证。

## 在手机上使用

1. 安装后从桌面打开「GPT 额度」，点「试试打开用量页」。首次使用时请确认浏览器地址为 chatgpt.com，并登录和 ChatGPT App 相同的账号，选择同一工作区。
2. 返回工具，点「添加到控制中心」，在系统弹窗中确认。此按钮需要 Android 13 或以上版本。
3. 如果没有该按钮或系统不弹窗，完整展开控制中心，点铅笔或「编辑」，把「GPT 额度」拖到第一页。不同品牌的入口略有区别。
4. 聊天时下拉，点「GPT 额度」。支持部分高度自定义标签页的浏览器会尝试以约三分之二屏幕高度打开，其他浏览器可能全屏打开。通过关闭按钮或返回手势回到原页面。

想取消入口时，在控制中心编辑页移除磁贴即可。卸载工具也会移除入口。

## 数据与权限

- 工具本身没有申请联网、悬浮窗、无障碍、通知或文件权限。系统通过受保护的 TileService 调起磁贴。网络请求和登录均由浏览器处理。
- 工具不读取 Cookie、密码、验证码、网页、聊天消息或账户用量，不在后台轮询。它不会估算能发送的消息数量。
- 代码中的 browser.invalid 只用于在 Android 系统内查询默认浏览器。程序唯一会打开的网页是上面的官方用量页。
- 若页面没显示对应额度，先确认账号和工作区，再对照 ChatGPT 的「设置 → 用量」。计划、功能开放进度和单独的模型限制可能影响显示内容。参阅 [OpenAI 的共享额度说明](https://help.openai.com/en/articles/20001625)。
- 这是个人使用的第三方快捷工具，与 OpenAI 无隶属关系。没有修改 ChatGPT 客户端。

## 用 Android Studio 构建

源码项目使用 Android Gradle Plugin 8.7.3、Gradle 8.9、JDK 17 和 Android SDK 35，最低 Android 7.0（API 24），不依赖第三方运行库。项目不包含签名私钥或 Gradle 二进制文件。

1. 准备 JDK 17、SDK 35 和 Gradle 8.9。在项目根目录用已安装的 Gradle 执行 `gradle wrapper --gradle-version 8.9` 即可生成本地 Wrapper。也可以直接用已有 Gradle 执行下一步。
2. 在 Android Studio 中打开本目录并同步，或执行 `gradle :app:assembleDebug`。调试 APK 输出到 `app/build/outputs/apk/debug/app-debug.apk`。
3. 自行构建的 APK 会使用自己的签名。如需和原包并存，可在本机调整 app/build.gradle 中的 applicationId，保留 namespace。签名不同的包不能直接相互覆盖。

主要代码位于 app/src/main/java/com/peeks/quotatile 下。SetupActivity 管理添加入口，UsageTile 处理点击和锁屏流程，UsageActivity 负责在浏览器中打开页面。

## 测试范围

运行 `python checks/run.py` 可用 JDK 和 Python 3 执行模拟测试。测试会在临时目录生成最少量的 Android 接口替身，覆盖不同 API 分支、解锁、系统添加反馈、浏览器回退和返回逻辑。替身不会被打进应用。

单独提供的 1.0 APK 使用同一份 Java 源码，在没有完整 Android SDK 的构建环境中通过本地字节码转换与资源打包生成，使用 APK v2 自签名。已检查签名、包结构、资源与字节码，尚无真机安装或登录验证。上面的 Gradle 构建方式使用标准 Android 工具链，输出文件哈希会有所不同。

真机检查建议先点「试试打开用量页」，再从 ChatGPT 对话下拉测试添加、打开、关闭和返回。锁屏时触发应先要求解锁。页面由网站和手机浏览器提供，半屏效果因系统及浏览器而异。

[Android 快捷设置文档](https://developer.android.com/develop/ui/views/quicksettings-tiles) · [Chrome 部分高度标签页](https://developer.chrome.com/docs/android/custom-tabs/guide-partial-custom-tabs/) · [构建工具兼容性](https://developer.android.com/build/releases/agp-8-7-0-release-notes)
