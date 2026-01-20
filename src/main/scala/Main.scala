import cats.effect.{IO, IOApp}
import data.MovieRepository
import utilities.DataCleaner
import models.{Movie, MovieClean, Crew}
import cats.syntax.all.*
import io.circe.syntax.*
import io.circe.generic.auto.*

object Main extends IOApp.Simple {

  val ruta = "src/main/resources/data/pi-movies-complete-2025-12-04.csv"

  def run: IO[Unit] = for {
    // 1. CARGA DE DATOS
    movies <- MovieRepository.cargarPeliculas(ruta)

    // ==============================================
    // PRINTS DE: LEER MOVIES (Parte 1)
    // ==============================================
    _ <- IO.println("==============================================")
    _ <- IO.println("        ANALISIS DE DATOS      ")
    _ <- IO.println("==============================================")
    _ <- IO.println(s"Total registros en CSV: ${movies.length}")

    // ==============================================
    // PRINTS DE: AVANCE 2 LIMPIEZA (Resúmenes)
    // ==============================================
    _ <- IO.println(s"Total de registros leídos: ${movies.size}")
    _ <- DataCleaner.resumenBoolean("Adult", movies.map(_.adult))
    _ <- DataCleaner.resumenDouble("Budget", movies.map(_.budget))
    _ <- DataCleaner.resumenDouble("Revenue", movies.map(_.revenue))
    _ <- DataCleaner.resumenDouble("Popularity", movies.map(_.popularity))
    _ <- DataCleaner.resumenDouble("Runtime", movies.map(_.runtime))
    _ <- DataCleaner.resumenDouble("Vote Average", movies.map(_.vote_average))
    _ <- DataCleaner.resumenDouble("Vote Count", movies.map(_.vote_count))
    _ <- DataCleaner.resumenString("Original Language", movies.map(_.original_language))
    _ <- DataCleaner.resumenString("Status", movies.map(_.status))

    // LIMPIEZA FINAL
    moviesLimpias = DataCleaner.limpiarMovies(movies)

    _ <- IO.println(s"Total registros limpios: ${moviesLimpias.length}")
    _ <- IO.println(s"\nTotal de películas procesadas: ${moviesLimpias.size}")
    _ <- IO.println("")

    // ==============================================
    // PRINTS DE: LEER MOVIES (Estadísticas)
    // ==============================================
    _ <- DataCleaner.imprimirStats("Budget", moviesLimpias.map(m => Some(m.budget)))
    _ <- DataCleaner.imprimirStats("Revenue", moviesLimpias.map(m => Some(m.revenue)))
    _ <- DataCleaner.imprimirStats("Popularity", moviesLimpias.map(m => Some(m.popularity)))
    _ <- DataCleaner.imprimirStats("Vote Average", moviesLimpias.map(m => Some(m.vote_average)))
    _ <- DataCleaner.frecuenciaTexto("Idioma", moviesLimpias.map(m => Some(m.original_language)))
    _ <- DataCleaner.frecuenciaTexto("Status", moviesLimpias.map(m => Some(m.status)))

    // ==============================================
    // PRINTS DE: AVANCE 2 LIMPIEZA (Tops)
    // ==============================================
    _ <- IO.println("\nIDIOMAS MÁS COMUNES (TOP 10):")
    _ <- moviesLimpias.groupBy(_.original_language).view.mapValues(_.size).toSeq.sortBy(-_._2).take(10).traverse_ {
      case (lang, count) => IO.println(f"  $lang%-10s -> $count%,6d")
    }

    _ <- IO.println("\nESTADOS MÁS COMUNES (TOP 10):")
    _ <- moviesLimpias.groupBy(_.status).view.mapValues(_.size).toSeq.sortBy(-_._2).take(10).traverse_ {
      case (status, count) => IO.println(f"  $status%-20s -> $count%,6d")
    }

    // ==============================================
    // PRINTS DE: AVANCE 2 CIRCE (Crew)
    // ==============================================
    crewsRaw = movies.flatMap(_.crew).filter(c => c.nonEmpty && c != "[]")
    listaCrew = crewsRaw.flatMap(MovieRepository.extraerDatosCrew)
    crewLimpio = DataCleaner.limpiarCrew(listaCrew)

    // Variables de conteo (Exacto a tu lógica original)
    credit_idNull = crewLimpio.count(_.credit_id.isEmpty)
    idNull = crewLimpio.count(_.id.isEmpty)
    gendersNull = crewLimpio.count(_.gender.isEmpty)
    nombresNull = crewLimpio.count(_.name.isEmpty)
    deptosNull = crewLimpio.count(_.department.isEmpty)
    jobsNull = crewLimpio.count(_.job.isEmpty)
    profilesNull = crewLimpio.count(_.profile_path.isEmpty)

    _ <- IO.println("\n" + "=" * 60)
    _ <- IO.println("RESUMEN DE PROCESAMIENTO CON CIRCE")
    _ <- IO.println("=" * 60)
    _ <- IO.println(s"Total de registros Crew procesados: ${crewLimpio.size}")
    _ <- IO.println(s"\n Campos con valores null:")
    _ <- IO.println(s"  - Credit_id null: $credit_idNull")
    _ <- IO.println(s"  - Departamentos null: $deptosNull")
    _ <- IO.println(s"  - Generos null: $gendersNull")
    _ <- IO.println(s"  - ID null: $idNull")
    _ <- IO.println(s"  - Jobs null: $jobsNull")
    _ <- IO.println(s"  - Nombres null: $nombresNull")
    _ <- IO.println(s"  - Profile paths null: $profilesNull")

    _ <- IO.println("\n" + "=" * 60)
    _ <- IO.println("PRIMEROS 5 REGISTROS (incluyendo nulls)")
    _ <- IO.println("=" * 60)
    _ <- IO.delay {
      crewLimpio.take(5).foreach { crew =>
        println("\nMiembro del equipo:")
        println(s"  Credit_id: ${crew.credit_id.getOrElse("null")}")
        println(s"  Departamento: ${crew.department.getOrElse("null")}")
        println(s"  Genero: ${crew.gender.getOrElse("null")}")
        println(s"  Id: ${crew.id.getOrElse("null")}")
        println(s"  Trabajo: ${crew.job.getOrElse("null")}")
        println(s"  Nombre: ${crew.name.getOrElse("null")}")
        println(s"  Perfil: ${crew.profile_path.getOrElse("null")}")
      }
    }

    _ <- IO.println("\n" + "=" * 60)
    _ <- IO.println("ESTADÍSTICAS POR DEPARTAMENTO (TOP 10)")
    _ <- IO.println("=" * 60)
    _ <- IO.delay {
      crewLimpio.filter(_.department.isDefined).groupBy(_.department.get).view.mapValues(_.size)
        .toSeq.sortBy(-_._2).take(10).foreach { case (dept, count) =>
          println(f"  $dept%-30s: $count%,6d registros")
        }
    }

    _ <- IO.println("\n" + "=" * 60)
    _ <- IO.println("TRABAJOS MÁS COMUNES (TOP 10)")
    _ <- IO.println("=" * 60)
    _ <- IO.delay {
      crewLimpio.filter(_.job.isDefined).groupBy(_.job.get).view.mapValues(_.size)
        .toSeq.sortBy(-_._2).take(10).foreach { case (job, count) =>
          println(f"  $job%-30s: $count%,6d registros")
        }
    }

    _ <- IO.println("\n" + "=" * 60)
    _ <- IO.println("JSON LIMPIO CON NULLS (Muestra de 3 registros)")
    _ <- IO.println("=" * 60)
    _ <- IO.println(crewLimpio.take(3).asJson.spaces2)

    _ <- IO.println("\n" + "=" * 60)
    _ <- IO.println("PROCESAMIENTO COMPLETADO ✓")
    _ <- IO.println("=" * 60)

  } yield ()
}