package data

import cats.effect.IO
import fs2.io.file.{Files, Path}
import fs2.text
import fs2.data.csv.*
import fs2.data.csv.generic.semiauto.*
import io.circe.parser.*
import io.circe.generic.auto.* // Necesario para decodificar Crew automáticamente
import models.{Movie, Crew}
import utilities.DataCleaner

object MovieRepository {
  import utilities.DataCleaner.given
  given CsvRowDecoder[Movie, String] = deriveCsvRowDecoder[Movie]

  def cargarPeliculas(ruta: String): IO[List[Movie]] = {
    Files[IO]
      .readAll(Path(ruta))
      .through(text.utf8.decode)
      .through(decodeUsingHeaders[Movie](';'))
      .compile
      .toList
  }

  // Lógica de Avance2Circe.scala para extraer el JSON de la columna
  def extraerDatosCrew(jsonSucio: String): List[Crew] = {
    val jsonLimpio = DataCleaner.cleanCrewJson(jsonSucio)
    decode[List[Crew]](jsonLimpio) match {
      case Right(lista) => lista
      case Left(_)      => List.empty[Crew]
    }
  }
}
