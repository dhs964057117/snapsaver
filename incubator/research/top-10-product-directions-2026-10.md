# Android 副业工具：10 个方向的证据与优先级

调研截止：2026-10-19。本文承接首轮市场调查，优先级以本文为准。当前没有一个方向完成商业验证；本轮不新增产品工程。

## 结论与排序依据

建议先验证 **轻应用网页工作台、通知规则助手、轮班工时日历**。它们都有用户侧的付费线索，前者还能承接已有浏览器开发经验。PDF 上传准备是第四备选。这个顺序是下一笔验证投入的顺序，不是市场大小、收入或成功概率排名。

排序考虑：具体任务是否反复发生、用户为什么付费、现有免费方案是否足够、能否找到目标人群、个人开发的交付和维护负担，以及已有经验。没有关键词量、CPI、当期下载与收入数据，因此不编制带小数的市场评分。

| 优先级 | 产品方向与首个用户任务 | 用户侧付费证据 | 对我们最关键的限制 |
|---|---|---|---|
| 1 | 轻应用网页工作台：平板/手机集中使用多个网站与身份 | 近期自述购买、旧购买持续使用；官方买断功能 | Hermit、Native Alpha 已覆盖核心功能；切换理由未证实 |
| 2 | 通知规则助手：同一应用内保留重要消息、过滤推广 | 付费应用 $3.99；多处购买自述与实际规则案例 | 厂商后台限制、授权信任、系统和成熟竞品替代 |
| 3 | 轮班与工时日历：重复班表、跨夜班、加班及收入估算 | 近期职业社区付费意愿；Android 评论认可买断 | 排班与工时功能成熟，地区规则和获客渠道待确认 |
| 4 | 扫描到上传合格 PDF：合并、排序、体积与清晰度检查 | 明确买断意向，另有扫描工具购买自述 | 免费替代很强，目标体积也已有直接竞品 |
| 5 | 文件夹自动备份：指定目录单向备份至自有 NAS/WebDAV | 有买断自述；官方付费版本；持续使用案例 | 数据可靠性与售后成本高，免费版本来就很强 |
| 6 | 本地有声书/长音频播放器：便捷导入、可靠续播 | 成熟买断产品，用户自述购买与多年使用 | 免费 Voice 覆盖广，单纯简洁/离线不足以切换 |
| 7 | 视频交付压缩：按大小限制输出、批量处理和比较 | 大量累计分发、付费供给；近期价格异议 | 尚缺近期独立成交证据；免费工具已做预估和比较 |
| 8 | 专注应用/网站限制：固定时段减少刷屏 | Android 评论有年订阅购买自述 | 免费 ScreenZen、成熟买断竞品；权限与维护负担 |
| 9 | 网页离线收藏阅读：跨应用保存、全文查找与导出 | 官方订阅，折叠屏社区有付费用户自述 | 跨端期待高；抓取维护、同步和免费替代 |
| 10 | 本地录音文件转文字：长录音、时间戳与字幕导出 | 类别有新品热度和商业价格，目标细分成交证据弱 | 设备性能、准确率、耗电及大量免费/买断替代 |

“用户侧付费证据”包含未经交易凭证核验的自述，不等于我们核实了订单。仅有标价的类别不列为已有客户成交。

## 1. 轻应用网页工作台

**服务谁、解决什么：**经常在 Android 平板或手机上操作多个网站、工作和私人账号的人。先验证“一组常用网站能否稳定完成工作”，不把所有浏览器用户视为潜在买家。

**证据：**Hermit 的 Play 页显示 1M+ 累计下载；官方说明容器是一次购买的高级功能。[H1][H2] 8 月发起的讨论中，9 月有用户自述因平板网页体验而购买；另一近期主题中有旧买家自述仍每天使用。[H3][N4] 这比“有人想要浏览器”更接近具体购买理由，但没有核验付款。

**反证：**Native Alpha 已提供独立网页窗口、逐站设置和容器，其 GitHub 构建也覆盖部分原付费功能。[H4] Hermit 自己已经有多窗口、桌面模式和备份。多账号、免广告、离线隐私均不能直接当作独特优势。旧评论里的登录问题未经当前版本复现，不计为现存缺口。

**值得测试的产品形态：**面向平板的常用网站工作台，突出首次配置、网站组合和任务连续性。这里的可用性优势是待验证假设。先用同一组实际网站比较 Hermit、Native Alpha 与现有浏览器：登录、上传、下载、跳转和恢复是否都能完成。

**收费和渠道假设：**基础工作台免费，进阶工作空间买断；从平板/轻应用用户的具体任务寻找需求。相关社区是调查对象，不代表已取得推广许可或流量。

**为何第 1：**公开购买理由和现有浏览器经验同时存在，验证成本相对可控。若同任务对比没有明显改善，立即下调；代码复用本身不能证明市场机会。

## 2. 通知规则助手

**任务：**用户仍需接收某应用的工作消息或设备状态，但不想接收该应用的推广与重复提醒。重点是应用内的内容规则，而不是只做开关通知。

**证据：**BuzzKill 当前 Play 页显示 $3.99 购买、100K+ 累计下载。[N1] 7 月原始讨论有过滤家电推广、加强水箱状态提醒的具体使用案例。[N2] 2 月原帖自述购买后处理大量工作群通知；9 月讨论也出现购买者。[N3][N4] 公开付费下载档位不可乘当前标价估算收入，历史折扣、退款、地区和家庭共享等均未知。

**反证：**同一 9 月主题也有用户买后找不到用途。[N4] Android 已内置通知设置、历史和部分设备的 notification cooldown。[N5] BuzzKill 本身已经强调易用规则与隐私，没有证据表明再做一套模板就一定更好。

**值得测试的形态：**以“保留什么/过滤什么”为入口，用用户已收到的样例预览规则将如何处理，再确认启用。先研究学习与配置障碍是否真实存在。默认本地处理，不把所有通知上传到服务器。

**收费和投入：**试用后买断；先测试少量规则、跨品牌后台恢复及误过滤恢复。通知涉及信任，错误地隐藏重要消息可能直接导致弃用。首版没有必要实现自动点击或复杂自动化。

**为何第 2：**有明确商业供给和具体购买用途；相对网页工作台，技术与已有项目的重合较少，后台可靠性也需要更多实测。

## 3. 轮班与工时日历

**任务：**个人班表重复填入、跨午夜展示、临时加班、多份工作及工资粗估。先选择一类轮班人群，而不是承包医院或公司的排班管理。

**证据：**10 月 13 日护理社区求推荐排班应用，跟帖有人明确赞成买断 Pro，也有人提到用收入估算决定额外班次。[S1] Supershift Android 页显示 1M+ 累计下载，其 8 月评论认可买断；7 月护士讨论也能看到个人规划班次的任务。[S2][S3] 社区中部分人可能使用 iOS，不能把那里的所有付费线索都当成 Android 成交。

**反证：**Google/Apple 日历已满足部分护士；Supershift 已提供重复周期、收入、加班、日历与 PDF 导出。[S2][S3] 近期新进入者 ShiftGrid 也已有离线、周期、小组件和工时功能。[S4] 其评论请求的部分功能后来已实现，不能继续当空白。

**值得测试的形态：**一个地区、一类轮班制度的“班表与实际工时核对”。用真实跨夜班、休息、补班和不同工资周期验算，让用户自己配置费率。工资只作估算，不能在未核验地区规则时承诺精确工资或税额。

**收费和渠道：**基础排班免费，复杂周期/导出买断；可定位护理、安保、工厂轮班社区。尚未取得任何社区客户，不能把明确职业人群等同于低获客成本。

**为何第 3：**付费用途具体、反复发生、可找到职业群体；但领域知识和当前竞品覆盖要求先证明切换理由。7 月评论要求多工作管理，9 月竞品已更新多工作支持，因此不把该评论当作最新缺口。

## 4. 扫描到上传合格 PDF

**任务：**把已有图片或纸件处理成能提交的 PDF：页序正确、大小满足限制、文字仍清晰。扫描和 PDF 处理属于同一交付链，不拆成两个品类凑数。

**证据：**微软官方确认 Lens 已于 2026 年停止新扫描，并推荐 OneDrive；官方说明 OneDrive 不能把扫描件保存到本地。[D1] 8 月有 Android 用户明确寻找离线转换/合并并愿买断。[D2] 另一扫描求助帖出现 TurboScan 购买自述，TurboScan 官方也提供买断结构。[D3][D7]

**反证：**扫描求助者最后选择免费 FairScan，说明愿意付费不等于一定付款。[D3][D6] PaperKnife 提供离线 PDF 工具；PDF Ready 已宣传目标体积及按文档导出购买。[D4][D5] OneDrive “只剩单页”的个人说法在原帖被其他用户反驳，本研究不采用为事实。

**值得测试的形态：**一个明确提交场景的文件检查助手，先拿匿名真实文件和大小/格式要求对比成功率。不能预先保证任意文件压到指定 KB 仍不失真；无效的大小承诺会破坏交付。

**收费与排名：**试用后批量/预设买断，或测量低频用户是否接受按次；现有媒体经验有帮助。但 Lens 退出距今已有数月，不能当作刚出现、尚未被满足的迁移红利。免费供给和低频使用让它低于前三。

## 5. 指定目录自动备份至 NAS / WebDAV

**任务：**不仅自动备份相册，也备份用户指定的文档目录到自己的存储。首版如果进入，只做一种传输目标的单向、保留源文件备份。

**证据：**FolderSync Play 页显示 1M+ 累计下载，官方有付费 Pro 和去广告升级。[F1][F2] 对比讨论含用户自述买断，即便免费版本已够用；8 月 NAS 家庭用户也描述持续自动备份 Android。[F3][F4] F3 是较早发起、含后续评论的主题，不把相对时间不明确的留言包装成最近成交。

**反证：**FolderSync 免费版覆盖很多功能，Pro 差异主要是无广告与 webhook/自动化。[F2] Syncthing-Fork 为另一类自有设备同步提供开源替代，但它并非 WebDAV 的完全同类替代。[F5]

**待测假设：**配置更容易、失败原因更清楚、换机恢复可验证，是否足以让 NAS 新用户换用新产品。竞品已经支持相同协议，不以增加协议数量作为首版卖点。

**收费与风险：**高级备份计划买断；用户自备存储，我们不承担云盘容量。网络与凭据、系统后台、文件冲突、失败重试和恢复正确性带来较高测试/售后成本。因此虽有付款线索，仍排第 5。

## 6. 本地有声书 / 长音频播放器

**任务：**用自己的无 DRM 书籍或课程音频，稳定导入、续播、睡眠定时和定位章节；不销售或抓取未经授权内容。

**证据：**Smart AudioBook Player Play 页显示 5M+ 累计下载，提供 30 天完整功能试用和一次付费；7 月用户讨论有购买与多年使用的自述。[A1][A2]

**反证：**Voice 已提供本地文件、章节、书签、睡眠定时、倍速、续播及 Android Auto。[A3] 另一新播放器作者寻求反馈时，用户直接追问它与已有工具的区别。[A4] 无注册、离线、无广告本来就是现有供给；Libby 等封闭内容也不能简单导入第三方播放器。

**待测形态：**重点研究用户自己的课程/有声书导入与恢复流程，先验证文件夹、M4B 章节、蓝牙续播、长时间后台的体验。避免在未发现任务缺口时泛做音乐播放器。

**收费与排名：**免费试用后功能买断；可接触本地书库与课程音频用户。付费模式有证据且无持续模型成本，但老产品口碑强、免费替代广，切换成本没有证据，列第 6。

## 7. 按交付限制压缩视频

**任务：**为消息、邮件或平台提交制作较小且可播放的视频，处理队列、预估大小、比较画质。图片尺寸调整是相邻功能，不另计一个品类。

**证据：**一款 Video Compressor & Converter 显示 10M+ 累计下载并提供内购；7 月评论抱怨收费频率并表达更愿接受年付或固定价。[V1] 另一 7 月原始求助描述剪短后导出文件反而变大的实际经历。[V2] 价格偏好与安装档位不能证明近期付费人数。

**反证：**免费开源 Minimo 已有端侧压缩、输出预估和画质对比。[V3] 这些不能作为我们独有功能；“无损压缩任何视频”也不能成为承诺。

**待测形态：**明确目标大小、失败时给出可行选择，批量保存并验证播放。先比较真实设备上的处理时间、发热、输出兼容性和最终上传成功率。

**收费与排名：**批量与常用交付预设买断；适合内容交付用户。它与现有下载/媒体经验接近，但最近的独立付费证据弱于上面的成熟买断工具，免费竞争强，排第 7。

## 8. 专注应用 / 网站限制

**证据：**AppBlock Play 页显示 10M+ 累计下载；8 月评论自述购买全年订阅，说明至少存在实际支付报告。[B1] 但该用户也抱怨严格模式容易绕过。厂商在另一回复中确认也提供买断，不能说“现有产品都是订阅”。

**反证：**ScreenZen 官网明确免费、接受捐赠并支持 Android。[B2] 另有小开发者 7 月自述获客停留在口碑和零散评论，这是未核验厂商自述，只用于提醒发行难点，不能证明整个行业都难获客。[B4]

**待测形态：**围绕一个固定场景，例如就寝前固定时间限制，验证配置与持续使用。更好看的番茄钟不足以构成立项理由。

**收费与风险：**进阶计划买断；若使用 AccessibilityService，Google Play 有声明、用途、显著告知和同意要求。[B3] 不设计成用户无法撤销授权/卸载的普通消费工具。此类限制和跨品牌稳定性直接影响交付，故排名较后。

## 9. 网页离线收藏与阅读

**证据：**Instapaper 官方 Premium 当前标价 $5.99/月或 $59.99/年，收费功能包括全文检索和永久存档。[R1] 9 月 Galaxy Fold 社区有人请求适合展开屏幕的阅读收藏布局，跟帖有 Instapaper 付费用户自述。[R2] 8 月还有拒绝订阅、寻找文章保存与批注方案的请求，但主要是 Apple 用户，不能等同于 Android 的付费规模。[R3]

**反证：**Instapaper 免费版可保存与跨端同步；Raindrop 在原帖被推荐改善布局；Wallabag 提供自托管方案。[R1][R2][R4] 折叠屏布局是小样本需求，不能据此认定存在大市场。

**待测形态：**本地保存、可导出的 Android 阅读资料库，研究真正反复阅读的人，而非只收藏不打开的人。正文抓取、登录网页、站点变化与跨端需求会持续增加维护。

**排名：**可复用部分浏览器经验，但期待往往跨手机、桌面和阅读器，单端低预算方案未必足够。先列第 9，不因 Pocket 过去退出就推断仍有无人满足的用户。

## 10. 本地录音文件转文字 / 字幕

**证据：**Product Hunt 2026 年 9 月榜列出语音输入产品 Voiskey，证明该形态在新品社区受关注。[T1] Wispr Flow Pro 官方月付 $15/用户，证明商业供给存在。[T2] 10 月 Android 求助涉及识别、长录音速度和导出；中文 V2EX 6 月也讨论跨软件语音整理，但较旧且不是同一任务。[T3][T5]

**证据边界：**语音输入、会议记录和文件转录相邻但不同，不能把桌面跨应用语音输入的订阅价直接当成 Android 离线字幕工具的成交证明。本轮没有核实这个目标细分的独立交易。

**反证：**9 月 Scribr 作者已宣传 Android 全离线转录、Whisper/Parakeet 和导出；这是直接供给，不是客户验证。[T4] Pixel 用户还可能直接使用 Recorder，不能声称所有 Android 都没有免费方案。[T3]

**待测形态：**已有录音文件的本地转录、时间戳、SRT/TXT 导出。先测数种设备和语言的速度、内存、耗电与错误率；不先做所有应用都能用的输入法。

**收费与排名：**若纯端侧可试用后买断；云服务若未来需要则先核算单位成本。本轮的新产品热度最明显，但目标任务付款证据不足、性能门槛高，因此第 10 是观察位，不因 AI 标签提高投入。

## 接下来的验证与停止条件

1. 先对前三名各制作一张任务与收费说明、一个可点击流程，整理相同任务在直接竞品中的步骤。网页公开研究和原型可以先完成，不开始三套完整工程。
2. 验证“原方案如何做、为什么不够、用户是否愿换”。必须让目标用户展示真实任务或文件，不能只收集“看起来不错”。尚未招募、发帖或向第三方发消息。
3. 只有一个方向进入可用测试版：建议要求至少找到 5 位符合目标的实际试用者，其中至少 3 位能说明当前替代方案不足，并愿在下一次真实任务中使用。数字是控制投入的自定门槛，不是统计结论。
4. 完成真实使用再测付款；记录安装来源、任务完成、再次使用、购买/退款和支持成本。3–5 笔非亲友真实订单可作为继续投入的早期信号，不能据此宣称产品市场匹配。
5. 经适当修复和约 20 位合适用户的真实试用仍无人付款，或始终找不到可重复获客来源，暂停该候选。不能靠不断加功能掩盖这个问题。

本次最优先的问题是：哪一个具体用户任务，我们能比已有产品做得明显更好，并能再次找到愿意付钱的人。用户来源与付款都尚待验证。

## 来源台账

官方页面与仓库于 2026-10-19 访问；其展示内容可能受地区、缓存和平台影响。论坛日期以正文/搜索展示的绝对日期为准，相对时间不强行换算。页面没有标注的价格、安装量和日期不推测。以下是链接数量，不是独立受访者数量。

| 编号 | 原始来源 | 证据性质与边界 |
|---|---|---|
| H1 | [Hermit Google Play](https://play.google.com/store/apps/details?id=com.chimbori.hermitcrab) | 官方功能、累计安装；不等于月新增 |
| H2 | [Hermit Sandbox](https://hermit.chimbori.com/features/sandbox) | 官方买断与容器说明；不采纳“唯一”宣传 |
| H3 | [年度发现讨论](https://www.reddit.com/r/androidapps/comments/1w1kopp/what_is_your_personal_android_app_find_of_the_year/) | 2026-08-29 主题，9 月平板用户购买自述；厂商下载/获客成本自述未采用 |
| H4 | [Native Alpha](https://github.com/cylonid/NativeAlphaForAndroid) | 官方项目的功能覆盖及可下载替代 |
| N1 | [BuzzKill Google Play](https://play.google.com/store/apps/details?id=com.samruston.buzzkill) | 本次页面 $3.99、100K+；官网仍显示更旧档位，不混用 |
| N2 | [解决未意识到的问题](https://www.reddit.com/r/androidapps/comments/1v6ep43/which_app_solved_a_problem_you_didnt_realize_you/) | 2026-07-25 原始使用案例；不代表随机样本 |
| N3 | [最近购买的应用](https://www.reddit.com/r/androidapps/comments/1qweu1k/apps_that_i_purchased_recently_few_of_them_was/) | 2026-02-05 较旧购买自述及工作群任务 |
| N4 | [较少被谈论的付费应用](https://www.reddit.com/r/androidapps/comments/1wrsafh/what_are_some_android_apps_you_paid_that_people/) | 2026-09-27；Hermit、BuzzKill 自述；同时有买而不用的反例 |
| N5 | [Android 通知控制](https://support.google.com/android/answer/9079661?hl=en) | 官方系统替代，实际功能受设备版本影响 |
| S1 | [护士 Roster app 求助](https://www.reddit.com/r/NursingAU/comments/1x4s74p/roster_app/) | 2026-10-13，职业任务与买断付费意向；平台混合 |
| S2 | [Supershift Google Play](https://play.google.com/store/apps/details?id=app.supershift&hl=en) | Android 累计安装、近期评论、功能与更新 |
| S3 | [不想使用 Nursegrid 的日历](https://www.reddit.com/r/nursing/comments/1v7t79s/calendar_thats_not_nursegrid/) | 2026-07-27，真实任务及免费日历反例 |
| S4 | [ShiftGrid 展示与反馈](https://www.reddit.com/r/droidappshowcase/comments/1vrm6yp/shiftgrid_shift_work_schedule/) | 2026-08-18，作者推广；有反馈，不是销量 |
| D1 | [微软 Lens 停用说明](https://support.microsoft.com/en-us/lens/retirement-of-microsoft-lens) | 官方停用时间与推荐替代；不是实时需求增速 |
| D2 | [离线转换与 PDF 合并请求](https://www.reddit.com/r/androidapps/comments/1vqtw25/need_an_offline_file_converter_pdf_merger_for/) | 2026-08-17，买断意向，同时接受 FOSS |
| D3 | [目前哪些扫描应用好用](https://www.reddit.com/r/androidapps/comments/1vt6iq7/what_are_the_best_scanning_apps_these_days/) | 2026-08-20，求助者最终选免费；跟帖有购买自述 |
| D4 | [PaperKnife](https://github.com/potatameister/PaperKnife) | 官方开源替代，不能把 stars 视为客户 |
| D5 | [PDF Ready 作者推广](https://www.reddit.com/r/androidapps/comments/1tg63do/self_promotion_megathread/) | 2026-05-19 主题内推广，目标体积已有供给，无营收验证 |
| D6 | [FairScan](https://github.com/pynicolas/FairScan) | 官方免费替代及功能 |
| D7 | [TurboScan Google Play](https://play.google.com/store/apps/details?id=com.piksoft.turboscan.free) | 官方买断结构及 1M+ 累计安装 |
| F1 | [FolderSync Google Play](https://play.google.com/store/apps/details?id=dk.tacit.android.foldersync.lite) | 官方功能与累计安装 |
| F2 | [FolderSync 版本区别](https://foldersync.io/docs/help/) | 付费与免费边界，不证明买家数量 |
| F3 | [FolderSync 与 Autosync 对比](https://www.reddit.com/r/androidapps/comments/1ru3h5p/foldersync_vs_autosync_questions/) | 较旧主题含后续买断自述，不给未核实的绝对成交日 |
| F4 | [自有存储家庭备份讨论](https://www.reddit.com/r/Tech_Philippines/comments/1vdzpia/iphoneipad_users_anong_app_gamit_nyo_to_backup/) | 2026-08-03，主题问 iOS，但作者说明其 Android 备份流程 |
| F5 | [Syncthing-Fork](https://github.com/researchxxl/syncthing-android) | 开源设备同步替代；不是全部云盘协议替代 |
| A1 | [Smart AudioBook Player Google Play](https://play.google.com/store/apps/details?id=ak.alizandro.smartaudiobookplayer) | 官方试用/买断、5M+ 累计安装 |
| A2 | [买过多年仍使用的应用](https://www.reddit.com/r/androidapps/comments/1v6d6uj/what_android_app_you_bought_long_time_ago_and/) | 2026-07-25，用户购买/长用自述；旧购价不是现价 |
| A3 | [Voice](https://github.com/PaulWoitaschek/Voice) | 开源播放器，主要功能已覆盖 |
| A4 | [简单播放器有没有需求](https://www.reddit.com/r/SideProject/comments/1r3k6gy/building_a_simple_offline_audiobook_player_for/) | 2026-02-13 较旧开发者求反馈；用户质疑差异化 |
| V1 | [Video Compressor & Converter Google Play](https://play.google.com/store/apps/details?id=com.videoconverter.videocompressor) | 10M+ 累计安装，2026-07-24 价格异议；未证明成交 |
| V2 | [视频导出变大后的求助](https://www.reddit.com/r/androidapps/comments/1va5b46/can_anyone_recommend_the_best_video_compression/) | 2026-07-29，具体原始任务 |
| V3 | [Minimo](https://github.com/minimo-pro/minimo_video) | 官方免费端侧供给及输出预估/比较 |
| B1 | [AppBlock Google Play](https://play.google.com/store/apps/details?id=cz.mobilesoft.appblock) | 10M+，2026-08-28 订阅购买自述，厂商确认也有买断 |
| B2 | [ScreenZen 官网](https://screenzen.co/) | 免费/捐赠替代，厂商自报活跃数字未用于市场计算 |
| B3 | [Google Play AccessibilityService 规则](https://support.google.com/googleplay/android-developer/answer/16558241?hl=en) | 官方能力与发布约束，提交时仍须复核 |
| B4 | [FocusComet 的获客困境](https://www.reddit.com/r/AppStoreOptimization/comments/1vbo9tb/android_struggling_to_get_past_wordofmouth_for_a/) | 2026-07-31，小开发者自述，不能外推行业 |
| R1 | [Instapaper Premium](https://www.instapaper.com/premium) | 官方价格、免费与收费边界，无付费人数 |
| R2 | [折叠屏稍后读请求](https://www.reddit.com/r/GalaxyFold/comments/1w94588/anyone_have_a_good_read_it_later_app_with/) | 2026-09-06，Android 特定需求，跟帖有订阅使用自述 |
| R3 | [文章保存与批注买断请求](https://www.reddit.com/r/productivity/comments/1vymt1e/free_or_one_time_cost_app_for_saving_articles_and/) | 2026-08-26，主要 Apple 平台，跨平台参考 |
| R4 | [Wallabag](https://wallabag.org/) | 官方自托管替代；托管服务另有成本 |
| T1 | [Product Hunt 2026 年 9 月榜](https://www.producthunt.com/leaderboard/monthly/2026/9) | Voiskey 等新品关注，不能替代成交/Android 分发 |
| T2 | [Wispr Flow 价格](https://wisprflow.ai/pricing) | $15/用户/月的公开报价；不是目标细分收入 |
| T3 | [10 月 Android 转录求助](https://www.reddit.com/r/androidapps/comments/1x6hqrz/whats_a_good_app_for_speechtotext_transcription/) | 2026-10-15，任务与替代建议，无付款核验 |
| T4 | [Scribr 作者发布](https://www.reddit.com/r/SideProject/comments/1wskin4/i_built_an_android_app_for_fully_offline_audio/) | 2026-09-28，端侧转录直接供给，自荐不计客户需求 |
| T5 | [V2EX 语音输入讨论](https://www.v2ex.com/t/1217603) | 2026-06-03 较旧中文场景；跨平台付费意向 |

## 数据不足与本轮未入选

这是定向桌面研究，搜索会偏向主动求助和讨论付费的人，不是随机用户调查。没有取得可信的 Google Trends 数值、Google Play 关键词搜索量、当月净新增、留存、广告单价、CPI 或竞品收入；没有购买并实际测试所有竞品，没有核验论坛订单，也没有联系第三方。部分页面在加地区参数后无法读取，已用不带参数的官方页核查，不能据此承诺各国同价。

维修照片报告没有进入这次前十：Asof 已提供高度接近的方案，我们也缺少直接客户渠道。通用工具箱没有作为额外品类：合并大量已免费的功能并不能增加购买证据。本轮按用户请求聚焦新工具，没有进行游戏市场比较，因此也不从此榜推出游戏无法盈利。
