package com.airsense.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF167C62)
private val Mint = Color(0xFFE6F5EF)
private val Sky = Color(0xFF279CC4)
private val Ink = Color(0xFF18332D)
private val Muted = Color(0xFF71847E)
private val SurfaceBg = Color(0xFFF5F8F6)
private val White = Color.White

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AirSenseTheme { AirSenseApp() } }
    }
}

@Composable
fun AirSenseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest, secondary = Sky, background = SurfaceBg,
            surface = White, onPrimary = White, onBackground = Ink
        ),
        content = content
    )
}

@Composable
fun AirSenseApp() {
    var page by remember { mutableStateOf("login") }
    var role by remember { mutableStateOf("USER") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = SurfaceBg) {
        when (page) {
            "login" -> LoginScreen(
                email, { email = it }, password, { password = it },
                onLogin = { role = "USER"; page = "home" },
                onAdmin = { page = "admin" }
            )
            "admin" -> LoginScreen(
                email, { email = it }, password, { password = it },
                admin = true,
                onLogin = { role = "ADMIN"; page = "home" },
                onAdmin = { page = "login" }
            )
            else -> MainShell(role = role, onLogout = { page = "login" })
        }
    }
}

@Composable
fun LoginScreen(
    email: String, onEmail: (String) -> Unit,
    password: String, onPassword: (String) -> Unit,
    admin: Boolean = false, onLogin: () -> Unit, onAdmin: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(82.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Eco, null, tint = Forest, modifier = Modifier.size(46.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text("AirSense", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Forest)
        Text(if (admin) "Acesso administrativo" else "Seu ambiente, sob controle", color = Muted)
        Spacer(Modifier.height(34.dp))
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = White)) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(if (admin) "Entrar como administrador" else "Bem-vindo de volta", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                OutlinedTextField(value = email, onValueChange = onEmail, label = { Text("E-mail") }, leadingIcon = { Icon(Icons.Default.Email, null) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = onPassword, label = { Text("Senha") }, leadingIcon = { Icon(Icons.Default.Lock, null) }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = onLogin, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Entrar")
                }
                TextButton(onClick = onAdmin, modifier = Modifier.fillMaxWidth()) {
                    Text(if (admin) "Voltar para login de usuário" else "Acessar como administrador")
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("Monitoramento inteligente • Ar • Clima • Plantas", color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun MainShell(role: String, onLogout: () -> Unit) {
    var selected by remember { mutableStateOf("Início") }
    val items = listOf("Início", "Ar", "Clima", "Plantas", "Alertas", "Histórico", "Perfil")
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = White) {
                val navItems = listOf(
                    "Início" to Icons.Default.Home, "Ar" to Icons.Default.Air,
                    "Clima" to Icons.Default.Cloud, "Plantas" to Icons.Default.Eco,
                    "Mais" to Icons.Default.Menu
                )
                navItems.forEach { (name, icon) ->
                    NavigationBarItem(
                        selected = if (name == "Mais") selected in listOf("Alertas","Histórico","Perfil") else selected == name,
                        onClick = { selected = if (name == "Mais") "Alertas" else name },
                        icon = { Icon(icon, null) }, label = { Text(name) }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("AirSense", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Forest)
                    Text(if (role == "ADMIN") "Painel administrativo" else "Painel de monitoramento", color = Muted, fontSize = 12.sp)
                }
                IconButton(onClick = { selected = "Alertas" }) { Icon(Icons.Default.Notifications, null, tint = Forest) }
            }
            when (selected) {
                "Início" -> HomeScreen(role, onSelect = { selected = it })
                "Ar" -> AirScreen()
                "Clima" -> ClimateScreen()
                "Plantas" -> PlantsScreen(role)
                "Alertas" -> AlertsScreen()
                "Histórico" -> HistoryScreen()
                "Perfil" -> ProfileScreen(role, onLogout)
                else -> HomeScreen(role, onSelect = { selected = it })
            }
        }
    }
}

@Composable
fun HomeScreen(role: String, onSelect: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("Olá! Ambiente saudável começa aqui.", color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Acompanhe os indicadores do seu espaço em tempo real.", color = Color(0xFFD9F3E9), fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFFB8F0D4))
                        Spacer(Modifier.width(8.dp))
                        Text("Todos os sistemas operacionais", color = White, fontSize = 12.sp)
                    }
                }
            }
        }
        item { Text("Visão geral", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Qualidade do ar", "Boa", "AQI 32", Icons.Default.Air, Modifier.weight(1f), Forest)
                MetricCard("Temperatura", "24°C", "Sensação 25°C", Icons.Default.Thermostat, Modifier.weight(1f), Sky)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Umidade", "58%", "Ideal", Icons.Default.WaterDrop, Modifier.weight(1f), Sky)
                MetricCard("CO₂", "420 ppm", "Normal", Icons.Default.Co2, Modifier.weight(1f), Forest)
            }
        }
        item { Text("Acesso rápido", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item {
            listOf("Ar", "Clima", "Plantas", "Alertas", "Histórico").forEach { label ->
                Card(Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { onSelect(label) }, colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(15.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(when(label) {
                            "Ar" -> Icons.Default.Air
                            "Clima" -> Icons.Default.Cloud
                            "Plantas" -> Icons.Default.Eco
                            "Alertas" -> Icons.Default.Notifications
                            else -> Icons.Default.ShowChart
                        }, null, tint = Forest)
                        Spacer(Modifier.width(12.dp))
                        Text(label, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Icon(Icons.Default.ChevronRight, null, tint = Muted)
                    }
                }
            }
        }
        if (role == "ADMIN") item {
            Card(colors = CardDefaults.cardColors(containerColor = Mint), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Ferramentas do administrador", fontWeight = FontWeight.Bold, color = Forest)
                    Text("Gerencie sensores, usuários, alertas e parâmetros do sistema.", color = Ink, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, color: Color) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(25.dp))
            Spacer(Modifier.height(12.dp))
            Text(title, fontSize = 12.sp, color = Muted)
            Text(value, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text(detail, fontSize = 11.sp, color = color)
        }
    }
}

@Composable
fun SectionPage(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text(subtitle, color = Muted, fontSize = 13.sp)
        }
        item { Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = content) }
    }
}

@Composable
fun AirScreen() = SectionPage("Monitoramento do ar", "Indicadores de qualidade do ar do ambiente.") {
    MetricCard("Índice de qualidade (AQI)", "32 • Bom", "Ar adequado", Icons.Default.Air, Modifier.fillMaxWidth(), Forest)
    MetricCard("CO₂", "420 ppm", "Concentração de dióxido de carbono", Icons.Default.Co2, Modifier.fillMaxWidth(), Sky)
    MetricCard("Material particulado PM2.5", "8 µg/m³", "Baixa concentração", Icons.Default.Grain, Modifier.fillMaxWidth(), Forest)
    MetricCard("Compostos orgânicos (VOC)", "0,18 mg/m³", "Dentro da faixa de referência", Icons.Default.Science, Modifier.fillMaxWidth(), Sky)
    InfoCard("Recomendação", "Mantenha a ventilação natural e acompanhe os indicadores ao longo do dia.")
}

@Composable
fun ClimateScreen() = SectionPage("Monitoramento do clima", "Condições ambientais registradas pelos sensores.") {
    MetricCard("Temperatura", "24°C", "Confortável", Icons.Default.Thermostat, Modifier.fillMaxWidth(), Sky)
    MetricCard("Umidade relativa", "58%", "Faixa recomendada", Icons.Default.WaterDrop, Modifier.fillMaxWidth(), Forest)
    MetricCard("Pressão atmosférica", "1013 hPa", "Estável", Icons.Default.Speed, Modifier.fillMaxWidth(), Sky)
    MetricCard("Luminosidade", "680 lux", "Boa iluminação", Icons.Default.WbSunny, Modifier.fillMaxWidth(), Forest)
    InfoCard("Dica", "Observe a relação entre temperatura e umidade para manter o ambiente confortável.")
}

data class PlantItemUi(
    val name: String,
    val soilMoisture: String,
    val lightLevel: String,
    val status: String
)

@Composable
fun PlantsScreen(role: String) {
    val isAdmin = role == "ADMIN"
    val plants = remember {
        androidx.compose.runtime.mutableStateListOf(
            PlantItemUi("Jiboia", "62%", "Adequada", "Saudável"),
            PlantItemUi("Espada-de-São-Jorge", "44%", "Moderada", "Saudável"),
            PlantItemUi("Lírio-da-paz", "35%", "Moderada", "Verificar rega")
        )
    }
    var showAddDialog by remember { mutableStateOf(false) }
    var plantName by remember { mutableStateOf("") }
    var soilMoisture by remember { mutableStateOf("") }
    var lightLevel by remember { mutableStateOf("Adequada") }
    var status by remember { mutableStateOf("Saudável") }
    var formError by remember { mutableStateOf("") }

    SectionPage("Minhas plantas", "Acompanhe as condições para o desenvolvimento das plantas.") {
        if (isAdmin) {
            Button(
                onClick = {
                    plantName = ""
                    soilMoisture = ""
                    lightLevel = "Adequada"
                    status = "Saudável"
                    formError = ""
                    showAddDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(6.dp))
                Text("Adicionar planta")
            }
        } else {
            InfoCard("Acesso de visualização", "Somente administradores podem cadastrar novas plantas.")
        }

        plants.forEach { plant ->
            InfoCard(
                "🌱 ${plant.name}",
                "Umidade do solo: ${plant.soilMoisture} • Luz: ${plant.lightLevel} • Status: ${plant.status}"
            )
        }
        if (plants.isEmpty()) {
            InfoCard("Nenhuma planta cadastrada", "Use o botão Adicionar planta para cadastrar a primeira planta.")
        }
    }

    if (showAddDialog && isAdmin) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Adicionar planta", color = Forest, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = plantName,
                        onValueChange = { plantName = it; formError = "" },
                        label = { Text("Nome da planta") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = soilMoisture,
                        onValueChange = { soilMoisture = it.filter { ch -> ch.isDigit() }.take(3); formError = "" },
                        label = { Text("Umidade do solo (%)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Nível de luz", fontWeight = FontWeight.Medium, color = Ink)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Baixa", "Moderada", "Adequada").forEach { option ->
                            FilterChip(
                                selected = lightLevel == option,
                                onClick = { lightLevel = option },
                                label = { Text(option, fontSize = 11.sp) }
                            )
                        }
                    }
                    Text("Status", fontWeight = FontWeight.Medium, color = Ink)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Saudável", "Atenção").forEach { option ->
                            FilterChip(
                                selected = status == option,
                                onClick = { status = option },
                                label = { Text(option, fontSize = 11.sp) }
                            )
                        }
                    }
                    if (formError.isNotBlank()) {
                        Text(formError, color = Color(0xFFB84242), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val moisture = soilMoisture.toIntOrNull()
                    when {
                        plantName.isBlank() -> formError = "Informe o nome da planta."
                        moisture == null || moisture !in 0..100 -> formError = "Informe a umidade entre 0 e 100."
                        else -> {
                            plants.add(PlantItemUi(plantName.trim(), "$moisture%", lightLevel, status))
                            showAddDialog = false
                        }
                    }
                }) { Text("Salvar planta") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun AlertsScreen() = SectionPage("Central de alertas", "Avisos importantes sobre o ambiente.") {
    InfoCard("✓ Sistema normal", "Todos os sensores estão enviando dados normalmente.")
    InfoCard("⚠ Atenção à umidade do solo", "O Lírio-da-paz pode precisar de água.")
    InfoCard("ℹ Qualidade do ar", "Indicadores dentro dos parâmetros de referência.")
}

@Composable
fun HistoryScreen() = SectionPage("Histórico", "Resumo ilustrativo das últimas medições.") {
    InfoCard("Hoje • 08:00", "Temperatura 24°C • Umidade 58% • AQI 32")
    InfoCard("Hoje • 07:00", "Temperatura 23°C • Umidade 60% • AQI 35")
    InfoCard("Ontem • 20:00", "Temperatura 25°C • Umidade 55% • AQI 29")
    InfoCard("Relatórios", "Área preparada para consultar e exportar relatórios de medições.")
}

@Composable
fun ProfileScreen(role: String, onLogout: () -> Unit) = SectionPage("Meu perfil", "Configurações da conta AirSense.") {
    InfoCard("Tipo de acesso", if (role == "ADMIN") "Administrador" else "Usuário")
    InfoCard("Conta", "Gerencie seus dados e preferências de notificação.")
    if (role == "ADMIN") InfoCard("Administração", "Área de gestão de usuários, sensores e parâmetros.")
    Button(onClick = onLogout, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB84242))) {
        Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("Sair da conta")
    }
}

@Composable
fun InfoCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = White), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = Forest)
            Spacer(Modifier.height(5.dp))
            Text(body, color = Muted, fontSize = 13.sp)
        }
    }
}
