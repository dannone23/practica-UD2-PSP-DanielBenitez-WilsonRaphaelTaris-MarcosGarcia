import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Simulación de un aparcamiento (práctica UD2 PSP). Esqueleto: completad los TODO en la fase que
 * indica cada uno. No cambiéis los nombres ni las firmas de los métodos.
 *
 * Llegan CARS coches, uno cada ARRIVAL_MS, por dos puertas. Cada coche es una tarea de un grupo
 * de THREADS hilos: espera una plaza libre, aparca un tiempo aleatorio y se va. Mientras tanto,
 * un ScheduledExecutorService escribe un informe cada segundo. Al final se escribe un resumen.
 *
 * Uso: java ParkingSimulation
 */
public class ParkingSimulation {

    static final int SPACES = 5;
    static final int CARS = 20;
    static final int THREADS = 10;
    static final long ARRIVAL_MS = 200;
    static final int MIN_STAY_MS = 500;
    static final int MAX_STAY_MS = 2000;
    static final String[] GATES = {"Norte", "Sur"};
    static final long START = System.currentTimeMillis();

    public static void main(String[] args) throws InterruptedException {
        ParkingLot lot = new ParkingLot(SPACES);
        Random random = new Random(42);       // con la misma semilla, siempre los mismos tiempos

        try (ScheduledExecutorService reportScheduler = Executors.newSingleThreadScheduledExecutor()) {
            reportScheduler.scheduleAtFixedRate(() -> report(lot), 1, 1, TimeUnit.SECONDS);

            try (ExecutorService carExecutor = Executors.newFixedThreadPool(THREADS)) {
                for (int i = 1; i <= CARS; i++) {
                    String car = String.format("Coche-%02d", i);
                    String gate = GATES[i % GATES.length];
                    long stayMs = MIN_STAY_MS + random.nextInt(MAX_STAY_MS - MIN_STAY_MS + 1);

                    carExecutor.submit(() -> visit(lot, car, gate, stayMs));

                    if (i < CARS) {
                        Thread.sleep(ARRIVAL_MS);
                    }
                }
            }
        }

        printSummary(lot);
    }

    /** Lo que hace cada coche: entra, aparca stayMs milisegundos y sale. */
    static void visit(ParkingLot lot, String car, String gate, long stayMs) {
        boolean entered = false;
        try {
            lot.enter(car, gate);
            entered = true;
            Thread.sleep(stayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (entered) {
                lot.leave(car);
            }
        }
    }

    /** Informe periódico: cuántos coches hay dentro, cuántos esperan y cuántos se han ido. */
    static void report(ParkingLot lot) {
        log(String.format(
                "INFORME: dentro %d %d, esperando %d, se han ido %d",
                lot.getInside(),
                lot.getCapacity(),
                lot.getWaiting(),
                lot.getServedCars()
        ));
    }

    /** Resumen final, cuando ya se han ido todos los coches. */
    static void printSummary(ParkingLot lot) {
        int served = lot.getServedCars();
        double averageWaitMs = served == 0 ? 0.0 : (double) lot.getTotalWaitMs() / served;

        System.out.println();
        System.out.println("Resumen");
        System.out.printf(" Coches que han aparcado: %d de %d%n", served, CARS);
        System.out.println(" Por puerta: " + lot.getCarsByGate());
        System.out.printf(" Espera media: %.0f ms%n", averageWaitMs);
        System.out.printf(" Al terminar: dentro %d, esperando %d%n", lot.getInside(), lot.getWaiting());
    }

    /** Escribe un mensaje con los milisegundos desde el inicio y el nombre del hilo. Ya está hecho. */
    static void log(String message) {
        long ms = System.currentTimeMillis() - START;
        System.out.printf("%5d ms  %-16s %s%n", ms, Thread.currentThread().getName(), message);
    }
}