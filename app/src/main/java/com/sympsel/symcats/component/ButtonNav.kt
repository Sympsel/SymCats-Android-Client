package com.sympsel.symcats.component;

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember

import androidx.compose.material.icons.Icons;
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItemDefaults;
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector;

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun MainScreenWithBottomNav() {
    // 2. 声明导航列表
    val navItems = listOf(
        BottomNavItem("首页", Icons.Default.Home, "home"),
        BottomNavItem("搜索", Icons.Default.Search, "search"),
        BottomNavItem("我的", Icons.Default.Person, "profile")
    )

    // 3. 记录当前选中的索引
    var selectedItemIndex by remember {
        mutableIntStateOf(0)
    }

    // 4. 使用 Scaffold 构建页面
    Scaffold(
        bottomBar = {
            NavigationBar {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = selectedItemIndex == index,
                        onClick = {
                            selectedItemIndex = index // 切换状态
                        },
                        // 定制选中时的颜色（可选）
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xff1ea39e),
                            selectedTextColor = Color(0xff1ea39e),
                            indicatorColor = Color(0xff1ea39e).copy(alpha = 0.1f) // 选中背景胶囊色
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        // 5. 内容区域：根据 selectedItemIndex 切换显示不同的页面
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding), // 防止被底部导航栏遮挡
            contentAlignment = Alignment.Center
        ) {
            when (selectedItemIndex) {
                0 -> Text("首页内容")
                1 -> Text("搜索页面内容")
                2 -> Text("个人中心内容")
            }
        }
    }
}
