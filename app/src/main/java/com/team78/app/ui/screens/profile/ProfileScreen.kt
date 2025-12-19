package com.team78.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.team78.app.data.model.UserBadge
import com.team78.app.data.model.UserProfile
import com.team78.app.ui.theme.BlackBackground
import com.team78.app.ui.theme.DarkSurface
import com.team78.app.ui.theme.PrimaryAccent
import com.team78.app.ui.theme.SecondaryText
import com.team78.app.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val profileState by viewModel.profileState.collectAsState()
    val badgesState by viewModel.badgesState.collectAsState()
    val activityState by viewModel.activityState.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Refresh data when screen is shown
    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.refreshData()
    }
    
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            val iStream = context.contentResolver.openInputStream(it)
            val bytes = iStream?.readBytes()
            iStream?.close()
            if (bytes != null) {
                 viewModel.uploadAvatar(bytes)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BlackBackground,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val state = profileState) {
                is Resource.Loading -> CircularProgressIndicator(color = Color.White)
                is Resource.Error -> Text("Error loading profile", color = Color.Red)
                is Resource.Success -> {
                    ProfileHeader(user = state.data, onAvatarClick = { launcher.launch("image/*") })
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            // Weekly Activity Chart
            when (val state = activityState) {
                is Resource.Success -> {
                    com.team78.app.ui.components.ActivityBarChart(
                         activityMap = state.data,
                         modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
                else -> {}
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Badge Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "EARNED BADGES",
                    style = MaterialTheme.typography.titleMedium,
                    color = SecondaryText
                )
                androidx.compose.material3.TextButton(onClick = { viewModel.toggleBadgeDialog(true) }) {
                    Text("DETAILS", color = PrimaryAccent)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            when (val state = badgesState) {
                is Resource.Loading -> CircularProgressIndicator(color = Color.White)
                is Resource.Error -> Text("Failed to load badges", color = SecondaryText)
                is Resource.Success -> {
                    if (state.data.isEmpty()) {
                        Text("No badges earned yet. Keep working.", color = SecondaryText)
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.data) { badge ->
                                BadgeItem(badge)
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Dialog Logic
    val showDialog by viewModel.showBadgeDialog.collectAsState()
    val allBadges by viewModel.allBadgesState.collectAsState()
    val myBadges by viewModel.badgesState.collectAsState()
    
    if (showDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { viewModel.toggleBadgeDialog(false) }) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(16.dp),
                color = BlackBackground,
                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFF333333)),
                modifier = Modifier.fillMaxWidth().height(500.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Badge Collection", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (allBadges is Resource.Success && myBadges is Resource.Success) {
                        val all = (allBadges as Resource.Success).data
                        val mine = (myBadges as Resource.Success).data.map { it.badge.id }.toSet()
                        
                        if (all.isEmpty()) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("No badges found in the system.", color = SecondaryText)
                            }
                        } else {
                            androidx.compose.foundation.lazy.LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(all.size) { index ->
                                    val badge = all[index]
                                    val isUnlocked = mine.contains(badge.id)
                                    BadgeRow(badge, isUnlocked)
                                }
                            }
                        }
                    } else {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    androidx.compose.material3.Button(
                        onClick = { viewModel.toggleBadgeDialog(false) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = DarkSurface)
                    ) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileHeader(user: UserProfile, onAvatarClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(DarkSurface)
                .border(2.dp, Color.White, CircleShape)
                .clickable { onAvatarClick() },
            contentAlignment = Alignment.Center
        ) {
            if (user.avatarUrl != null) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = "Avatar",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        Text("Tap to change", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = user.name ?: "Unknown",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
        
        // Streak Display
        if (user.currentStreak > 0) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                 Icon(
                     imageVector = Icons.Default.Whatshot, 
                     contentDescription = "Streak",
                     tint = Color.Magenta, 
                     modifier = Modifier.size(20.dp)
                 )
                 Spacer(modifier = Modifier.width(4.dp))
                 Text(
                     text = "${user.currentStreak} Day Streak",
                     style = MaterialTheme.typography.bodyMedium,
                     color = Color.Magenta,
                     fontWeight = FontWeight.Bold
                 )
            }
        }
        
        Text(
            text = user.role.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = PrimaryAccent,
            fontWeight = FontWeight.Bold
        )
         Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${user.totalPoints} PTS",
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun BadgeItem(userBadge: UserBadge) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(DarkSurface, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        if (userBadge.badge.iconUrl != null) {
             AsyncImage(
                model = userBadge.badge.iconUrl,
                contentDescription = userBadge.badge.name,
                modifier = Modifier.size(48.dp)
            )
        } else {
             Box(Modifier.size(48.dp).background(Color.Gray, CircleShape))
        }
       
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = userBadge.badge.name,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun BadgeRow(badge: com.team78.app.data.model.Badge, isUnlocked: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurface, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
             if (badge.iconUrl != null) {
                 AsyncImage(
                    model = badge.iconUrl,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    alpha = if (isUnlocked) 1f else 0.3f,
                    colorFilter = if (!isUnlocked) androidx.compose.ui.graphics.ColorFilter.tint(Color.Gray, androidx.compose.ui.graphics.BlendMode.SrcIn) else null
                )
            } else {
                 Box(Modifier.size(48.dp).background(if (isUnlocked) Color.Magenta else Color.Gray, CircleShape))
            }
            
            if (!isUnlocked) {
                Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.LightGray, modifier = Modifier.size(24.dp))
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column {
            Text(
                text = badge.name,
                style = MaterialTheme.typography.labelLarge,
                color = if (isUnlocked) Color.White else Color.Gray,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = badge.condition ?: "Keep participating to unlock.",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
        }
    }
}
