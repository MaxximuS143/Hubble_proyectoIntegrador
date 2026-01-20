# ProyectoIntegrador_PFR
Repositorio del proyecto integrador - Programación funcional y reactiva

Integrantes:
- David Apolo
- Israel Calle
- Jhordy Camacas
- Michael Carrion
## Tecnologías Utilizadas

**Scala 3**: Lenguaje de programación que combina programación orientada a objetos y funcional, utilizado como base de todos los programas.

**cats-effect**: Biblioteca que proporciona el tipo IO para manejar efectos secundarios de forma pura y componible, permitiendo escribir programas funcionales completos.

**fs2**: Biblioteca de streaming funcional que permite procesar archivos y datos de forma eficiente mediante streams, sin cargar todo en memoria innecesariamente.

**fs2-data-csv**: Extensión de fs2 especializada en parsear archivos CSV, proporcionando decoders automáticos y manejo de headers.

**circe**: Biblioteca completa para trabajar con JSON en Scala, incluyendo parseo, generación, y transformaciones de datos JSON.

**SBT**: Simple Build Tool, la herramienta estándar para compilar, ejecutar y gestionar dependencias en proyectos Scala.

# Programas Incluidos

## 1. Main – Análisis, Limpieza y Procesamiento del Dataset

El archivo Main.scala funciona como el núcleo del proyecto, encargándose de coordinar todo el flujo de procesamiento de datos. El programa está implementado como un IOApp.Simple, por lo que toda su ejecución se realiza dentro del contexto IO de cats-effect, garantizando un manejo seguro y controlado de los efectos secundarios.

El programa inicia cargando el archivo CSV de películas mediante MovieRepository, transformando cada fila en objetos Movie. Una vez cargados los datos, se imprime un resumen inicial que muestra el número total de registros, permitiendo verificar que el dataset fue leído correctamente y proporcionando una primera visión general del volumen de información disponible.

Posteriormente se ejecuta un análisis de calidad de datos, donde se generan reportes para cada campo del dataset. Para los campos numéricos se contabilizan valores válidos e inválidos, para los booleanos se analiza la presencia o ausencia de información, y para los campos de texto se detectan valores vacíos o nulos. Esta etapa permite evaluar el estado real de los datos antes de aplicar cualquier limpieza.

Luego se aplica la limpieza y normalización final, transformando los objetos Movie en MovieClean. En este proceso, los valores numéricos negativos o ausentes se convierten en 0.0, los booleanos indefinidos en false y los textos vacíos en "UNKNOWN". El resultado es un dataset completamente consistente, sin valores nulos y listo para análisis estadístico.

Con los datos limpios, el programa calcula estadísticas descriptivas como promedio, máximo y mínimo para los principales campos numéricos. Además, se generan distribuciones de frecuencia para campos categóricos como el idioma original y el estado de la película, mostrando tanto resúmenes generales como rankings de los valores más comunes.

Finalmente, el programa procesa el campo crew, que contiene información del equipo técnico en formato JSON embebido dentro del CSV. Utilizando la biblioteca Circe, estos datos son limpiados, normalizados y convertidos en objetos Crew. Se generan reportes sobre valores nulos, rankings de departamentos y trabajos más frecuentes, muestras de registros completos y una exportación de ejemplos en formato JSON limpio. El programa concluye mostrando un mensaje de confirmación de que todo el procesamiento fue completado correctamente.

## 2. DataCleaner – Limpieza y Normalización de Datos

El módulo DataCleaner concentra toda la lógica encargada de validar, corregir y normalizar los datos antes de que sean utilizados en los análisis. Su objetivo principal es transformar datos inconsistentes o incompletos en información confiable, manteniendo siempre un enfoque de programación funcional.

Para la lectura del archivo CSV, DataCleaner define decoders personalizados que indican cómo convertir cada celda de texto en un tipo Scala específico. El decoder para valores numéricos intenta convertir el texto a Double y, si la conversión falla o el valor está vacío, asigna automáticamente 0.0. El decoder para valores booleanos reconoce explícitamente las cadenas "true" y "false", ignorando mayúsculas, y asigna false a cualquier otro valor. El decoder para texto elimina espacios innecesarios al inicio y al final de cada campo. Estos decoders permiten que la lectura del CSV sea robusta y no falle ante datos mal formateados.

Una vez leídos los datos, se utilizan funciones de normalización para corregir valores inválidos. La función normalizarDouble recibe un valor opcional y retorna el número si es no negativo; en caso contrario, devuelve 0.0. De forma similar, normalizarBoolean reemplaza valores ausentes por false, mientras que normalizarString convierte textos vacíos o nulos en el valor "UNKNOWN". Estas funciones garantizan que ningún campo quede sin valor definido.

La función limpiarMovies aplica estas reglas de normalización a cada película del dataset. Transforma una lista de objetos Movie, que contienen campos opcionales, en una lista de MovieClean, donde todos los campos son valores concretos. Esta transformación es pura, no genera efectos secundarios y produce siempre el mismo resultado para la misma entrada, lo que facilita el razonamiento y las pruebas del sistema.

Para el procesamiento del campo crew, DataCleaner incluye funciones especializadas. cleanCrewJson se encarga de corregir el pseudo-JSON original, reemplazando comillas simples por dobles, convirtiendo valores como None, True y False al formato JSON válido y eliminando caracteres de escape innecesarios. Esto permite que los datos puedan ser parseados correctamente con Circe.

Las funciones normalizarTexto y normalizarEntero se utilizan para limpiar los datos del modelo Crew. La primera elimina espacios redundantes y convierte cadenas vacías en valores nulos (None), mientras que la segunda corrige valores enteros negativos, reemplazándolos por cero. La función limpiarCrew aplica estas normalizaciones a cada miembro del equipo técnico y elimina registros duplicados exactos, garantizando consistencia en los datos finales.

Finalmente, DataCleaner incluye funciones de reporte como resumenDouble, resumenBoolean y resumenString, que generan estadísticas de calidad de datos, así como funciones para calcular estadísticas descriptivas y frecuencias de valores categóricos. Todas estas funciones producen su salida dentro del contexto IO, asegurando que la impresión de resultados esté correctamente controlada dentro del flujo funcional del programa.

## 3. Models – Definición de los Modelos de Datos

El paquete models define las estructuras fundamentales del sistema mediante case class. El modelo Movie representa los datos crudos leídos directamente del CSV y utiliza tipos Option para reflejar la posible ausencia de información. MovieClean es la versión normalizada de este modelo, donde todos los campos son valores definitivos y seguros para análisis.

Por otro lado, el modelo Crew representa los datos semiestructurados extraídos del campo JSON del CSV. El uso de Option en sus atributos permite manejar correctamente datos incompletos y facilita su serialización a JSON mediante Circe. Esta separación clara entre datos crudos, datos limpios y datos JSON mejora la organización del proyecto, la mantenibilidad del código y la claridad conceptual del procesamiento de datos.

## Salida del Programa

Al ejecutar el programa, la salida en consola se presenta de forma estructurada y progresiva, permitiendo al usuario seguir claramente cada etapa del procesamiento del dataset de películas.

En primer lugar, el programa muestra un encabezado de análisis junto con el total de registros leídos desde el archivo CSV, lo que confirma que la carga de datos se realizó correctamente y permite validar el tamaño inicial del dataset.

A continuación, se imprimen los resúmenes de calidad de datos para cada campo del modelo Movie. Para los campos numéricos se muestra el número total de registros, cuántos valores eran válidos, cuántos fueron inválidos y corregidos, y el porcentaje de validez. En el caso de los campos booleanos se indica cuántos valores estaban definidos y cuántos no, mientras que para los campos de texto se reporta cuántos registros contenían información y cuántos estaban vacíos o eran nulos.

Después de aplicar la limpieza y normalización de datos, el programa imprime el total de registros limpios, confirmando cuántas películas permanecen en el dataset una vez corregidos los valores inválidos. Con estos datos ya normalizados, se presentan estadísticas descriptivas para los principales campos numéricos, incluyendo el promedio, el valor máximo y el valor mínimo, lo que ofrece una visión general del comportamiento del dataset.

Posteriormente, el programa muestra frecuencias y rankings de campos categóricos. Se imprimen los idiomas originales más frecuentes y los estados de producción más comunes, tanto en forma de frecuencias generales como en listados tipo Top 10, ordenados de mayor a menor cantidad de registros.

En la sección final, correspondiente al procesamiento del campo crew, el programa imprime un resumen del uso de Circe, indicando el total de registros de miembros del equipo técnico procesados y el conteo de valores nulos por cada atributo. Además, se muestran los primeros cinco registros completos, incluyendo campos nulos representados explícitamente, lo que permite verificar visualmente la calidad del proceso de limpieza.

Finalmente, se imprimen los rankings de los departamentos y trabajos más comunes, seguidos de una muestra de registros exportados en formato JSON limpio, demostrando la correcta serialización de los datos. El programa concluye mostrando un mensaje de confirmación que indica que todo el procesamiento se completó exitosamente.

## Imagenes de la salida:

<img width="465" height="775" alt="image" src="https://github.com/user-attachments/assets/10e2fc68-ed4e-4791-85df-e0a639bb0f7b" />
<img width="465" height="857" alt="image" src="https://github.com/user-attachments/assets/c7407937-7a83-4af3-a626-a4395d892ad7" />
<img width="859" height="846" alt="image" src="https://github.com/user-attachments/assets/1d97668f-a4ac-49c9-a107-0bcf01107770" />
<img width="668" height="565" alt="image" src="https://github.com/user-attachments/assets/fc7a6801-126f-4f1b-969f-b2f75a08c5dd" />
<img width="732" height="839" alt="image" src="https://github.com/user-attachments/assets/76ee4484-6b0f-4fb1-b85d-966233672738" />
<img width="630" height="764" alt="image" src="https://github.com/user-attachments/assets/dd6e553f-3ced-4601-bf8b-6df68a997bbf" />
<img width="672" height="883" alt="image" src="https://github.com/user-attachments/assets/45c20065-de6a-46f2-84a2-3291348ded09" />



