package Servicios;

import Entidades.Camion;
import Entidades.Paquete;

import java.util.List;

public class Solucion {
    private List<Camion> camionesAsignados;
    private int pesoNoAsignado;
    private int metrica;

    public Solucion(List<Camion> camiones, int pesoNoAsignado, int metrica) {
        this.camionesAsignados = camiones;
        this.pesoNoAsignado = pesoNoAsignado;
        this.metrica = metrica;
    }

    // El toString formatea la salida exactamente como lo pide el PDF
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Solución obtenida:\n");

        for (Camion c : camionesAsignados) {
            sb.append(" - Camión ").append(c.getPatente()).append(" lleva: ");
            if (c.getPaquetesCargados().isEmpty()) {
                sb.append("Vacío");
            } else {
                for (Paquete p : c.getPaquetesCargados()) {
                    sb.append("[").append(p.getCodigo_paquete()).append("] ");
                }
            }
            sb.append("\n");
        }

        sb.append("Peso no asignado: ").append(pesoNoAsignado).append(" kg.\n");
        sb.append("Métrica para analizar el costo de la solución: ").append(metrica).append("\n");

        return sb.toString();
    }
}
