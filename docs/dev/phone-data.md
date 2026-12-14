# 手机数据直读直写（phonedata）

模型不用打开 App，直接读写安卓自己的数据：短信、通话记录、联系人、日历、健康（Health Connect）、照片/文件、通知栏、剪贴板、设备状态、位置、使用时长、已装 App、系统设置；还能改开关、管 App、发短信。

## 工具

| 工具 | 风险 | 做什么 |
|---|---|---|
| `phone_data_read` | 只读 | `kind` 选一类：sms、sms_code、sms_thread、call_log、contacts、contact、calendar、health、media、clipboard、device_status、location、app_usage、app_storage、apps、system_setting、notifications、system_audio |
| `phone_data_write` | 写 | sms_insert / sms_mark_read / sms_delete、call_log_delete、contact_save / contact_delete、calendar_save / calendar_delete、health_write、clipboard、system_setting、toggle（wifi、bluetooth、mobile_data、airplane、location、nfc、dnd、auto_rotate）、app（force_stop、clear_data、disable、enable、uninstall、grant、revoke）、screen |
| `sms_send` | 写 | 用 SmsManager 发短信，会等系统的发送回执，最多等 30 秒 |

- 删除、卸载、清数据、发短信的审批档位是 Irreversible，其它写操作的档位是 Change。只有卸载、清数据先问用户；发短信、删一条短信／通话记录／联系人／日程直接做（群聊里起的任务、MCP、子任务不做 Irreversible 的）。
- 写操作的结果都带回读字段：`before` / `after` / `expected`、`changed`、`verified`，以及 `state_change_unconfirmed`，模型据此判断到底改成了没有。
- 短信验证码：登录等要验证码时，模型点了 App 的「获取验证码」后读 `kind=sms_code`：先看最近 2 分钟收到的，没有就每秒看一次，最多等 `seconds` 秒（默认 60），返回最新一条带验证码短信里的码、发件人和原文，`query` 可以只看某个 App 或服务名的短信；模型自己把码填进去。认码规则在 `VerificationCode`（验证码、校验码、动态码、code、OTP 这类字旁边的 4–8 位数字）。验证码不打码，所有安卓手机通用，不用任何设置；原来那套要先登记 App、控件 ID 的「短信验证码登录」已退役。
- `from`、`to` 只写日期时按手机时区算：`from` 从当天 0 点起，`to` 到当天结束（`parseTimeEnd`）。`from`、`to` 写同一天，读到的就是这一整天。带时间的值和时间戳照原样（没写时区的仍按手机时区）。

## 通知与系统声音

- `kind=notifications` 读通知栏里现有的通知。通知访问连着时从监听服务读，与主动能力开没开无关；没连上时，由内置助手跑 `dumpsys notification --noredact` 去读。
- `kind=system_audio` 录手机正在放的声音，`seconds` 为 1–600 秒。内置助手以 shell 身份向 media_projection 服务要一个投屏（不弹框），用 AudioPlaybackCapture 录，扬声器照常出声；拿不到投屏时退回 REMOTE_SUBMIX，录音期间扬声器可能没声。安卓 14 的荣耀真机上 shell 没有 MANAGE_MEDIA_PROJECTION，走的就是 REMOTE_SUBMIX。
  - 录好的 WAV 存在「音乐/Mika」里，模型用 copy_device_file 拷进工作区，再交给 audio_transcribe 转写。
  - 声明了不许被录（allowAudioPlaybackCapture=false）的 App，它的声音录不到。

## 权限与隐私：默认拒绝，按需开启

- 清单声明权限不等于用户已授权。短信、通话记录、联系人、日历、媒体、位置、应用列表、使用情况、系统设置和 Health Connect 都可能包含敏感数据。
- `ShellBroker.ensure` 现在只检查 Android 当前是否已授予所需权限；它不会调用 `pm grant`、`appops set`，也不会让内置助手代用户补权限。
- 连接内置助手不会自动授予任何手机数据权限；旧的 `PhoneDataAutoGrant` 自动授权监听器已移除。
- 每次数据访问前都会重新检查当前权限。只要该类别所需权限有一项缺失，就停止访问并返回 `permission_missing`；不会在失败后偷偷重新授权或重试敏感读取。
- 已安装应用列表仍会检查结果是否只包含 Mika 自己；这种结果不被误报为成功读取。
- 用户必须在 Android 系统设置或 Health Connect 的对应页面中，按实际需要自行开启权限。撤销权限后，后续访问应立即失败关闭。
- Settings 中的「手机数据」说明不再把「助手已连接」描述成数据授权。逐类别的同意管理界面和更细粒度权限映射仍是后续工作，不能把当前实现描述成已经具备完整的类别级同意流程。
- 需要 Shell 执行的设备操作仍可能要求助手连接；这不代表助手因此获得读取短信、联系人、通话记录等数据的权限。原有工具仍按各自的权限和能力执行。

## 代码

- core：`core/cap/phonedata/PhoneData.kt`，包含工具、PhoneDataPort 和能力说明；提示词在 `prompts/{tools,entries,capabilities}/phone*`。
- app：`cap/phonedata/`，其中 AndroidPhoneData 负责分发，ShellBroker 负责检查系统已授予的权限，CommsData、CalendarData、HealthData、DeviceData、NotificationData 各管一类数据。
- 健康数据走安卓 14 自带的 Health Connect，不加依赖。权限说明页用 `.HealthPermissionsRationale` 这个 activity-alias。厂商把数据只留在自家 App 里时结果为空，模型改去开那个 App。
