# Aparcamiento

> Plantilla del README de la práctica UD2 PSP. Sustituid todo lo que está entre corchetes y borrad
> esta nota. Cada sección tiene una explicación de lo que hay que poner. Cuidad la ortografía y
> el orden: cuentan en la nota.

Esta aplicación simula un aparcamiento con cinco plazas y dos puertas (`Norte` y `Sur`) al que llegan coches de forma periódica y son gestionados mediante un grupo de hilos en Java. Mientras los coches esperan plaza, aparcan un tiempo aleatorio y salen, un hilo periódico muestra informes cada segundo y, al finalizar todos, se imprime un resumen estadístico.

## Grupo

| Wilson Raphael Taris | Fases 1 y 2 (`main` con `ExecutorService`, `visit`, `Semaphore` en `ParkingLot`, depuración en IntelliJ IDEA y pruebas de `THREADS = 5` y sin semáforo) |

| Daniel Benítez | Fase 3 (estadísticas con variables atómicas y `ConcurrentHashMap`, getters, `printSummary`, Javadoc de `ParkingLot` y pruebas de valores base y `CARS = 100`) |

| Marcos García | Fases 4 y 5 (`ScheduledExecutorService`, `report`, volcado de hilos, prueba de `SPACES = 1` y revisión final del `README.md`) |

## Cómo se ejecuta

El proyecto es un proyecto Java estándar sin Maven ni Gradle, sin paquete, que requiere **JDK 21**. Desde la terminal, situados en la carpeta del proyecto (`partida-practica-UD2-PSP`), se compila y ejecuta con:

```
bash
javac -d out *.java
java -cp out ParkingSimulation
```
## Hilos y recursos compartidos

| Hilo | Qué hace | Qué comparte | Cómo se sincroniza |
|---|---|---|---|
| main | Crea el aparcamiento y el generador aleatorio, programa el informe periódico, envía las tareas de los coches con su espera de llegada y muestra el resumen final | ParkingLot, Random, el ScheduledExecutorService y el ExecutorService de coches| Estructuras try-with-resources anidadas que cierran y esperan la finalización ordenada del grupo de coches antes de detener el informe y mostrar el resumen|
| Grupo de hilos de los coches (pool-2-thread-N, THREADS) | Ejecutan visit(...) de cada coche: adquieren plaza, esperan stayMs milisegundos y liberan la plaza en finally| Instancia compartida de ParkingLot (semáforo de plazas, contadores y mapa por puerta) y salida estándar (log) | Semaphore(capacity, true) para controlar el aforo, bloque try / finally para garantizar leave(...), AtomicInteger, AtomicLong y ConcurrentHashMap.merge(...)|
| Hilo del informe (pool-1-thread-1, ScheduledExecutorService)| Ejecuta report(lot) cada segundo para mostrar cuántos coches hay dentro, cuántos esperan y cuántos se han ido| Lectura de estadísticas de ParkingLot y salida estándar (log)| Lecturas atómicas mediante los métodos getInside(), getCapacity(), getWaiting() y getServedCars(), ejecutadas periódicamente hasta el cierre del planificador|

ParkingLot es segura para hilos (thread-safe) porque el acceso a las plazas se limita mediante un Semaphore de capacity permisos (liberado en finally dentro de visit(...)), y las estadísticas se actualizan de forma atómica con AtomicInteger, AtomicLong y ConcurrentHashMap mediante merge, evitando condiciones de carrera y pérdidas de actualización entre hilos.

## Pruebas realizadas

Cada prueba, repetida al menos tres veces.

| Prueba | Resultado esperado | Resultado obtenido |
|---|---|---|
| Valores del enunciado | Han aparcado 20 coches, 10 por la puerta norte y 10 por la puerta sur, al terminar no quedan coches ni dentro ni esperando. | Intento 1: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 497ms; Al terminar dentro: 0, esperando: 0.<br/> Intento 2: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 502ms; Al terminar dentro: 0, esperando: 0.<br/> Intento 3: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 500ms; Al terminar dentro: 0, esperando: 0.  |
| Aumentamos el numero de coches a 100 | Han aparcado 100 coches, 50 por la puerta norte y 50 por la puerta sur, al terminar no quedan coches ni dentro ni esperando.| Intento 1: 100 de 100; Puerta norte: 50, Puerta Sur: 50; Espera media: 1097ms; Al terminar dentro: 0, esperando: 0.<br/> Intento 2: 100 de 100; Puerta norte: 50, Puerta Sur: 50; Espera media: 1116ms; Al terminar dentro: 0, esperando: 0.<br/> Intento 3: 100 de 100; Puerta norte: 50, Puerta Sur: 50; Espera media: 1106ms; Al terminar dentro: 0, esperando: 0.|
| Reducimos a una sola plaza, 20 coches | Han aparcado 20 coches, 10 por la puerta norte y 10 por la puerta sur, al terminar no quedan coches ni dentro ni esperando.| Intento 1: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 8588ms; Al terminar dentro: 0, esperando: 0.<br/> Intento 2: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 8191ms; Al terminar dentro: 0, esperando: 0.<br/> Intento 3: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 7933ms; Al terminar dentro: 0, esperando: 0.|
| Mismo numero de hilos que de plazas (5) | Han aparcado 20 coches, 10 por la puerta norte y 10 por la puerta sur, al termianr no quedan coches ni dentro ni esperando.| Intento 1: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 0ms; Al terminar dentro: 0, esperando: 0.<br/> Intento 2: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 0ms; Al terminar dentro: 0, esperando: 0.<br/> Intento 3: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 0ms; Al terminar dentro: 0, esperando: 0.|
| Sin semáforo | Han aparcado 20 coches, 10 por la puerta norte y 10 por la puerta sur, al termianr no quedan coches ni dentro ni esperando.| Intento 1: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 0ms; Al terminar dentro: 0, esperando: 0.<br/> Intento 2: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 0ms; Al terminar dentro: 0, esperando: 0.<br/> Intento 3: 20 de 20; Puerta norte: 10, Puerta Sur: 10; Espera media: 0ms; Al terminar dentro: 0, esperando: 0.|

## Depuración

[img.png](img.png) 

En la captura de IntelliJ IDEA, la ejecución está detenida en el punto de ruptura de `ParkingLot.enter` con política *Thread* y se muestra la pestaña *Threads & Variables* para un hilo del grupo de coches (`pool-2-thread-...`) ejecutando `visit` desde `main` para `Coche-01` por la puerta `Sur`, con `waiting` en `10` y `spaces` con `Permits = 5`

* **Hilo `main`:** crea el aparcamiento y el generador aleatorio, programa el informe periódico, envía las tareas de los coches respetando la pausa de llegada (`ARRIVAL_MS`) y espera al cierre ordenado de los ejecutores antes de mostrar el resumen final.
* **Grupo de hilos de los coches (`pool-2-thread-N`):** el hilo detenido en el breakpoint queda pausado en `enter`; los hilos que ya obtuvieron permiso del semáforo permanecen dentro aparcando (`TIMED_WAITING` en `Thread.sleep`), y los que llegan sin plazas libres quedan esperando permiso en él `Semaphore` (`WAITING`).
* **Hilo del informe (`pool-1-thread-1`):** corresponde al `ScheduledExecutorService` que ejecuta `report(lot)` cada segundo para mostrar los coches dentro, esperando y que se han ido.
