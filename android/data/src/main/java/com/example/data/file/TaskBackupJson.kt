package com.example.data.file

import com.example.domain.exception.InvalidBackupFileException
import com.example.domain.model.BackupTask
import com.example.domain.model.RepeatOption
import com.google.gson.GsonBuilder
import com.google.gson.JsonParseException
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// 백업 파일(JSON) 형식. 날짜·시각은 ISO 문자열로 담는다.
// 형식을 바꾸면 version을 올리고, 이전 버전 파일도 읽을 수 있게 유지한다.
private data class TaskBackupFile(
    val app: String?,
    val version: Int?,
    val exportedAt: String?,
    val tasks: List<BackupTaskJson>?
)

private data class BackupTaskJson(
    val title: String?,
    val startDate: String?,
    val endTime: String?,
    val isImportant: Boolean?,
    val notificationMinutes: Int?,
    val repeatType: String?,
    val repeatEndDate: String?,
    val repeatDaysOfWeek: List<String>?,
    val repeatDaysOfMonth: List<Int>?,
    val excludeHoliday: Boolean?,
    val isCompleted: Boolean?,
    val completedAt: String?
)

private const val BackupAppId = "todo-with-spirits"
private const val BackupVersion = 1

private val gson = GsonBuilder().setPrettyPrinting().create()

internal object TaskBackupJson {
    fun encode(tasks: List<BackupTask>, exportedAt: LocalDateTime = LocalDateTime.now()): String = gson.toJson(
        TaskBackupFile(
            app = BackupAppId,
            version = BackupVersion,
            exportedAt = exportedAt.toString(),
            tasks = tasks.map { it.toJson() }
        )
    )

    fun decode(json: String): List<BackupTask> {
        val file = try {
            gson.fromJson(json, TaskBackupFile::class.java)
        } catch (e: JsonParseException) {
            throw InvalidBackupFileException("백업 파일을 읽을 수 없어요")
        }
        if (file?.app != BackupAppId || file.tasks == null) throw InvalidBackupFileException("백업 파일이 아니에요")
        if ((file.version ?: 0) > BackupVersion) throw InvalidBackupFileException("앱을 업데이트한 뒤 다시 시도해 주세요")

        return try {
            file.tasks.map { it.toDomain() }
        } catch (e: RuntimeException) {
            throw InvalidBackupFileException("백업 파일이 손상되었어요")
        }
    }
}

private fun BackupTask.toJson(): BackupTaskJson = BackupTaskJson(
    title = title,
    startDate = startDate.toString(),
    endTime = endTime?.toString(),
    isImportant = isImportant,
    notificationMinutes = notificationMinutes,
    repeatType = repeatType.name,
    repeatEndDate = repeatEndDate?.toString(),
    repeatDaysOfWeek = repeatDaysOfWeek.map { it.name },
    repeatDaysOfMonth = repeatDaysOfMonth,
    excludeHoliday = excludeHoliday,
    isCompleted = isCompleted,
    completedAt = completedAt?.toString()
)

private fun BackupTaskJson.toDomain(): BackupTask = BackupTask(
    title = requireNotNull(title?.takeIf { it.isNotBlank() }),
    startDate = LocalDate.parse(requireNotNull(startDate)),
    endTime = endTime?.let { LocalTime.parse(it) },
    isImportant = isImportant ?: false,
    notificationMinutes = notificationMinutes,
    repeatType = repeatType?.let { RepeatOption.valueOf(it) } ?: RepeatOption.NONE,
    repeatEndDate = repeatEndDate?.let { LocalDate.parse(it) },
    repeatDaysOfWeek = repeatDaysOfWeek.orEmpty().map { DayOfWeek.valueOf(it) },
    repeatDaysOfMonth = repeatDaysOfMonth.orEmpty(),
    excludeHoliday = excludeHoliday ?: false,
    isCompleted = isCompleted ?: false,
    completedAt = completedAt?.let { LocalDateTime.parse(it) }
)
