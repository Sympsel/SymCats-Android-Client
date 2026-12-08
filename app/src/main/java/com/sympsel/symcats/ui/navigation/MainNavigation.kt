package com.sympsel.symcats.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.sympsel.symcats.ui.mock.MockData
import com.sympsel.symcats.ui.screen.admin.AdminDashboardScreen
import com.sympsel.symcats.ui.screen.admin.ReviewDetailScreen
import com.sympsel.symcats.ui.screen.adoption.AdoptionFormScreen
import com.sympsel.symcats.ui.screen.adoption.ApplicationsScreen
import com.sympsel.symcats.ui.screen.announcement.AnnouncementsScreen
import com.sympsel.symcats.ui.screen.consultation.ConsultationScreen
import com.sympsel.symcats.ui.screen.home.HomeScreen
import com.sympsel.symcats.ui.screen.pet.PetDetailScreen
import com.sympsel.symcats.ui.screen.pet.PetListScreen
import com.sympsel.symcats.ui.screen.profile.ProfileScreen
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymPrimary
import com.sympsel.symcats.ui.theme.SymSurface

/**
 * 标签页
 */
private enum class MainTab(
    val title: String,
    val icon: ImageVector
) {
    HOME("首页", Icons.Default.Home),
    PETS("宠物", Icons.Default.Favorite),
    APPLICATIONS("申请", Icons.AutoMirrored.Filled.List),
    ANNOUNCEMENTS("公告", Icons.Default.Notifications),
    PROFILE("我的", Icons.Default.Person)
}

/**
 * 子页面
 */
private enum class OverlayScreen {
    PET_DETAIL,
    ADOPTION_FORM,
    CONSULTATION,
    ADMIN_DASHBOARD,
    REVIEW_DETAIL
}

@Composable
fun MainScreenWithBottomNav() {
    var selectedTabName by rememberSaveable {
        mutableStateOf(MainTab.HOME.name)
    }
    var overlayName by rememberSaveable {
        mutableStateOf<String?>(null)
    }
    var selectedPetId by rememberSaveable {
        mutableStateOf(MockData.pets.first().id)
    }

    val selectedTab = MainTab.valueOf(selectedTabName)
    val overlay = overlayName?.let(OverlayScreen::valueOf)
    val selectedPet = MockData.pets.firstOrNull { it.id == selectedPetId }
        ?: MockData.pets.first()

    fun closeOverlay() {
        overlayName = null
    }

    BackHandler(enabled = overlay != null) {
        overlayName = when (overlay) {
            OverlayScreen.ADOPTION_FORM -> OverlayScreen.PET_DETAIL.name
            OverlayScreen.REVIEW_DETAIL -> OverlayScreen.ADMIN_DASHBOARD.name
            else -> null
        }
    }

    Scaffold(
        containerColor = GlobalBackgroundColor,
        bottomBar = {
            if (overlay == null) {
                NavigationBar(
                    containerColor = SymSurface,
                    tonalElevation = 0.dp
                ) {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTabName = tab.name },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SymPrimary,
                                selectedTextColor = SymPrimary,
                                indicatorColor = SymPrimary.copy(alpha = 0.1f),
                                unselectedIconColor = Color(0xFF88968F),
                                unselectedTextColor = Color(0xFF88968F)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (overlay) {
                OverlayScreen.PET_DETAIL -> PetDetailScreen(
                    pet = selectedPet,
                    onBack = { closeOverlay() },
                    onApply = {
                        overlayName = OverlayScreen.ADOPTION_FORM.name
                    }
                )
                OverlayScreen.ADOPTION_FORM -> AdoptionFormScreen(
                    pet = selectedPet,
                    onBack = {
                        overlayName = OverlayScreen.PET_DETAIL.name
                    },
                    onSubmit = {
                        selectedTabName = MainTab.APPLICATIONS.name
                        closeOverlay()
                    }
                )
                OverlayScreen.CONSULTATION -> ConsultationScreen(
                    onBack = { closeOverlay() }
                )
                OverlayScreen.ADMIN_DASHBOARD -> AdminDashboardScreen(
                    onBack = { closeOverlay() },
                    onReviewClick = {
                        overlayName = OverlayScreen.REVIEW_DETAIL.name
                    }
                )
                OverlayScreen.REVIEW_DETAIL -> ReviewDetailScreen(
                    review = MockData.pendingReview,
                    onBack = {
                        overlayName = OverlayScreen.ADMIN_DASHBOARD.name
                    },
                    onResolved = {
                        overlayName = OverlayScreen.ADMIN_DASHBOARD.name
                    }
                )
                null -> when (selectedTab) {
                    MainTab.HOME -> HomeScreen(
                        onPetClick = { pet ->
                            selectedPetId = pet.id
                            overlayName = OverlayScreen.PET_DETAIL.name
                        },
                        onSearchClick = {
                            selectedTabName = MainTab.PETS.name
                        }
                    )
                    MainTab.PETS -> PetListScreen(
                        onPetClick = { pet ->
                            selectedPetId = pet.id
                            overlayName = OverlayScreen.PET_DETAIL.name
                        }
                    )
                    MainTab.APPLICATIONS -> ApplicationsScreen()
                    MainTab.ANNOUNCEMENTS -> AnnouncementsScreen()
                    MainTab.PROFILE -> ProfileScreen(
                        onApplicationsClick = {
                            selectedTabName = MainTab.APPLICATIONS.name
                        },
                        onConsultationClick = {
                            overlayName = OverlayScreen.CONSULTATION.name
                        },
                        onAnnouncementsClick = {
                            selectedTabName = MainTab.ANNOUNCEMENTS.name
                        },
                        onAdminClick = {
                            overlayName = OverlayScreen.ADMIN_DASHBOARD.name
                        }
                    )
                }
            }
        }
    }
}
