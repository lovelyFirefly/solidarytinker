# Solidary Tinker 1.1.4 · Dependency review / 依赖许可检查

## Build / 构建

Use JDK 17 and Gradle 8.10. Obtain the local dependencies below from their authorized distributors and place them in lib/ under the project root. Run `gradle build` from that root. Gradle resolves the other dependencies from the repositories in build.gradle. The source ZIP excludes local dependency binaries and the Gradle wrapper executable. A successful local build does not establish the right to redistribute every dependency or resource.

本次检查基于工作区实际使用的 JAR、META-INF/mods.toml、包内许可文件、源码引用和 jdeps 字节码引用。涵盖 lib 中的 21 个模组及 Gradle 声明的 5 个游戏依赖项，Mekanism 有两个来源。未逐一审计所有传递依赖及构建插件。以下是发行核对记录，不为第三方组件变更授权。

## Release checks / 发布核对

- Minecraft 1.19.2 受 [Minecraft EULA](https://www.minecraft.net/en-us/eula) 约束。仅发行模组，不随包分发游戏、修改后的游戏或 Mojang 源码。GPL 是否允许分发某个与专有组件紧密结合的组合，取决于作品关系和具体权限。此项目未新增链接例外。
- CTI 1.2.3 和 ETSHTinker 2.0.9 均声明 All Rights Reserved。编译产物中存在对两个模组的类引用，例如 InteractFinishHook 和 FluidSpecialManager。团队成员身份与许可范围是两个问题。请记录有权许可者允许的组合使用、对外分发及第三方构建范围。若属于一个受 GPL 覆盖的整体，单独允许作者分发也未必足够。需取得兼容授权、调整集成方式，或由全部相关权利人另行决定是否授予例外。
- L2Hostility 1.1.0 的 mods.toml 写 ARR，包内 LICENSE 和 [CF 项目许可页](https://www.curseforge.com/minecraft/mc-mods/l2hostility/license) 指向 LGPL 2.1。该版本直接用到 MobTraitCap 和 LHTraits。优先核实该版本的授权范围，再决定是否随仓库再分发。
- Botania 使用自定义 Botania License。未在主模组字节码中发现直接调用，仍需核对其 JAR 再分发条款。Citadel、Ice and Fire 和 Tinkers' Ingenuity 元数据仅写 LGPL，需核实具体版本。后两者有直接类引用。
- Forge、Curios、L2Library、SoL-Carrot 标注 LGPL 2.1 或 3.0 族。按各自许可保留声明、允许替换库并满足适用源码义务。Moonlight 声明 GPLv3。MIT 代码一般可与 GPLv3 结合，复制时保留原版权和许可。Biomancy 代码与非商业资源分开授权，训练假人也将代码和美术分开。不把这些模组的代码条款套用到美术上。
- 仓库当前跟踪 lib 中的 21 个 JAR，Git 索引中的 CTI 为 1.2.2，工作区使用 1.2.3。对外提供整个仓库会涉及独立的再分发义务。建议在公开之前改用授权下载渠道并核对历史版本。当前构建未改变 Git 跟踪状态。
- 资源核对见 THIRD-PARTY-NOTICES.md。对 CTI、ETSH 共享贴图、画师作品、游戏录音和第三方角色图形逐项确认再分发权。录制行为及署名本身不解决原作品许可。匠魂原始许可随附，仍需核实第三方素材是否有例外。
- 按 [GPLv3 第 1、5、6、7 条](https://opensource.org/license/gpl-3-0) 核对实际发布物。若通过网络提供二进制，可在同一下载位置提供对应版本的源码压缩包，或清晰标注符合第 6(d) 条的等效源码下载地址。压缩包包含源码、资源和构建文件，未打入 lib。检查是否还须提供特定紧密耦合组件的源码、接口定义以及素材的首选修改形式。请勿用未固定版本的仓库首页代替对应源码。

## Gradle dependencies / Gradle 解析

| Component | Version / File | Declared license |
| --- | --- | --- |
| Minecraft Forge | 1.19.2-43.4.0 | LGPL 2.1 with upstream notices |
| Tinkers' Construct | 1.19.2-3.8.5.58 | MIT |
| Mantle | 1.19.2-1.10.48 | MIT |
| Mekanism | Curse Maven 268560/4644795 | MIT |
| Ice and Fire | Curse Maven 264231/5037952 | LGPL, version unspecified |

## Local dependencies / 本地依赖

| File under lib/ | Declared license |
| --- | --- |
| biomancy-forge-1.19.2-2.3.2.0.jar | MIT & CC-BY-NC-4.0 |
| Botania-1.19.2-440-FORGE.jar | Botania License |
| citadel-2.1.4-1.19.jar | GNU LESSER GENERAL PUBLIC LICENSE |
| cti-1.2.3.jar | All Rights Reserved |
| curios-forge-1.19.2-5.1.6.3.jar | LGPL-3.0-or-later |
| dummmmmmy-1.19.2-1.7.1.jar | code: Public Domain, assets: ARR |
| etshtinker-2.0.9.jar | All Rights Reserved |
| FarmersDelight-1.19.2-1.2.4.jar | MIT License |
| Gobber2-Forge-1.19.2-2.7.32.jar | MIT |
| jei-1.19.2-forge-11.6.0.1024.jar | The MIT License (MIT) |
| l2hostility-1.1.0.jar | All rights reserved |
| l2library-1.10.0.jar | LGPL v2.1 |
| Mekanism-1.19.2-10.3.9.13.jar | MIT |
| moonlight-1.19.2-2.3.7-forge.jar | gplv3 |
| SoL-Carrot-1.19.2-1.14.0.jar | LGPL-2.1 |
| tconjei-1.19.2-1.4.2.jar | MIT License |
| tinkers_ingenuity-2.0.8.jar | LGPL |
| Tinkers-Thinking-0.1.3.3.jar | MIT |
| tinkerscalibration-1.19.2-1.1.0b.jar | MIT License |
| tinkersinnovation-1.19.2-2.0.5_no_compat.jar | MIT License |
| TinkersLevellingAddon-1.19.2-1.4.1.jar | MIT, https://spdx.org/licenses/MIT.html |
