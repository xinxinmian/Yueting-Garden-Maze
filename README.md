# 月汀园·迷踪

PICO Spatial SDK 原生空间迷宫游戏。花轿到来前，阿汀要穿过月汀园，救出铁匠江砚，帮他与绾月重逢。

## 体验

开启手部追踪，面向空桌。张手，然后在桌面上方两厘米处用拇指和食指捏合半秒。张开手掌向前推门。按中文提示完成练习。

- 右手在空处捏住，前送、后拉或横移行走，松手停。左手捏移转向或环顾。
- 右手握拳俯瞰，张开返回。俯瞰时双手捏合重摆园林。
- 指尖碰到账册或物品，捏住提起四厘米后松开。桥上拖动阿汀绕到画屏背后。
- 双掌朝自己两秒暂停。右食指靠近选项，亮起后捏合或轻点。退出不保存本局进度。

## 构建

版本 1.0，包名 cn.yueting.mr.night。使用 JDK 21、Android SDK 35、Gradle 8.13 和 PICO 中国区 Maven 仓库。通过 ANDROID_HOME 指定 SDK。Windows 执行 gradlew.bat :app:assembleDebug :app:testDebugUnitTest，Linux 使用 ./gradlew。安装 app/build/outputs/apk/debug/app-debug.apk 至兼容的 PICO SpaceOS 设备，授予手部追踪权限。

游戏逻辑与手势位于 app/src/main/java/cn/yueting/mr，园林与角色资源在 app/src/main/assets。HandRunTest 使用合成手势与游戏地面数据检查主流程，佩戴体验需另行验证。
