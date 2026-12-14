package com.yukiteka.android.ui.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yukiteka.R
import com.yukiteka.android.testPublication
import com.yukiteka.android.ui.theme.YukiTekaTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PublicationDetailScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun string(id: Int): String = context.getString(id)

    @Test
    fun showsBibliographicAndPersonalData() {
        val publication = testPublication()
        compose.setContent {
            YukiTekaTheme {
                PublicationDetailScreen(
                    state = DetailUiState(publication = publication, isLoading = false),
                    onBack = {},
                    onEdit = {},
                    onDelete = {},
                    onRetry = {},
                )
            }
        }

        compose.onNodeWithText(publication.title).assertIsDisplayed()
        compose.onNodeWithText(publication.authors.single()).assertIsDisplayed()
        compose.onNodeWithText(publication.publisher!!).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.detail_section_personal)).assertIsDisplayed()
    }

    @Test
    fun deleteRequiresConfirmation() {
        var deleted = false
        val publication = testPublication()
        compose.setContent {
            YukiTekaTheme {
                PublicationDetailScreen(
                    state = DetailUiState(publication = publication, isLoading = false),
                    onBack = {},
                    onEdit = {},
                    onDelete = { deleted = true },
                    onRetry = {},
                )
            }
        }

        compose.onNodeWithText(string(R.string.action_delete)).performClick()

        compose.onNodeWithText(string(R.string.detail_delete_title)).assertIsDisplayed()
        assertTrue(!deleted)

        compose.onNode(
            hasAnyAncestor(isDialog()) and
                androidx.compose.ui.test.hasText(string(R.string.action_delete)),
        ).performClick()

        assertTrue(deleted)
    }

    @Test
    fun missingPublicationShowsNotFound() {
        compose.setContent {
            YukiTekaTheme {
                PublicationDetailScreen(
                    state = DetailUiState(publication = null, isLoading = false),
                    onBack = {},
                    onEdit = {},
                    onDelete = {},
                    onRetry = {},
                )
            }
        }

        compose.onNodeWithText(string(R.string.detail_not_found)).assertIsDisplayed()
    }
}
