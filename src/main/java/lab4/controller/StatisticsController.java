package lab4.controller;

import lab4.model.StateSnapshot;
import lab4.state.ResultsBean;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Controller
public final class StatisticsController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
            .withZone(ZoneId.of("Europe/Moscow"));
    private final ResultsBean resultsBean;

    public StatisticsController(ResultsBean resultsBean) {
        this.resultsBean = resultsBean;
    }

    @GetMapping("/")
    public String statistics(Model model) {
        StateSnapshot snapshot = resultsBean.snapshot();
        model.addAttribute("snapshot", snapshot);
        model.addAttribute("lastCleared", snapshot.getLastClearedAt() == null ?
                "Ещё не выполнялась" : DATE_FORMAT.format(snapshot.getLastClearedAt()) + " МСК");
        return "stats";
    }

    @PostMapping("/clear")
    public String clear() {
        resultsBean.clear();
        return "redirect:/";
    }
}
