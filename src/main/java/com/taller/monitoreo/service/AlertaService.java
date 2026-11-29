package com.taller.monitoreo.service;

import com.taller.monitoreo.dto.response.AlertaStock;

import java.util.List;

public interface AlertaService {

    List<AlertaStock> generarAlertas();
}
