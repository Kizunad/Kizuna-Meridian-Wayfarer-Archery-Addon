# 行矢

Minecraft 26.2 的弓弩功法数据附属：一书三卷、九式与拉空弓。

项目文档见 [Wiki 首页](docs/wiki/Home.md)、[目录与时序](docs/wiki/Catalog.md)、
[接口与装配](docs/wiki/Integration.md)和[验证](docs/wiki/Verification.md)。

## 构建与测试

不需要维护者用的 kz 脚本。装好 JDK 25，把 [Kizuna-Meridian-Mod-Framework](https://github.com/Kizunad/Kizuna-Meridian-Mod-Framework) 和本仓克隆到同一个目录，在本仓目录运行：

```sh
python3 ../Kizuna-Meridian-Mod-Framework/scripts/siblings.py
./gradlew test
```

`siblings.py` 克隆缺的兄弟仓，并编好编译时要读的别的仓 JAR。GameTest、客户端验收和提 PR 的约定见[参与开发](https://github.com/Kizunad/Kizuna-Meridian-Mod-Framework/blob/main/CONTRIBUTING.md)。
