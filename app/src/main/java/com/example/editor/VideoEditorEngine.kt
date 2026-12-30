package com.example.editor

import com.example.data.VideoProjectEntity
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Representasi segmen klip nyata di Timeline NLE (Non-Linear Editor).
 * Setiap operasi Split, Trim, Duplicate, Speed, dan Delete memodifikasi daftar klip ini secara nyata.
 */
data class TimelineClip(
    val id: String = UUID.randomUUID().toString().take(8),
    val label: String,
    val sourceStartMs: Long,
    val sourceEndMs: Long,
    val speed: Float = 1.0f,
    val volume: Float = 1.0f,
    val isMuted: Boolean = false,
    val transitionIn: String = "None",
    val sourceUri: String = "",
    val maxSourceDurationMs: Long = 0L
) {
    val sourceDurationMs: Long
        get() = (sourceEndMs - sourceStartMs).coerceAtLeast(300L)

    val effectiveDurationMs: Long
        get() = (sourceDurationMs / speed.coerceIn(0.25f, 4.0f)).toLong().coerceAtLeast(250L)

    fun resolvedMaxDurationMs(fallbackMs: Long): Long {
        return maxOf(maxSourceDurationMs, sourceEndMs, fallbackMs).coerceAtLeast(500L)
    }
}

data class TextOverlayItem(
    val id: String = UUID.randomUUID().toString().take(8),
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val posXFraction: Float = 0f,
    val posYFraction: Float = 0.30f,
    val style: String = "Klasik"
)

data class ActiveClipPosition(
    val clipIndex: Int,
    val clip: TimelineClip,
    val timelineStartMs: Long,
    val timelineEndMs: Long,
    val sourcePositionMs: Long
)

data class EditorSnapshot(
    val project: VideoProjectEntity,
    val clips: List<TimelineClip>,
    val textOverlays: List<TextOverlayItem> = emptyList()
)

object TimelineEngine {

    private const val MIN_CLIP_DURATION_MS = 500L

    fun loadClips(project: VideoProjectEntity): List<TimelineClip> {
        val fallbackUri = project.videoUri.orEmpty()
        val totalMs = (project.durationSec.coerceAtLeast(1) * 1000L)
        if (project.timelineClipsJson.isNotBlank()) {
            val parsed = deserializeClips(project.timelineClipsJson, fallbackUri, totalMs)
            if (parsed.isNotEmpty()) return parsed
        }
        val endMs = if (project.trimEndMs in (MIN_CLIP_DURATION_MS..totalMs)) project.trimEndMs else totalMs
        val startMs = project.trimStartMs.coerceIn(0L, (endMs - MIN_CLIP_DURATION_MS).coerceAtLeast(0L))
        val baseLabel = project.videoFileName?.substringBeforeLast(".")?.take(18)?.ifBlank { "Klip Utama" } ?: "Klip Utama"
        return listOf(
            TimelineClip(
                id = "clip_main",
                label = baseLabel,
                sourceStartMs = startMs,
                sourceEndMs = endMs,
                speed = parseSpeedMultiplier(project.speedRamping),
                volume = project.masterVolume,
                isMuted = project.isAudioMuted,
                transitionIn = "None",
                sourceUri = fallbackUri,
                maxSourceDurationMs = totalMs
            )
        )
    }

    fun resetClipsForNewVideo(
        fileName: String?,
        durationSec: Int,
        sourceUri: String = ""
    ): List<TimelineClip> {
        val totalMs = durationSec.coerceAtLeast(1) * 1000L
        val baseLabel = fileName?.substringBeforeLast(".")?.take(18)?.ifBlank { "Klip 1" } ?: "Klip 1"
        return listOf(
            TimelineClip(
                id = UUID.randomUUID().toString().take(8),
                label = baseLabel,
                sourceStartMs = 0L,
                sourceEndMs = totalMs,
                speed = 1.0f,
                volume = 1.0f,
                isMuted = false,
                sourceUri = sourceUri,
                maxSourceDurationMs = totalMs
            )
        )
    }

    fun appendVideoClip(
        existingClips: List<TimelineClip>,
        fileName: String?,
        durationSec: Int,
        sourceUri: String
    ): List<TimelineClip> {
        val totalMs = durationSec.coerceAtLeast(1) * 1000L
        val label = fileName?.substringBeforeLast(".")?.take(18)?.ifBlank { "Klip ${existingClips.size + 1}" }
            ?: "Klip ${existingClips.size + 1}"
        val newClip = TimelineClip(
            id = UUID.randomUUID().toString().take(8),
            label = label,
            sourceStartMs = 0L,
            sourceEndMs = totalMs,
            speed = 1.0f,
            volume = 1.0f,
            isMuted = false,
            transitionIn = "Cut",
            sourceUri = sourceUri,
            maxSourceDurationMs = totalMs
        )
        return existingClips + newClip
    }

    fun serializeClips(clips: List<TimelineClip>): String {
        val arr = JSONArray()
        clips.forEach { clip ->
            arr.put(JSONObject().apply {
                put("id", clip.id)
                put("label", clip.label)
                put("sourceStartMs", clip.sourceStartMs)
                put("sourceEndMs", clip.sourceEndMs)
                put("speed", clip.speed.toDouble())
                put("volume", clip.volume.toDouble())
                put("isMuted", clip.isMuted)
                put("transitionIn", clip.transitionIn)
                put("sourceUri", clip.sourceUri)
                put("maxSourceDurationMs", clip.maxSourceDurationMs)
            })
        }
        return arr.toString()
    }

    fun deserializeClips(
        json: String,
        fallbackUri: String = "",
        fallbackMaxMs: Long = 10_000L
    ): List<TimelineClip> {
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val endMs = obj.optLong("sourceEndMs", 10_000L).coerceAtLeast(500L)
                    val maxMs = obj.optLong("maxSourceDurationMs", 0L).let {
                        if (it > 0L) it else maxOf(endMs, fallbackMaxMs)
                    }
                    add(
                        TimelineClip(
                            id = obj.optString("id", "clip_$i"),
                            label = obj.optString("label", "Klip ${i + 1}"),
                            sourceStartMs = obj.optLong("sourceStartMs", 0L),
                            sourceEndMs = endMs,
                            speed = obj.optDouble("speed", 1.0).toFloat().coerceIn(0.25f, 4.0f),
                            volume = obj.optDouble("volume", 1.0).toFloat().coerceIn(0f, 1.5f),
                            isMuted = obj.optBoolean("isMuted", false),
                            transitionIn = obj.optString("transitionIn", "None"),
                            sourceUri = obj.optString("sourceUri", "").ifBlank { fallbackUri },
                            maxSourceDurationMs = maxMs
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun totalDurationMs(clips: List<TimelineClip>): Long {
        return clips.sumOf { it.effectiveDurationMs }.coerceAtLeast(1000L)
    }

    fun findActiveClipAt(clips: List<TimelineClip>, timelineMs: Long): ActiveClipPosition? {
        if (clips.isEmpty()) return null
        val clampedMs = timelineMs.coerceIn(0L, totalDurationMs(clips))
        var cursor = 0L
        clips.forEachIndexed { index, clip ->
            val clipEnd = cursor + clip.effectiveDurationMs
            if (clampedMs <= clipEnd || index == clips.lastIndex) {
                val offsetInClip = (clampedMs - cursor).coerceIn(0L, clip.effectiveDurationMs)
                val sourcePos = (clip.sourceStartMs + (offsetInClip * clip.speed)).toLong()
                    .coerceIn(clip.sourceStartMs, clip.sourceEndMs)
                return ActiveClipPosition(
                    clipIndex = index,
                    clip = clip,
                    timelineStartMs = cursor,
                    timelineEndMs = clipEnd,
                    sourcePositionMs = sourcePos
                )
            }
            cursor = clipEnd
        }
        return null
    }

    fun clipStartOnTimelineMs(clips: List<TimelineClip>, clipId: String): Long {
        var cursor = 0L
        for (clip in clips) {
            if (clip.id == clipId) return cursor
            cursor += clip.effectiveDurationMs
        }
        return 0L
    }

    /**
     * Memotong klip tepat pada posisi playhead seperti aplikasi NLE profesional (CapCut / Premiere).
     */
    fun splitAtPlayhead(clips: List<TimelineClip>, playheadMs: Long): List<TimelineClip>? {
        val active = findActiveClipAt(clips, playheadMs) ?: return null
        val clip = active.clip
        val splitSourceMs = active.sourcePositionMs
        if (splitSourceMs - clip.sourceStartMs < MIN_CLIP_DURATION_MS ||
            clip.sourceEndMs - splitSourceMs < MIN_CLIP_DURATION_MS
        ) {
            return null
        }

        val left = clip.copy(
            id = UUID.randomUUID().toString().take(8),
            label = "${clip.label.substringBefore(" (")} (1)",
            sourceEndMs = splitSourceMs
        )
        val right = clip.copy(
            id = UUID.randomUUID().toString().take(8),
            label = "${clip.label.substringBefore(" (")} (2)",
            sourceStartMs = splitSourceMs,
            transitionIn = "Cut"
        )
        return clips.toMutableList().apply {
            removeAt(active.clipIndex)
            add(active.clipIndex, left)
            add(active.clipIndex + 1, right)
        }
    }

    /**
     * Memotong satu klip di beberapa titik waktu sumber sekaligus berdasarkan deteksi adegan AI.
     * @param cutPoints Daftar pasangan (sourceTimeMs, optionalLabel) untuk segmen baru yang dimulai di titik tersebut.
     */
    fun splitClipAtSourceTimestamps(
        clips: List<TimelineClip>,
        clipId: String,
        cutPoints: List<Pair<Long, String?>>
    ): List<TimelineClip>? {
        val index = clips.indexOfFirst { it.id == clipId }
        if (index < 0 || cutPoints.isEmpty()) return null
        val target = clips[index]

        val validCuts = cutPoints
            .sortedBy { it.first }
            .fold(mutableListOf<Pair<Long, String?>>()) { acc, item ->
                val prevMs = acc.lastOrNull()?.first ?: target.sourceStartMs
                val t = item.first
                if (t - prevMs >= MIN_CLIP_DURATION_MS &&
                    target.sourceEndMs - t >= MIN_CLIP_DURATION_MS
                ) {
                    acc.add(item)
                }
                acc
            }

        if (validCuts.isEmpty()) return null

        val baseName = target.label.substringBefore(" (").take(14).ifBlank { "Adegan" }
        val segments = mutableListOf<TimelineClip>()
        var cursorStart = target.sourceStartMs
        var currentLabel: String? = null

        validCuts.forEachIndexed { i, (cutMs, nextLabel) ->
            val segLabel = currentLabel?.take(18)?.ifBlank { null } ?: "$baseName (${i + 1})"
            segments.add(
                target.copy(
                    id = UUID.randomUUID().toString().take(8),
                    label = segLabel,
                    sourceStartMs = cursorStart,
                    sourceEndMs = cutMs,
                    transitionIn = if (i == 0) target.transitionIn else "Cut"
                )
            )
            cursorStart = cutMs
            currentLabel = nextLabel
        }

        val tailLabel = currentLabel?.take(18)?.ifBlank { null } ?: "$baseName (${segments.size + 1})"
        segments.add(
            target.copy(
                id = UUID.randomUUID().toString().take(8),
                label = tailLabel,
                sourceStartMs = cursorStart,
                sourceEndMs = target.sourceEndMs,
                transitionIn = "Cut"
            )
        )

        return clips.toMutableList().apply {
            removeAt(index)
            addAll(index, segments)
        }
    }

    fun trimClip(
        clips: List<TimelineClip>,
        clipId: String,
        newStartMs: Long,
        newEndMs: Long,
        maxSourceDurationMs: Long
    ): List<TimelineClip> {
        val maxMs = maxSourceDurationMs.coerceAtLeast(MIN_CLIP_DURATION_MS)
        return clips.map { clip ->
            if (clip.id == clipId) {
                val safeStart = newStartMs.coerceIn(0L, (maxMs - MIN_CLIP_DURATION_MS).coerceAtLeast(0L))
                val safeEnd = newEndMs.coerceIn(safeStart + MIN_CLIP_DURATION_MS, maxMs)
                clip.copy(sourceStartMs = safeStart, sourceEndMs = safeEnd)
            } else {
                clip
            }
        }
    }

    fun duplicateClip(clips: List<TimelineClip>, clipId: String): List<TimelineClip> {
        val index = clips.indexOfFirst { it.id == clipId }
        if (index < 0) return clips
        val source = clips[index]
        val copy = source.copy(
            id = UUID.randomUUID().toString().take(8),
            label = "${source.label.take(14)} Copy"
        )
        return clips.toMutableList().apply {
            add(index + 1, copy)
        }
    }

    fun deleteClip(clips: List<TimelineClip>, clipId: String): List<TimelineClip> {
        if (clips.size <= 1) return clips
        return clips.filterNot { it.id == clipId }
    }

    fun moveClip(clips: List<TimelineClip>, clipId: String, delta: Int): List<TimelineClip> {
        val idx = clips.indexOfFirst { it.id == clipId }
        val target = idx + delta
        if (idx < 0 || target !in clips.indices) return clips
        return clips.toMutableList().apply {
            val item = removeAt(idx)
            add(target, item)
        }
    }

    fun updateClip(clips: List<TimelineClip>, clipId: String, transform: (TimelineClip) -> TimelineClip): List<TimelineClip> {
        return clips.map { if (it.id == clipId) transform(it) else it }
    }

    fun parseSpeedMultiplier(speedLabel: String): Float = when {
        "0.25" in speedLabel -> 0.25f
        "0.5" in speedLabel -> 0.5f
        "0.75" in speedLabel -> 0.75f
        "1.25" in speedLabel -> 1.25f
        "1.5" in speedLabel -> 1.5f
        "2x" in speedLabel || "2.0" in speedLabel -> 2.0f
        else -> 1.0f
    }

    fun syncProjectFromClips(project: VideoProjectEntity, clips: List<TimelineClip>): VideoProjectEntity {
        val totalSec = (totalDurationMs(clips) / 1000L).toInt().coerceAtLeast(1)
        val firstStart = clips.firstOrNull()?.sourceStartMs ?: 0L
        val lastEnd = clips.lastOrNull()?.sourceEndMs ?: (totalSec * 1000L)
        return project.copy(
            videoUri = clips.firstOrNull()?.sourceUri?.takeIf { it.isNotBlank() } ?: project.videoUri,
            durationSec = totalSec,
            timelineClipsJson = serializeClips(clips),
            trimStartMs = firstStart,
            trimEndMs = lastEnd,
            clipsSummary = "${clips.size} Klip · ${totalSec}s",
            updatedAt = System.currentTimeMillis()
        )
    }
}

object TextOverlayEngine {
    private const val MIN_TEXT_DURATION_MS = 500L

    fun loadOverlays(project: VideoProjectEntity, totalTimelineMs: Long): List<TextOverlayItem> {
        if (project.textOverlaysJson.isNotBlank()) {
            val trimmed = project.textOverlaysJson.trim()
            if (trimmed.startsWith("[")) {
                return deserializeOverlays(trimmed, totalTimelineMs)
            }
            val parsed = deserializeOverlays(trimmed, totalTimelineMs)
            if (parsed.isNotEmpty()) return parsed
        }
        val initialText = project.animatedCaptionText.ifBlank { "Teks Video" }
        val style = when {
            "Cyberpunk" in project.captionAnimationStyle -> "Cyberpunk"
            "Berita" in project.captionAnimationStyle -> "Berita"
            else -> "Klasik"
        }
        return listOf(
            TextOverlayItem(
                id = "txt_1",
                text = initialText,
                startMs = 0L,
                endMs = totalTimelineMs.coerceAtLeast(1000L),
                posXFraction = (project.keyframePositionX / 150f).coerceIn(-0.40f, 0.40f),
                posYFraction = (0.30f + project.keyframePositionY / 150f).coerceIn(-0.40f, 0.40f),
                style = style
            )
        )
    }

    fun serializeOverlays(overlays: List<TextOverlayItem>): String {
        val arr = JSONArray()
        overlays.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("text", item.text)
                put("startMs", item.startMs)
                put("endMs", item.endMs)
                put("posXFraction", item.posXFraction.toDouble())
                put("posYFraction", item.posYFraction.toDouble())
                put("style", item.style)
            })
        }
        return arr.toString()
    }

    fun deserializeOverlays(json: String, totalTimelineMs: Long): List<TextOverlayItem> {
        return try {
            val arr = JSONArray(json)
            val maxMs = totalTimelineMs.coerceAtLeast(1000L)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val start = obj.optLong("startMs", 0L).coerceIn(0L, (maxMs - MIN_TEXT_DURATION_MS).coerceAtLeast(0L))
                    val end = obj.optLong("endMs", maxMs).coerceIn(start + MIN_TEXT_DURATION_MS, maxMs.coerceAtLeast(start + MIN_TEXT_DURATION_MS))
                    add(
                        TextOverlayItem(
                            id = obj.optString("id", "txt_$i"),
                            text = obj.optString("text", "Teks ${i + 1}"),
                            startMs = start,
                            endMs = end,
                            posXFraction = obj.optDouble("posXFraction", 0.0).toFloat().coerceIn(-0.42f, 0.42f),
                            posYFraction = obj.optDouble("posYFraction", 0.30).toFloat().coerceIn(-0.42f, 0.42f),
                            style = obj.optString("style", "Klasik")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun activeOverlaysAt(overlays: List<TextOverlayItem>, playheadMs: Long): List<TextOverlayItem> {
        return overlays.filter { playheadMs in it.startMs..it.endMs }
    }

    fun createOverlayAt(playheadMs: Long, totalTimelineMs: Long): TextOverlayItem {
        val maxMs = totalTimelineMs.coerceAtLeast(1000L)
        val start = playheadMs.coerceIn(0L, (maxMs - MIN_TEXT_DURATION_MS).coerceAtLeast(0L))
        val end = (start + 4000L).coerceAtMost(maxMs).coerceAtLeast(start + MIN_TEXT_DURATION_MS)
        return TextOverlayItem(
            id = UUID.randomUUID().toString().take(8),
            text = "Teks Baru",
            startMs = start,
            endMs = end,
            posXFraction = 0f,
            posYFraction = 0.25f,
            style = "Klasik"
        )
    }

    fun syncProject(project: VideoProjectEntity, overlays: List<TextOverlayItem>): VideoProjectEntity {
        return project.copy(
            textOverlaysJson = serializeOverlays(overlays),
            animatedCaptionText = overlays.firstOrNull()?.text ?: project.animatedCaptionText,
            updatedAt = System.currentTimeMillis()
        )
    }
}

class EditorHistoryManager(private val maxHistory: Int = 30) {
    private val undoStack = ArrayDeque<EditorSnapshot>()
    private val redoStack = ArrayDeque<EditorSnapshot>()

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun recordBeforeMutation(current: EditorSnapshot) {
        if (undoStack.lastOrNull() != current) {
            undoStack.addLast(current)
            if (undoStack.size > maxHistory) undoStack.removeFirst()
            redoStack.clear()
        }
    }

    fun undo(current: EditorSnapshot): EditorSnapshot? {
        if (undoStack.isEmpty()) return null
        val previous = undoStack.removeLast()
        redoStack.addLast(current)
        return previous
    }

    fun redo(current: EditorSnapshot): EditorSnapshot? {
        if (redoStack.isEmpty()) return null
        val next = redoStack.removeLast()
        undoStack.addLast(current)
        return next
    }
}

fun formatTimecode(ms: Long): String {
    val safeMs = ms.coerceAtLeast(0L)
    val totalSec = safeMs / 1000L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    val tenths = (safeMs % 1000L) / 100L
    return String.format("%02d:%02d.%d", mins, secs, tenths)
}
