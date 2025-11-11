package com.kharcha.app
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kharcha.app.ui.screens.HomeScreen
import com.kharcha.app.ui.theme.KharchaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
@get:Rule
val composeTestRule = createComposeRule()
@Test
fun testHomeScreenDisplayed() {
composeTestRule.setContent {
KharchaTheme {
val navController = rememberNavController()
HomeScreen(navController = navController)
}
}
composeTestRule.onNodeWithText("Kharcha").assertIsDisplayed()
}
}
