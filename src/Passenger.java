class Passenger
{
    private int id;
    private long arrivalTime;
    private long departureTime;

    public Passenger(int id, long arrivalTime)
    {
        this.id = id;
        this.arrivalTime = arrivalTime;
    }

    public void setDepartureTime(long departureTime)
    {
        this.departureTime = departureTime;
    }

    public long getWaitingTime()
    {
        return departureTime - arrivalTime;
    }

    public int getId()
    {
        return id;
    }
    public long getArrivalTime()
    {
        return arrivalTime;
    }
}