package lab4.controller;

import jakarta.servlet.http.HttpServletRequest;
import lab4.model.CheckResult;
import lab4.service.PointService;
import lab4.state.ResultsBean;
import lab4.validation.PointValidator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public final class PointController {
    private final PointService pointService;
    private final ResultsBean resultsBean;

    public PointController(PointService pointService, ResultsBean resultsBean) {
        this.pointService = pointService;
        this.resultsBean = resultsBean;
    }

    @GetMapping("/points")
    public String points(@RequestParam(name = "r", defaultValue = "") String r, ModelMap model) {
        showForm(model, "", "", PointValidator.RADII.contains(r) ? r : "");
        return "points";
    }

    @PostMapping("/points")
    public ModelAndView checkForm(HttpServletRequest request, RedirectAttributes redirect) {
        try {
            CheckResult result = pointService.check(request.getParameterMap(), false);
            redirect.addAttribute("r", result.getR().toPlainString());
            return new ModelAndView("redirect:/points");
        } catch (IllegalArgumentException error) {
            ModelAndView view = new ModelAndView("points");
            view.setStatus(HttpStatus.BAD_REQUEST);
            showForm(view.getModelMap(), firstParameter(request, "x"), firstParameter(request, "y"),
                    firstParameter(request, "r"));
            view.addObject("error", error.getMessage());
            return view;
        }
    }

    @PostMapping("/points/graph")
    public ModelAndView checkGraph(HttpServletRequest request) {
        ModelAndView view = new ModelAndView("fragments/results :: results");
        try {
            pointService.check(request.getParameterMap(), true);
        } catch (IllegalArgumentException error) {
            view.setStatus(HttpStatus.BAD_REQUEST);
            view.addObject("error", error.getMessage());
        }
        view.addObject("snapshot", resultsBean.snapshot());
        return view;
    }

    private void showForm(ModelMap model, String x, String y, String r) {
        model.addAttribute("xValues", List.of(-4, -3, -2, -1, 0, 1, 2, 3, 4));
        model.addAttribute("rValues", List.of(1, 2, 3, 4, 5));
        model.addAttribute("xText", x);
        model.addAttribute("yText", y);
        model.addAttribute("rText", r);
        model.addAttribute("snapshot", resultsBean.snapshot());
    }

    private static String firstParameter(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.strip();
    }
}
