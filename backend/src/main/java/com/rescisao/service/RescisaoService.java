package com.rescisao.service;

import com.rescisao.dto.RescisaoRequest;
import com.rescisao.dto.RescisaoResponse;
import com.rescisao.model.TipoAviso;
import com.rescisao.model.TipoRescisao;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class RescisaoService {

    // Tabela progressiva INSS 2024
    private static final double[][] TABELA_INSS = {
        {1412.00,  0.075},
        {2666.68,  0.090},
        {4000.03,  0.120},
        {7786.02,  0.140}
    };

    // Tabela progressiva IRRF 2024
    private static final double[][] TABELA_IRRF = {
        {2259.20, 0.0,   0.00},
        {2826.65, 0.075, 169.44},
        {3751.05, 0.150, 381.44},
        {4664.68, 0.225, 662.77},
        {Double.MAX_VALUE, 0.275, 869.36}
    };

    public RescisaoResponse calcular(RescisaoRequest req) {
        LocalDate admissao = req.getDataAdmissao();
        LocalDate demissao = req.getDataDemissao();

        long totalDias = ChronoUnit.DAYS.between(admissao, demissao);
        int anos  = (int) (totalDias / 365);
        int meses = (int) ((totalDias % 365) / 30);
        int dias  = (int) (totalDias % 30);

        int diasUltimoMes = demissao.getDayOfMonth();
        double salario = req.getSalarioBruto();

        // ---- Saldo de salário ----
        double saldoSalario = round2((salario / 30.0) * diasUltimoMes);

        // ---- Aviso prévio indenizado ----
        // Só se sem justa causa ou acordo, e tipo INDENIZADO
        boolean temAvisoIndenizado =
            req.getTipoAviso() == TipoAviso.INDENIZADO
            && req.getTipoRescisao() != TipoRescisao.POR_JUSTA_CAUSA
            && req.getTipoRescisao() != TipoRescisao.PEDIDO_DEMISSAO;
        double avisoIndenizado = temAvisoIndenizado ? salario : 0;

        // ---- Férias proporcionais ----
        // Conta o mês corrente se >= 15 dias trabalhados
        int mesesFerias = meses + (diasUltimoMes >= 15 ? 1 : 0);
        double feriasProporcionais = round2((salario / 12.0) * mesesFerias);
        double tercoFeriasProporcionais = round2(feriasProporcionais / 3.0);

        // ---- Férias vencidas ----
        // Na justa causa, só mantém férias vencidas + 1/3
        double feriasVencidas     = round2((salario / 30.0) * req.getFeriasvencidas());
        double tercoFeriasVencidas = round2(feriasVencidas / 3.0);

        // ---- 13º proporcional ----
        // Justa causa perde o 13º
        double decimoTerceiro = 0;
        if (req.getTipoRescisao() != TipoRescisao.POR_JUSTA_CAUSA) {
            int meses13 = meses + (diasUltimoMes >= 15 ? 1 : 0);
            decimoTerceiro = round2((salario / 12.0) * meses13);
        }

        // ---- FGTS acumulado estimado ----
        long mesesFgts = totalDias / 30;
        double fgtsAcumulado = round2(salario * 0.08 * mesesFgts);

        // ---- Multa FGTS ----
        double percentualMulta = 0;
        if (req.getTipoRescisao() == TipoRescisao.SEM_JUSTA_CAUSA)  percentualMulta = 0.40;
        else if (req.getTipoRescisao() == TipoRescisao.ACORDO_MUTUO) percentualMulta = 0.20;
        double multaFgts = round2(fgtsAcumulado * percentualMulta);

        // ---- Horas extras ----
        double valorHora = salario / 220.0;
        double horasExtrasVal = round2(req.getHorasExtras() * valorHora * 1.5);

        // ---- Banco de horas ----
        double bancoHorasVal = round2(req.getBancoHoras() * valorHora);

        // ---- Total bruto ----
        double totalBruto = round2(
            saldoSalario + avisoIndenizado
            + feriasProporcionais + tercoFeriasProporcionais
            + feriasVencidas + tercoFeriasVencidas
            + decimoTerceiro + multaFgts
            + horasExtrasVal + bancoHorasVal
        );

        // ---- Descontos ----
        // Base INSS: saldo + aviso + horas extras (não incide sobre férias, multa, 13º)
        double baseInss = saldoSalario + avisoIndenizado + horasExtrasVal;
        double descontoInss = round2(calcularInss(baseInss));

        // Base IRRF: base INSS - desconto INSS - dedução dependente (não implementado aqui)
        double baseIrrf = baseInss - descontoInss;
        double descontoIrrf = round2(calcularIrrf(baseIrrf));

        double totalDescontos = round2(descontoInss + descontoIrrf);
        double totalLiquido   = round2(totalBruto - totalDescontos);

        // ---- Flags ----
        boolean podeSacarFgts = req.getTipoRescisao() != TipoRescisao.PEDIDO_DEMISSAO
                                && req.getTipoRescisao() != TipoRescisao.POR_JUSTA_CAUSA;
        boolean temSeguro = req.getTipoRescisao() == TipoRescisao.SEM_JUSTA_CAUSA && anos >= 1;

        return RescisaoResponse.builder()
            .anosServico(anos).mesesServico(meses).diasServico(dias)
            .saldoSalario(saldoSalario)
            .avisoPrevioIndenizado(avisoIndenizado)
            .feriasProporcionais(feriasProporcionais)
            .tercoFeriasProporcionais(tercoFeriasProporcionais)
            .feriasVencidas(feriasVencidas)
            .tercoFeriasVencidas(tercoFeriasVencidas)
            .decimoTerceiroProporcional(decimoTerceiro)
            .multaFgts(multaFgts)
            .horasExtras(horasExtrasVal)
            .bancoHoras(bancoHorasVal)
            .descontoInss(descontoInss)
            .descontoIrrf(descontoIrrf)
            .totalBruto(totalBruto)
            .totalDescontos(totalDescontos)
            .totalLiquido(totalLiquido)
            .fgtsAcumuladoEstimado(fgtsAcumulado)
            .percentualMultaFgts(percentualMulta * 100)
            .podeSacarFgts(podeSacarFgts)
            .temDireitoSeguroDesemprego(temSeguro)
            .build();
    }

    // ---- Tabela progressiva INSS (alíquota efetiva por faixa) ----
    private double calcularInss(double salario) {
        if (salario <= 0) return 0;
        double inss = 0;
        double anterior = 0;
        for (double[] faixa : TABELA_INSS) {
            double teto  = faixa[0];
            double aliq  = faixa[1];
            if (salario <= teto) {
                inss += (salario - anterior) * aliq;
                break;
            } else {
                inss += (teto - anterior) * aliq;
            }
            anterior = teto;
            if (salario <= teto) break;
        }
        return inss;
    }

    // ---- Tabela IRRF 2024 ----
    private double calcularIrrf(double base) {
        for (double[] faixa : TABELA_IRRF) {
            if (base <= faixa[0]) {
                double bruto = base * faixa[1] - faixa[2];
                return Math.max(0, bruto);
            }
        }
        return 0;
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
