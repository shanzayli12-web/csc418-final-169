package pk.edu.comsats.csc418;

public class Calculator {
    // Personal values for N = 169: K = (N mod 9) + 2, C = N mod 13
    static final int K = 9;
    static final int C = 0;

    public long score(int x) {
        return (long) x * K + C;
    }

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }
}
