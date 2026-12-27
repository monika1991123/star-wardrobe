# 星愿衣橱

[下载安卓版 1.1](https://github.com/monika1991123/star-wardrobe/raw/refs/heads/main/download/Star-2.apk)

支持 Android 8 及以上。旧版请直接覆盖安装，勿卸载。开启通知后，系统约每 12 小时安排更新检查，也可以在游戏首页点击「家长 · 检查更新」。更新需要网络能够连接 raw.githubusercontent.com。安装前由家长确认。

游戏存档留在设备上。双人模式使用同一家庭 Wi-Fi，不需要游戏服务器。检查更新时手机向 GitHub 请求版本文件，不上传分数或存档。

## 维护

运行 `node check.js` 测试游戏。每次正式发布提高 AndroidManifest.xml 的 versionCode 和 versionName，使用原始本地密钥签名，校验证书和版本，再将 download/Star-版本号.apk 与 download/latest.json 一起提交。版本号使用整数 versionCode。不要提交签名密钥和密码。
