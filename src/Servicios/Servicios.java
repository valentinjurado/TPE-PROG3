package Servicios;

import Entidades.Camion;
import Entidades.Paquete;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;

public class Servicios {
    //Paquetes


    private TreeMap<Integer, List<Paquete>> paquetesPorUrgencia;
    private HashMap<String, Paquete> paquetesPorCodigo;
    private List<Paquete> conAlimentos;
    private List<Paquete> sinAlimentos;
    private List<Paquete> todosLosPaquetes;

    //Camiones
    private Solucion mejorSolucionBacktracking;
    private int mejorPesoNoAsignado;
    private int estadosGenerados;
    private List<Camion> camiones;
    private int candidatosConsiderados;



    /*
     * Complejidad temporal: O(P + C)
     * (P = cantidad total de paquetes, C = cantidad total de camiones)
     */

    public Servicios(String pathCamiones, String pathPaquetes) {
        this.paquetesPorCodigo = new HashMap<>();
        this.conAlimentos = new ArrayList<>();
        this.sinAlimentos = new ArrayList<>();
        this.camiones = new ArrayList<>();
        this.paquetesPorUrgencia = new TreeMap<>();
        this.todosLosPaquetes = new ArrayList<>();

        // Cargamos los datos
        cargarCamiones(pathCamiones);
        cargarPaquetes(pathPaquetes);
    }



    private void cargarPaquetes(String path) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String linea = br.readLine();

            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split(";");

                // Parseo de datos según el orden del enunciado
                int id_paquete = Integer.parseInt(datos[0].trim());
                String codigo_paquete = datos[1].trim();
                int peso_kg = Integer.parseInt(datos[2].trim());
                boolean contiene_alimentos = datos[3].trim().equals("1");
                int nivel_urgencia = Integer.parseInt(datos[4].trim());

                Paquete p = new Paquete(id_paquete, codigo_paquete, peso_kg, contiene_alimentos, nivel_urgencia);

                todosLosPaquetes.add(p);
                // Para Servicio 1 (O(1))
                paquetesPorCodigo.put(codigo_paquete, p);

                // Para Servicio 2
                if (contiene_alimentos) {
                    conAlimentos.add(p);
                } else {
                    sinAlimentos.add(p);
                }

                if (!paquetesPorUrgencia.containsKey(nivel_urgencia)) {
                    paquetesPorUrgencia.put(nivel_urgencia, new ArrayList<>());
                }
                paquetesPorUrgencia.get(nivel_urgencia).add(p);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void cargarCamiones(String path) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String linea = br.readLine();

            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split(";");

                int id_camion = Integer.parseInt(datos[0].trim());
                String patente = datos[1].trim();
                boolean esta_refrigerado = datos[2].trim().equals("1"); // 1 es true
                int capacidad_kg = Integer.parseInt(datos[3].trim());

                Camion c = new Camion(id_camion, patente, esta_refrigerado, capacidad_kg);


                camiones.add(c);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }




    /*
     * Complejidad temporal: O(1)
     */
    public Paquete servicio1(String codigo_paquete) {
        return paquetesPorCodigo.get(codigo_paquete);
    }





    /*
     * Complejidad temporal: O(1)
     */
    public List<Paquete> servicio2(boolean contiene_alimentos) {
        if (contiene_alimentos) {
            return conAlimentos;
        } else {
            return sinAlimentos;
        }
    }



    /*
     * Complejidad temporal: O(K * log U + R)
     * (K = tamaño del rango iterado, U = niveles de urgencia en el árbol, R = paquetes encontrados)
     */
    public List<Paquete> servicio3(int urgenciaMinima, int urgenciaMaxima) {

        List<Paquete> paquetesEnRango = new ArrayList<>();

        for (int i = urgenciaMinima; i <= urgenciaMaxima; i++) {

            if (paquetesPorUrgencia.containsKey(i)) {

                List<Paquete> paquetesEncontrados = paquetesPorUrgencia.get(i);
                paquetesEnRango.addAll(paquetesEncontrados);
            }
        }

        return paquetesEnRango;
    }




    public Solucion backtracking() {

        this.mejorSolucionBacktracking = null;
        this.mejorPesoNoAsignado = Integer.MAX_VALUE;
        this.estadosGenerados = 0;


        for (Camion c : camiones) {
            c.limpiarCamion();
        }

        List<Paquete> todosLosPaquetes = new ArrayList<>(paquetesPorCodigo.values());

        back(todosLosPaquetes, 0, 0);

        return mejorSolucionBacktracking;
    }

    private void back(List<Paquete> todosLosPaquetes, int indicePaquete, int pesoNoAsignadoActual) {
        this.estadosGenerados++;


        if (pesoNoAsignadoActual >= mejorPesoNoAsignado) {
            return;
        }

        if (indicePaquete == todosLosPaquetes.size()) {
            this.mejorPesoNoAsignado = pesoNoAsignadoActual;

            this.mejorSolucionBacktracking = nuevaCopiaDeSolucion(pesoNoAsignadoActual, estadosGenerados);
            return;
        }

        Paquete p = todosLosPaquetes.get(indicePaquete);


        for (Camion c : camiones) {
            if (c.puedeCargar(p)) {
                c.agregarPaquete(p);
                back(todosLosPaquetes, indicePaquete + 1, pesoNoAsignadoActual);
                c.quitarPaquete(p);
            }
        }

        back(todosLosPaquetes, indicePaquete + 1, pesoNoAsignadoActual + p.getPeso_kg());
    }
    private Solucion nuevaCopiaDeSolucion(int pesoNoAsignado, int estados) {
        List<Camion> copiaExactaCamiones = new ArrayList<>();

        for (Camion c : camiones) {

            Camion copiaCamion = new Camion(c.getId_camion(), c.getPatente(), c.isEsta_refrigerado(), c.getCapacidad_kg());

            for (Paquete p : c.getPaquetesCargados()) {
                copiaCamion.agregarPaquete(p);
            }

            copiaExactaCamiones.add(copiaCamion);
        }

        return new Solucion(copiaExactaCamiones, pesoNoAsignado, estados);
    }


    public Solucion greedy() {
        this.candidatosConsiderados = 0;

        for (Camion c : camiones) {
            c.limpiarCamion();
        }

        List<Paquete> candidatos = new ArrayList<>(paquetesPorCodigo.values());

        while (!candidatos.isEmpty()) {

            Paquete mejorCandidato = seleccionarMejorCandidato(candidatos);

            if (mejorCandidato == null) {
                break;
            }

            for (Camion c : camiones) {
                if (c.puedeCargar(mejorCandidato)) {
                    c.agregarPaquete(mejorCandidato);
                    candidatos.remove(mejorCandidato);
                    break;
                }
            }
        }

        int pesoNoAsignado = 0;
        for (Paquete p : candidatos) {
            pesoNoAsignado += p.getPeso_kg();
        }

        return nuevaCopiaDeSolucion(pesoNoAsignado, candidatosConsiderados);
    }



    private Paquete seleccionarMejorCandidato(List<Paquete> candidatos) {
        Paquete mejor = null;

        for (Paquete p : candidatos) {
            this.candidatosConsiderados++;

            if (mejor == null || p.getPeso_kg() > mejor.getPeso_kg()) {


                if (entraEnAlgunCamion(p)) {
                    mejor = p;
                }
            }
        }
        return mejor;
    }

    private boolean entraEnAlgunCamion(Paquete p) {
        for (Camion c : camiones) {
            if (c.puedeCargar(p)) {
                return true;
            }
        }
        return false;
    }
}
