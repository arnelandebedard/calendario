package com.calendario;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

@Controller
public class CalendarioController {

    @GetMapping("/")
    public String index() {
        return "redirect:/calendario";
    }

    @GetMapping("/calendario")
    public String mostrarCalendario(
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio,
            Model model) {
        
        // Obtener fecha actual si no se especifica
        LocalDate hoy = LocalDate.now();
        int mesActual = (mes != null) ? mes : hoy.getMonthValue();
        int anioActual = (anio != null) ? anio : hoy.getYear();
        
        // Crear el objeto YearMonth
        YearMonth yearMonth = YearMonth.of(anioActual, mesActual);
        LocalDate primerDia = yearMonth.atDay(1);
        int diasEnMes = yearMonth.lengthOfMonth();
        
        // Obtener el día de la semana del primer día (1=Lunes, 7=Domingo)
        int primerDiaSemana = primerDia.getDayOfWeek().getValue();
        
        // Crear la matriz del calendario
        List<List<Integer>> semanas = new ArrayList<>();
        List<Integer> semanaActual = new ArrayList<>();
        
        // Rellenar días vacíos al inicio
        for (int i = 1; i < primerDiaSemana; i++) {
            semanaActual.add(0);
        }
        
        // Rellenar los días del mes
        for (int dia = 1; dia <= diasEnMes; dia++) {
            semanaActual.add(dia);
            
            if (semanaActual.size() == 7) {
                semanas.add(new ArrayList<>(semanaActual));
                semanaActual.clear();
            }
        }
        
        // Completar la última semana si es necesario
        while (semanaActual.size() < 7 && !semanaActual.isEmpty()) {
            semanaActual.add(0);
        }
        if (!semanaActual.isEmpty()) {
            semanas.add(semanaActual);
        }
        
        // Calcular mes anterior y siguiente
        YearMonth mesAnterior = yearMonth.minusMonths(1);
        YearMonth mesSiguiente = yearMonth.plusMonths(1);
        
        // Agregar atributos al modelo
        model.addAttribute("mesActual", mesActual);
        model.addAttribute("anioActual", anioActual);
        model.addAttribute("nombreMes", getNombreMes(mesActual));
        model.addAttribute("semanas", semanas);
        model.addAttribute("diaHoy", hoy.getDayOfMonth());
        model.addAttribute("mesHoy", hoy.getMonthValue());
        model.addAttribute("anioHoy", hoy.getYear());
        model.addAttribute("mesAnteriorNum", mesAnterior.getMonthValue());
        model.addAttribute("anioAnterior", mesAnterior.getYear());
        model.addAttribute("mesSiguienteNum", mesSiguiente.getMonthValue());
        model.addAttribute("anioSiguiente", mesSiguiente.getYear());
        
        return "calendario";
    }
    
    private String getNombreMes(int mes) {
        String[] meses = {
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        };
        return meses[mes - 1];
    }
}