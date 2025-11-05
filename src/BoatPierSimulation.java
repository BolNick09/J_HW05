import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

public class boatPierSimulation
{
    private List<TimePeriod> timePeriods;
    private boolean isFinalStop;
    private Random random;

    // Статистика
    private List<Long> passengerWaitingTimes;
    private int maxConcurrentPassengers;
    private int totalPassengersServed;

    public boatPierSimulation(boolean isFinalStop)
    {
        this.timePeriods = new ArrayList<>();
        this.isFinalStop = isFinalStop;
        this.random = new Random();
        this.passengerWaitingTimes = new ArrayList<>();
        this.maxConcurrentPassengers = 0;
        this.totalPassengersServed = 0;
    }

    // Добавление временного периода
    public void addTimePeriod(TimePeriod period)
    {
        timePeriods.add(period);
    }

    // Генерация времени до следующего события
    private double generateExponentialTime(double mean)
    {
        return -mean * Math.log(1 - random.nextDouble());
    }

    // Генерация вместимости катера (случайная величина 10--50)
    private int generateBoatCapacity()
    {

        return ThreadLocalRandom.current().nextInt(10, 51);
    }

    // Запуск симуляции
    public void runSimulation(int simulationTime, int maxPassengersAllowed)
    {
        System.out.println("=== ЗАПУСК СИМУЛЯЦИИ ПРИЧАЛА ===");
        System.out.println("Тип остановки: " + (isFinalStop ? "конечная" : "промежуточная"));
        System.out.println("Время симуляции: " + simulationTime + " минут");
        System.out.println("Максимально допустимое количество людей: " + maxPassengersAllowed);

        Queue<Passenger> passengerQueue = new LinkedList<>();
        List<Passenger> currentPassengers = new ArrayList<>();

        double currentTime = 0;
        int passengerId = 1;
        int boatId = 1;

        // Начальные времена следующих событий
        double nextPassengerArrival = 0;
        double nextBoatArrival = 0;

        // Выбор первого временного периода
        TimePeriod currentTimePeriod = timePeriods.get(0);

        while (currentTime < simulationTime)
        {
            // Смена временного периода (упрощенная логика)
            if (currentTime % 240 == 0 && timePeriods.size() > 1)
            {
                int periodIndex = ((int)currentTime / 240) % timePeriods.size();
                currentTimePeriod = timePeriods.get(periodIndex);
                System.out.printf("\nСмена временного периода: %s (время: %.1f мин)\n",
                        currentTimePeriod.getName(), currentTime);
            }

            // Следующее событие
            boolean passengerArrivalNext = nextPassengerArrival <= nextBoatArrival;
            double nextEventTime = passengerArrivalNext ? nextPassengerArrival : nextBoatArrival;

            // Обновление времени
            currentTime = nextEventTime;

            if (currentTime >= simulationTime)
                break;

            if (passengerArrivalNext)
            {
                // Прибытие пассажира
                Passenger passenger = new Passenger(passengerId++, (long)currentTime);
                passengerQueue.add(passenger);
                currentPassengers.add(passenger);

                // Обновляем статистику по максимальному количеству людей
                if (currentPassengers.size() > maxConcurrentPassengers)
                    maxConcurrentPassengers = currentPassengers.size();


                System.out.printf("Время %.1f: Прибыл пассажир %d. Людей на остановке: %d\n",
                        currentTime, passenger.getId(), currentPassengers.size());

                // Генерация времени до следующего пассажира
                nextPassengerArrival = currentTime + generateExponentialTime(currentTimePeriod.getPassengerArrivalRate());

            }
            else
            {
                // Прибытие катера
                int capacity = generateBoatCapacity();
                Boat boat = new Boat(boatId++, capacity);

                System.out.printf("\nВремя %.1f: Прибыл катер %d (вместимость: %d мест)\n",
                        currentTime, boat.getId(), boat.getCapacity());

                // Посадка пассажиров
                int boardedPassengers = 0;
                Iterator<Passenger> iterator = currentPassengers.iterator();
                while (iterator.hasNext() && boat.canBoard())
                {
                    Passenger passenger = iterator.next();
                    passenger.setDepartureTime((long)currentTime);
                    passengerWaitingTimes.add(passenger.getWaitingTime());
                    boat.boardPassenger();
                    iterator.remove();
                    boardedPassengers++;
                    totalPassengersServed++;
                }

                // Удаление пассажиров из очереди
                for (int i = 0; i < boardedPassengers && !passengerQueue.isEmpty(); i++)
                    passengerQueue.poll();


                System.out.printf("Катер %d забрал %d пассажиров. Осталось людей: %d\n",
                        boat.getId(), boardedPassengers, currentPassengers.size());

                // Генерирация времени до следующего катера
                nextBoatArrival = currentTime + generateExponentialTime(currentTimePeriod.getBoatArrivalRate());
            }
        }

        // Вывод результатов
        printStatistics(maxPassengersAllowed);
    }

    // Расчет достаточного интервала между катерами
    public double calculateSufficientBoatInterval(int maxPassengersAllowed, TimePeriod timePeriod)
    {
        // Упрощенная формула на основе теории массового обслуживания (помогла нейросеть)
        double passengerArrivalRate = 1.0 / timePeriod.getPassengerArrivalRate();
        double requiredBoatArrivalRate = passengerArrivalRate / maxPassengersAllowed;
        return 1.0 / requiredBoatArrivalRate;
    }

    // Вывод статистики
    private void printStatistics(int maxPassengersAllowed)
    {
        System.out.println("\n=== РЕЗУЛЬТАТЫ СИМУЛЯЦИИ ===");

        if (passengerWaitingTimes.isEmpty())
        {
            System.out.println("Нет данных о времени ожидания пассажиров.");
            return;
        }

        // Среднее время ожидания
        double avgWaitingTime = passengerWaitingTimes.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0);

        System.out.printf("Среднее время пребывания на остановке: %.2f минут\n", avgWaitingTime);
        System.out.printf("Максимальное количество людей одновременно: %d\n", maxConcurrentPassengers);
        System.out.printf("Общее количество обслуженных пассажиров: %d\n", totalPassengersServed);

        // Расчет рекомендуемых интервалов для каждого временного периода
        System.out.println("\n=== РЕКОМЕНДУЕМЫЕ ИНТЕРВАЛЫ МЕЖДУ КАТЕРАМИ ===");
        for (TimePeriod period : timePeriods)
        {
            double sufficientInterval = calculateSufficientBoatInterval(maxPassengersAllowed, period);
            System.out.printf("Период '%s': %.2f минут между катерами\n", period.getName(), sufficientInterval);
        }

        // Проверка условий
        if (maxConcurrentPassengers <= maxPassengersAllowed)
            System.out.println("\n✓ Условие по максимальному количеству людей выполнено!");
        else
            System.out.printf("\n⚠ Внимание! Максимальное количество людей (%d) превышает допустимое (%d)\n",
                    maxConcurrentPassengers, maxPassengersAllowed);
    }
}

// Метод для ручного ввода параметров и запуска симуляции
public void runInteractiveSimulation()
{
    Scanner scanner = new Scanner(System.in);

    System.out.println("=== НАСТРОЙКА СИМУЛЯЦИИ ПРИЧАЛА МОРСКИХ КАТЕРОВ ===");

    // Тип остановки
    System.out.print("Тип остановки (1 - конечная, 2 - промежуточная): ");
    boolean isFinalStop = scanner.nextInt() == 1;

    boatPierSimulation simulation = new boatPierSimulation(isFinalStop);

    // Ввод временных периодов
    System.out.print("Сколько временных периодов хотите добавить? ");
    int periodsCount = scanner.nextInt();

    for (int i = 0; i < periodsCount; i++) {
        scanner.nextLine(); // очистка буфера

        System.out.printf("\n--- Временной период %d ---\n", i + 1);
        System.out.print("Название периода (например, 'Утро', 'День', 'Вечер'): ");
        String name = scanner.nextLine();

        System.out.print("Среднее время между появлениями пассажиров (минуты): ");
        double passengerRate = scanner.nextDouble();

        System.out.print("Среднее время между появлениями катеров (минуты): ");
        double boatRate = scanner.nextDouble();

        simulation.addTimePeriod(new TimePeriod(name, passengerRate, boatRate));
    }

    // Параметры симуляции
    System.out.print("\nВремя симуляции (минуты): ");
    int simulationTime = scanner.nextInt();

    System.out.print("Максимально допустимое количество людей на остановке: ");
    int maxPassengers = scanner.nextInt();

    scanner.close();

    // Запуск симуляции
    simulation.runSimulation(simulationTime, maxPassengers);
}

public void main(String[] args)
{
    //Автосимуляция
    System.out.println("=== ТЕСТОВАЯ СИМУЛЯЦИЯ ===");

    boatPierSimulation testSimulation = new boatPierSimulation(true);

    testSimulation.addTimePeriod(new TimePeriod("Утро", 5.0, 15.0));    // пассажиры каждые 5 мин, катера каждые 15 мин
    testSimulation.addTimePeriod(new TimePeriod("День", 3.0, 10.0));     // более интенсивное движение
    testSimulation.addTimePeriod(new TimePeriod("Вечер", 8.0, 20.0));    // менее интенсивное движение

    testSimulation.runSimulation(480, 20);

    // runInteractiveSimulation(); //Ручной режиим
}
