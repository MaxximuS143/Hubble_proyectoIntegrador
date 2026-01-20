package utilities

import cats.effect.IO
import cats.syntax.all.*
import fs2.data.csv.*
import models.{Movie, MovieClean, Crew}

object DataCleaner {

  // ==========================================
  // 1. DECODERS CSV (De Avance2LimpiezaDatos)
  // ==========================================
  given CellDecoder[Double] = CellDecoder.stringDecoder.map { s =>
    s.trim.toDoubleOption.getOrElse(0.0)
  }

  given CellDecoder[Boolean] = CellDecoder.stringDecoder.map { s =>
    s.trim.toLowerCase match {
      case "true"  => true
      case "false" => false
      case _       => false
    }
  }

  given CellDecoder[String] = CellDecoder.stringDecoder.map(_.trim)


  // ==========================================
  // 2. NORMALIZADORES (De Avance2LimpiezaDatos)
  // ==========================================
  def normalizarDouble(v: Option[Double]): Double =
    v match {
      case Some(x) if x >= 0 => x
      case _ => 0.0
    }

  def normalizarBoolean(v: Option[Boolean]): Boolean =
    v.getOrElse(false)

  def normalizarString(v: Option[String]): String =
    v match {
      case Some(s) if s.nonEmpty => s
      case _ => "UNKNOWN"
    }


  // ==========================================
  // 3. LIMPIEZA DE MODELOS (De Avance2LimpiezaDatos)
  // ==========================================
  def limpiarMovies(movies: List[Movie]): List[MovieClean] =
    movies.map { m =>
      MovieClean(
        adult = normalizarBoolean(m.adult),
        budget = normalizarDouble(m.budget),
        revenue = normalizarDouble(m.revenue),
        popularity = normalizarDouble(m.popularity),
        runtime = normalizarDouble(m.runtime),
        vote_average = normalizarDouble(m.vote_average),
        vote_count = normalizarDouble(m.vote_count),
        original_language = normalizarString(m.original_language),
        status = normalizarString(m.status)
      )
    }


  // ==========================================
  // 4. LÓGICA DE CREW / CIRCE (De Avance2Circe)
  // ==========================================
  def cleanCrewJson(crewJson: String): String = {
    crewJson.trim
      .replaceAll("'", "\"")
      .replaceAll("None", "null")
      .replaceAll("True", "true")
      .replaceAll("False", "false")
      .replaceAll("""\\""", "")
  }

  def normalizarTexto(texto: String): Option[String] = {
    val limpio = texto.trim.replaceAll("\\s+", " ")
    if (limpio.isEmpty) None else Some(limpio)
  }

  def normalizarEntero(valor: Int): Option[Int] =
    Some(if (valor >= 0) valor else 0)

  def limpiarCrew(crews: List[Crew]): List[Crew] = {
    crews.map(c => c.copy(
      credit_id = c.credit_id.flatMap(normalizarTexto),
      department = c.department.flatMap(normalizarTexto),
      gender = c.gender.flatMap(normalizarEntero),
      id = c.id.flatMap(normalizarEntero),
      job = c.job.flatMap(normalizarTexto),
      name = c.name.flatMap(normalizarTexto),
      profile_path = c.profile_path.flatMap(normalizarTexto)
    )).distinct
  }


  // ==========================================
  // 5. TODOS LOS PRINTS (De los 3 avances)
  // ==========================================

  // De Avance2LimpiezaDatos
  def resumenDouble(nombre: String, valores: List[Option[Double]]): IO[Unit] = {
    val total = valores.size
    val validos = valores.count(v => v.exists(_ >= 0))
    val invalidos = total - validos
    IO.println(s"\n$nombre") >>
      IO.println(s"  Total: $total") >>
      IO.println(s"  Válidos: $validos") >>
      IO.println(s"  Inválidos-corregidos: $invalidos") >>
      IO.println(f"  Validos: ${validos * 100.0 / total}%.2f%%")
  }

  def resumenBoolean(nombre: String, valores: List[Option[Boolean]]): IO[Unit] = {
    val total = valores.size
    val validos = valores.count(_.isDefined)
    IO.println(s"\n$nombre") >>
      IO.println(s"  Total: $total") >>
      IO.println(s"  Válidos: $validos") >>
      IO.println(s"  Inválidos: ${total - validos}")
  }

  def resumenString(nombre: String, valores: List[Option[String]]): IO[Unit] = {
    val total = valores.size
    val validos = valores.count(v => v.exists(_.nonEmpty))
    IO.println(s"\n$nombre") >>
      IO.println(s"  Total: $total") >>
      IO.println(s"  Válidos: $validos") >>
      IO.println(s"  Vacíos-null: ${total - validos}")
  }

  // De LeerMovies
  def imprimirStats(nombre: String, valores: List[Option[Double]]): IO[Unit] = {
    val definitivos = valores.flatten
    if (definitivos.isEmpty) IO.println(s"$nombre: Sin datos válidos")
    else {
      val avg = definitivos.sum / definitivos.length
      IO.println(f"$nombre%-5s = Promedio: $avg%12.2f | Max: ${definitivos.max}%12.2f | Min: ${definitivos.min}%12.2f")
    }
  }

  def frecuenciaTexto(titulo: String, datos: List[Option[String]]): IO[Unit] = {
    IO.println(s"\nFrecuencia del $titulo") >> IO.unit.flatMap { _ =>
      val conteos = datos.flatten
        .map(_.trim)
        .filter(_.nonEmpty)
        .groupBy(identity)
        .view.mapValues(_.size)
        .toList
        .sortBy(-_._2)
        .take(5)

      conteos.traverse_ { case (k, v) => IO.println(s"$k -> $v") }
    }
  }
}   