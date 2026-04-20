import java.io.*;
import java.util.Random;

public class MezclaDirecta {

    public static void main(String[] args) {
        String archivoOrigen = "datos.dat";
        int cantidad = 20; // Usamos 20 para que se vea claro en la consola

        try {
            // 1. Generar y mostrar estado inicial
            generarArchivo(archivoOrigen, cantidad);
            System.out.println("--- ESTADO INICIAL (Desordenado) ---");
            mostrarArchivo(archivoOrigen);
            System.out.println("------------------------------------\n");

            // 2. Ejecutar Ordenación
            System.out.println("Ordenando archivo...");
            ordenarMezclaDirecta(archivoOrigen);

            // 3. Mostrar estado final
            System.out.println("\n--- ESTADO FINAL (Ordenado) ---");
            mostrarArchivo(archivoOrigen);
            System.out.println("------------------------------------");

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // NUEVO MÉTODO PARA VALIDACIÓN
    public static void mostrarArchivo(String nombre) throws IOException {
        try (DataInputStream in = new DataInputStream(new FileInputStream(nombre))) {
            int contador = 0;
            while (in.available() > 0) {
                System.out.print(in.readInt() + "\t");
                contador++;
                // Salto de línea cada 10 números para que se vea ordenado
                if (contador % 10 == 0) System.out.println();
            }
            System.out.println();
        } catch (FileNotFoundException e) {
            System.out.println("El archivo aún no existe.");
        }
    }

    public static void ordenarMezclaDirecta(String archivo) throws IOException {
        int lon = 1;
        int n = contarElementos(archivo);

        while (lon < n) {
            particionar(archivo, "f1.dat", "f2.dat", lon);
            fusionar(archivo, "f1.dat", "f2.dat", lon);
            lon *= 2;
        }
    }

    private static void particionar(String origen, String f1, String f2, int lon) throws IOException {
        try (DataInputStream in = new DataInputStream(new FileInputStream(origen));
             DataOutputStream out1 = new DataOutputStream(new FileOutputStream(f1));
             DataOutputStream out2 = new DataOutputStream(new FileOutputStream(f2))) {

            boolean destinoF1 = true;
            while (in.available() > 0) {
                for (int i = 0; i < lon && in.available() > 0; i++) {
                    int num = in.readInt();
                    if (destinoF1) out1.writeInt(num);
                    else out2.writeInt(num);
                }
                destinoF1 = !destinoF1;
            }
        }
    }

    private static void fusionar(String destino, String f1, String f2, int lon) throws IOException {
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(destino));
             DataInputStream in1 = new DataInputStream(new FileInputStream(f1));
             DataInputStream in2 = new DataInputStream(new FileInputStream(f2))) {

            while (in1.available() > 0 && in2.available() > 0) {
                int i = 0, j = 0;
                int num1 = in1.readInt();
                int num2 = in2.readInt();

                while (i < lon && j < lon) {
                    if (num1 <= num2) {
                        out.writeInt(num1);
                        i++;
                        if (i < lon && in1.available() > 0) num1 = in1.readInt();
                        else break;
                    } else {
                        out.writeInt(num2);
                        j++;
                        if (j < lon && in2.available() > 0) num2 = in2.readInt();
                        else break;
                    }
                }
                while (i < lon) { 
                    out.writeInt(num1); i++; 
                    if (i < lon && in1.available() > 0) num1 = in1.readInt(); 
                }
                while (j < lon) { 
                    out.writeInt(num2); j++; 
                    if (j < lon && in2.available() > 0) num2 = in2.readInt(); 
                }
            }
            while (in1.available() > 0) out.writeInt(in1.readInt());
            while (in2.available() > 0) out.writeInt(in2.readInt());
        }
    }

    private static void generarArchivo(String nombre, int n) throws IOException {
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(nombre))) {
            Random r = new Random();
            for (int i = 0; i < n; i++) out.writeInt(r.nextInt(100));
        }
    }

    private static int contarElementos(String nombre) throws IOException {
        try (DataInputStream in = new DataInputStream(new FileInputStream(nombre))) {
            int count = 0;
            while (in.available() > 0) { in.readInt(); count++; }
            return count;
        }
    }
}
