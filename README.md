# 码了个码 | Code Sheep

一款以编程语言 Logo 为卡牌元素的分层三消游戏，使用 `JavaFX` 开发。

## 运行

需要安装 `JDK 26`。Windows 下执行：

```powershell
.\run.bat
```

或使用 Maven Wrapper：

```powershell
.\mvnw.cmd javafx:run
```

## 测试

```powershell
.\test.bat
```

## 打包

```powershell
.\package.bat
java --enable-native-access=ALL-UNNAMED -jar .\target\codesheep.jar
```

## 许可

项目采用 [MIT License](LICENSE)。

第三方素材的相关许可见 `src/main/resources/third-party/`。
