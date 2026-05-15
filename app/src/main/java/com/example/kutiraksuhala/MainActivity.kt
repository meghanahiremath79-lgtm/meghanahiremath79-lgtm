package com.example.kutiraksuhala
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kutiraksuhala.ui.theme.KutiraKsuhalaTheme

// Navigation state to manage different screens
sealed class Screen {
    data object Welcome : Screen()
    data object CategorySelection : Screen()
    data class JobBio(val craft: CraftItem) : Screen()
}

data class CraftItem(
    val name: String,
    val bio: String,
    val location: String,
    val icon: ImageVector,
    val investment: String,
    val earnings: String,
    val tools: String,
    val difficulty: String,
    val startupSteps: List<String>,
    val marketPotential: String,
    val govtSchemes: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KutiraKsuhalaTheme {
                KutiraKsuhalaApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KutiraKsuhalaApp() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Welcome) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Handle physical back button functionality
    BackHandler(enabled = currentScreen !is Screen.Welcome) {
        currentScreen = when (currentScreen) {
            is Screen.JobBio -> Screen.CategorySelection
            is Screen.CategorySelection -> Screen.Welcome
            else -> Screen.Welcome
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            if (currentScreen !is Screen.Welcome) {
                LargeTopAppBar(
                    title = {
                        Text(
                            "Kutira Kushala",
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            currentScreen = when (currentScreen) {
                                is Screen.JobBio -> Screen.CategorySelection
                                else -> Screen.Welcome
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    scrollBehavior = scrollBehavior
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val screen = currentScreen) {
                is Screen.Welcome -> WelcomeScreen(onNext = { currentScreen = Screen.CategorySelection })
                is Screen.CategorySelection -> CategorySelectionScreen(
                    onCategoryClick = { craft ->
                        currentScreen = Screen.JobBio(craft)
                    }
                )
                is Screen.JobBio -> JobBioScreen(screen.craft)
            }
        }
    }
}

@Composable
fun WelcomeScreen(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), MaterialTheme.colorScheme.surface)
                )
            )
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(140.dp),
            shape = RoundedCornerShape(40.dp),
            color = MaterialTheme.colorScheme.primary,
            tonalElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.Home,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Kutira Kushala",
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            ),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Your journey to self-reliance begins here. Transform traditional skills into a sustainable home business.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(64.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
        ) {
            Text(
                "Explore Business Opportunities",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }
}

@Composable
fun CategorySelectionScreen(onCategoryClick: (CraftItem) -> Unit) {
    val crafts = remember { getCraftsData() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Craft Your Future",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select a craft to view the complete startup kit",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(crafts) { craft ->
            ElevatedCard(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .clickable { onCategoryClick(craft) },
                shape = RoundedCornerShape(24.dp)
            ) {
                Column {
                    // Photo Placeholder
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            craft.icon,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "PHOTO: ${craft.name}",
                            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = craft.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = craft.difficulty, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.width(16.dp))
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF4CAF50))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "High Demand", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JobBioScreen(craft: CraftItem) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            // "Exact app material" header
            Surface(
                modifier = Modifier.fillMaxWidth().height(240.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(craft.icon, contentDescription = null, modifier = Modifier.size(120.dp), tint = MaterialTheme.colorScheme.primary)
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = craft.name,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(24.dp)) {
                // Business stats at a glance
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatChip(label = "Capital", value = craft.investment, icon = Icons.Default.ShoppingCart)
                    StatChip(label = "Earnings", value = "High", icon = Icons.Default.Add)
                }

                Spacer(modifier = Modifier.height(32.dp))

                SectionHeader("Business Vision")
                Text(text = craft.bio, style = MaterialTheme.typography.bodyLarge, lineHeight = 28.sp)

                Spacer(modifier = Modifier.height(32.dp))
                SectionHeader("Startup Action Plan")
                craft.startupSteps.forEachIndexed { index, step ->
                    StepItem(number = index + 1, text = step)
                }

                Spacer(modifier = Modifier.height(32.dp))
                SectionHeader("Market Potential")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = craft.marketPotential,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                SectionHeader("Government Support")
                Text(text = craft.govtSchemes, style = MaterialTheme.typography.bodyMedium)

                Spacer(modifier = Modifier.height(32.dp))
                SectionHeader("Primary Hubs")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = craft.location, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(40.dp))
                Button(
                    onClick = { /* Promote self employment action */ },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Download Full Business Toolkit", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StatChip(label: String, value: String, icon: ImageVector) {
    Surface(
        modifier = Modifier.height(72.dp).width(160.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StepItem(number: Int, text: String) {
    Row(modifier = Modifier.padding(vertical = 8.dp)) {
        Surface(
            modifier = Modifier.size(28.dp),
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = number.toString(), color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

fun getCraftsData() = listOf(
    CraftItem(
        "Tailor",
        "Tailoring involves designing and stitching clothing. As an entrepreneur, you can create a custom fashion line or provide specialized wedding services.",
        "Local communities, Urban centers, and Fashion hubs across India.",
        Icons.Default.Edit,
        "₹5k - ₹20k",
        "₹15k - ₹60k",
        "Sewing machine, shears, designer kit.",
        "Intermediate",
        listOf("Complete a 3-month fashion course", "Setup a well-lit workspace", "Start with high-demand uniform orders", "Market via local social networks"),
        "Massive demand for ethnic wear and custom fitting in every town.",
        "PMEGP (Prime Minister Employment Generation Programme) offers up to 35% subsidy."
    ),
    CraftItem(
        "Carpenter",
        "Woodworking is a high-value trade. Self-employed carpenters can focus on modular interiors or artisanal furniture restoration.",
        "Saharanpur (UP), Jodhpur (Rajasthan), and nationwide hubs.",
        Icons.Default.Build,
        "₹15k - ₹40k",
        "₹25k - ₹80k",
        "Circular saw, planers, drills, chisels.",
        "High Skill",
        listOf("Apprentice with a master craftsman", "Invest in durable power tools", "Build 5 signature pieces for a catalogue", "Partner with local builders"),
        "Steady growth in luxury home decor and essential housing furniture.",
        "MUDRA loans (Shishu & Kishor) are widely available for tool purchase."
    ),
    CraftItem(
        "Potter",
        "Pottery is turning simple clay into functional art. Sell eco-friendly terracotta decor to urban premium consumers.",
        "Jaipur, Khurja, and Kumartuli clusters.",
        Icons.Default.Face,
        "₹3k - ₹10k",
        "₹10k - ₹50k",
        "Potter's wheel, clay, kiln, carving tools.",
        "Artistic",
        listOf("Learn clay preparation techniques", "Master wheel throwing and symmetry", "Experiment with organic glazing", "Exhibit at urban handicraft fairs"),
        "High premium on eco-friendly alternatives to plastic cookware.",
        "NSIC schemes help in setting up shared kiln facilities."
    ),
    CraftItem(
        "Food Processor",
        "Process organic honey, spices, or pickles and brand them for health-conscious consumers.",
        "Coorg (Karnataka), Wayanad (Kerala), Hill stations.",
        Icons.Default.Refresh,
        "₹10k - ₹30k",
        "₹20k - ₹1.5L",
        "Grinders, packaging tools, storage.",
        "Moderate",
        listOf("Source fresh organic produce locally", "Obtain basic FSSAI certification", "Focus on attractive, glass-based packaging", "Sell through health stores or online"),
        "Consumers pay a premium for trust-based, pure, farm-direct food products.",
        "SFAC (Small Farmers' Agri-Business Consortium) offers startup support."
    ),
    CraftItem(
        "Silk Weaver",
        "Handloom silk is a global luxury asset. Weavers create high-value products that command premium prices.",
        "Kanchipuram, Banaras, and Bhagalpur.",
        Icons.Default.CheckCircle,
        "₹30k - ₹60k",
        "₹25k - ₹1.2L",
        "Handloom, silk thread, shuttles.",
        "Very High",
        listOf("Master traditional motifs and loom operation", "Apply for government Artisan ID Card", "Partner with silk yarn cooperatives", "Focus on wedding season collections"),
        "Authentic hand-woven silk is always in demand for ceremonies and exports.",
        "Handloom Weavers Comprehensive Welfare Scheme provides insurance and grants."
    )
)

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    KutiraKsuhalaTheme {
        KutiraKsuhalaApp()
    }
}
