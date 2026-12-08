import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Aparcamiento compartido por los hilos de los coches y el hilo del informe, con un número fijo de plazas.
 *
 * Esta clase es segura para hilos porque:
 * -El acceso a las plazas se controla con un Semaphore para que no entren más coches que plazas.
 * -Los contadores (inside, waiting, servedCars y totalWaitMs) usan AtomicInteger y AtomicLong para evitar condiciones de carrera al modificarlos a la vez.
 * -El mapa de coches por puerta es un ConcurrentHashMap y se actualiza con merge de forma automática.
 */
public class ParkingLot {

    private final int capacity;
    private final Semaphore spaces;
    private final AtomicInteger inside = new AtomicInteger(0);
    private final AtomicInteger waiting = new AtomicInteger(0);
    private final AtomicInteger servedCars = new AtomicInteger(0);
    private final AtomicLong totalWaitMs = new AtomicLong(0);
    private final ConcurrentHashMap<String, Integer> carsByGate = new ConcurrentHashMap<>();

    /**
     * Creamos un aparcamiento con la capacidad indicada
     * @param capacity número de plazas disponibles
     */
    public ParkingLot(int capacity) {
        this.capacity = capacity;
        this.spaces = new Semaphore(capacity);
    }

    /**
     * El coche espera a que haya una plaza libre y la ocupa. Anota cuánto ha esperado y por qué
     * puerta ha entrado.
     *
     * @param car nombre del coche.
     * @param gate puerta por la que entra.
     * @throws InterruptedException si el hilo es interrumpido mientras espera plaza.
     */
    public void enter(String car, String gate) throws InterruptedException {
        waiting.incrementAndGet();
        long startWait = System.currentTimeMillis();

        try {
            spaces.acquire();
        } catch (InterruptedException e) {
            waiting.decrementAndGet();
            throw e;
        }

        long waitTime = System.currentTimeMillis() - startWait;
        waiting.decrementAndGet();
        totalWaitMs.addAndGet(waitTime);
        inside.incrementAndGet();
        carsByGate.merge(gate, 1, Integer::sum);

        ParkingSimulation.log(car+ " entra por la puerta " +gate);
    }

    /** El coche se va del aparcamiento, actualiza las estadísticas y deja libre su plaza.
     *
     * @param car nombre del coche
     * */
    public void leave(String car) {
        inside.decrementAndGet();
        servedCars.incrementAndGet();
        ParkingSimulation.log(car+ " sale");
        spaces.release();
    }

    public int getCapacity() {
        return capacity;
    }

    public int getInside() {
        return inside.get();
    }

    public int getWaiting() {
        return waiting.get();
    }

    public int getServedCars() {
        return servedCars.get();
    }

    public long getTotalWaitMs() {
        return totalWaitMs.get();
    }

    public Map<String, Integer> getCarsByGate() {
        return carsByGate;
    }
}