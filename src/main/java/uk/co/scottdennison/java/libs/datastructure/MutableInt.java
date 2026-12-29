package uk.co.scottdennison.java.libs.datastructure;

public class MutableInt {
    private int value;

    public MutableInt(int value) {
        this.value = value;
    }

    public int get() {
        return value;
    }

    public void set(int value) {
        this.value = value;
    }

    public void increment() {
        value++;
    }

    public int getAndIncrement() {
        return value++;
    }

    public int incrementAndGet() {
        return ++value;
    }

    public void incrementBy(int increase) {
        value += increase;
    }

    public int getAndIncrementBy(int increase) {
        int temp = value;
        value += increase;
        return temp;
    }

    public int incrementByAndGet(int increase) {
        return value += increase;
    }

    public void decrement() {
        value--;
    }

    public int getAndDecrement() {
        return value--;
    }

    public int decrementAndGet() {
        return --value;
    }

    public void decrementBy(int increase) {
        value -= increase;
    }

    public int getAndDecrementBy(int increase) {
        int temp = value;
        value -= increase;
        return temp;
    }

    public int decrementByAndGet(int increase) {
        return value -= increase;
    }
}
