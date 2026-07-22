
import java.io.IOException;
import java.util.ArrayList;

public interface File_IO<T> {

    void saveData(String filename, ArrayList<T> list) throws IOException;

    ArrayList<T> loadData(String filename) throws IOException, ClassNotFoundException;
}
