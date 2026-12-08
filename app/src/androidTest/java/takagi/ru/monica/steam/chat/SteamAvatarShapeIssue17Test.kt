package takagi.ru.monica.steam.chat

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import com.monica.telegramchat.SteamAvatarView
import com.monica.telegramchat.upstream.UserCell
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.steam.SteamComposeFixtureActivity
import takagi.ru.monica.steam.friends.chat.telegram.TelegramNativeContactRow
import takagi.ru.monica.steam.friends.domain.SteamFriend
import takagi.ru.monica.steam.friends.domain.SteamFriendRelationship

class SteamAvatarShapeIssue17Test {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()

    @Test fun avatarOpensProfileAndRowKeepsItsOwnAction() {
        var profiles = 0
        var rows = 0
        compose.setContent { MaterialTheme {
            TelegramNativeContactRow(
                friend = SteamFriend("76561198000000001", SteamFriendRelationship.FRIEND, personaName = "Synthetic friend"),
                status = "Offline", onClick = { rows++ }, onAvatarClick = { profiles++ }
            )
        } }
        onView(isAssignableFrom(SteamAvatarView::class.java)).perform(click())
        compose.runOnIdle { assertEquals(1, profiles); assertEquals(0, rows) }
        onView(isAssignableFrom(UserCell::class.java)).perform(click())
        compose.runOnIdle { assertEquals(1, profiles); assertEquals(1, rows) }
    }

    @Test fun nativeChatAvatarCanSwitchBetweenSquareRoundedAndCircle() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync {
            val avatar = SteamAvatarView(instrumentation.targetContext)
            avatar.layout(0, 0, 64, 64)
            avatar.setInitials("", Color.BLUE, Color.WHITE)
            val photo = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.GREEN) }
            avatar.setBitmap(photo)
            val rendered = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
            for (radius in listOf(-1, 0, 12, 0, -1)) {
                rendered.eraseColor(Color.TRANSPARENT)
                avatar.setRoundRadius(radius)
                avatar.draw(Canvas(rendered))
                assertEquals("Avatar centre remains filled", Color.GREEN, rendered.getPixel(32, 32))
                assertEquals("Radius $radius clips the actual bitmap", if (radius == 0) 255 else 0,
                    Color.alpha(rendered.getPixel(0, 0)))
            }
            avatar.setBitmap(null)
            photo.recycle()
            rendered.recycle()
        }
    }
}
