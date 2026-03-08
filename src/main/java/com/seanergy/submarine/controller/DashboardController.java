package com.seanergy.submarine.controller;

import com.seanergy.submarine.model.SubmarineStatus;
import com.seanergy.submarine.service.HistoryService;
import com.seanergy.submarine.service.SubmarineSimulatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final SubmarineSimulatorService simulatorService;
    private final HistoryService            historyService;

    /** Dashboard temps réel */
    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("status", simulatorService.getCurrentStatus());
        return "dashboard";
    }

    /** Snapshot JSON — polling AJAX toutes les secondes */
    @GetMapping(value = "/api/status", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<SubmarineStatus> getStatus() {
        return ResponseEntity.ok(simulatorService.getCurrentStatus());
    }

    /** Page historique paginée */
    @GetMapping("/history")
    public String history(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {
        model.addAttribute("history", historyService.buildHistoryView(page, size));
        return "history";
    }
}
