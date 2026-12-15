package com.watchly.tv.data.sample

import com.watchly.tv.data.model.*

/** Swap SampleRepository for a backend-backed implementation later. */
interface ContentRepository {
    val all: List<Content>
    fun byId(id: Int): Content
    fun cast(id: Int): List<CastMember>
    fun episodes(season: Int): List<Episode>
    val seasons: List<Int>
}

object SampleRepository : ContentRepository {
    private fun m(
        id: Int,
        title: String,
        year: Int,
        rating: Double,
        genres: String,
        color: Long,
        overview: String,
        minutes: Int = 120,
        language: String = "",
        country: String = "",
        originalTitle: String = title
    ) = Content(
        id = id,
        title = title,
        isShow = false,
        year = year,
        rating = rating,
        genres = genres.split(","),
        minutes = minutes,
        color = color,
        overview = overview,
        originalLanguage = language,
        productionCountry = country,
        originalTitle = originalTitle
    )

    private fun s(id: Int, title: String, year: Int, rating: Double, genres: String, color: Long, overview: String, status: String = "") =
        Content(id, title, true, year, rating, genres.split(","), 45, color, overview, status)

    override val all = listOf(
        m(1, "Dune: Part Two", 2024, 8.2, "Sci-Fi,Action", 0xFF92400E, "Paul Atreides joins the Fremen and weighs revenge against a terrible future."),
        m(2, "Oppenheimer", 2023, 8.1, "Drama", 0xFF7C2D12, "The physicist who led the atomic bomb project faces what he helped create."),
        m(3, "The Batman", 2022, 7.7, "Thriller,Action", 0xFF7F1D1D, "A young Batman follows a killer’s riddles into Gotham’s corruption."),
        m(4, "Coco", 2017, 8.2, "Animation,Family", 0xFF6D28D9, "A boy who loves music crosses into the Land of the Dead."),
        m(5, "Parasite", 2019, 8.5, "Thriller,Drama", 0xFF14532D, "A struggling family works its way into a wealthy household."),
        m(6, "Barbie", 2023, 7.0, "Comedy", 0xFFBE185D, "Barbie leaves her perfect world to find out what is wrong."),
        m(7, "Mad Max: Fury Road", 2015, 7.6, "Action", 0xFFB45309, "A desert escape turns into a long, furious chase."),
        m(8, "Interstellar", 2014, 8.4, "Sci-Fi,Drama", 0xFF1E3A8A, "Explorers travel through a wormhole to find humanity a new home."),

        // Indian sample movies. A rating of 0.0 means no verified rating is supplied yet.
        // Hindi / Bollywood
        m(201, "Dangal", 2016, 0.0, "Drama,Sport", 0xFF78350F, "A former wrestler trains his daughters to compete in wrestling.", 161, "Hindi", "India"),
        m(202, "3 Idiots", 2009, 0.0, "Comedy,Drama", 0xFF166534, "Three engineering students question pressure, expectations and the meaning of success.", 170, "Hindi", "India"),
        m(203, "Queen", 2013, 0.0, "Comedy,Drama", 0xFF9D174D, "A young woman takes her planned honeymoon trip alone and discovers independence.", 146, "Hindi", "India"),
        m(204, "Lagaan", 2001, 0.0, "Drama,Sport", 0xFF92400E, "Villagers challenge colonial officers to a high-stakes cricket match.", 224, "Hindi", "India"),
        m(205, "Andhadhun", 2018, 0.0, "Thriller,Crime", 0xFF312E81, "A pianist becomes entangled in a murder mystery built around deception.", 139, "Hindi", "India"),

        // Telugu cinema
        m(206, "RRR", 2022, 0.0, "Action,Drama", 0xFF9A3412, "Two revolutionaries form a powerful friendship while fighting colonial rule.", 187, "Telugu", "India"),
        m(207, "Baahubali: The Beginning", 2015, 0.0, "Action,Fantasy", 0xFF1D4ED8, "A young man discovers his connection to a legendary kingdom.", 159, "Telugu", "India"),
        m(208, "Baahubali 2: The Conclusion", 2017, 0.0, "Action,Drama", 0xFF1E40AF, "The story reveals the events behind the fall of a great king.", 167, "Telugu", "India"),
        m(209, "Eega", 2012, 0.0, "Fantasy,Action", 0xFF047857, "A murdered man returns as a housefly to seek justice and protect his love.", 134, "Telugu", "India"),
        m(210, "Arjun Reddy", 2017, 0.0, "Romance,Drama", 0xFF7F1D1D, "A brilliant but self-destructive surgeon struggles after a difficult breakup.", 186, "Telugu", "India"),

        // Tamil cinema
        m(211, "Jai Bhim", 2021, 0.0, "Drama,Crime", 0xFF0F766E, "A lawyer fights for justice for a tribal woman whose husband has disappeared in police custody.", 164, "Tamil", "India"),
        m(212, "Vikram", 2022, 0.0, "Action,Thriller", 0xFF334155, "A special investigation uncovers a dangerous network of criminals.", 175, "Tamil", "India"),
        m(213, "Kaithi", 2019, 0.0, "Action,Thriller", 0xFF7C2D12, "An ex-convict races through one night to help police protect a group of officers.", 145, "Tamil", "India"),
        m(214, "Asuran", 2019, 0.0, "Action,Drama", 0xFF854D0E, "A farmer must protect his family amid a violent land conflict.", 141, "Tamil", "India"),
        m(215, "Soorarai Pottru", 2020, 0.0, "Drama", 0xFF1D4ED8, "An ambitious man works to make air travel accessible to ordinary people.", 153, "Tamil", "India"),

        // Malayalam cinema
        m(216, "Drishyam", 2013, 0.0, "Thriller,Crime", 0xFF166534, "A family man uses careful planning to protect his family after an unexpected incident.", 164, "Malayalam", "India"),
        m(217, "Premam", 2015, 0.0, "Romance,Comedy", 0xFFBE185D, "A young man's experiences of love change as he moves through different stages of life.", 156, "Malayalam", "India"),
        m(218, "Bangalore Days", 2014, 0.0, "Drama,Romance", 0xFF0E7490, "Three cousins move to Bangalore and navigate friendship, family and relationships.", 171, "Malayalam", "India"),
        m(219, "Kumbalangi Nights", 2019, 0.0, "Drama", 0xFF0F766E, "Four brothers living in a fishing village face family tensions and personal change.", 135, "Malayalam", "India"),
        m(220, "Manjummel Boys", 2024, 0.0, "Thriller,Adventure", 0xFF1E3A8A, "A group of friends face a desperate rescue mission during a trip.", 135, "Malayalam", "India"),

        // Kannada cinema
        m(221, "Kantara", 2022, 0.0, "Action,Drama", 0xFF9A3412, "A conflict over land and tradition brings a village's beliefs to the forefront.", 148, "Kannada", "India"),
        m(222, "777 Charlie", 2022, 0.0, "Adventure,Drama", 0xFF92400E, "A lonely factory worker's life changes after a dog enters it.", 164, "Kannada", "India"),
        m(223, "K.G.F: Chapter 1", 2018, 0.0, "Action,Crime", 0xFF713F12, "A determined man enters a powerful gold-mining empire.", 156, "Kannada", "India"),
        m(224, "K.G.F: Chapter 2", 2022, 0.0, "Action,Crime", 0xFF78350F, "Rocky faces new enemies while holding power over the Kolar Gold Fields.", 168, "Kannada", "India"),
        m(225, "Lucia", 2013, 0.0, "Thriller,Drama", 0xFF4338CA, "A cinema usher experiences a blurred boundary between dreams and reality.", 135, "Kannada", "India"),

        // Marathi cinema
        m(226, "Sairat", 2016, 0.0, "Romance,Drama", 0xFFBE123C, "Two teenagers from different social backgrounds fall in love and face opposition.", 174, "Marathi", "India"),
        m(227, "Natsamrat", 2016, 0.0, "Drama", 0xFF7C2D12, "A celebrated stage actor confronts family conflict after retirement.", 166, "Marathi", "India"),
        m(228, "Fandry", 2013, 0.0, "Drama", 0xFF365314, "A teenager's first love is shaped by social inequality in his village.", 104, "Marathi", "India"),
        m(229, "Court", 2014, 0.0, "Drama", 0xFF475569, "A courtroom case exposes the everyday workings of the justice system.", 116, "Marathi", "India"),
        m(230, "Elizabeth Ekadashi", 2014, 0.0, "Drama,Family", 0xFF0F766E, "Two children try to save their family's bicycle-rickshaw from being sold.", 90, "Marathi", "India"),

        // Bengali cinema
        m(231, "Pather Panchali", 1955, 0.0, "Drama", 0xFF854D0E, "A young boy and his family experience everyday life in a rural Bengali village.", 125, "Bengali", "India"),
        m(232, "Apur Sansar", 1959, 0.0, "Drama,Romance", 0xFF1D4ED8, "A young writer begins a new chapter of life after an unexpected marriage.", 105, "Bengali", "India"),
        m(233, "Charulata", 1964, 0.0, "Drama,Romance", 0xFF7C2D12, "A lonely woman in nineteenth-century Calcutta develops a close intellectual bond with a relative.", 117, "Bengali", "India"),
        m(234, "Chokher Bali", 2003, 0.0, "Drama,Romance", 0xFF9D174D, "A widow's arrival changes the relationships within a Bengali household.", 167, "Bengali", "India"),
        m(235, "Praktan", 2016, 0.0, "Drama,Romance", 0xFF0E7490, "Former spouses unexpectedly meet during a train journey.", 119, "Bengali", "India"),

        // Punjabi cinema
        m(236, "Carry On Jatta", 2012, 0.0, "Comedy", 0xFFB45309, "A man's plan to marry leads to a series of comic misunderstandings.", 140, "Punjabi", "India"),
        m(237, "Jatt & Juliet", 2012, 0.0, "Comedy,Romance", 0xFFBE185D, "Two very different people travel to Canada and find themselves drawn together.", 140, "Punjabi", "India"),
        m(238, "Punjab 1984", 2014, 0.0, "Drama", 0xFF7F1D1D, "A mother searches for her missing son during a turbulent period in Punjab.", 159, "Punjabi", "India"),
        m(239, "Angrej", 2015, 0.0, "Romance,Drama", 0xFF166534, "A young man navigates love and tradition in pre-partition Punjab.", 139, "Punjabi", "India"),
        m(240, "Qismat", 2018, 0.0, "Romance,Drama", 0xFF4338CA, "A student's life changes after he falls in love while away from home.", 137, "Punjabi", "India"),

        // Other Indian regional cinema (Assamese and Gujarati examples)
        m(241, "Village Rockstars", 2017, 0.0, "Drama", 0xFF365314, "A young girl in rural Assam dreams of forming a rock band.", 87, "Assamese", "India"),
        m(242, "Kothanodi", 2015, 0.0, "Drama,Fantasy", 0xFF7C2D12, "Four folktale-inspired stories explore fear, family and the supernatural in Assam.", 120, "Assamese", "India"),
        m(243, "Aamis", 2019, 0.0, "Drama,Romance,Thriller", 0xFF991B1B, "An unusual friendship develops into an unsettling story of desire and obsession.", 108, "Assamese", "India"),
        m(244, "Hellaro", 2019, 0.0, "Drama,Music", 0xFF9D174D, "Women in a drought-stricken Gujarati village find expression through dance.", 121, "Gujarati", "India"),
        m(245, "Reva", 2018, 0.0, "Drama", 0xFF0F766E, "A young man travels along the Narmada and begins a journey of self-discovery.", 123, "Gujarati", "India"),
        s(101, "Stranger Things", 2016, 8.6, "Thriller,Sci-Fi", 0xFF7F1D1D, "A boy’s disappearance exposes strange forces in a small town.", "Airing"),
        s(102, "The Bear", 2022, 8.2, "Comedy,Drama", 0xFF1E40AF, "A fine-dining chef takes over his family’s sandwich shop."),
        s(103, "The Pitt", 2025, 8.6, "Drama", 0xFF065F46, "One hospital emergency shift, told hour by hour.", "Airing"),
        s(104, "The Mandalorian", 2019, 8.4, "Sci-Fi,Action", 0xFF374151, "A lone bounty hunter protects a very unusual child.", "Airing"),
        s(105, "Wednesday", 2022, 8.3, "Family,Comedy", 0xFF4C1D95, "Wednesday Addams investigates mysteries at her new school."),
        s(106, "Harry Potter", 2026, 0.0, "Family,Drama", 0xFF78350F, "A new series adaptation of the boy wizard’s first years.", "Upcoming"),
        s(107, "Neuromancer", 2027, 0.0, "Sci-Fi,Drama", 0xFF831843, "A washed-up hacker is hired for one dangerous job.", "Upcoming")
    )

    private val casts = mapOf(
        1 to "Timothée Chalamet,Zendaya,Rebecca Ferguson,Austin Butler",
        2 to "Cillian Murphy,Emily Blunt,Robert Downey Jr.,Matt Damon",
        3 to "Robert Pattinson,Zoë Kravitz,Paul Dano,Colin Farrell",
        4 to "Anthony Gonzalez,Gael García Bernal,Benjamin Bratt",
        5 to "Song Kang-ho,Choi Woo-shik,Park So-dam,Cho Yeo-jeong",
        6 to "Margot Robbie,Ryan Gosling,America Ferrera",
        7 to "Tom Hardy,Charlize Theron,Nicholas Hoult",
        8 to "Matthew McConaughey,Anne Hathaway,Jessica Chastain",
        101 to "Millie Bobby Brown,Finn Wolfhard,Winona Ryder,David Harbour",
        102 to "Jeremy Allen White,Ayo Edebiri,Ebon Moss-Bachrach",
        103 to "Noah Wyle,Katherine LaNasa,Patrick Ball",
        104 to "Pedro Pascal,Katee Sackhoff,Carl Weathers",
        105 to "Jenna Ortega,Emma Myers,Gwendoline Christie",
        106 to "Dominic McLaughlin,Arabella Stanton,Alastair Stout,John Lithgow",
        107 to "Callum Turner,Briana Middleton"
    )

    val genres = all.flatMap { it.genres }.distinct()
    override fun byId(id: Int) = all.first { it.id == id }
    override fun cast(id: Int): List<CastMember> {
        return casts[id]
            ?.split(",")
            ?.map { actor ->
                CastMember(
                    name = actor.trim(),
                    character = "Character name unavailable",
                    profilePath = null
                )
            }
            .orEmpty()
    }

    override val seasons = listOf(1, 2, 3)
    override fun episodes(season: Int) = (1..5).map {
        Episode(season, it, "Episode $it", "Sample listing. Real episode details will come from the backend.", 42 + it)
    }
}
