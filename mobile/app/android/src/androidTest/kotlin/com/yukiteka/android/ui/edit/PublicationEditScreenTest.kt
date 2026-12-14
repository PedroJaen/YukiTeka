package com.yukiteka.android.ui.edit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yukiteka.R
import com.yukiteka.android.ui.theme.YukiTekaTheme
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.validation.ValidationCode
import com.yukiteka.shared.validation.ValidationIssue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PublicationEditScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun string(id: Int, vararg args: Any): String = context.getString(id, *args)

    @Test
    fun titleValidationIssueIsRendered() {
        val state = PublicationEditUiState(
            isNew = true,
            issues = listOf(
                ValidationIssue(
                    field = "title",
                    code = ValidationCode.REQUIRED,
                    message = "Title is required.",
                ),
            ),
        )

        compose.setContent {
            YukiTekaTheme {
                PublicationEditScreen(
                    state = state,
                    onFormChange = {},
                    onSave = {},
                    onBack = {},
                    onRetry = {},
                )
            }
        }

        compose.onNodeWithText(string(R.string.validation_required)).assertIsDisplayed()
    }

    @Test
    fun saveActionInvokesCallback() {
        var saved = false
        compose.setContent {
            YukiTekaTheme {
                PublicationEditScreen(
                    state = PublicationEditUiState(isNew = true),
                    onFormChange = {},
                    onSave = { saved = true },
                    onBack = {},
                    onRetry = {},
                )
            }
        }

        compose.onNode(
            hasText(string(R.string.action_save)) and hasAnyAncestor(hasScrollAction()),
        ).performScrollTo().performClick()
        compose.waitForIdle()

        assertTrue(saved)
    }

    @Test
    fun loadFailureOffersRetry() {
        var retried = false
        compose.setContent {
            YukiTekaTheme {
                PublicationEditScreen(
                    state = PublicationEditUiState(isNew = false, loadFailed = true),
                    onFormChange = {},
                    onSave = {},
                    onBack = {},
                    onRetry = { retried = true },
                )
            }
        }

        compose.onNodeWithText(string(R.string.edit_load_error)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.action_retry)).performClick()

        assertTrue(retried)
    }

    @Test
    fun saveFailureIsShown() {
        compose.setContent {
            YukiTekaTheme {
                PublicationEditScreen(
                    state = PublicationEditUiState(
                        isNew = true,
                        saveFailed = true,
                        form = PublicationForm(title = "Dune"),
                    ),
                    onFormChange = {},
                    onSave = {},
                    onBack = {},
                    onRetry = {},
                )
            }
        }

        compose.onNodeWithText(string(R.string.edit_save_error))
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun unitHeaderUsesTheVolumeLabel() {
        compose.setContent {
            YukiTekaTheme {
                PublicationEditScreen(
                    state = PublicationEditUiState(
                        isNew = true,
                        form = PublicationForm(
                            kind = PublicationKind.COLLECTION,
                            units = listOf(UnitForm(label = "7")),
                        ),
                    ),
                    onFormChange = {},
                    onSave = {},
                    onBack = {},
                    onRetry = {},
                )
            }
        }

        compose.onNodeWithText(string(R.string.edit_unit_number, "7"))
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun bulkAddActionIsAvailableForCollections() {
        compose.setContent {
            YukiTekaTheme {
                PublicationEditScreen(
                    state = PublicationEditUiState(
                        isNew = true,
                        form = PublicationForm(
                            kind = PublicationKind.COLLECTION,
                            units = listOf(UnitForm(label = "1")),
                        ),
                    ),
                    onFormChange = {},
                    onSave = {},
                    onBack = {},
                    onRetry = {},
                )
            }
        }

        compose.onNodeWithText(string(R.string.edit_add_multiple_units))
            .performScrollTo()
    }
}
