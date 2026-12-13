# 《我的城市：迷上城建》模组简介
《我的城市：迷上城建》是一个基于Fabric 1.20.1开发的兼容性模组，可以让《我的城市》的路牌像《迷上城建》中的指示牌那样自定义编辑而不需要对原版《我的城市》做任何修改。
# 模组特点：
- 仅明确列入模组白名单的《我的城市》路牌可编辑；旧版不存在的 ID 静默忽略。
- 由于《我的城市》本体路牌部分已停更，因此本模组不包含动态更新Citymod添加的路牌功能。
- 模组直接复用《迷上城建》编辑界面和文本格式，支持本地实时预览。
- 新建兼容文字的默认 Z 偏移为 +1.5，不修改《迷上城建》原生指示牌的默认值。
- roadsign_a、roadsign_b、railway_station_sign、railway_station_sign_big、railway_station_sign_big2 双面显示同一文字，其余单面。
- 打开编辑器前使用原版 BlockEntityProvider 路径解析实体，并向客户端同步文字数据。
- 兼容《迷上城建：豹猫指示牌》模组，可使用该模组向《我的城市》指示牌添加交通标识等图片。
- libs/dev/ocelotsignmod-1.0.2-1.20.1-Fabric.jar 通过 modLocalRuntime 加载，只用于开发运行环境兼容性测试，不嵌入发布 jar，不列入 fabric.mod.json 依赖。

本模组由CodeX和Deepseek Harness帮助编写。\
构建：`./gradlew.bat build`。 \
启动客户端：`./gradlew.bat runClient`。
