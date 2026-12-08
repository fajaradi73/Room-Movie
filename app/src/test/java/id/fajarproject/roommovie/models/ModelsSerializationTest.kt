package id.fajarproject.roommovie.models

import com.google.gson.Gson
import id.fajarproject.roommovie.models.people.People
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ModelsSerializationTest {

    private val gson = Gson()

    @Test
    fun `Movie response deserializes TMDB JSON accurately`() {
        val json = """
            {
              "page": 1,
              "total_pages": 50,
              "total_results": 1000,
              "dates": {
                "maximum": "2024-08-01",
                "minimum": "2024-07-01"
              },
              "results": [
                {
                  "id": 550,
                  "title": "Fight Club",
                  "original_title": "Fight Club",
                  "original_language": "en",
                  "release_date": "1999-10-15",
                  "vote_average": 8.4,
                  "vote_count": 28000,
                  "poster_path": "/poster.jpg",
                  "backdrop_path": "/backdrop.jpg",
                  "genre_ids": [18, 53]
                }
              ]
            }
        """.trimIndent()

        val movie = gson.fromJson(json, Movie::class.java)

        assertEquals(1, movie.page)
        assertEquals(50, movie.totalPages)
        assertEquals(1000, movie.totalResults)
        assertEquals("2024-08-01", movie.dates?.maximum)
        assertEquals(1, movie.movieList?.size)
        val item = movie.movieList?.first()
        assertNotNull(item)
        assertEquals(550, item?.id)
        assertEquals("Fight Club", item?.title)
        assertEquals(8.4, item?.voteAverage ?: 0.0, 0.001)
        assertEquals(listOf(18, 53), item?.genresIds)
    }

    @Test
    fun `People response deserializes TMDB JSON accurately`() {
        val json = """
            {
              "page": 2,
              "total_pages": 10,
              "total_results": 200,
              "results": [
                {
                  "id": 6384,
                  "name": "Keanu Reeves",
                  "gender": 2,
                  "known_for_department": "Acting",
                  "birthday": "1964-09-02",
                  "also_known_as": ["Keanu Charles Reeves"],
                  "popularity": 75.5
                }
              ]
            }
        """.trimIndent()

        val people = gson.fromJson(json, People::class.java)

        assertEquals(2, people.page)
        assertEquals(10, people.totalPages)
        assertEquals(1, people.results?.size)
        val person = people.results?.first()
        assertEquals(6384, person?.id)
        assertEquals("Keanu Reeves", person?.name)
        assertEquals(2, person?.gender)
        assertEquals("Acting", person?.knownForDepartment)
        assertEquals(listOf("Keanu Charles Reeves"), person?.alsoKnownAs)
    }

    @Test
    fun `Credits Genre and Videos deserialize TMDB JSON accurately`() {
        val creditsJson = """
            {
              "cast": [{"id": 1, "name": "Brad Pitt", "character": "Tyler Durden", "vote_count": 500}],
              "crew": [{"id": 2, "name": "David Fincher", "department": "Directing", "job": "Director"}]
            }
        """.trimIndent()
        val credits = gson.fromJson(creditsJson, Credits::class.java)
        assertEquals("Brad Pitt", credits.cast?.first()?.name)
        assertEquals("Director", credits.crew?.first()?.job)

        val genreJson = """{"genres": [{"id": 28, "name": "Action"}]}"""
        val genre = gson.fromJson(genreJson, Genre::class.java)
        assertEquals(28, genre.genreList?.first()?.id)
        assertEquals("Action", genre.genreList?.first()?.name)

        val videosJson = """{"results": [{"id": "v1", "key": "SUXWAEX2jlg", "name": "Trailer", "site": "YouTube", "type": "Trailer"}]}"""
        val videos = gson.fromJson(videosJson, Videos::class.java)
        assertEquals("SUXWAEX2jlg", videos.results?.first()?.key)
        assertEquals("YouTube", videos.results?.first()?.site)
    }
}
