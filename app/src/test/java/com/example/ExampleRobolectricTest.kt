package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AuthOperationResult
import com.example.data.PreferencesRepository
import com.example.data.UserScholarRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Al-Fatwa AI", appName)
    }

    @Test
    fun `guest mode default and local signup signin flow`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = PreferencesRepository(context)

        val initial = repo.preferences.first()
        assertFalse(initial.accountSession.isSignedIn)

        val signUpResult = repo.signUpLocal(
            fullName = "Zia Khalid",
            email = "zia@example.com",
            password = "secret123",
            role = UserScholarRole.STUDENT
        )
        assertTrue(signUpResult is AuthOperationResult.Success)
        val afterSignUp = repo.preferences.first()
        assertTrue(afterSignUp.accountSession.isSignedIn)
        assertEquals("Zia Khalid", afterSignUp.accountSession.fullName)

        repo.signOutToGuest()
        val afterSignOut = repo.preferences.first()
        assertFalse(afterSignOut.accountSession.isSignedIn)

        val badSignIn = repo.signInLocal("zia@example.com", "wrongpass")
        assertTrue(badSignIn is AuthOperationResult.Error)

        val goodSignIn = repo.signInLocal("zia@example.com", "secret123")
        assertTrue(goodSignIn is AuthOperationResult.Success)
        val afterSignIn = repo.preferences.first()
        assertTrue(afterSignIn.accountSession.isSignedIn)
        assertEquals(UserScholarRole.STUDENT, afterSignIn.accountSession.role)
    }
}
