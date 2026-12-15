# Downloads posters and backdrops from TMDB into the app's drawable folder.
$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$key = (Read-Host "Paste your TMDB API key or Read Access Token").Trim()
$headers = @{}
$auth = ""
if ($key.StartsWith("eyJ")) { $headers.Authorization = "Bearer $key" } else { $auth = "&api_key=$key" }

$out = Join-Path $PSScriptRoot "app\src\main\res\drawable-nodpi"
New-Item -ItemType Directory -Force $out | Out-Null

$items = @(
    @(1, "movie", "Dune: Part Two", 2024), @(2, "movie", "Oppenheimer", 2023),
    @(3, "movie", "The Batman", 2022), @(4, "movie", "Coco", 2017),
    @(5, "movie", "Parasite", 2019), @(6, "movie", "Barbie", 2023),
    @(7, "movie", "Mad Max: Fury Road", 2015), @(8, "movie", "Interstellar", 2014),
    @(101, "tv", "Stranger Things", 2016), @(102, "tv", "The Bear", 2022),
    @(103, "tv", "The Pitt", 2025), @(104, "tv", "The Mandalorian", 2019),
    @(105, "tv", "Wednesday", 2022), @(106, "tv", "Harry Potter", 2026),
    @(107, "tv", "Neuromancer", 2027),
    # Indian movies added to SampleContent.kt
    @(201, "movie", "Dangal", 2016), @(202, "movie", "3 Idiots", 2009),
    @(203, "movie", "Queen", 2013), @(204, "movie", "Lagaan", 2001), @(205, "movie", "Andhadhun", 2018),
    @(206, "movie", "RRR", 2022), @(207, "movie", "Baahubali: The Beginning", 2015),
    @(208, "movie", "Baahubali 2: The Conclusion", 2017), @(209, "movie", "Eega", 2012), @(210, "movie", "Arjun Reddy", 2017),
    @(211, "movie", "Jai Bhim", 2021), @(212, "movie", "Vikram", 2022), @(213, "movie", "Kaithi", 2019),
    @(214, "movie", "Asuran", 2019), @(215, "movie", "Soorarai Pottru", 2020),
    @(216, "movie", "Drishyam", 2013), @(217, "movie", "Premam", 2015), @(218, "movie", "Bangalore Days", 2014),
    @(219, "movie", "Kumbalangi Nights", 2019), @(220, "movie", "Manjummel Boys", 2024),
    @(221, "movie", "Kantara", 2022), @(222, "movie", "777 Charlie", 2022),
    @(223, "movie", "K.G.F: Chapter 1", 2018), @(224, "movie", "K.G.F: Chapter 2", 2022), @(225, "movie", "Lucia", 2013),
    @(226, "movie", "Sairat", 2016), @(227, "movie", "Natsamrat", 2016), @(228, "movie", "Fandry", 2013),
    @(229, "movie", "Court", 2014), @(230, "movie", "Elizabeth Ekadashi", 2014),
    @(231, "movie", "Pather Panchali", 1955), @(232, "movie", "Apur Sansar", 1959),
    @(233, "movie", "Charulata", 1964), @(234, "movie", "Chokher Bali", 2003), @(235, "movie", "Praktan", 2016),
    @(236, "movie", "Carry On Jatta", 2012), @(237, "movie", "Jatt & Juliet", 2012),
    @(238, "movie", "Punjab 1984", 2014), @(239, "movie", "Angrej", 2015), @(240, "movie", "Qismat", 2018),
    @(241, "movie", "Village Rockstars", 2017), @(242, "movie", "Kothanodi", 2015), @(243, "movie", "Aamis", 2019),
    @(244, "movie", "Hellaro", 2019), @(245, "movie", "Reva", 2018)
)

foreach ($item in $items) {
    $id, $type, $title, $year = $item
    try {
        $yearName = if ($type -eq "movie") { "primary_release_year" } else { "first_air_date_year" }
        $base = "https://api.themoviedb.org/3/search/${type}?query=$([uri]::EscapeDataString($title))$auth"
        $results = @((Invoke-RestMethod "$base&$yearName=$year" -Headers $headers).results)
        if ($results.Count -eq 0) { $results = @((Invoke-RestMethod $base -Headers $headers).results) }
        $match = $results | Where-Object { $_.title -eq $title -or $_.name -eq $title } | Select-Object -First 1
        if (-not $match) { $match = $results[0] }
        $got = @()
        if ($match.poster_path) {
            $posterFile = "$out\poster_$id.jpg"
            if (-not (Test-Path $posterFile)) {
                Invoke-WebRequest "https://image.tmdb.org/t/p/w500$($match.poster_path)" -OutFile $posterFile -UseBasicParsing
            }
            $got += "poster"
        }
        if ($match.backdrop_path) {
            $backdropFile = "$out\backdrop_$id.jpg"
            if (-not (Test-Path $backdropFile)) {
                Invoke-WebRequest "https://image.tmdb.org/t/p/w1280$($match.backdrop_path)" -OutFile $backdropFile -UseBasicParsing
            }
            $got += "backdrop"
        }
        Write-Host "$title : $($got -join ', ')"
    } catch {
        Write-Host "$title : FAILED - $($_.Exception.Message)" -ForegroundColor Yellow
    }
}
Write-Host "Done. Now rebuild the app in Android Studio."
