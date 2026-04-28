package com.lakshya.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lakshya.myapplication.data.BusinessItem

@Composable
fun RoadmapScreen() {
    val marketplaceItems = listOf(
        BusinessItem("1", "Paracetamol 500mg", "Medicine", "$5.00", "Essential pain relief."),
        BusinessItem("2", "Dr. Sarah Smith", "Freelance Doctor", "$50/hr", "Specialist in Emergency Medicine."),
        BusinessItem("3", "Full Blood Count", "Diagnostics", "$35.00", "Comprehensive lab test."),
        BusinessItem("4", "Insulin Pen", "Supplies", "$12.00", "Critical diabetic supply.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Business Network / Marketplace", style = MaterialTheme.typography.headlineSmall)
        Text("Browse goods and professional medical services.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(marketplaceItems) { item ->
                MarketplaceCard(item)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text("Coming Soon to Future Tab:", style = MaterialTheme.typography.titleMedium)
        Text("• Integrated Insurance Claims\n• Global Organ Donor Registry\n• Real-time Blood Supply Tracking", 
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun MarketplaceCard(item: BusinessItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Text(item.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                Text(item.description, style = MaterialTheme.typography.bodyMedium)
            }
            Text(item.price, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
        }
    }
}
