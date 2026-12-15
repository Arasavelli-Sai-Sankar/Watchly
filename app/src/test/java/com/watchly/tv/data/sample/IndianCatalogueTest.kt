package com.watchly.tv.data.sample

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IndianCatalogueTest {
    private val indianMovies = SampleRepository.all.filter { it.isIndianMovie }

    @Test
    fun preservesExistingInternationalMoviesAndShows() {
        assertTrue(SampleRepository.all.any { it.id == 1 && it.title == "Dune: Part Two" })
        assertTrue(SampleRepository.all.any { it.id == 101 && it.title == "Stranger Things" && it.isShow })
    }

    @Test
    fun hasAtLeastFiveMoviesForEachRequestedLanguage() {
        val languages = listOf("Hindi", "Telugu", "Tamil", "Malayalam", "Kannada", "Marathi", "Bengali", "Punjabi")
        languages.forEach { language ->
            assertTrue("Expected at least five $language movies", indianMovies.count { it.originalLanguage == language } >= 5)
        }
    }

    @Test
    fun everyIndianSampleMovieHasIndiaAsProductionCountry() {
        assertTrue(indianMovies.isNotEmpty())
        assertTrue(indianMovies.all { it.productionCountry == "India" && !it.isShow })
    }

    @Test
    fun hindiCategoryContainsOnlyHindiOriginalIndianMovies() {
        val hindi = indianMovies.filter { it.originalLanguage == "Hindi" }
        assertEquals(5, hindi.size)
        assertTrue(hindi.all { it.productionCountry == "India" })
    }

    @Test
    fun otherRegionalCinemaHasNonHindiIndianLanguages() {
        val other = indianMovies.filter { it.originalLanguage in setOf("Assamese", "Gujarati") }
        assertTrue(other.size >= 5)
        assertTrue(other.all { it.productionCountry == "India" && it.originalLanguage != "Hindi" })
    }
}
