package com.example.moneytrackerai.shared.component.image

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.moneytrackerai.core.designsystem.MtTheme
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ImageSourceBottomSheetTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sheetDisplaysActionsAndEmitsCallbacks() {
        val galleryClicked = AtomicBoolean(false)
        val cameraClicked = AtomicBoolean(false)
        val closeClicked = AtomicBoolean(false)

        composeRule.setContent {
            MtTheme {
                ImageSourceBottomSheet(
                    visible = true,
                    title = "Add bill image",
                    subtitle = "Choose how you want to add your bill image",
                    onDismiss = { closeClicked.set(true) },
                    onPickFromGallery = { galleryClicked.set(true) },
                    onTakePhoto = { cameraClicked.set(true) },
                )
            }
        }

        composeRule.onNodeWithTag(ImageSourceTestTags.BottomSheet).assertIsDisplayed()
        composeRule.onNodeWithText("Add bill image").assertIsDisplayed()
        composeRule.onNodeWithTag(ImageSourceTestTags.PickGalleryButton)
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithTag(ImageSourceTestTags.TakePhotoButton)
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithTag(ImageSourceTestTags.CloseButton)
            .assertIsDisplayed()
            .performClick()

        composeRule.runOnIdle {
            assertTrue(galleryClicked.get())
            assertTrue(cameraClicked.get())
            assertTrue(closeClicked.get())
        }
    }
}
