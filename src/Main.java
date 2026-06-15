import Servicios.Servicios;
import Servicios.Solucion;

public class Main {
    public static void main(String[] args) {
        Servicios misServicios = new Servicios("src/CSV/Camiones.csv", "src/CSV/Paquetes.csv");


        System.out.println("Backtracking:");
        Solucion solucionBack = misServicios.backtracking();
        System.out.println(solucionBack.toString());


        System.out.println("\n Greedy:");
        Solucion solucionGreedy = misServicios.greedy();
        System.out.println(solucionGreedy.toString());
    }
}