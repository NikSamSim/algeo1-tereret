package algeo.modules;

import java.util.List;

public class EliminationResult {
    public Matriks hasil;     
    public List<String> langkah; 
    public String metode;      

    public EliminationResult(Matriks hasil, List<String> langkah, String metode) {
        this.hasil = hasil;
        this.langkah = langkah;
        this.metode = metode;
    }
}
