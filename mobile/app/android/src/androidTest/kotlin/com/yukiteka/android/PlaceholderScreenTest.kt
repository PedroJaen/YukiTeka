package com.yukiteka.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yukiteka.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaceholderScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun showsThePlaceholderTitle() {
        val title = composeRule.activity.getString(R.string.placeholder_title)
        composeRule.onNodeWithText(title).assertIsDisplayed()
    }

    @Test
    fun showsTheApplicationName() {
        composeRule.onNodeWithText("YukiTeka").assertIsDisplayed()
    }
}
