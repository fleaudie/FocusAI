package com.fleaudie.focusai.data.local

import com.fleaudie.focusai.core.model.*
import com.fleaudie.focusai.domain.usecase.PlannerEngine
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

internal data class Record(val kind: String, val key: String, val json: String)

internal object WorkspaceCodec {
    private fun obj(vararg fields: Pair<String, Any?>): JSONObject = JSONObject().apply {
        fields.forEach { (key, value) -> put(key, value ?: JSONObject.NULL) }
    }
    private fun JSONObject.nullable(key: String): String? = if (isNull(key)) null else getString(key)
    private fun JSONObject.intOrNull(key: String): Int? = if (isNull(key)) null else getInt(key)
    private fun JSONObject.longOrNull(key: String): Long? = if (isNull(key)) null else getLong(key)
    private fun JSONObject.date(key: String): LocalDate = LocalDate.parse(getString(key))
    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }
    private fun row(kind: String, key: String, json: JSONObject) = Record(kind, key, json.toString())

    fun encode(w: Workspace): List<Record> = buildList {
        val p = w.profile
        add(row("profile", "profile", obj("name" to p.name, "intent" to p.intent, "from" to p.fromMinute,
            "until" to p.untilMinute, "focus" to p.focusMinutes, "goal" to p.dailyGoalMinutes,
            "onboarded" to p.onboarded, "reminders" to p.reminders, "theme" to p.theme.name)))
        w.tasks.forEach { t ->
            add(row("task", t.id, obj("id" to t.id, "title" to t.title, "notes" to t.notes,
                "category" to t.category, "tags" to t.tags, "priority" to t.priority.name,
                "date" to t.date.toString(), "minutes" to t.minutes, "completed" to t.completed,
                "completedOn" to t.completedOn?.toString(), "goalId" to t.goalId, "repeat" to t.repeat.name,
                "reminder" to t.reminderMinute, "subtasks" to JSONArray(t.subtasks.map {
                    obj("id" to it.id, "title" to it.title, "done" to it.done)
                }))))
        }
        w.habits.forEach { h ->
            add(row("habit", h.id, obj("id" to h.id, "title" to h.title, "description" to h.description,
                "days" to JSONArray(h.days.sorted()), "target" to h.target, "started" to h.started.toString(),
                "reminder" to h.reminderMinute)))
        }
        w.logs.forEach { l -> add(row("log", "${l.habitId}:${l.date}", obj("habitId" to l.habitId, "date" to l.date.toString(), "count" to l.count))) }
        w.goals.forEach { g -> add(row("goal", g.id, obj("id" to g.id, "title" to g.title, "description" to g.description, "due" to g.due.toString()))) }
        w.blocks.forEach { b -> add(row("block", b.id, obj("id" to b.id, "taskId" to b.taskId, "date" to b.date.toString(), "start" to b.start, "duration" to b.duration))) }
        w.sessions.forEach { f -> add(row("session", f.id, obj("id" to f.id, "taskId" to f.taskId, "date" to f.date.toString(), "seconds" to f.seconds))) }
        w.timer?.let { t -> add(row("timer", "timer", obj("id" to t.id, "mode" to t.mode.name, "taskId" to t.taskId,
            "total" to t.totalSeconds, "remaining" to t.remainingSeconds, "endsAt" to t.endsAt))) }
    }

    fun decode(records: List<Record>): Workspace {
        fun rows(kind: String) = records.filter { it.kind == kind }.map { JSONObject(it.json) }
        val profile = rows("profile").singleOrNull()?.let { p ->
            Profile(p.getString("name"), p.getString("intent"), p.getInt("from"), p.getInt("until"),
                p.getInt("focus"), p.getInt("goal"), p.getBoolean("onboarded"), p.getBoolean("reminders"), ThemeMode.valueOf(p.getString("theme")))
        } ?: Profile()
        val tasks = rows("task").map { t ->
            Task(t.getString("id"), t.getString("title"), t.getString("notes"), t.getString("category"),
                t.getString("tags"), Priority.valueOf(t.getString("priority")), t.date("date"), t.getInt("minutes"),
                t.getBoolean("completed"), t.nullable("completedOn")?.let(LocalDate::parse),
                t.getJSONArray("subtasks").objects().map { Subtask(it.getString("id"), it.getString("title"), it.getBoolean("done")) },
                t.nullable("goalId"), Repeat.valueOf(t.getString("repeat")), t.intOrNull("reminder"))
        }
        val habits = rows("habit").map { h ->
            val days = h.getJSONArray("days")
            Habit(h.getString("id"), h.getString("title"), h.getString("description"),
                (0 until days.length()).map { days.getInt(it) }.toSet(), h.getInt("target"), h.date("started"), h.intOrNull("reminder"))
        }
        val logs = rows("log").map { HabitLog(it.getString("habitId"), it.date("date"), it.getInt("count")) }
        val goals = rows("goal").map { Goal(it.getString("id"), it.getString("title"), it.getString("description"), it.date("due")) }
        val blocks = rows("block").map { PlanBlock(it.getString("id"), it.getString("taskId"), it.date("date"), it.getInt("start"), it.getInt("duration")) }
        val sessions = rows("session").map { FocusSession(it.getString("id"), it.nullable("taskId"), it.date("date"), it.getLong("seconds")) }
        val timer = rows("timer").singleOrNull()?.let { ActiveTimer(it.getString("id"), SessionMode.valueOf(it.getString("mode")),
            it.nullable("taskId"), it.getLong("total"), it.getLong("remaining"), it.longOrNull("endsAt")) }
        return Workspace(profile, tasks, habits, logs, goals, blocks, sessions, timer)
    }

    fun validate(w: Workspace) {
        fun validId(s: String) = s.isNotBlank() && s.length <= 128
        fun validTitle(s: String) = s.isNotBlank() && s.length <= 200
        fun validReminder(value: Int?) = value == null || value in 0..1439
        fun validDate(value: LocalDate) = value.year in 2000..2100
        require(w.profile.name.length <= 100 && w.profile.intent.length <= 300)
        require(w.profile.fromMinute in 0..1439 && w.profile.untilMinute in 1..1440 && w.profile.fromMinute < w.profile.untilMinute)
        require(w.profile.focusMinutes in 1..180 && w.profile.dailyGoalMinutes in 1..720)
        require(w.tasks.size <= 5000 && w.habits.size <= 500 && w.goals.size <= 500 && w.logs.size <= 100000 && w.blocks.size <= 20000 && w.sessions.size <= 100000)
        val taskIds = w.tasks.map(Task::id).toSet()
        val goalIds = w.goals.map(Goal::id).toSet()
        val habitIds = w.habits.map(Habit::id).toSet()
        require((taskIds + goalIds + habitIds).all(::validId))
        require(taskIds.size == w.tasks.size && goalIds.size == w.goals.size && habitIds.size == w.habits.size)
        require(w.tasks.all { validTitle(it.title) && it.notes.length <= 4000 && it.category.length <= 80 && it.tags.length <= 200 &&
            it.minutes in 1..720 && validDate(it.date) && (it.completedOn?.let(::validDate) ?: true) &&
            (it.goalId?.let { id -> id in goalIds } ?: true) && validReminder(it.reminderMinute) &&
            it.subtasks.size <= 100 && it.subtasks.all { sub -> validId(sub.id) && validTitle(sub.title) } &&
            it.subtasks.map(Subtask::id).distinct().size == it.subtasks.size })
        require(w.habits.all { validTitle(it.title) && it.description.length <= 1000 && it.target in 1..100 && it.days.isNotEmpty() && it.days.all { d -> d in 1..7 } &&
            validDate(it.started) && validReminder(it.reminderMinute) })
        require(w.goals.all { validTitle(it.title) && it.description.length <= 2000 && validDate(it.due) })
        require(w.logs.all { it.habitId in habitIds && it.count in 0..100 && validDate(it.date) })
        require(w.logs.map { it.habitId to it.date }.distinct().size == w.logs.size)
        require(w.blocks.all { validId(it.id) && validDate(it.date) } && PlannerEngine.validBlocks(w.blocks, w))
        require(w.sessions.all { validId(it.id) && (it.taskId?.let(::validId) ?: true) && it.seconds in 1..10800 && validDate(it.date) })
        require(w.timer?.let { it.totalSeconds in 60..10800 && it.remainingSeconds in 0..it.totalSeconds && validId(it.id) &&
            (it.taskId?.let { id -> id in taskIds } ?: true) } ?: true)
        val keys = encode(w).map { it.kind to it.key }
        require(keys.distinct().size == keys.size)
    }

    fun backup(w: Workspace): String = obj("schemaVersion" to 1, "records" to JSONArray(encode(w.copy(timer = null)).map {
        obj("kind" to it.kind, "key" to it.key, "json" to JSONObject(it.json))
    })).toString(2).also { raw ->
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_BACKUP_BYTES) { "Backup is too large." }
    }

    fun parseBackup(raw: String): Workspace {
        require(raw.length <= MAX_BACKUP_BYTES && raw.toByteArray(Charsets.UTF_8).size <= MAX_BACKUP_BYTES) { "Backup is too large." }
        val root = JSONObject(raw)
        require(root.opt("schemaVersion") == 1) { "Unsupported backup version." }
        val rows = root.getJSONArray("records").objects().map { Record(it.getString("kind"), it.getString("key"), it.getJSONObject("json").toString()) }
        require(rows.all { it.kind in setOf("profile", "task", "habit", "log", "goal", "block", "session") })
        require(rows.map { it.kind to it.key }.distinct().size == rows.size && rows.count { it.kind == "profile" } == 1)
        val workspace = decode(rows)
        validate(workspace)
        require(encode(workspace).map { it.kind to it.key }.toSet() == rows.map { it.kind to it.key }.toSet())
        return workspace
    }
}
