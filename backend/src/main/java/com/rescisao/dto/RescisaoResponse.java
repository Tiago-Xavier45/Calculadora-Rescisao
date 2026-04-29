package com.rescisao.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RescisaoResponse {

    // --- Período ---
    private int anosServico;
    private int mesesServico;
    private int diasServico;

    // --- Verbas rescisórias (créditos) ---
    private double saldoSalario;
    private double avisoPrevioIndenizado;
    private double feriasProporcionais;
    private double tercoFeriasProporcionais;
    private double feriasVencidas;
    private double tercoFeriasVencidas;
    private double decimoTerceiroProporcional;
    private double multaFgts;          // 40% sem justa causa / 20% acordo mútuo
    private double horasExtras;
    private double bancoHoras;

    // --- Descontos ---
    private double descontoInss;
    private double descontoIrrf;

    // --- Totais ---
    private double totalBruto;
    private double totalDescontos;
    private double totalLiquido;

    // --- FGTS ---
    private double fgtsAcumuladoEstimado;
    private double percentualMultaFgts;

    // --- Flags informativas ---
    private boolean podeSacarFgts;
    private boolean temDireitoSeguroDesemprego;
}
