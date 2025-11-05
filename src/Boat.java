class Boat
{
    private int id;
    private int capacity;
    private int currentPassengers;

    public Boat(int id, int capacity)
    {
        this.id = id;
        this.capacity = capacity;
        this.currentPassengers = 0;
    }

    public boolean canBoard()
    {
        return currentPassengers < capacity;
    }

    public void boardPassenger()
    {
        if (canBoard()) {
            currentPassengers++;
        }
    }

    public int getAvailableSeats()
    {
        return capacity - currentPassengers;
    }
    public int getId()
    {
        return id;
    }
    public int getCapacity()
    {
        return capacity;
    }
    public int getCurrentPassengers()
    {
        return currentPassengers;
    }
}