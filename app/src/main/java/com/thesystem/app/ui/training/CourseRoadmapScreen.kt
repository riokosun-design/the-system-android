package com.thesystem.app.ui.training

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.thesystem.app.core.theme.*
import com.thesystem.app.core.ui.*
import com.thesystem.app.data.model.CourseDto
import com.thesystem.app.data.model.CourseQuestDto
import com.thesystem.app.data.model.UserCourseDto
import com.thesystem.app.data.repo.TrainingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * v1.0.1 §3 — COURSE ROADMAP: the live destination behind COURSE INFO →
 * CONTINUE. The enrolled course's full week/day quest ladder, its progress
 * charge, and its schedule — read straight from the server rails. Enrollment
 * is persisted server-side; this view is the standing proof of it.
 */

data class RoadmapState(
    val loading: Boolean = true,
    val course: CourseDto? = null,
    val plan: List<CourseQuestDto> = emptyList(),
    val enrollment: UserCourseDto? = null,
)

@HiltViewModel
class CourseRoadmapViewModel @Inject constructor(
    private val training: TrainingRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RoadmapState())
    val state: StateFlow<RoadmapState> = _state
    private var loadedFor: String? = null

    fun load(courseId: String) {
        if (loadedFor == courseId) return
        loadedFor = courseId
        viewModelScope.launch {
            val course = training.courses(null).firstOrNull { it.id == courseId }
            val plan = training.courseQuests(courseId)
            val enrollment = training.myCourses().firstOrNull { it.courseId == courseId }
            _state.value = RoadmapState(loading = false, course = course, plan = plan, enrollment = enrollment)
        }
    }
}

@Composable
fun CourseRoadmapScreen(
    courseId: String,
    nav: NavHostController,
    vm: CourseRoadmapViewModel = hiltViewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(courseId) { vm.load(courseId) }

    SystemBackground {
        LazyColumn(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()        // v1.0.1 §1 — never under the status bar
                .navigationBarsPadding()
                .padding(horizontal = Grid.Margin),
            verticalArrangement = Arrangement.spacedBy(Grid.S12),
            contentPadding = PaddingValues(vertical = Grid.S16),
        ) {
            // ── header row ─────────────────────────────────────────────────
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GhostButton("BACK", { nav.popBackStack() })
                    Spacer(Modifier.weight(1f))
                    s.enrollment?.let { e ->
                        Text(
                            if (e.status == "ACTIVE") "TRACK ACTIVE ✓" else e.status,
                            style = MonoLabel,
                            color = if (e.status == "ACTIVE") VenomGreen else WarningAmber,
                        )
                    }
                }
            }

            // ── course identity card ───────────────────────────────────────
            s.course?.let { c ->
                item {
                    GlowCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = c.cover, contentDescription = c.title,
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Spacer(Modifier.width(Grid.S12))
                            Column(Modifier.weight(1f)) {
                                Text(c.title.uppercase(), style = MaterialTheme.typography.titleMedium, color = PaperWhite)
                                Text("${c.type} · ${c.difficulty} · ${c.durationMonths}M", style = MonoLabel, color = SkyBlue)
                            }
                        }
                        s.enrollment?.let { e ->
                            Spacer(Modifier.height(Grid.S12))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("PROGRESS", style = MonoLabel, color = LabelGray)
                                Spacer(Modifier.weight(1f))
                                Text("%.0f%%".format(e.progressPercent), style = MonoLabel, color = PaperWhite)
                            }
                            Spacer(Modifier.height(6.dp))
                            Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(TrackGray)) {
                                Box(
                                    Modifier.fillMaxHeight()
                                        .fillMaxWidth((e.progressPercent / 100.0).toFloat().coerceIn(0f, 1f))
                                        .background(SkyBlue),
                                )
                            }
                        }
                        Spacer(Modifier.height(Grid.S8))
                        Text(
                            "SCHEDULE · " + (c.weeklyDays.joinToString(" · ").ifBlank { "SEE WEEK PLAN" }),
                            style = MonoLabel, color = LabelGray,
                        )
                    }
                }
            }

            // ── the ladder: WEEK → DAY → QUEST ─────────────────────────────
            if (s.plan.isNotEmpty()) {
                s.plan.groupBy { it.week }.toSortedMap().forEach { (week, quests) ->
                    item {
                        Text("WEEK ${week + 1}", style = MonoLabel, color = SkyBlue)
                    }
                    items(quests.sortedWith(compareBy({ it.day }, { it.sort })), key = { it.id }) { q ->
                        PlanRow(q)
                    }
                }
            } else if (!s.loading) {
                item {
                    Text(
                        "ROADMAP SYNCING — the quest ladder seals itself the moment the server answers.",
                        style = MaterialTheme.typography.bodySmall, color = FaintGray,
                    )
                }
            }

            item { Spacer(Modifier.height(60.dp)) }
        }
    }
}
