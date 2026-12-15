package com.watchly.tv

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.watchly.tv.data.remote.ApiClient
import com.watchly.tv.data.remote.HealthApi
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @Test
    fun useAppContext() {
        val appContext =
            InstrumentationRegistry.getInstrumentation().targetContext

        assertEquals("com.watchly.tv", appContext.packageName)
    }

    @Test
    fun backendHealthEndpointIsReachable() = runBlocking {
        val api = ApiClient.retrofit.create(HealthApi::class.java)

        val response = api.checkHealth()

        assertTrue(
            "Backend returned HTTP ${response.code()}",
            response.isSuccessful
        )

        assertEquals("UP", response.body()?.status)
    }
}