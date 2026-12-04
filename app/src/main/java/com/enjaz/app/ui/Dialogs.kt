package com.enjaz.app.ui

import android.widget.NumberPicker
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.enjaz.app.data.Priority
import com.enjaz.app.data.Subject
import com.enjaz.app.data.TaskType
import com.enjaz.app.theme.*
import java.util.Calendar
import java.util.Locale

private val ArabicMonths = arrayOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)

private fun isoDate(year: Int, month: Int, day: Int): String =
    String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)

@Composable
private fun WheelNumberPicker(
    value: Int,
    min: Int,
    max: Int,
    displayedValues: Array<String>? = null,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier.height(144.dp),
        factory = { context ->
            NumberPicker(context).apply {
                wrapSelectorWheel = true
                descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
                setOnValueChangedListener { _, _, newValue -> onValueChange(newValue) }
            }
        },
        update = { picker ->
            picker.setOnValueChangedListener(null)
            picker.minValue = min
            picker.maxValue = max
            picker.displayedValues = null
            if (displayedValues != null) picker.displayedValues = displayedValues
            picker.value = value.coerceIn(min, max)
            picker.setOnValueChangedListener { _, _, newValue -> onValueChange(newValue) }
        }
    )
}

@Composable
private fun DateWheelPickerDialog(
    initialDate: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val today = remember { Calendar.getInstance() }
    val initial = remember(initialDate) {
        Calendar.getInstance().apply {
            if (!initialDate.isNullOrBlank()) {
                val parts = initialDate.split("-")
                if (parts.size == 3) {
                    runCatching {
                        set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
                    }
                }
            }
        }
    }
    var year by remember { mutableStateOf(initial.get(Calendar.YEAR)) }
    var month by remember { mutableStateOf(initial.get(Calendar.MONTH)) }
    var day by remember { mutableStateOf(initial.get(Calendar.DAY_OF_MONTH)) }
    val maxDay = remember(year, month) {
        Calendar.getInstance().apply { set(year, month, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface1,
        title = { Text("اختر التاريخ", color = Gold) },
        text = {
            Column {
                Text("اليوم                 الشهر                 السنة", color = TextSoft)
                Row {
                    WheelNumberPicker(
                        value = day.coerceAtMost(maxDay), min = 1, max = maxDay,
                        onValueChange = { day = it }, modifier = Modifier.weight(1f)
                    )
                    WheelNumberPicker(
                        value = month, min = 0, max = 11, displayedValues = ArabicMonths,
                        onValueChange = {
                            month = it
                            day = day.coerceAtMost(Calendar.getInstance().apply {
                                set(year, it, 1)
                            }.getActualMaximum(Calendar.DAY_OF_MONTH))
                        }, modifier = Modifier.weight(1.2f)
                    )
                    WheelNumberPicker(
                        value = year, min = today.get(Calendar.YEAR) - 5,
                        max = today.get(Calendar.YEAR) + 15,
                        onValueChange = {
                            year = it
                            day = day.coerceAtMost(Calendar.getInstance().apply {
                                set(it, month, 1)
                            }.getActualMaximum(Calendar.DAY_OF_MONTH))
                        }, modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(isoDate(year, month, day.coerceAtMost(maxDay))) }) {
                Text("تأكيد", color = Gold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = TextSoft) }
        }
    )
}

@Composable
private fun DateField(
    value: String,
    label: String,
    onDateSelected: (String) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value.ifBlank { "لم يتم التحديد" },
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        label = { Text(label) },
        trailingIcon = {
            TextButton(onClick = { showPicker = true }) { Text("اختيار", color = Gold) }
        }
    )
    if (showPicker) {
        DateWheelPickerDialog(
            initialDate = value.ifBlank { null },
            onDismiss = { showPicker = false },
            onConfirm = {
                onDateSelected(it)
                showPicker = false
            }
        )
    }
}

@Composable
fun AddSubjectDialog(onDismiss: () -> Unit, onSubmit: (String, String) -> String?) {
    var name by remember { mutableStateOf("") }
    var exam by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface1,
        title = { Text("مادة جديدة", color = Gold) },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text("اسم المادة") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                DateField(exam, "تاريخ الامتحان (اختياري)") { exam = it }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = onSubmit(name, exam)
                if (e == null) onDismiss() else error = e
            }) { Text("إضافة", color = Gold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء", color = TextSoft) } }
    )
}

@Composable
fun AddTaskDialog(
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSubmit: (Long?, TaskType, String, String, String, Priority) -> String?
) {
    var subjectId by remember { mutableStateOf(subjects.firstOrNull()?.id) }
    var type by remember { mutableStateOf(TaskType.LECTURE) }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var title by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("60") }
    var due by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface1,
        title = { Text("مهمة جديدة", color = Gold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("المادة", color = TextSoft)
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    subjects.forEach { s ->
                        FilterChip(
                            selected = subjectId == s.id, onClick = { subjectId = s.id },
                            label = { Text(s.name) }, modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
                Row {
                    TaskType.values().forEach { t ->
                        FilterChip(
                            selected = type == t, onClick = { type = t },
                            label = { Text(t.label) }, modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
                OutlinedTextField(title, { title = it }, label = { Text("العنوان") }, singleLine = true)
                OutlinedTextField(
                    duration, { duration = it }, label = { Text("المدة بالدقائق") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
                DateField(due, "موعد المهمة (اختياري)") { due = it }
                Text("الأولوية", color = TextSoft, modifier = Modifier.padding(top = 8.dp))
                Row {
                    Priority.values().forEach { p ->
                        FilterChip(
                            selected = priority == p, onClick = { priority = p },
                            label = { Text(p.label) }, modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = onSubmit(subjectId, type, title, duration, due, priority)
                if (e == null) onDismiss() else error = e
            }) { Text("إضافة", color = Gold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء", color = TextSoft) } }
    )
}
