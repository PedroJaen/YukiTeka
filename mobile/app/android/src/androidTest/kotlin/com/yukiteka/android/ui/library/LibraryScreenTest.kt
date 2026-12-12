package com.yukiteka.android.ui.library

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yukiteka.R
import com.yukiteka.android.testPublication
import com.yukiteka.android.ui.theme.YukiTekaTheme
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.query.PublicationQuery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LibraryScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun string(id: Int): String = context.getString(id)

    @Test
    fun emptyLibraryShowsMessageAndAddsPublication() {
        var added = false
        compose.setContent {
            YukiTekaTheme {
                LibraryScreen(
                    state = LibraryUiState(isLoading = false),
                    onSearchChange = {},
                    onToggleType = {},
                    onToggleStatus = {},
                    onSortChange = {},
                    onClearFilters = {},
                    onAdd = { added = true },
                    onOpen = {},
                    onRetry = {},
                )
            }
        }

        compose.onNodeWithText(string(R.string.library_empty_title)).assertIsDisplayed()
        compose.onAllNodesWithText(string(R.string.action_add))[0].performClick()

        assertTrue(added)
    }

    @Test
    fun listShowsPublicationAndOpensDetail() {
        val publication = testPublication()
        var openedId: String? = null
        compose.setContent {
            YukiTekaTheme {
                LibraryScreen(
                    state = LibraryUiState(
                        publications = listOf(publication),
                        isLoading = false,
                    ),
                    onSearchChange = {},
                    onToggleType = {},
                    onToggleStatus = {},
                    onSortChange = {},
                    onClearFilters = {},
                    onAdd = {},
                    onOpen = { openedId = it },
                    onRetry = {},
                )
            }
        }

        compose.onNodeWithText(publication.title).assertIsDisplayed()
        compose.onNodeWithText(publication.authors.single()).assertIsDisplayed()
        compose.onNodeWithText(publication.title).performClick()

        assertEquals(publication.id, openedId)
    }

    @Test
    fun searchFieldForwardsTypedText() {
        var search = ""
        compose.setContent {
            YukiTekaTheme {
                LibraryScreen(
                    state = LibraryUiState(isLoading = false),
                    onSearchChange = { search = it },
                    onToggleType = {},
                    onToggleStatus = {},
                    onSortChange = {},
                    onClearFilters = {},
                    onAdd = {},
                    onOpen = {},
                    onRetry = {},
                )
            }
        }

        compose.onNode(hasSetTextAction()).performTextInput("manga")

        assertEquals("manga", search)
    }

    @Test
    fun activeFilterStateIsVisibleAndCanBeCleared() {
        var cleared = false
        compose.setContent {
            YukiTekaTheme {
                LibraryScreen(
                    state = LibraryUiState(
                        query = PublicationQuery(
                            search = "missing",
                            types = setOf(PublicationType.MANGA),
                            statuses = setOf(ReadingStatus.UNREAD),
                        ),
                        publications = emptyList(),
                        isLoading = false,
                    ),
                    onSearchChange = {},
                    onToggleType = {},
                    onToggleStatus = {},
                    onSortChange = {},
                    onClearFilters = { cleared = true },
                    onAdd = {},
                    onOpen = {},
                    onRetry = {},
                )
            }
        }

        compose.onNodeWithText(string(R.string.library_no_results_title)).assertIsDisplayed()
        compose.onAllNodesWithText(string(R.string.action_clear_filters))[0].performClick()

        assertTrue(cleared)
    }
}
