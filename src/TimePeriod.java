// Класс для хранения конфигурации времени суток
class TimePeriod
{
    private String name;
    private double passengerArrivalRate; // среднее время между появлениями пассажиров (минуты)
    private double boatArrivalRate;      // среднее время между появлениями катеров (минуты)

    public TimePeriod(String name, double passengerArrivalRate, double boatArrivalRate)
    {
        this.name = name;
        this.passengerArrivalRate = passengerArrivalRate;
        this.boatArrivalRate = boatArrivalRate;
    }


    public String getName()
    {
        return name;
    }
    public double getPassengerArrivalRate()
    {
        return passengerArrivalRate;
    }
    public double getBoatArrivalRate()
    {
        return boatArrivalRate;
    }
}