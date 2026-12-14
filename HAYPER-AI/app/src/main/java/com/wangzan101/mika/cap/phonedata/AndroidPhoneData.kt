package com.wangzan101.mika.cap.phonedata

import android.content.Context
import com.wangzan101.mika.core.cap.phonedata.PhoneDataPort
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject

/**
 * 手机数据工具的 App 侧实现。每类数据先检查权限;不会通过 Shell/助手替用户自动授予。
 * 缺少权限时拒绝访问并返回 permission_missing。具备权限后再走 Android 标准接口。
 */
class AndroidPhoneData(
    context: Context,
    runner: () -> com.wangzan101.mika.core.device.shell.ShellCommandRunner?,
    helper: () -> com.wangzan101.mika.shell.IMikaShell?,
) : PhoneDataPort {
    private val app = context.applicationContext
    private val shell = ShellBroker(app, runner, helper)
    private val comms = CommsData(app, shell)
    private val calendar = CalendarData(app)
    private val health = HealthData(app)
    private val device = DeviceData(app, shell)
    private val notices = NotificationData(app, shell)
    private val audio = SystemAudioData(app, shell)

    private fun accessFor(kind: String, args: JsonObject, writing: Boolean): Access = when (kind) {
        "sms", "sms_code", "sms_thread" -> Access.SmsRead
        "sms_send" -> Access.SmsSend
        "sms_insert", "sms_mark_read", "sms_delete" -> Access.SmsWrite
        "call_log" -> Access.CallLogRead
        "call_log_delete" -> Access.CallLogWrite
        "contacts", "contact" -> Access.ContactsRead
        "contact_save", "contact_delete" -> Access.ContactsWrite
        "calendar" -> Access.CalendarRead
        "calendar_save", "calendar_delete" -> Access.CalendarWrite
        "media" -> Access.MediaAll
        "location" -> Access.Location
        "app_usage", "app_storage" -> Access.Usage
        "apps" -> Access.Apps
        "device_status" -> Access.Phone
        "system_setting" -> if (!writing) Access.SettingsRead else if ((args.s("type") ?: "system") == "system") Access.SettingsSystemWrite else Access.SettingsSecureWrite
        else -> Access.None
    }

    private fun healthPermission(kind: String, args: JsonObject, writing: Boolean): List<String>? {
        if (!kind.startsWith("health")) return null
        val raw = if (writing) args.obj("fields").s("type") ?: args.s("target") else args.s("type") ?: "steps"
        val type = when (raw) {
            "steps" -> "STEPS"
            "heart_rate" -> "HEART_RATE"
            "sleep" -> "SLEEP"
            "distance" -> "DISTANCE"
            "calories", "active_calories" -> "ACTIVE_CALORIES_BURNED"
            "total_calories" -> "TOTAL_CALORIES_BURNED"
            "weight" -> "WEIGHT"
            "exercise" -> "EXERCISE"
            else -> return emptyList()
        }
        if (writing && type !in setOf("STEPS", "DISTANCE", "ACTIVE_CALORIES_BURNED", "WEIGHT")) return emptyList()
        return listOf("android.permission.health.${if (writing) "WRITE" else "READ"}_$type")
    }

    private fun requiredMediaAccess(args: JsonObject): Access = when (args.s("type")) {
        "image" -> Access.MediaImages
        "video" -> Access.MediaVideo
        "audio" -> Access.MediaAudio
        "file" -> Access.MediaFiles
        else -> Access.MediaAll
    }

    private suspend fun run(kind: String, args: JsonObject = JsonObject(emptyMap()), writing: Boolean = false, block: suspend () -> JsonObject): JsonObject = withContext(Dispatchers.IO) {
        val healthPermissions = healthPermission(kind, args, writing)
        val access = if (kind == "media") requiredMediaAccess(args) else accessFor(kind, args, writing)
        val granted = when {
            healthPermissions != null -> healthPermissions.isNotEmpty() && shell.ensurePermissions(healthPermissions)
            access == Access.Location || access == Access.MediaImages -> shell.ensureAnyPermission(shell.permissionsOf(access))
            access == Access.Usage -> shell.hasUsageAccess() && shell.ensure(access)
            access == Access.MediaFiles -> shell.hasAllFilesAccess()
            access == Access.SettingsSystemWrite -> shell.hasWriteSettingsAccess()
            // Privileged helper availability is not proof of per-operation user consent.
            // Until an explicit, revocable grant is verified at execution time, fail closed
            // and require Android to report the corresponding permission as granted.
            else -> shell.ensure(access)
        }
        if (!granted) {
            return@withContext failResult(
                "permission_missing",
                "This data category is not enabled in Android permissions. Enable only the specific access you need in system settings.",
            )
        }
        ensureActive()
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            failResult("permission_missing", e.message ?: "Android denied access to this data category.")
        }
    }

    override suspend fun read(kind: String, args: JsonObject): JsonObject = run(kind, args) {
        when (kind) {
            "sms" -> comms.sms(args)
            "sms_code" -> comms.smsCode(args)
            "sms_thread" -> comms.thread(args)
            "call_log" -> comms.calls(args)
            "contacts" -> comms.contacts(args)
            "contact" -> comms.contact(args)
            "calendar" -> calendar.search(args)
            "health" -> health.read(args)
            "media" -> device.media(args)
            "clipboard" -> device.clipboard()
            "device_status" -> device.status()
            "location" -> device.location()
            "app_usage" -> device.usage(args)
            "app_storage" -> device.storage(args)
            "apps" -> device.apps(args)
            "system_setting" -> device.settingRead(args)
            "notifications" -> notices.read(args)
            "system_audio" -> audio.record(args)
            else -> failResult("bad_kind", "Unknown kind $kind.")
        }
    }

    override suspend fun write(kind: String, args: JsonObject): JsonObject = run(kind, args, writing = true) {
        when (kind) {
            "sms_insert" -> comms.smsInsert(args)
            "sms_mark_read" -> comms.smsMarkRead(args)
            "sms_delete" -> comms.smsDelete(args)
            "call_log_delete" -> comms.callDelete(args)
            "contact_save" -> comms.contactSave(args)
            "contact_delete" -> comms.contactDelete(args)
            "calendar_save" -> calendar.save(args)
            "calendar_delete" -> calendar.delete(args)
            "health_write" -> health.write(args)
            "clipboard" -> device.clipboardWrite(args)
            "system_setting" -> device.settingWrite(args)
            "toggle" -> device.toggle(args)
            "app" -> device.app(args)
            "screen" -> device.screen(args)
            else -> failResult("bad_kind", "Unknown kind $kind.")
        }
    }

    override suspend fun sendSms(to: String, text: String, sim: String?): JsonObject = run("sms_send") { comms.send(to, text, sim) }

    /** 相册里一项的 uri 和显示名,与读媒体同一项权限;找不到抛异常。 */
    suspend fun mediaSource(id: String): Pair<android.net.Uri, String> = withContext(Dispatchers.IO) {
        check(shell.ensureAnyPermission(shell.permissionsOf(Access.MediaImages) + shell.permissionsOf(Access.MediaVideo) + shell.permissionsOf(Access.MediaAudio))) { "Media access is not enabled in Android permissions." }
        device.mediaSource(id) ?: throw IllegalArgumentException("No media item $id; use an id from phone_data_read kind=media.")
    }

    /** 设置页显示:每组是否已有全部权限。 */
    fun status(): Map<String, Boolean> = Access.entries.filter { it != Access.None }.associate { a ->
        a.name to when (a) {
            Access.Location, Access.MediaImages -> shell.permissionsOf(a).any(shell::has)
            Access.Usage -> shell.hasUsageAccess() && shell.permissionsOf(a).all(shell::has)
            Access.MediaFiles -> shell.hasAllFilesAccess()
            // Report Android grants only. A connected helper may execute a privileged operation,
            // but its presence is not itself an OS permission grant and must never be shown as one.
            Access.SmsWrite, Access.SettingsSecureWrite -> shell.permissionsOf(a).all(shell::has)
            Access.SettingsSystemWrite -> shell.hasWriteSettingsAccess()
            else -> shell.permissionsOf(a).all(shell::has)
        }
    }
}
