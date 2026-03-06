**基于Android平台的音乐播放软件设计与实现 \- 毕业设计文档**

**1\. 项目概述**

本项目旨在设计并实现一款基于 Android 平台的 C/S（客户端/服务器）架构音乐播放应用。随着移动互联网技术的发展，用户对音乐获取的实时性与个性化管理提出了更高要求。本系统通过 Android 移动端作为交互入口，依托后端的强大逻辑处理能力与 MySQL 数据库的持久化存储，构建了一个闭环的音乐生态系统。系统的核心目标是攻克大文件流式传输、多维度数据检索、个人化数据隔离以及基于角色的精细化权限控制等技术难点。

**2\. 需求分析**

在软件开发生命周期中，需求分析是确保系统架构与业务逻辑契合的基础。本项目针对音乐播放器的典型应用场景及智能化发展趋势，从功能性需求、角色权限需求及非功能性需求三个维度进行详细深度解析。

**2.1 功能需求**

系统根据核心业务逻辑，将被拆分为以下六大功能模块。

**2.1.1 账户模块**

* **注册与登录：** 用户需要通过账号及密码进行注册与登录。系统需提供便捷的自动登录机制，提升应用启动体验。
* **个人资料管理：** 用户可以查看并修改个人资料，包括自定义昵称以及上传或更新个人头像图片。
* **系统基础设置：** 允许用户动态配置后端服务器连接地址节点，增强应用的网络环境适应性。

**2.1.2 播放模块**

* **首页面板与浏览：** 系统需提供首页首屏音乐发现列表，支持按瀑布流分页方式浏览平台最新的音乐资源。
* **基础播放控制：** 用户可以控制音乐的播放、暂停、切换上一曲/下一曲，并支持自由切换单曲循环、列表循环、随机播放等循环模式。
* **进度控制与持久后台：** 提供直观的进度条以支持随意拖拽定点播放，并依托系统后台前台服务能力，确保应用退至后台时音乐流依然能持续无缝播放。
* **歌词文件同步解析：** 播放详情界面需支持动态解析外挂歌词文件，并根据当下音轨进度实现毫秒级高亮滚动词本效果。

**2.1.3 歌单管理模块**

* **歌单创建与维护：** 用户可以创建多个自定义歌单（如“运动”、“学习”等），支持设置歌单名称、简介，并可上传自定义歌单封面。
* **歌曲划归：** 用户可以在浏览或播放音乐时，将自己喜欢的歌曲添加到指定的个人歌单中，也可随时从歌单中移除不再需要的歌曲。
* **歌单销毁：** 允许用户删除自己创建的完整歌单。

**2.1.4 搜索模块**

* **条件精确查询：** 用户可根据歌名、歌手或专辑等关键词进行条件检索，系统需提供历史搜索记录功能以便快速复用。
* **智能语义搜索：** 除了传统关键词，系统需支持基于自然语言描述的智能搜索，通过理解用户输入的意图语义，返回符合场景或情绪的音乐结果。

**2.1.5 推荐模块**

* **智能音乐推荐：** 系统需能记录用户有效播放时长，基于播放历史记录为用户生成个性化的每日音乐推荐。
* **心动播放模式：** 提供一种沉浸式连续播放模式，当用户开启后，系统能不断自动拉取并播放 AI 推荐的符合其偏好的歌曲。

**2.1.6 管理员模块**

* **资源上架（添加）：** 管理员可以在端内直接上传新的音乐资源，支持同时上传音频文件、歌曲封面图片以及对应的歌词文件，并填写相关基础元数据（歌名、歌手等）。
* **资源维护：** 允许管理员对平台内的歌曲进行维护管理（如删除违规或下架的歌曲）。

**2.2 角色定义与权限管理 (Permission Management)**

本系统采用基于角色的访问控制（RBAC）模型，通过身份令牌保护核心调用的安全性。

* **普通用户 (User)：**
  * **业务目标：** 享受高品质的音乐浏览、智能推荐及沉浸式播放服务，管理个人听歌记录与收藏偏好。
  * **权限边界：** 仅能对“个人专属数据”进行写操作。包括：个人账户资料修改、个人歌单的建立与销毁、以及个人歌单内歌曲数据内容的增删。对于全平台的公共音乐库，仅具备绝对只读（浏览、搜索、获取推荐、播放）权限。
* **管理员 (Admin)：**
  * **业务目标：** 维护全平台音乐库的资源质量与内容丰富度。
  * **权限边界：** 具备高级数据管理权限。不仅可以使用普通用户的所有业务功能，还能操作特定的高权限接口，执行对公共音乐资源库的直接添加（上传资源文件）操作与管控。

**2.3 非功能性需求分析 (Non-Functional Requirements)**

* **用户体验与呈现：** 系统应具备现代化、沉浸式的用户界面，视觉元素（如动画加载、视图过渡）需平滑自然无卡顿感。
* **响应性能：** 页面切换与数据加载延迟需控制在用户可接受范围内，列表滚动必须保持极高的流畅度以避免掉帧。
* **数据安全性：** 客户端与服务端的任何敏感数据交互及身份验证请求必须进行严苛的隔离与鉴权；涉及到持久化敏感数据（如认证凭据）时，必须在本地设备中使用安全加密存储方案。
* **可靠性与健壮性：** 在网络环境不佳、发生切换或服务端响应异常时，客户端应具备健壮的容错处理机制及友好的错误提示，防止应用崩溃。输入端需实施严格的格式验证约束，避免构造非法数据。

**2.4 用例说明**

根据以上需求分析，系统的主要功能用例拆解如下：

**2.4.1 账户模块用例**

*   **用例 1：注册用例**
    *   **用例目标：** 允许新用户创建系统账号。
    *   **前置条件：** 设备已连接网络，未登录状态。
    *   **基本事件流：** 
        1. 用户输入用户名、密码及昵称。
        2. 系统校验输入格式规范。
        3. 发送注册请求至服务端。
        4. 服务端落库并返回成功响应。
    *   **后置条件：** 账号创建成功，可直接登录。
*   **用例 2：登录用例**
    *   **用例目标：** 验证用户身份并下发鉴权令牌。
    *   **前置条件：** 拥有合法账号，网络状态正常。
    *   **基本事件流：** 
        1. 用户输入账号与密码（或触发本地 Token 免密）。
        2. 服务端校验凭证，生成 Token。
        3. 客户端接收 Token 并持久化存储至本地。
    *   **后置条件：** 系统进入已登录状态，允许进行带权操作。
*   **用例 3：用户信息个性化配置用例**
    *   **用例目标：** 允许用户修改展示资料。
    *   **前置条件：** 用户处于已登录状态。
    *   **基本事件流：** 
        1. 用户在个人中心触发昵称修改或选择本地图片作为新头像。
        2. 若为图片，客户端执行裁剪后长传至服务器。
        3. 服务器更新资料，回传最新用户信息。
        4. 客户端刷新本地 UI 展示。
    *   **后置条件：** 用户的公开展示资料更新完毕。

**2.4.2 播放模块用例**

*   **用例 1：播放/暂停控制用例**
    *   **用例目标：** 改变当前音频曲目的播放状态。
    *   **前置条件：** 播放队列非空。
    *   **基本事件流：** 
        1. 用户点击播放/暂停按钮。
        2. 客户端底层播放服务响应指令，执行流媒体的恢复或暂停。
    *   **后置条件：** 歌曲播放状态发生翻转，UI 图标同步切换。
*   **用例 2：上一首/下一首切换用例**
    *   **用例目标：** 强制改变当前播放索引定位。
    *   **前置条件：** 播放队列中存在至少两首歌曲。
    *   **基本事件流：** 
        1. 用户触发切歌操作。
        2. 系统根据当前播放模式计算出目标音乐的游标索引。
        3. MediaPlayer 挂起当前音轨，重载并预取目标流地址开始播放。
    *   **后置条件：** 焦点更新为目标歌曲，主界面信息板刷新。
*   **用例 3：播放模式切换用例**
    *   **用例目标：** 更改播放队列内音乐的轮转逻辑。
    *   **前置条件：** 播放器处于实例化状态。
    *   **基本事件流：** 
        1. 用户点击当前播放模式图标。
        2. 播放模式在（列表循环、单曲循环、随机播放）中顺序轮转。
        3. 底层 Service 同步该模式设定并重新编排后续索引生成算法。
    *   **后置条件：** 播放模式改变，配置参数同步持久化以待下次启动恢复。
*   **用例 4：进度跳转用例**
    *   **用例目标：** 实现音频的跳位定位播放。
    *   **前置条件：** 当前歌曲正在播放或处于暂停状态，且流媒体源支持 Range 请求。
    *   **基本事件流：** 
        1. 用户手指拖拽进度条。
        2. （可选分支）用户在歌词界面中，直接点击目标行的歌词文本。
        3. 进度条松手触发结束事件或歌词点击事件回传，获取相应的毫秒值目标进度。
        4. 调用内核 API 执行跳转操作。
    *   **后置条件：** 音乐自目标位置恢复发声，更新流媒体缓冲状态。
*   **用例 5：切换歌词/封面展示用例**
    *   **用例目标：** 切换播放视图的核心展示区。
    *   **前置条件：** 用户正处于音乐播放详情页面。
    *   **基本事件流：** 
        1. 用户在界面视图上半部分（动态封面或歌词展示区域）进行点击操作。
        2. 系统捕获点击事件，使得相关状态位发生翻转。
        3. UI 触发局部重组，动态黑胶唱机模型被隐藏，歌词滚动列表浮现（反之亦反）。
    *   **后置条件：** 视图完成从封面模式至歌词模式（或反向）的无缝切换。

**2.4.3 歌单管理模块用例**

*   **用例 1：新建歌单用例**
    *   **用例目标：** 新建用户歌单。
    *   **前置条件：** 用户处于登录状态。
    *   **基本事件流：** 
        1. 用户填写基础文本（标题、描述），可选配封面并提交。
        2. 服务端在相应的关系表中开辟主键，并建立所属人关联。
    *   **后置条件：** 我的歌单视图中展示该条目，其内部单曲容积为零。
*   **用例 2：添加/移除歌曲到歌单用例**
    *   **用例目标：** 添加/移除歌曲到歌单。
    *   **前置条件：** 用户已登录且至少拥有一张歌单。
    *   **基本事件流：** 
        1. 用户选中并发送指令要求将某首指定的音乐加入自身名下的某个歌单（或从中划除）。
        2. 服务端鉴权所有者身份。
        3. 后端执行对应联接表内元组的 INSERT（插入）或 DELETE（物理删除，非常规软删）。
    *   **后置条件：** 该歌单内部单曲量发生增减变化。

**2.4.4 搜索模块用例**

*   **用例 1：条件检索用例**
    *   **用例目标：** 获取包含特定字符碎片的匹配音乐集。
    *   **前置条件：** 无严格限制。
    *   **基本事件流：** 
        1. 用户选定搜索类别（标题或歌手等），输入文字词根。
        2. 服务端对数据库字段执行模糊比对匹配，截取并返回 Top N 结果。
    *   **后置条件：** 搜索结果视图页获得数据渲染渲染内容。
*   **用例 2：智能检索用例**
    *   **用例目标：** 根据模糊意境找到匹配倾向。
    *   **前置条件：** 智能搜索开关开启配置正确。
    *   **基本事件流：** 
        1. 用户键入长文自然语言（例如：“想听点适合深夜失眠的纯音乐”）。
        2. 服务端将长文送入 LLM 模型进行特征分析及搜索词重写。
        3. 持重写后的多组特征标签前往向量数据库匹配对应流派/韵律指标的歌曲向量并返回。
    *   **后置条件：** 客户端打上 AI 标签并展示弱规则关联的相似度排序结果。

**2.4.5 推荐模块用例**

*   **用例 1：心动模式启停用例**
    *   **用例目标：** 开启/关闭沉浸式 AI 无限续播队列生成。
    *   **前置条件：** 用户存在可信的历史收听数据基底。
    *   **基本事件流：** 
        1. 用户在悬浮球或指定入口点击“心动模式”。
        2. 系统锁定当前播放上下文，以队列最后一首先行播放。
        3. 每当歌曲播放进度抵达阈值时，客户端向 API 请求一首下切候选单曲，静默塞入下一排序号位。
    *   **后置条件：** 人工操作队列锁死为机器代理填弹，直至用户显式介入停止该模式。

**2.4.6 管理员模块用例**

*   **用例 1：资源上架用例**
    *   **用例目标：** 扩充公链服务器的歌曲储量。
    *   **前置条件：** 账户处于 Admin 管理员最高权限状态。
    *   **基本事件流：** 
        1. 管理员录入新曲目的格式化表单，添加核心实体 MP3 附件传输域。
        2. 客户端打包并行传输流推上服务器节点。
        3. 服务器拦截器鉴权该用户的越权操作资质。
        4. 鉴权通过，文件存放于物理盘，并于数据库 t_music 生成永久索引。
    *   **后置条件：** 该歌曲对外可被搜索查阅及调播。

概要设计阶段将需求转化为具体的系统架构和界面逻辑。本系统采用典型的 Android MVVM 架构，确保 UI 展示与业务逻辑的分离。

**3.1 系统整体架构设计**

系统整体采用 **C/S (Client/Server)** 架构。为了支撑复杂的交互与音视频数据流，Android 客户端一侧舍弃了传统的 XML + MediaPlayer 方案，全面转入现代化架构体系。结合代码工程结构，各层级组件的职责与技术选型被细化如下：

**3.1.1 Android 客户端分层架构 (MVVM + UDF)**

客户端严格落实了 **MVVM (Model-View-ViewModel)** 架构并贯彻了单向数据流（UDF, Unidirectional Data Flow）思想：

*   **UI 表现层 (UI Layer)：** 彻底抛弃传统的 XML 布局，全量采用 Kotlin 声明式 UI 框架 **Jetpack Compose (结合 Material 3 设计规范)**。界面的渲染降维为单纯的状态函数映射，如 `PlayerScreen` 视图本身不保存任何业务控制逻辑，其黑胶唱片转动及歌词重绘完全受控于顶层收集的 `StateFlow` 或内置状态去触发协程闭包内的界面重组 (Recomposition)。
*   **状态控制层 (ViewModel Layer)：** 大量依赖 Kotlin **协程 (Coroutines)** 与 **Flow** 异步流组件。ViewModel (如 `PlayerViewModel`) 作为 UI 层与数据层的总调度阀，承接来自于前端视图的动作意图（如播放、切歌、搜索），调度后台线程池进行耗时操作，并将终态结果包装为前台生命周期安全的只读 `StateFlow` 供 UI 直接订阅展示。
*   **核心媒体引擎层 (Player & Service Layer)：** 摒弃原生的 MediaPlayer，系统的影音底座直接构筑于 **AndroidX Media3 (ExoPlayer)** 框架之上。为了确保退至后台后音乐不受系统进程回收机制的干扰，采用了 `MediaSessionService` 前台服务作为挂载端点。它不仅直接负责远端 HTTP 网络媒体分片流的获取与解码，还对接了系统原生的媒体通知栏控制中心。
*   **数据模型与总线层 (Data/Repository Layer)：** 全面采用 Repository 仓库模式充当单一数据源控制点（SSOT）隔离业务与底层实现，并拆分为两条并行的数据拉取路径：
    *   **远程网关 (Remote)：** 借助 **Retrofit2 + OkHttp** 搭建 RESTful API 层。引入了自定义的 OkHttp Interceptor 拦截器，保证所有的异步接口请求能被动态注入鉴权头部，同时使用 Gson 完成 JSON 流到本地 Kotlin 对象的反序列化解析。
    *   **本地固化 (Local)：** 底层结构化数据存储引擎依托于 Google 官方的 **Room (SQLite ORM)**，用以高并发读写“近期播放队列”(`RecentPlayEntity`) 等持久化表；对类似用户登录凭据（JWT Token）等高频零碎键值参数，则动用基于协程响应的 **DataStore (Preferences)** 替代了旧的 SharedPreferences 加固线程与类型安全。
*   **依赖注入容器 (DI)：** 工程挂载了定制化的 **Dagger Hilt** 框架，全面接管了诸如网络 `ApiService` 实例、数据库全局示例以及所有界面 `ViewModel` 实例的图集生成与生命周期自动化装配，实现了高内聚低耦合的客户端模块隔离。

**3.1.2 服务端与基础库支持**

系统的服务端设施解耦为主业务后台服务器与 AI 搜推微服务双引擎架构，以支撑高并发的常规业务流与高算力的 AI 推荐模型：

*   **主业务后台服务 (Java & Spring Boot 4.0)：** 
    作为系统核心中枢，全面升档至 **Java 25** 与 **Spring Boot 4.0.1** 体系构建。
    *   **架构模式：** 秉承严谨的 **MVC 分层**架构（Controller-Service-DAO），持久层依托 **MyBatis-Plus** 作为强力 ORM 提供单表及关联映射，免除繁杂的 JDBC 拼写。 
    *   **安全与上下文流转：** 控制层拥抱无状态 **JWT (Bearer Token)** 身份模型。设计了从全局拦截器(`LoginInterceptor`)至本地线程结构(`ThreadLocal`)无缝传导的 `UserContext` 隐匿链路，使得敏感校验呈 O(1) 复杂度极简开销。
    *   **异常自愈控制：** 引入面向切面的 `@RestControllerAdvice` 构建 `GlobalExceptionHandler` 全局防波堤，拦截并统整封装自定义的 `BizException` 业务异常，格式化 JSON 打回客户端以阻止容器原生报错栈外泄。

*   **智能搜索与推荐微服务 (Python & FastAPI)：** 
    剥离出的重度 AI 逻辑运算被单独寄放于 Python 微服务群落：
    *   **架构形态：** 基于高吞吐异步框架 **FastAPI** 搭建，向上承接 Java 中枢委派的分析任务，向下接管本地模型推理。
    *   **混合模型调度：** 底层横向编排三大基石大模型——音频听感剖析 **MERT**、歌词深度语义提取 **BGE-M3** 以及文本意图投射声音映射的跨模态骨干 **LAION-CLAP**。系统能自适应调用如 CUDA 显卡、XPU (Intel 核显生态) 的加速计算接口。
    *   **搜推算法域：** “搜索板块”通过大型语言模型 (LLM) 进行意图重写 (Query Rewrite)，再辅以歌词与音色的双通路融合 (RRF 倒数秩融合算法) 定位歌曲；“每日推荐”板块则引入时间衰退函数 (Time Decay) 以及听感与语义双通道加权相似度比对。最终环节辅以极高温度的软采样策略 (Temperature Sampling) 及随机扰动成分介入打破推荐茧房，同时依靠大模型自动撰写音乐推荐金句。
    *   **极致资源优化：** 面向中小成本云服务器（如2核4G）进行深度重构加载链路：剥离臃杂 BGE 本地权重改为 API 远程推理，对庞杂的 CLAP 模型开展基于切面劫持拦截加载树逻辑 (Monkey Patch)、FP16 半精度重加载与直接剔除音频分支。强制剪枝使得原本近 5GB 占用的臃肿怪兽缩水到 1.5GB 低保真无损运行。

*   **双规制数据基座 (MySQL + ChromaDB)：** 
    系统的资产中心切分为二：
    *   **关系库：** 结构性的用户信息（`t_user`）、歌曲本体元数据（`t_music`），以及海量的歌单收录桥接群等高频读写场景落盘于高度事务强一致性的 **MySQL 8.0+** 持久节点中。
    *   **向量库：** 由独立构建离线脚本所处理生成的音频段与语义文本混合特征向量组，导入专属轻量级持久化的本地向量检索引擎 **ChromaDB**。用以充当计算欧氏距离、余弦相似并加速毫秒级 K-NN 召回 1024 维及 512 维特征结果集。

**3.2 页面功能实现与业务逻辑详细描述**

根据需求分析，移动端应用被划分为以下核心功能页面，每个页面承载特定的业务逻辑：

**3.2.1 登录与注册模块业务逻辑与数据流 (Login & Register)**

**功能描述**：提供用户身份验证入口，实现凭证校验与登录状态的持久化管理。目前客户端已弃用 SharedPreferences (SP)，全面采纳支持协程 Flow 的 `DataStore` 作为状态持久化方案。

**1. 注册模块业务逻辑**

注册的核心是收集用户基本信息并安全落库。

*   **UI 与视图模型层 (UI & ViewModel)**
    *   **信息输入**：用户在 `RegisterScreen` 输入账号 (`username`)、密码 (`password`) 及昵称 (`nickname`)。
    *   **状态校验**：点击“注册”按钮时，`AuthViewModel` 前置过滤空字符等非法输入。校验通过后，将 UI 的 `isLoading` 状态设为 `true`。
*   **网络请求 (Network Layer)**
    *   **建立请求**：`AuthViewModel` 调用 `UserRepository.register()`，通过 Retrofit 发送 `POST /api/user/register` 请求。请求体由 `RegisterRequest` DTO 封装。
*   **服务端落库 (Server Backend)**
    *   **业务处理**：服务端 `UserController` 接收请求，`UserServiceImpl` 通过 MyBatis-Plus 检查账号唯一性。
    *   **加密保障**：采用 Spring Security 的 `BCryptPasswordEncoder` 对明文密码进行强哈希加密。
    *   **持久化**：将脱敏且加密后的数据映射至 `t_user` 表，默认分配 `user` 角色。
    *   **响应回调**：返回 `ApiResponse`，客户端 `AuthUiState.registerSuccess` 标志位置为 `true`，随后自动跳转至登录页。

**2. 登录模块业务逻辑**

登录的核心是用户身份校验与无状态 JWT 签发。

*   **UI 与请求发起 (UI & Network)**
    *   **信息提交**：在 `LoginScreen` 提交凭据，调用 `AuthViewModel.login()` 发送 `POST /api/user/login` 请求，传输包含明文账号与密码的 `LoginRequest`。
*   **服务端鉴权 (Server Backend)**
    *   **状态拦截**：`UserServiceImpl` 检索用户记录。若状态 `status == 0`（封禁），则直接拦截并返回异常。
    *   **密码比对**：使用 `BCrypt.matches` 验证输入的明文密码与数据库哈希值是否相符。
    *   **签发 Token (JWT)**：校验通过后，通过 `JwtUtils` 生成无状态的 JWT Bearer Token，并在其 Payload 中记录角色 (`role`) 和用户 ID (`uid`)。
    *   **返回结果**：返回 `LoginResponse` DTO，包含 `token` 及核心用户数据（`uid`, `nickname`, `role`, `avatarUrl`等），避免客户端二次发请求获取基础资料。

**3. 登录状态持久化与全局授权**

实现客户端无缝“免密登录”与 API 交互的安全防护。

*   **客户端状态缓存 (DataStore)**
    *   **数据保存**：登录成功后，`UserRepository` 调用 `PreferencesManager`，将 `token` 及用户信息异步写入 `DataStore`。同时通过 `saveCredentials()` 缓存账号密码以支持后期的自动登录 (`autoLogin`)。
    *   **UI 自动渲染**：基于 Kotlin 协程 的 `Flow` (`isLoggedInFlow`)，全局路由监听到认证状态改变后，自动跳转至业务首页。
*   **网络拦截授权 (AuthInterceptor)**
    *   **请求拦截**：OkHttp 的 `AuthInterceptor` 会拦截所有业务主域名的 HTTP 通讯。
    *   **携带 Token**：每次请求放行前，通过 `runBlocking` 从 `DataStore` 读取最新 `token`，并写入请求头 (`Authorization: Bearer <token>`)。
*   **服务端验签 (LoginInterceptor)**
    *   **权限解析**：到达服务端的请求会被 `LoginInterceptor` 拦截。验签合法后解析载荷数据。
    *   **上下文流转**：将用户信息打入基于 `ThreadLocal` 代理的 `UserContext`，交由深层业务逻辑直接调用，实现高度解耦。

**3.2.2 首页与发现模块业务逻辑与数据流 (Home & Discovery)**

**功能描述**：首页是用户进入应用的首个核心视图，负责展示最新上架和推荐的音乐。该模块承载了首屏渲染与音乐内容分发的主要功能。

客户端全面使用 Jetpack Compose 的 `LazyColumn` 替代传统的 RecyclerView，并结合 Kotlin 协程 Flow 构建了基于单向数据流 (UDF) 的响应式 UI 控制模型。

**1. 音乐列表获取与分页加载**

首页通过分页加载实现首屏快速显示与无限滚动浏览。

*   **UI 与视图模型层 (UI & ViewModel)**
    *   **初始化加载**：用户进入 `HomeScreen` 时，`HomeViewModel` 将初始化并自动执行 `loadMusicList()`，将 UI 状态的 `isLoading` 设为 `true`。
    *   **状态订阅**：UI 层通过 `collectAsState()` 监听 `HomeUiState`。根据 `musicList` 是否为空，按需渲染加载提示 `LoadingView` 或是歌曲条目 `MusicCard`。
    *   **滑动分页 (Infinite Scrolling)**：利用 `rememberLazyListState()` 监听 `LazyColumn` 的滚动状态。当列表滑动至距离底部不足 3 个条目，且存在下一页数据 (`hasMore` 为真) 时，自动调用 `viewModel.loadMore()` 发起下一页请求，实现无缝加载。
*   **网络请求与数据源 (Network & Repository)**
    *   **数据调度**：`HomeViewModel` 调用 `MusicRepository`，在受控的协程作用域 (`viewModelScope`) 中发起网络请求。
    *   **接口调用**：通过 Retrofit 的 `MusicApi` 发起 `GET /api/music/list` 请求，传入分页参数 `page` 和 `size`。
*   **服务端处理与分发 (Server Backend)**
    *   **接口处理**：后端的 `MusicController` 接收请求并提取分页参数向后传递。
    *   **随机抽取机制**：MyBatis-Plus 的 `MusicServiceImpl` 在查询时拼接 SQL 片段 `ORDER BY RAND()`，以打乱歌曲的顺序返回，为前端“每日发现”提供随机探索的体验。
    *   **结果返回**：接口返回统一格式的泛型 `ApiResponse<List<Music>>` 返回，包裹着音频 (`fileUrl`)、封面 (`coverUrl`) 以及歌词 (`lyricUrl`) 相对路径形成完整音乐实体。

**2. 列表交互与操作控制**

除了基础的列表展示，发现主页还集成了下拉刷新功能与多种用户交互链路。

*   **下拉刷新 (Pull-To-Refresh)**
    *   **手势触发**：页面外层嵌套了 Material 3 规范的 `PullToRefreshBox` 组件。用户下拉触发刷新后，会向 ViewModel 发送带有强制刷新标记的指令 `loadMusicList(refresh = true)`。
    *   **数据同步**：ViewModel 将 `isRefreshing` 设为 `true` 以维持界面的刷新指示器。网络请求成功后，用最新获取的第一页数据直接覆盖替换原有的 `musicList` 集合，随后关闭刷新指示器，确保旧数据被彻底清除。
*   **深层次业务交互 (Interactions)**
    *   **单击播放**：用户点击列表某首歌曲 (`MusicCard.onClick`) 时，该歌曲对象将被回传给根路由控制器，并传递至 `MusicPlayerService` 开始解封装音频流，同时页面路由引导至全屏的 `PlayerScreen` 播放界面。
    *   **长按操作面板**：用户长按单曲 (`onLongClick`)，UI 层将定锚并记录该歌曲的实体，同时在底部唤出操作视窗 `SongOptionsDialog`。用户可在此点击“添加到下一首播放”，将其实时推入系统的播放顺位中；或点击“添加到歌单”，继续唤出 `AddToPlaylistDialog` 列表界面以选定目标，随后触发 `POST /api/playlist/addSong` 请求，实现向服务器发送入库指令。

**3.2.3 搜索页面业务逻辑与数据流 (Search - 条件查询核心)**

**功能描述**：提供双模式（普通关键字检索与 AI 自然语言检索）的条件查询功能，基于协程 Flow 精细化控制请求频率，并整合本地 Room 数据库实现搜索记录的高效回溯（此处主要阐述客户端侧实现）。

**1. 搜索意图与防抖拦截 (UI & Flow Control)**
*   **输入与模式管理**：在 `SearchScreen` 中，用户可经 `TabRow` 切换普通搜索 (`NORMAL`) 与智能搜索 (`SMART`)。键入关键字时，状态同步至 ViewModel 的 `_searchQuery` (StateFlow)。
*   **协程防抖机制**：为避免无效高频查询消耗带宽，利用 Flow 操作符 `debounce(300)` 进行 300 毫秒防抖拦截，辅以 `filter { it.isNotBlank() }` 与 `distinctUntilChanged()`，确保仅向后端发送有效变更数据流，实现无缝的实时查询联想体验。

**2. 双模式查询控制 (Data Flow)**
*   **普通模式推流**：在输入流触发或回车后，调用 `musicRepository.searchMusic(query)` 发起网络请求，检索底层音乐数据资源。结果更新至 `SearchUiState`，UI 层通过 Compose `LazyColumn` 动态展现 `MusicCard` 组件。
*   **AI 智能模式流转**：针对场景描述触发，调用 `recommendationRepository.naturalSearch(query)`。鉴于大模型 (LLM) 推理延时，会展示特制的“AI 正在理解中”加载提示层。检索返回后根据内部的 `matchType` 给精准匹配项 (“DUAL_MATCH”) 添加显眼的标签辅助识别。

**3. 历史搜索本地持久化 (Local Persistence)**
*   **Room 缓存下沉**：执行检索请求前，通过 Repository 将用户行为词组及搜索类别标态下沉至本地 Room 数据库长期保存。
*   **响应式界面映射**：ViewModel 在初始化时，主动 `collect` 底层 `MusicRepository.recentSearches` 这条热流。数据库中任意查询记录的新增、点选重查与删减清出，都能借由协程流自下而上实时传导，刷新 UI 界面的搜索历史面板。

**3.2.4 歌单管理与详情页 (Playlist Management)**

**功能描述**：提供个人歌单的完整生命周期管理（查询、创建、删除）及歌单内部曲目的深度联结控制（添加、移除、批量播放）。模块严格遵循单向数据流（UDF）架构，通过 Hilt 依赖注入及协程 Flow 确保 UI 状态的线程安全与视图响应。

**1. 歌单核心管理逻辑 (MyPlaylistsScreen)**
* **状态拉取与网格展示**：进入页面后，`PlaylistViewModel` 通过 `PlaylistRepository` 发起 `GET /api/playlist/my` 请求以拉取专属歌单数据。协程挂起结束后，原始实体集合将覆写 `PlaylistUiState` 数据流并向 UI 层推流。视图层通过 `collectAsState()` 订阅状态，并依托 `LazyVerticalGrid` 与 Coil 异步图像引擎，动态映射渲染双列歌单网格卡片 (`PlaylistGridItem`)。
* **带校验的表单创建**：点击悬浮按钮唤出创建弹窗 (`CreatePlaylistDialog`)。系统运用工具类 `InputValidator` 实时拦截并反馈输入框状态（涵盖边际长度约束与非法字符校验）。结合原生相册拾取器 (`rememberImagePickerWithCrop`)，若存在配图，将通过请求中包装的 `MultipartBody.Part` 流式打包为表单数据传输；核心入参皆满足安全设定后方使得网络提交按钮解禁，确保了前端数据的高健壮性。
* **长按销毁**：选定特定卡片长按直接激活防误删对话框。下达删除指令后，系统发送请求释放对应 `pid` 关系树资源。ViewModel 在接收到 API 处理终了的反馈后，不单独构建数据减量闭包，而是立即触发全量状态拉取 (`loadPlaylists()`)，保证主界面的持久层态完全同步。

**2. 歌单详情与歌曲联结逻辑 (PlaylistDetailScreen)**
* **详情联查与沉浸视图**：路由导航下钻时通过参入路由参数 `pid` 定位歌单，发起复合查询指令，返回组合业务领域模型 (`PlaylistDetailResponse`)。上层获取到内含的音乐集合状态后渲染层叠视界：于核心展现区域，抽取封面元素应用 Compose 原生 `blur(20.dp)` 滤镜并叠嵌 `Brush.verticalGradient` 渐变蒙版，塑造了高度沉浸式信息展示头部域 (`PlaylistHeader`)。
* **曲目映射改签**：详情内歌单元素组件统一复接为 `MusicCard`。客户端截获元素长按动作并上浮控制面板 (`SongOptionsDialog`) 提供以下深层流转：
  * **移出本歌单**：确认剥离从属关系后，封装实体携带对应 `mid` 和当前 `pid` 推送至 `POST /api/playlist/removeSong` 进行解绑卸载，请求核准后回拨给 ViewModel 专控的 `loadPlaylistDetail()` 函数进行独立本页面范围状态的覆盖。
  * **挂载进其他歌单**：在全局流转播放态下，调用组件 `AddToPlaylistDialog` 唤出其他合法承接的容器列表，点击即完成远程库桥接，借助作用域 `SnackbarHostState` 向宿主呈递即时变更的系统推送通知。
* **批处理接管**：系统头部预留顶层触发端口供全局队列操控（即“全部播放”功能）。点击事件直通并上推详情视图持有的所有数据序列，委托转让给应用前台服务管理器 `PlayerViewModel.replacePlaylist()`。底层随即中断现有焦点顺位，并编排这组全新的引用进行流播媒体焦点倒转覆盖。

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