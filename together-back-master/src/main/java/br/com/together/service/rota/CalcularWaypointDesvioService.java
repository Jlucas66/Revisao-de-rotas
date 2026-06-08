package br.com.together.service.rota;

import br.com.together.model.NivelRiscoEnum;
import br.com.together.model.Relato;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CalcularWaypointDesvioService {

    //distância de desvio em graus (~1 grau ≈ 111km, então 0.003 ≈ 333m)
    private static final double DESVIO_SEGURO_GRAUS      = 0.006; //~666m
    private static final double DESVIO_EQUILIBRADO_GRAUS = 0.003; //~333m

    public double[] calcularCentroideRisco(List<Relato> relatos) {
        if (relatos.isEmpty()) return null;

        //filtra apenas ALTO e CRITICO para o cálculo do cluster
        List<Relato> perigosos = relatos.stream()
                .filter(r -> r.getNivelRisco() == NivelRiscoEnum.ALTO
                        || r.getNivelRisco() == NivelRiscoEnum.CRITICO)
                .toList();

        if (perigosos.isEmpty()) return null;

        double latMedia = perigosos.stream()
                .mapToDouble(r -> r.getLatitude().doubleValue())
                .average()
                .orElse(0);

        double lonMedia = perigosos.stream()
                .mapToDouble(r -> r.getLongitude().doubleValue())
                .average()
                .orElse(0);

        return new double[]{latMedia, lonMedia};
    }

    public double[] calcularWaypoint(double latOrigem, double lonOrigem,
                                     double latDestino, double lonDestino,
                                     double[] centroideRisco,
                                     double desvioGraus) {
        //ponto médio do trajeto
        double latMedio = (latOrigem + latDestino) / 2.0;
        double lonMedio = (lonOrigem + lonDestino) / 2.0;

        //vetor direção do trajeto (origem → destino)
        double dLat = latDestino - latOrigem;
        double dLon = lonDestino - lonOrigem;

        //vetor perpendicular (rotação 90°): (-dLon, dLat)
        double norma = Math.sqrt(dLat * dLat + dLon * dLon);
        if (norma == 0) return new double[]{latMedio, lonMedio};

        double perpLat = -dLon / norma;
        double perpLon =  dLat / norma;

        //escolhe o lado do desvio que se afasta do cluster de risco
        double sinal = 1.0;
        if (centroideRisco != null) {
            //produto escalar para saber de qual lado o cluster está
            double dotLat = centroideRisco[0] - latMedio;
            double dotLon = centroideRisco[1] - lonMedio;
            double dot = dotLat * perpLat + dotLon * perpLon;
            //se o cluster está do lado positivo da perpendicular, desvia para o negativo
            sinal = dot > 0 ? -1.0 : 1.0;
        }

        double waypointLat = latMedio + sinal * perpLat * desvioGraus;
        double waypointLon = lonMedio + sinal * perpLon * desvioGraus;

        return new double[]{waypointLat, waypointLon};
    }

    public double[] waypointSeguro(double latO, double lonO, double latD, double lonD,
                                   double[] centroide) {
        return calcularWaypoint(latO, lonO, latD, lonD, centroide, DESVIO_SEGURO_GRAUS);
    }

    public double[] waypointEquilibrado(double latO, double lonO, double latD, double lonD,
                                        double[] centroide) {
        return calcularWaypoint(latO, lonO, latD, lonD, centroide, DESVIO_EQUILIBRADO_GRAUS);
    }
}