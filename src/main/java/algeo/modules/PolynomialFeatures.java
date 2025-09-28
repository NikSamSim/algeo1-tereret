package algeo.modules;

import java.util.List;

public class PolynomialFeatures {
    public Matriks X;                  // matriks fitur polinomial
    public List<int[]> monomials;      // daftar eksponen monomial

    public PolynomialFeatures(Matriks X, List<int[]> monomials) {
        this.X = X;
        this.monomials = monomials;
    }
}
