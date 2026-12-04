package lab4.service;

import lab4.model.CheckResult;
import lab4.model.Point;
import lab4.state.ResultsBean;
import lab4.validation.PointValidator;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public final class PointService {
    private final ResultsBean resultsBean;

    public PointService(ResultsBean resultsBean) {
        this.resultsBean = resultsBean;
    }

    public CheckResult check(Map<String, String[]> parameters, boolean graph) {
        long started = System.nanoTime();
        Point point = PointValidator.validate(parameters, graph);
        boolean hit = AreaChecker.isHit(point.getX(), point.getY(), point.getR());
        double durationMs = (System.nanoTime() - started) / 1_000_000.0;
        CheckResult result = new CheckResult(point.getX(), point.getY(), point.getR(), hit, durationMs);
        resultsBean.add(result);
        return result;
    }
}
