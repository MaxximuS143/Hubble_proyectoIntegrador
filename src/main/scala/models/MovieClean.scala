package models

case class MovieClean(
                       adult: Boolean,
                       budget: Double,
                       revenue: Double,
                       popularity: Double,
                       runtime: Double,
                       vote_average: Double,
                       vote_count: Double,
                       original_language: String,
                       status: String
                     )