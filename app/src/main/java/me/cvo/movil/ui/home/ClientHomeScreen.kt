package me.cvo.movil.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import me.cvo.movil.data.remote.dto.AppointmentDto
import me.cvo.movil.data.remote.dto.PetDto
import me.cvo.movil.ui.home.client.ClientViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientHomeScreen(
    viewModel: ClientViewModel,
    onLogout: () -> Unit = {}
) {
    val currentPets         by viewModel.pets
    val currentAppointments by viewModel.appointments
    val currentUserName     by viewModel.userName
    val isLoading           by viewModel.isLoading
    val errorMessage        by viewModel.errorMessage

    var showPetModal         by remember { mutableStateOf(false) }
    var showAppointmentModal by remember { mutableStateOf(false) }

    val petSheetState         = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val appointmentSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Cliente") },
                actions = {
                    IconButton(onClick = { viewModel.loadAllData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = { showPetModal = true },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(Icons.Default.Pets, contentDescription = "Nueva Mascota")
                }
                ExtendedFloatingActionButton(
                    onClick = { showAppointmentModal = true },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Agendar Cita") }
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Saludo
            Text(
                text = "Hola, $currentUserName",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Bienvenido a la app de CVO Nata",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            // Banner de error
            errorMessage?.let { msg ->
                Spacer(Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Sección Mascotas ──────────────────────────────────
            SectionHeader(title = "Mis Mascotas", count = currentPets.size.toString())

            Spacer(Modifier.height(8.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (currentPets.isEmpty()) {
                EmptyStateCard("No tienes mascotas registradas.\nToca el botón 🐾 para agregar una.")
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(currentPets) { pet -> PetCard(pet) }
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── Sección Citas ─────────────────────────────────────
            SectionHeader(title = "Citas Próximas", count = currentAppointments.size.toString())

            Spacer(Modifier.height(8.dp))

            if (!isLoading && currentAppointments.isEmpty()) {
                EmptyStateCard("No tienes citas agendadas.\nToca 'Agendar Cita' para crear una.")
            } else {
                currentAppointments.forEach { appointment ->
                    AppointmentCard(appointment)
                    Spacer(Modifier.height(12.dp))
                }
            }

            // Espacio extra para no quedar tapado por el FAB
            Spacer(Modifier.height(100.dp))
        }

        // ── Modal: Nueva Mascota ──────────────────────────────────
        if (showPetModal) {
            ModalBottomSheet(
                onDismissRequest = { showPetModal = false },
                sheetState = petSheetState
            ) {
                PetRegistrationForm(
                    viewModel = viewModel,
                    onSuccess = { showPetModal = false }
                )
            }
        }

        // ── Modal: Nueva Cita ─────────────────────────────────────
        if (showAppointmentModal) {
            ModalBottomSheet(
                onDismissRequest = { showAppointmentModal = false },
                sheetState = appointmentSheetState
            ) {
                AppointmentForm(
                    viewModel = viewModel,
                    onSuccess = { showAppointmentModal = false }
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────
// COMPONENTES DE APOYO
// ─────────────────────────────────────────────────────────

@Composable
fun SectionHeader(title: String, count: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.weight(1f))
        Badge { Text(count) }
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                message,
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun PetCard(pet: PetDto) {
    Card(
        modifier = Modifier.size(140.dp, 100.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Pets, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(pet.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text(pet.species, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
fun AppointmentCard(appointment: AppointmentDto) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    appointment.pet?.name ?: "Mascota",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    appointment.service?.name ?: "Servicio",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    appointment.timeSlot?.startTime ?: "--:--",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                appointment.timeSlot?.workingDay?.date?.let { date ->
                    Text(date, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
            StatusBadge(appointment.status)
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val bgColor = when (status.lowercase()) {
        "confirmed"   -> Color(0xFFC8E6C9)
        "pending"     -> Color(0xFFFFF9C4)
        "cancelled"   -> Color(0xFFFFCDD2)
        "in_progress" -> Color(0xFFBBDEFB)
        "completed"   -> Color(0xFFE1BEE7)
        else          -> Color(0xFFE0E0E0)
    }
    val label = when (status.lowercase()) {
        "confirmed"   -> "CONFIRMADA"
        "pending"     -> "PENDIENTE"
        "cancelled"   -> "CANCELADA"
        "in_progress" -> "EN CURSO"
        "completed"   -> "COMPLETADA"
        else          -> status.uppercase()
    }
    Surface(color = bgColor, shape = MaterialTheme.shapes.small) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall
        )
    }
}

// ─────────────────────────────────────────────────────────
// FORMULARIO: NUEVA MASCOTA
// ─────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetRegistrationForm(
    viewModel: ClientViewModel,
    onSuccess: () -> Unit
) {
    var name            by remember { mutableStateOf("") }
    var species         by remember { mutableStateOf("") }
    var sex             by remember { mutableStateOf("") }
    var breed           by remember { mutableStateOf("") }
    var ageYears        by remember { mutableStateOf("") }
    var ageMonths       by remember { mutableStateOf("") }
    var weight          by remember { mutableStateOf("") }
    var color           by remember { mutableStateOf("") }
    var specialMarks    by remember { mutableStateOf("") }
    var isSubmitting    by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    var speciesExpanded by remember { mutableStateOf(false) }
    var sexExpanded     by remember { mutableStateOf(false) }

    val speciesList = listOf("Perro", "Gato", "Conejo", "Ave", "Reptil", "Otro")
    val sexList     = listOf("Macho" to "male", "Hembra" to "female")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Nueva Mascota",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // ── Nombre ────────────────────────────────────────────
        OutlinedTextField(
            value         = name,
            onValueChange = { name = it },
            label         = { Text("Nombre *") },
            modifier      = Modifier.fillMaxWidth(),
            singleLine    = true
        )

        // ── Especie (dropdown) ────────────────────────────────
        ExposedDropdownMenuBox(
            expanded         = speciesExpanded,
            onExpandedChange = { speciesExpanded = !speciesExpanded }
        ) {
            OutlinedTextField(
                value         = species,
                onValueChange = {},
                readOnly      = true,
                label         = { Text("Especie *") },
                trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = speciesExpanded) },
                modifier      = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded         = speciesExpanded,
                onDismissRequest = { speciesExpanded = false }
            ) {
                speciesList.forEach { option ->
                    DropdownMenuItem(
                        text    = { Text(option) },
                        onClick = {
                            species         = option
                            speciesExpanded = false
                        }
                    )
                }
            }
        }

        // ── Sexo (dropdown) ───────────────────────────────────
        ExposedDropdownMenuBox(
            expanded         = sexExpanded,
            onExpandedChange = { sexExpanded = !sexExpanded }
        ) {
            OutlinedTextField(
                value         = sexList.find { it.second == sex }?.first ?: "",
                onValueChange = {},
                readOnly      = true,
                label         = { Text("Sexo *") },
                trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sexExpanded) },
                modifier      = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded         = sexExpanded,
                onDismissRequest = { sexExpanded = false }
            ) {
                sexList.forEach { (label, value) ->
                    DropdownMenuItem(
                        text    = { Text(label) },
                        onClick = {
                            sex         = value
                            sexExpanded = false
                        }
                    )
                }
            }
        }

        // ── Raza ──────────────────────────────────────────────
        OutlinedTextField(
            value         = breed,
            onValueChange = { breed = it },
            label         = { Text("Raza (opcional)") },
            modifier      = Modifier.fillMaxWidth(),
            singleLine    = true
        )

        // ── Edad (años + meses) ───────────────────────────────
        Text(
            "Edad (opcional)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value         = ageYears,
                onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) ageYears = it },
                label         = { Text("Años") },
                modifier      = Modifier.weight(1f),
                singleLine    = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                suffix        = { Text("años") }
            )
            OutlinedTextField(
                value         = ageMonths,
                onValueChange = {
                    if (it.length <= 2 && it.all(Char::isDigit) && (it.toIntOrNull() ?: 0) <= 11)
                        ageMonths = it
                },
                label         = { Text("Meses") },
                modifier      = Modifier.weight(1f),
                singleLine    = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                suffix        = { Text("mes") }
            )
        }

        // ── Peso ──────────────────────────────────────────────
        OutlinedTextField(
            value         = weight,
            onValueChange = { if (it.matches(Regex("^\\d{0,3}(\\.\\d{0,2})?\$"))) weight = it },
            label         = { Text("Peso (opcional)") },
            modifier      = Modifier.fillMaxWidth(),
            singleLine    = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            suffix        = { Text("kg") }
        )

        // ── Color ─────────────────────────────────────────────
        OutlinedTextField(
            value         = color,
            onValueChange = { color = it },
            label         = { Text("Color (opcional)") },
            modifier      = Modifier.fillMaxWidth(),
            singleLine    = true,
            placeholder   = { Text("ej. Negro con blanco") }
        )

        // ── Marcas especiales ─────────────────────────────────
        OutlinedTextField(
            value         = specialMarks,
            onValueChange = { specialMarks = it },
            label         = { Text("Marcas especiales (opcional)") },
            modifier      = Modifier.fillMaxWidth(),
            minLines      = 2,
            placeholder   = { Text("ej. Mancha en la pata derecha") }
        )

        // ── Feedback ──────────────────────────────────────────
        feedbackMessage?.let {
            Text(
                text  = it,
                color = if (it.startsWith("Error") || it.startsWith("El"))
                    MaterialTheme.colorScheme.error
                else Color(0xFF388E3C),
                style = MaterialTheme.typography.bodySmall
            )
        }

        // ── Botón ─────────────────────────────────────────────
        Button(
            onClick = {
                when {
                    name.isBlank()    -> feedbackMessage = "El nombre es obligatorio"
                    species.isBlank() -> feedbackMessage = "La especie es obligatoria"
                    sex.isBlank()     -> feedbackMessage = "El sexo es obligatorio"
                    else -> {
                        isSubmitting = true
                        // Convertir años+meses a un solo Int de meses totales, o solo años
                        val totalAgeMonths = ((ageYears.toIntOrNull() ?: 0) * 12) +
                                (ageMonths.toIntOrNull() ?: 0)

                        viewModel.createPet(
                            name         = name.trim(),
                            species      = species,
                            sex          = sex,
                            breed        = breed.trim().ifBlank { null },
                            age          = if (totalAgeMonths > 0) totalAgeMonths else null,
                            weight       = weight.toDoubleOrNull(),
                            color        = color.trim().ifBlank { null },
                            specialMarks = specialMarks.trim().ifBlank { null }
                        ) { success, message ->
                            isSubmitting    = false
                            feedbackMessage = message
                            if (success) onSuccess()
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled  = !isSubmitting
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier    = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color       = Color.White
                )
            } else {
                Text("Registrar Mascota")
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ─────────────────────────────────────────────────────────
// FORMULARIO: NUEVA CITA
// ─────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentForm(
    viewModel: ClientViewModel,
    onSuccess: () -> Unit
) {
    val pets           by viewModel.pets
    val services       by viewModel.services
    val workingDays    by viewModel.workingDays
    val availableSlots by viewModel.availableSlots

    var selectedPetId     by remember { mutableStateOf<Int?>(null) }
    var selectedServiceId by remember { mutableStateOf<Int?>(null) }
    var selectedDayId     by remember { mutableStateOf<Int?>(null) }
    var selectedSlotId    by remember { mutableStateOf<Int?>(null) }
    var notes             by remember { mutableStateOf("") }
    var isSubmitting      by remember { mutableStateOf(false) }
    var feedbackMessage   by remember { mutableStateOf<String?>(null) }

    // Cargar servicios y días al abrir el formulario
    LaunchedEffect(Unit) {
        val now = java.util.Calendar.getInstance()
        viewModel.loadServices()
        viewModel.loadWorkingDays(
            month = now.get(java.util.Calendar.MONTH) + 1,
            year  = now.get(java.util.Calendar.YEAR)
        )
    }

    // Cuando se selecciona un día, cargar sus slots
    LaunchedEffect(selectedDayId) {
        selectedDayId?.let {
            selectedSlotId = null
            viewModel.loadSlotsForDay(it)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Agendar Cita",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // ── Mascota ──────────────────────────────────────
        Text("Mascota *", style = MaterialTheme.typography.labelMedium, color = Color.Gray)

        if (pets.isEmpty()) {
            Text(
                "No tienes mascotas registradas. Registra una primero.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(pets) { pet ->
                    FilterChip(
                        selected = selectedPetId == pet.id,
                        onClick  = { selectedPetId = pet.id },
                        label    = { Text("🐾 ${pet.name}") }
                    )
                }
            }
        }

        // ── Servicio ──────────────────────────────────────
        Text("Servicio *", style = MaterialTheme.typography.labelMedium, color = Color.Gray)

        if (services.isEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Cargando servicios...", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            // Grid 2 columnas simulado con LazyRow + Column
            val chunked = services.chunked(2)
            chunked.forEach { row ->
                Row(
                    modifier            = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { service ->
                        FilterChip(
                            selected = selectedServiceId == service.id,
                            onClick  = { selectedServiceId = service.id },
                            label    = { Text(service.name) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Relleno si la fila tiene 1 solo elemento
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        // ── Día disponible ────────────────────────────────
        Text("Día disponible *", style = MaterialTheme.typography.labelMedium, color = Color.Gray)

        if (workingDays.isEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Cargando días...", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(workingDays) { day ->
                    FilterChip(
                        selected = selectedDayId == day.id,
                        onClick  = { selectedDayId = day.id },
                        label    = { Text(day.date) }
                    )
                }
            }
        }

        // ── Horario ───────────────────────────────────────
        if (selectedDayId != null) {
            Text("Horario disponible *", style = MaterialTheme.typography.labelMedium, color = Color.Gray)

            if (availableSlots.isEmpty()) {
                Text(
                    "No hay horarios disponibles para este día.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableSlots) { slot ->
                        FilterChip(
                            selected = selectedSlotId == slot.id,
                            onClick  = { selectedSlotId = slot.id },
                            label    = { Text(slot.startTime) }
                        )
                    }
                }
            }
        }

        // ── Notas ─────────────────────────────────────────
        OutlinedTextField(
            value         = notes,
            onValueChange = { notes = it },
            label         = { Text("Notas adicionales (opcional)") },
            modifier      = Modifier.fillMaxWidth(),
            minLines      = 2
        )

        // ── Mensaje de error/éxito ────────────────────────
        feedbackMessage?.let {
            Text(
                text  = it,
                color = if (it.startsWith("Error") || it.startsWith("Selecciona"))
                    MaterialTheme.colorScheme.error
                else Color(0xFF388E3C),
                style = MaterialTheme.typography.bodySmall
            )
        }

        // ── Botones ───────────────────────────────────────
        Button(
            onClick = {
                when {
                    selectedPetId == null     -> feedbackMessage = "Selecciona una mascota"
                    selectedServiceId == null -> feedbackMessage = "Selecciona un servicio"
                    selectedSlotId == null    -> feedbackMessage = "Selecciona un horario"
                    else -> {
                        isSubmitting = true
                        viewModel.createAppointment(
                            petId     = selectedPetId!!,
                            slotId    = selectedSlotId!!,
                            serviceId = selectedServiceId!!,
                            notes     = notes.trim().ifBlank { null }
                        ) { success, message ->
                            isSubmitting    = false
                            feedbackMessage = message
                            if (success) onSuccess()
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled  = !isSubmitting
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier    = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color       = Color.White
                )
            } else {
                Text("Confirmar Cita")
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}