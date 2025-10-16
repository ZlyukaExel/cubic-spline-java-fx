package org.example.javafx;

public class CubicSpline {
    private final double[] x;
    private final double[] a, b, c, d;

    public CubicSpline(double[] x, double[] y) {
        // Проверка значений
        if (x.length != y.length) {
            throw new IllegalArgumentException("Длины x и y не совпадают!");
        }

        if (x.length < 2) {
            throw new IllegalArgumentException("Слишком мало точек для построения сплайна!");
        }

        this.x = x.clone();
        int n = x.length; // Кол-во точек
        this.a = y.clone();
        this.b = new double[n - 1];
        this.c = new double[n];
        this.d = new double[n - 1];

        // Длины отрезков
        double[] h = new double[n - 1];
        for (int i = 0; i < n - 1; i++) {
            h[i] = x[i + 1] - x[i];
        }

        double[][] A = new double[n][n];
        double[] B = new double[n];

        A[0][0] = 1.0;
        A[n - 1][n - 1] = 1.0;

        for (int i = 1; i < n - 1; i++) {
            A[i][i - 1] = h[i - 1];
            A[i][i] = 2.0 * (h[i - 1] + h[i]);
            A[i][i + 1] = h[i];
            B[i] = 3.0 * ((a[i + 1] - a[i]) / h[i] - (a[i] - a[i - 1]) / h[i - 1]);
        }

        double[] cSol = solveLinearSystem(A, B);
        System.arraycopy(cSol, 0, c, 0, n);

        for (int i = 0; i < n - 1; i++) {
            d[i] = (c[i + 1] - c[i]) / (3.0 * h[i]);
            b[i] = (a[i + 1] - a[i]) / h[i] - h[i] * (c[i + 1] + 2.0 * c[i]) / 3.0;
        }
    }

    public double point(double param) {
        if (param < x[0] || param > x[x.length - 1]) {
            return Double.NaN;
        }

        int i = searchIndex(param);
        double dx = param - x[i];
        return a[i] + b[i] * dx + c[i] * dx * dx + d[i] * dx * dx * dx;
    }

    private int searchIndex(double xVal) {
        int lo = 0;
        int hi = x.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            if (x[mid] <= xVal && xVal < x[mid + 1]) {
                return mid;
            } else if (xVal < x[mid]) {
                hi = mid - 1;
            } else {
                lo = mid + 1;
            }
        }
        return x.length - 2;
    }

    private double[] solveLinearSystem(double[][] A, double[] B) {
        int n = A.length;
        // Прямой ход метода Гаусса с частичным выбором главного элемента
        for (int i = 0; i < n; i++) {
            // Частичный выбор главного элемента
            int maxRow = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(A[k][i]) > Math.abs(A[maxRow][i])) {
                    maxRow = k;
                }
            }
            // Обмен строк
            double[] tempA = A[i];
            A[i] = A[maxRow];
            A[maxRow] = tempA;
            double tempB = B[i];
            B[i] = B[maxRow];
            B[maxRow] = tempB;

            // Приведение к верхнетреугольному виду
            for (int k = i + 1; k < n; k++) {
                double factor = A[k][i] / A[i][i];
                B[k] -= factor * B[i];
                for (int j = i; j < n; j++) {
                    A[k][j] -= factor * A[i][j];
                }
            }
        }

        // Обратный ход
        double[] xSol = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            xSol[i] = B[i];
            for (int j = i + 1; j < n; j++) {
                xSol[i] -= A[i][j] * xSol[j];
            }
            xSol[i] /= A[i][i];
        }
        return xSol;
    }
}