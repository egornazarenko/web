package lab3;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Bean-компонент со списком результатов предыдущих проверок.
 * Хранится в сессии пользователя (атрибут "resultsBean"), поэтому у каждого посетителя своя история.
 */
public class ResultsBean implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_RESULTS = 1000;

    private final List<PointResult> results = new ArrayList<>();

    public ResultsBean() {
    }

    public synchronized void add(PointResult result) {
        results.add(result);
        while (results.size() > MAX_RESULTS) {
            results.remove(0);
        }
    }

    /** Копия списка: безопасно перебирать, пока другие запросы добавляют записи. */
    public synchronized List<PointResult> getResults() {
        return new ArrayList<>(results);
    }

    public synchronized int getSize() {
        return results.size();
    }

    public synchronized void clear() {
        results.clear();
    }
}
