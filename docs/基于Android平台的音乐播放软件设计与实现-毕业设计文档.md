**基于Android平台的音乐播放软件设计与实现 \- 毕业设计文档**

**1\. 项目概述**

本项目旨在设计并实现一款基于 Android 平台的 C/S（客户端/服务器）架构音乐播放应用。随着移动互联网技术的发展，用户对音乐获取的实时性与个性化管理提出了更高要求。本系统通过 Android 移动端作为交互入口，依托后端的强大逻辑处理能力与 MySQL 数据库的持久化存储，构建了一个闭环的音乐生态系统。系统的核心目标是攻克大文件流式传输、多维度数据检索、个人化数据隔离以及基于角色的精细化权限控制等技术难点。

**2\. 需求分析**

在软件开发生命周期中，需求分析是确保系统架构与业务逻辑契合的基础。本项目针对音乐播放器的典型应用场景，从功能性需求、角色权限需求及非功能性需求三个维度进行深度解析。

**2.1 移动客户端（Android User End）功能需求**

这是普通用户使用的 App 部分，重点在于播放体验和交互。

**2.1.1 用户账号系统**

* **注册与登录：** 用户通过手机号/账号注册，数据存入远程 MySQL。  
* **个人信息管理：** 修改昵称、头像、密码（体现“修改”功能）。

**2.1.2 音乐搜索与展示**

* **条件查询：** 支持按**歌名、歌手、专辑**等关键词进行模糊搜索（满足题目“条件查询”要求）。  
* **音乐分类：** 按照流派（流行、摇滚、古风等）或热门榜单展示。

**2.1.3 音乐播放核心（核心模块）**

* **播放控制：** 播放/暂停、上一曲/下一曲、播放模式（单曲循环、随机播放、列表循环）。  
* **进度控制：** 拖动进度条跳转播放位置。  
* **歌词显示：** 滚动显示当前播放进度对应的歌词。

**2.1.4 个人歌单管理（体现 CRUD）**

* **收藏功能：** 点击“喜欢”，将歌曲添加到个人收藏列表（添加）。  
* **歌单创建：** 用户可以创建多个歌单，如“学习专用”、“运动专用”（添加）。  
* **歌单维护：** 修改歌单名称、删除歌单或移除歌单中的某首歌（修改、删除）。

**2.2 管理端（Admin End）功能需求**

根据题目要求，系统需要“信息添加、修改、删除”及“权限管理”。这部分通常建议做一个简单的**后台管理页面**（可以是 Android 端的高权限界面，也可以是 Web 端）。

**2.2.1 音乐资源管理**

* **歌曲上架（添加）：** 上传新的音频文件（或录入 URL）及封面图。  
* **信息编辑（修改）：** 修改歌曲的歌名、歌手、所属专辑等元数据。  
* **下架处理（删除）：** 逻辑删除或物理删除违规、失效的歌曲。

**2.2.2 用户管理**

* **用户列表：** 查看所有已注册用户的信息。  
* **状态控制：** 禁用/启用某个账号。

**2.2.3 数据统计（进阶建议）**

* 统计最受欢迎的歌曲或最近新增的用户数。

**2.3 角色定义与权限管理 (Permission Management)**

本系统采用基于角色的访问控制（RBAC）模型，通过身份令牌（Token）在服务端进行严格校验。

* **普通用户 (User)：**  
* **业务目标：** 享受高品质的在线播放服务，管理个人听歌记录与情感偏好。  
  * **权限边界：** 仅能对“个人关联数据”进行写操作。包括：个人资料修改、个人歌单的创建/修改/删除、将歌曲加入/移除歌单。对于公共音乐库，仅具备只读（播放与搜索）权限。  
* **管理员 (Admin)：**  
* **业务目标：** 维护全平台的资源质量与合规性。  
  * **权限边界：** 拥有全局最高权限。除了具备普通用户的所有功能外，能够进入“管理端”入口，对公共音乐库进行“增删改”操作，并能管理所有用户的账号状态（如封禁违规用户）。

**2.4 非功能性需求分析 (Non-Functional Requirements)**

* **响应性能：** 页面切换延迟需控制在 300ms 以内，首屏数据加载（含图片）需在 1.5s 内完成。  
* **安全性：** 涉及用户密码时必须采用不可逆加密（如 BCrypt/MD5+Salt），所有 C/S 通讯需通过 Token 进行鉴权。  
* **可靠性：** 即使在网络波动（如 4G 切换 WiFi）的情况下，音乐播放需具备自动重连或缓冲补偿机制。  
* **可维护性：** 代码需遵循 Android 开发规范（如 MVVM），后端 API 遵循 RESTful 标准，便于后期功能的迭代开发。

**3\. 概要设计**

概要设计阶段将需求转化为具体的系统架构和界面逻辑。本系统采用典型的 Android MVVM 架构，确保 UI 展示与业务逻辑的分离。

**3.1 系统整体架构设计**

系统采用 **C/S (Client/Server)** 架构，各层级职责明确：

* **客户端 (Android)：** 负责 UI 渲染、多媒体播放（基于 MediaPlayer Service）和本地数据缓存（基于 Room 或 SQLite）。  
* **网络层：** 使用 Retrofit2 库进行 RESTful API 调用，通过 JSON 格式交换数据。  
* **服务端 (Server)：** 基于后端框架处理业务逻辑，执行数据库 CRUD 操作。  
* **数据库 (MySQL)：** 存储核心业务数据，包括用户信息、音乐元数据及关联表。

**3.2 页面功能与业务逻辑详细描述**

根据需求分析，移动端应用被划分为以下核心功能页面，每个页面承载特定的业务逻辑：

**3.2.1 登录与注册页面 (Login & Register)**

* **功能描述：** 提供用户进入系统的身份验证入口。  
* **业务逻辑：** \* **注册流程：** 用户输入账号、密码及昵称，后端在 t\_user 表中创建记录，默认分配 user 角色。  
* **登录校验：** 验证成功后，服务器下发 Token（令牌）和 Role（角色）。  
  * **状态持久化：** 客户端将 Token 存入 SharedPreferences (SP)，并在后续所有请求中携带，实现免密自动登录。

**3.2.2 首页与发现页面 (Home / Discovery)**

* **功能描述：** 展示系统内最新上架、最热门的音乐资源。  
* **业务逻辑：** \* **动态拉取：** 通过 GET /api/music/list 请求最新的歌曲列表，利用 RecyclerView 进行高效展示。  
* **分类导航：** 支持按流派（如流行、古典、摇滚）进行过滤显示。  
  * **交互引导：** 点击任一音乐条目，系统将歌曲对象传递至播放服务，并跳转至播放器页面。

**3.2.3 搜索页面 (Search \- 条件查询核心)**

* **功能描述：** 满足题目要求的“多维度条件查询”功能。  
* **业务逻辑：** \* **多维度匹配：** 支持对 歌名、歌手、专辑 三个字段进行模糊匹配。  
* **实时反馈：** 随着用户输入，通过请求后端模糊查询接口实时刷新搜索结果。  
  * **历史缓存：** 本地 SQLite 存储搜索记录，方便用户快速回溯。

**3.2.4 歌单管理与详情页 (Playlist Management)**

歌单管理

* **功能描述：** 展示用户自己创建的歌单列表以及公共推荐歌单。  
1. **业务逻辑：**  
* **查询：** 展示当前用户账号下的所有个人歌单（如“我喜欢的”、“运动听”）。  
  * **添加（Create）：** 点击“新建歌单”按钮，弹出对话框输入歌单名称及简介。  
  * **修改（Update）：** 长按歌单可修改名称或更换封面图。  
  * **删除（Delete）：** 点击删除图标，同步删除数据库中的歌单及该歌单下的歌曲关联记录。

详情

* **功能描述：** 展示某一特定歌单内的所有歌曲。  
* **业务逻辑：**  
* **关联检索：** 根据歌单 ID 从 Playlist\_Music 关联表中取出所有对应歌曲。  
  * **歌曲移出：** 管理员或歌单创建者可以从歌单中移除某首歌曲（Delete 关联）。  
  * **批量播放：** 点击“播放全部”将当前歌单所有歌曲加入播放队列。

**3.2.5 音乐播放详情页 (Music Player)**

* **功能描述：** 系统的核心交互中心，负责多媒体流控制。  
* **业务逻辑：** \* **播放控制：** 包含播放/暂停、切歌、播放模式（循环、随机、单曲）切换。  
* **进度同步：** 播放器 Service 实时回传当前进度，更新进度条（SeekBar）位置。  
  * **歌词解析：** 同步读取并解析 .lrc 文件，根据当前毫秒值滚动显示对应行歌词。

**3.2.6 个人中心与管理入口 (Profile & Admin Portal)**

* **功能描述：** 维护个人信息，并作为管理员功能的动态入口。  
* **业务逻辑：** \* **资料更新：** 支持修改昵称、上传本地头像至服务器。  
* **权限分发：** 页面在 onCreate 阶段检查 SP 中的 Role 字段。若为 admin，则渲染并显示“系统管理中心”按钮，否则该按钮不可见。

**3.2.7 集成管理后台功能 (Admin Management)**

* **功能描述：** 仅限管理员访问，执行全局资源的维护。  
* **业务逻辑：** \* **歌曲管理：** 管理员可在此页面填写新歌曲信息并上传 MP3 文件（Add），也可点击编辑按钮修改已有歌曲详情（Update），或下架已过期的歌曲（Delete）。  
* **用户监督：** 查看用户列表，封禁或恢复用户账号，确保平台合规性。

**4\. 数据库设计**

本系统采用 C/S 架构，数据存储遵循“云端同步、本地缓存”的原则。服务端使用 MySQL 数据库进行全量数据的持久化，移动端使用 SQLite (Room) 进行轻量级状态存储。

**4.1 服务端数据库设计 (MySQL)**

服务端数据库是系统的核心，承担着用户信息校验、多媒体元数据存储及权限控制的重任。为了提高查询效率并确保数据安全性，我们在设计中应用了反范式化权衡、软删除机制以及多维度索引策略。

**4.1.1 设计策略与原则**

* **软删除 (Soft Delete)：** 考虑到音乐软件涉及大量的关联数据（如用户收藏、播放历史），物理删除会导致严重的数据不一致。所有表均包含 is\_deleted 字段，执行删除操作时仅进行逻辑标记。  
* **反范式化权衡 (Denormalization)：** 在 t\_music 表中冗余了 play\_count，在 t\_playlist 表中冗余了 song\_count。这虽然略微增加了更新开销，但显著提升了列表查询速度，避免了高频的 JOIN 和 COUNT 操作。

**4.1.2 核心表结构定义**

**1\. 用户信息表 (t\_user)**

CREATE TABLE \`t\_user\` (

\`uid\` INT AUTO\_INCREMENT PRIMARY KEY COMMENT '用户ID',

\`username\` VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',

\`password\` VARCHAR(255) NOT NULL COMMENT '加密存储的密码',

\`nickname\` VARCHAR(50) DEFAULT '新用户' COMMENT '显示名称',

\`role\` ENUM('user', 'admin') DEFAULT 'user' COMMENT '角色：普通用户/管理员',

\`avatar\_url\` VARCHAR(255) DEFAULT NULL COMMENT '头像文件路径',

\`status\` TINYINT(1) DEFAULT 1 COMMENT '状态：1正常, 0封禁',

\`create\_time\` DATETIME DEFAULT CURRENT\_TIMESTAMP COMMENT '注册时间',

\`is\_deleted\` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标记',

INDEX \`idx\_login\` (\`username\`, \`status\`)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

**2\. 音乐信息表 (t\_music)**

CREATE TABLE \`t\_music\` (

\`mid\` INT AUTO\_INCREMENT PRIMARY KEY COMMENT '歌曲ID',

\`title\` VARCHAR(100) NOT NULL COMMENT '歌名',

\`artist\` VARCHAR(100) DEFAULT '群星' COMMENT '歌手',

\`album\` VARCHAR(100) DEFAULT NULL COMMENT '专辑名',

\`duration\` INT DEFAULT 0 COMMENT '时长(秒)',

\`file\_url\` VARCHAR(255) NOT NULL COMMENT 'MP3文件URL',

\`cover\_url\` VARCHAR(255) DEFAULT NULL COMMENT '封面图片URL',

\`lyric\_url\` VARCHAR(255) DEFAULT NULL COMMENT '歌词LRC文件URL',

\`play\_count\` INT DEFAULT 0 COMMENT '播放次数(冗余字段)',

\`create\_time\` DATETIME DEFAULT CURRENT\_TIMESTAMP,

\`update\_time\` DATETIME ON UPDATE CURRENT\_TIMESTAMP,

\`is\_deleted\` TINYINT(1) DEFAULT 0,

INDEX \`idx\_music\_search\` (\`title\`, \`artist\`)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

3.歌单表 (`t_playlist`)  
CREATE TABLE \`t\_playlist\` (  
  \`pid\` INT AUTO\_INCREMENT PRIMARY KEY,  
  \`uid\` INT NOT NULL COMMENT '创建者ID',  
  \`name\` VARCHAR(100) NOT NULL COMMENT '歌单名称',  
  \`description\` TEXT COMMENT '歌单简介',  
  \`cover\_url\` VARCHAR(255) DEFAULT NULL,  
  \`song\_count\` INT DEFAULT 0 COMMENT '歌曲总数(反范式化冗余)',  
  \`is\_deleted\` TINYINT(1) DEFAULT 0,  
  FOREIGN KEY (\`uid\`) REFERENCES \`t\_user\`(\`uid\`),  
  INDEX \`idx\_uid\` (\`uid\`)  
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

4.歌单-歌曲关联表 (`t_playlist_music`)  
CREATE TABLE \`t\_playlist\_music\` (  
  \`id\` INT AUTO\_INCREMENT PRIMARY KEY,  
  \`pid\` INT NOT NULL COMMENT '歌单ID',  
  \`mid\` INT NOT NULL COMMENT '歌曲ID',  
  \`create\_time\` DATETIME DEFAULT CURRENT\_TIMESTAMP,  
  \-- 唯一键约束：防止同一歌单重复添加同一首歌  
  UNIQUE KEY \`uk\_playlist\_music\` (\`pid\`, \`mid\`),  
  FOREIGN KEY (\`pid\`) REFERENCES \`t\_playlist\`(\`pid\`),  
  FOREIGN KEY (\`mid\`) REFERENCES \`t\_music\`(\`mid\`)  
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

**4.2 移动端本地数据库设计**

移动端存储设计侧重于**响应速度优化**与**弱网环境下的可用性**。设计原则是“本地为辅、云端为主、状态实时”。

**4.2.1 结构化存储 (SQLite/Room)**

* **歌曲缓存表 (local\_music\_cache)：** 记录本地已缓存的音频文件索引。  
* **搜索历史表 (search\_history)：** 存储用户本地搜索词。  
* **播放队列持久化表 (play\_queue)：** 确保应用重新启动后能恢复之前的听歌场景。

| 表名 | 关键字段 | 用途 |
| :---- | :---- | :---- |
| **local\_music\_cache** | mid, title, artist, local\_path, is\_downloaded | 记录本地已下载的音乐及其路径，避免重复下载。 |
| **search\_history** | id, keyword, timestamp | 存储本地搜索历史，支持“清除历史”功能。 |
| **play\_queue** | id, mid, title, artist, sort\_order | 存储退出 App 前最后的播放列表，实现“断点续听”。 |
| **lyric\_cache** | mid, content | 缓存已加载过的歌词文本，减少请求。 |

**5\. 后端接口设计 (Backend API Design)**

后端接口是连接 Android 客户端与 MySQL 数据库的唯一桥梁。为了简化开发联调，系统接口统一使用 **GET** 和 **POST** 请求方法，数据交换格式采用标准 **JSON**。

**5.1 通讯协议与通用规范**

* **协议：** HTTP/1.1  
* **基础路径：** http://your-server-ip:8080/api/v1  
* **身份认证：** 在请求头（Header）中携带 Authorization: Bearer \<token\>。  
* **全局状态码定义：**  
* 200：操作成功。  
  * 401：Token 失效，需重新登录。  
  * 403：权限不足（如普通用户尝试删除音乐）。  
  * 404：资源未找到。  
  * 500：服务器内部逻辑错误。

**5.1.1 文件传输与流媒体**

* **通用接口：** `/api/file/{type}/{fileName}`
* **特性：** 支持 HTTP Range 请求头，实现音频/视频的断点续传与在线流式播放。
* **类型(type)：** music, cover, lyric, avatar

**5.2 用户认证与资料管理模块**

**5.2.1 用户注册 (POST)**

* **路径：** /user/register  
* **入参：** {"username": "user123", "password": "secure\_pass", "nickname": "乐迷小王"}  
* **业务逻辑：** 服务端校验账号唯一性，对密码进行加密处理后存入 t\_user 表。

**5.2.2 用户登录 (POST)**

* **路径：** /user/login  
* **入参：** {"username": "user123", "password": "secure\_pass"}  
* **出参示例：**

  {

  "code": 200,

  "data": {

  "token": "eyJhbG...jwt\_token",

  "role": "admin",

  "userInfo": { "uid": 1, "nickname": "乐迷小王", "avatarUrl": "/files/default.jpg" }

  }

  }

**5.2.3 获取个人详细资料 (GET)**

* **路径：** /user/getProfile  
* **说明：** 移动端启动或进入“我的”页面时调用，刷新本地 UI 状态。

**5.2.4 更新资料 (POST)**

* **路径：** `/user/update`
* **参数：** `nickname` (String), `avatarUrl` (String).

**5.2.5 头像上传 (POST - Multipart)**

* **路径：** `/user/avatar`
* **参数：** `file` (File - 头像图片).
* **出参：** 返回图片的访问URL.

**5.3 音乐资源与检索模块 (核心功能)**

**5.3.1 获取推荐/最新歌曲列表 (GET)**

* **路径：** `/music/list`
* **参数：** `page=1&size=20`
* **出参：**
  ```json
  {
      "code": 200,
      "data": [
          { "mid": 1, "title": "晴天", "artist": "周杰伦", "coverUrl": "..." }
      ]
  }
  ```

**5.3.2 音乐条件查询 (GET - 满足题目要求)**

* **路径：** /music/search  
* **参数：** keyword=周杰伦\&type=all (type 可选 title/artist/album)  
* **逻辑：** 执行 SQL LIKE 模糊查询，返回匹配的歌曲集合。

**5.3.3 管理员上架新音乐 (POST - Admin)**

* **路径：** `/music/add`
* **参数：** `title`, `artist`, `file` (mp3), `cover` (jpg, optional), `lyric` (lrc, optional)。
* **逻辑：** 仅限管理员角色。后端将文件持久化到磁盘，并将路径存入数据库。

**5.3.4 修改与下架音乐 (POST \- Admin)**

* **修改路径：** /music/update | **入参：** {"mid": 10, "title": "新名字"}  
* **删除路径：** /music/delete | **入参：** {"mid": 10}  
* **说明：** 删除采用“软删除”，不物理擦除磁盘文件，仅更新数据库标记。

**5.4 个人歌单与业务交互模块**

**5.4.1 创建/删除歌单 (POST)**

**5.4.1 创建/删除歌单 (POST)**

* **路径：** `/playlist/create`
* **参数：** `name` (String), `description` (String), `cover` (File, Optional)
* **注意：** 使用 `multipart/form-data` 格式提交。

* **路径：** `/playlist/delete`
* **入参：** `pid` (Integer), `uid` (Integer)

**5.4.2 歌单歌曲管理 (POST)**

* **功能：** 向歌单添加歌曲 (addSong) 或从歌单移除歌曲 (removeSong)。  
* **参数：** {"pid": 1, "mid": 102}。

**5.4.3 获取我的歌单及详情 (GET)**

* **路径：** /playlist/my,  
* **说明：** 返回歌单内的完整歌曲对象列表，用于二级页面渲染。

{

    "code": 200,

    "data": \[

        { "pid": 10, "name": "我的收藏", "songCount": 5 }

    \]

}

*  /playlist/getDetail?pid=1

{

    "code": 200,

    "data": {

        "pid": 10,

        "name": "我的收藏",

        "songs": \[

            { "mid": 1, "title": "晴天", "artist": "周杰伦" }

        \]

    }

}

**5.5 系统管理与拦截模块 (Admin System)**

**5.5.1 用户状态控制 (POST)**

* **路径：** /admin/user/setStatus  
* **入参：** {"uid": 101, "status": 0} (0 为禁用，1 为激活)。

**5.5.2 权限动态变更 (POST)**

* **路径：** /admin/user/setRole  
* **参数：** {"uid": 101, "role": "admin"}。

**6\. 业务场景数据流向分析 (Data Flow Analysis)**

在 C/S 架构中，数据流向描述了信息在客户端、服务器、数据库及文件系统之间的传递路径。本章详细分析五大核心业务场景下的数据流。

**6.1 认证与身份识别流 (Auth Flow)**

* **场景描述：** 用户登录 App 并获取管理权限。  
* **数据流向：**  
1. **输入阶段：** 用户在 Android 登录界面输入账号密码。  
2. **网络传输：** 客户端通过 POST /api/user/login 将加密后的凭证发送至后端。  
3. **校验阶段：** 后端在 MySQL t\_user 表中检索匹配记录。  
4. **授权反馈：** 校验成功后，后端根据该记录的 role 字段生成 JWT Token，并将 uid、role 及 Token 返回。  
5. **本地存储：** 客户端将 Token 和 Role 写入 SharedPreferences。  
6. **UI 响应：** App 根据本地存储的 Role 字段，动态决定是否在个人中心显示“管理端”入口。

**6.2 智能化条件查询流 (Search Flow)**

* **场景描述：** 用户搜索“周杰伦”相关的音乐。  
* **数据流向：**  
1. **触发阶段：** 用户在搜索框输入关键词，点击搜索按钮。  
2. **请求阶段：** 客户端发起 GET /api/music/search?keyword=周杰伦 请求。  
3. **数据库操作：** 后端接收请求，利用 idx\_music\_search 复合索引，执行 SQL：SELECT \* FROM t\_music WHERE (title LIKE '%周杰伦%' OR artist LIKE '%周杰伦%') AND is\_deleted \= 0。  
4. **数据下发：** 将匹配的歌曲对象列表序列化为 JSON 返回。  
5. **渲染阶段：** 客户端解析 JSON，更新 RecyclerView 的 Adapter，同时将该搜索词存入本地 SQLite search\_history 表。

**6.3 多媒体在线播放流 (Media Flow)**

* **场景描述：** 用户点击播放一首未缓存的歌曲。  
* **数据流向：**  
1. **资源请求：** 客户端点击歌曲，Service 获取该歌曲的 file\_url。  
2. **文件校验：** Service 首先检查本地外部存储目录中是否存在该 mid.mp3。  
3. **流式获取：** 若本地不存在，MediaPlayer 启动 HTTP Progressive Streaming（渐进式流播放），从服务器文件系统中分段读取音频流。  
4. **缓存同步：** 边播边下，下载完成后将文件写入本地 Internal Storage，并在本地 local\_music\_cache 表中记录路径。  
5. **状态反馈：** Service 通过接口或回调实时更新播放进度及当前播放状态至内存中的 ViewModel。

**6.4 管理员资源维护流 (Admin CRUD Flow)**

* **场景描述：** 管理员上架一首新歌。  
* **数据流向：**  
1. **采集阶段：** 管理员在 App 内填写歌名、歌手，并从手机相册/文件选择器选取 MP3 和图片。  
2. **上传阶段：** 客户端构建 MultipartBody 请求，通过 POST /api/music/add 发送。  
3. **存储阶段：** 后端将音频存入 /uploads/music/ 目录，将图片存入 /uploads/cover/ 目录。  
4. **入库阶段：** 后端将文件的相对路径及元数据写入 MySQL t\_music 表。  
5. **全局刷新：** 服务端返回成功后，向所有已连接的客户端（或用户下拉刷新时）下发最新列表。

**6.5 个人歌单与数据一致性流 (Playlist Flow)**

* **场景描述：** 用户将歌曲添加到个人歌单。  
* **数据流向：**  
1. **用户交互：** 用户在播放详情页点击“收藏至歌单”。  
2. **写操作：** 客户端发送 POST /api/playlist/addSong，包含 pid 和 mid。  
3. **服务端逻辑：** 后端向 t\_playlist\_music 插入记录，并触发原子操作或事务更新 t\_playlist 表中的 song\_count 冗余字段。  
4. **同步机制：** 更新成功后，客户端同步更新本地 SQLite 缓存中的相关数据，确保用户下次进入歌单详情页时数据已即时更新。

设计总结：

后端接口严格遵循 C/S 交互规范，通过 code 区分业务状态，通过 role 区分功能权限。在涉及多媒体上传的场景中，强制使用