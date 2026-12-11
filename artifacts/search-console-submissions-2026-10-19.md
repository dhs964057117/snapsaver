# Google Search Console 提交记录

日期：2026-10-19（America/New_York）

站点：<https://snapsaver.suanss.com/>。Search Console 属性：`sc-domain:suanss.com`。

## 站点地图

已重新提交 <https://snapsaver.suanss.com/sitemap.xml>，界面确认“已成功提交站点地图”。随后站点地图表格显示：

- 提交日期：2026-10-19。
- 上次读取日期：2026-10-19。
- 状态：成功。
- 已发现的网页：32。

![站点地图读取成功并发现 32 页](gsc-sitemap-32-pages.png)

## 优先抓取请求

以下四页均通过“测试实际网址”，显示“网址可编入 Google 索引”；随后点击“请求编入索引”，均收到“已请求编入索引”与“已将网址添加到优先抓取队列中”的确认。

| 页面 | URL | 结果 |
| --- | --- | --- |
| 英文首页 | <https://snapsaver.suanss.com/> | 已加入优先抓取队列 |
| 简中首页 | <https://snapsaver.suanss.com/zh-CN/> | 已加入优先抓取队列 |
| 英文下载指南 | <https://snapsaver.suanss.com/guides/download-videos/> | 已加入优先抓取队列 |
| 简中下载指南 | <https://snapsaver.suanss.com/zh-CN/guides/download-videos/> | 已加入优先抓取队列 |

英文指南首次实际网址测试遇到 Google 临时错误，重试后通过；两个指南均检测到 1 项有效的路径（Breadcrumb）内容。

其他页面已包含在成功处理的 sitemap 中，本次未逐一重复发送手动索引请求。

## 请求凭证

- [英文首页](gsc-home-index-requested.png)
- [简中首页](gsc-zh-home-index-requested.png)
- [英文下载指南](gsc-en-guide-index-requested.png)
- [简中下载指南](gsc-zh-guide-index-requested.png)

请求成功代表 Google 接受重新抓取请求，不代表页面已收录。后续结果应以 Search Console 的网页索引报告和 URL 检查为准。
