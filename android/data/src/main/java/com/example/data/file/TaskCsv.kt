package com.example.data.file

import com.example.domain.model.AlarmOption
import com.example.domain.model.BackupTask
import com.example.domain.model.RepeatOption
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// 데이터 내보내기 파일(CSV). 엑셀이 한글을 깨뜨리지 않도록 UTF-8 BOM을 붙인다.
internal object TaskCsv {
    private val header = listOf(
        "제목", "날짜", "시간", "중요", "알림", "반복", "반복 요일", "반복 날짜", "반복 종료일", "공휴일 제외", "완료", "완료 일시"
    )
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun encode(tasks: List<BackupTask>): String = buildString {
        append('﻿')
        appendRow(header)
        tasks.forEach { appendRow(it.toRow()) }
    }

    private fun BackupTask.toRow(): List<String> {
        val isRepeating = repeatType != RepeatOption.NONE
        return listOf(
            title,
            startDate.toString(),
            endTime?.format(timeFormatter) ?: "하루 종일",
            isImportant.toYesNo(),
            AlarmOption.fromMinutes(notificationMinutes).displayName,
            repeatType.displayName,
            repeatDaysOfWeek.sorted().joinToString(" ") { it.getDisplayName(TextStyle.SHORT, Locale.KOREAN) },
            repeatDaysOfMonth.sorted().joinToString(" ") { "${it}일" },
            repeatEndDate?.toString().orEmpty(),
            if (isRepeating) excludeHoliday.toYesNo() else "",
            // 반복 일정은 회차마다 완료 여부가 달라 비워 둔다.
            if (isRepeating) "" else isCompleted.toYesNo(),
            completedAt?.format(dateTimeFormatter).orEmpty()
        )
    }

    private fun StringBuilder.appendRow(cells: List<String>) {
        append(cells.joinToString(",") { it.escape() })
        append("\r\n")
    }

    // 쉼표·따옴표·줄바꿈이 들어간 칸은 따옴표로 감싸고 안의 따옴표는 두 번 쓴다. (RFC 4180)
    private fun String.escape(): String =
        if (any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"${replace("\"", "\"\"")}\"" else this

    private fun Boolean.toYesNo(): String = if (this) "O" else "X"
}
