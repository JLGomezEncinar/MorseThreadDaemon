package org.example;

import java.time.LocalTime;
import java.util.concurrent.TimeUnit;

/****************************************************************************************************************************************
 *   CLASE: "MorseThreadDaemon"
 ****************************************************************************************************************************************
 *   @author  José Luis Gómez                                                                                                            *
 *   @version 1.0 - Versión inicial de la clase.                                                                                         *
 *   @since 14MAY26                                                                                                                      *
 *   @version 2.0 - Añadido soporte para hilos daemon y reloj en segundo plano.                                                          *
 *   @since 27MAY26                                                                                                                      *
 ****************************************************************************************************************************************
 *   COMENTARIOS:                                                                                                                        *
 *        - Adaptación del ejercicio de traducción a Morse utilizando la clase Thread.                                                   *
 *        - Se ha comprobado el comportamiento del hilo del reloj al cambiar el valor de su constante Daemon:                            *
 *        - Si se pone el valor a True el hilo del Reloj termina al finalizar el Productor y el Consumidor.                              *
 *        - Si se pone el valor a False el hilo del Reloj no termina y continúa de manera infinita.                                      *
 ****************************************************************************************************************************************/
public class MorseThreadDaemon {


    public static final boolean PRODUCTOR_DAEMON = false;
    public static final boolean CONSUMIDOR_DAEMON = false;
    public static final boolean RELOJ_DAEMON = true;

    // Constantes de clase
    public static int NUMERO_HILOS = 3;

    public static volatile Buzon a_Buzon;


    public static final String TEXTO = "Nací el 15 de enero de 1980";

    public static final String TEXTO_CONVERTIDO = TEXTO.toUpperCase()
            .replaceAll("[ÁÀÄÂÃÅĀ]", "A")
            .replaceAll("[ÉÈËÊĒĘ]", "E")
            .replaceAll("[ÍÌÏÎĪ]", "I")
            .replaceAll("[ÓÒÖÔÕŌØ]", "O")
            .replaceAll("[ÚÙÜÛŪ]", "U");

    public static final String[] TEXTO_PALABRAS = TEXTO_CONVERTIDO.split(" ");

    public static final String ABECEDARIO_MORSE[] = {
            ".-", "-...", "-.-.", "-..", ".", "..-.", "--.", "....", "..",      // A-I
            ".---", "-.-", ".-..", "--", "-.", "--.--", "---", ".--.", "--.-",  // J-Q
            ".-.", "...", "-", "..-", "...-", ".--", "-..-", "-.--", "--..",    // R-Z
            "-----", ".----", "..---", "...--", "....-",                         // 0-4
            ".....", "-....", "--...", "---..", "----.",                         // 5-9
            ".-.-.-", "--..--", "---...", "..--..", "..--..", ".----.",          // signos
            "-....-", "-..-.", "-.--.-", "-.--.-", ".-..-."
    };

    public static final String ABECEDARIO =
            "ABCDEFGHIJKLMNÑOPQRSTUVWXYZ" +
                    "0123456789" +
                    ".,:¿?'-/()\"";

    public static final int TIEMPO_ESPERA = 1000;
    public static boolean REPRODUCIR_AUDIO = true;

    public static void main(String[] args) {

        a_Buzon = new Buzon();

        Productor l_Productor = new Productor(a_Buzon);
        Consumidor l_Consumidor = new Consumidor(a_Buzon);
        Reloj l_Reloj = new Reloj();

        Thread hiloProductor = new Thread(l_Productor, "Hilo-Productor");
        Thread hiloConsumidor = new Thread(l_Consumidor, "Hilo-Consumidor");
        Thread hiloReloj = new Thread(l_Reloj, "Hilo-Reloj");

        // Configuración de daemon
        hiloProductor.setDaemon(PRODUCTOR_DAEMON);
        hiloConsumidor.setDaemon(CONSUMIDOR_DAEMON);
        hiloReloj.setDaemon(RELOJ_DAEMON);

        hiloProductor.start();
        hiloConsumidor.start();
        hiloReloj.start();

        try {
            hiloProductor.join();
            hiloConsumidor.join();


        } catch (InterruptedException e) {
            System.out.println("ERROR: Hilo interrumpido");
        }

        System.out.println("Programa principal finalizado");
    } // main
} // MorseThreadDaemon

class Productor implements Runnable {

    private Buzon a_Buzon = null;

    public Productor(Buzon p_Buzon) {
        a_Buzon = p_Buzon;
    } // Productor()

    @Override
    public void run() {

        for (int l_Contador = 0;
             l_Contador < MorseThreadDaemon.TEXTO_PALABRAS.length;
             l_Contador++) {




                a_Buzon.setA_Palabra(MorseThreadDaemon.TEXTO_PALABRAS[l_Contador]);

        }

        // Mostrar si es daemon antes de finalizar
        System.out.println(
                Thread.currentThread().getName()
                        + " finaliza. ¿Es daemon?: "
                        + Thread.currentThread().isDaemon()
        );
    } // run()
} // Productor

class Consumidor implements Runnable {

    private Buzon a_Buzon = null;
    private String l_PalabraATraducir = "";
    private int l_ContadorLetras = 0;
    private String l_PalabraTraducida = null;

    private MorseAudio l_Reproductor = new MorseAudio();

    public Consumidor(Buzon p_Buzon) {
        a_Buzon = p_Buzon;
    } // Consumidor()

    @Override
    public void run() {

        for (l_ContadorLetras = 0;
             l_ContadorLetras < MorseThreadDaemon.TEXTO_PALABRAS.length;
             l_ContadorLetras++) {

            String l_PalabraATraducir = a_Buzon.getA_Palabra();

            String l_PalabraTraducida = traducirPalabraAMorse(l_PalabraATraducir);
            procesarSalida(l_PalabraATraducir, l_PalabraTraducida);

        }

        // Mostrar si es daemon antes de finalizar
        System.out.println(
                Thread.currentThread().getName()
                        + " finaliza. ¿Es daemon?: "
                        + Thread.currentThread().isDaemon()
        );
    } // run()

    private void procesarSalida(
            String p_PalabraATraducir,
            String p_PalabraTraducida) {

        System.out.println(
                p_PalabraATraducir
                        + " -> "
                        + p_PalabraTraducida
        );
        if (MorseThreadDaemon.REPRODUCIR_AUDIO) {
            l_Reproductor.reproducirAudioMorse(p_PalabraTraducida);
            l_Reproductor.silencio("PALABRA");
        } else {
            try {
                TimeUnit.MILLISECONDS.sleep(MorseThreadDaemon.TIEMPO_ESPERA);
            } catch (InterruptedException p_Excepcion) {
                System.out.println("ERROR: No se pudo hacer sleep()");
            }
        }
    } // procesarSalida

    private String traducirPalabraAMorse(
            String p_PalabraAConvertir) {

        String l_PalabraTraducida = "";
        int l_IndiceLetra = 0;
        char l_LetraATraducir;

        for (int l_Contador = 0;
             l_Contador < p_PalabraAConvertir.length();
             l_Contador++) {

            l_LetraATraducir =
                    p_PalabraAConvertir.charAt(l_Contador);

            l_IndiceLetra =
                    MorseThreadDaemon.ABECEDARIO.indexOf(l_LetraATraducir);

            if (l_IndiceLetra >= 0) {
                l_PalabraTraducida +=
                        MorseThreadDaemon.ABECEDARIO_MORSE[l_IndiceLetra]
                                + " ";
            } else {
                System.out.println(
                        "No se pudo traducir la letra "
                                + l_LetraATraducir
                );
            }
        }

        return l_PalabraTraducida;
    } // traducirPalabraAMorse
} // Consumidor

class Reloj implements Runnable {

    @Override
    public void run() {

        while (true) {

            System.out.println(
                    "[RELOJ] Hora actual: "
                            + LocalTime.now()
            );

            try {
                TimeUnit.SECONDS.sleep(5);

            } catch (InterruptedException e) {
                System.out.println("ERROR: Reloj interrumpido");
            }
        }
    } // run()
} // Reloj

class Buzon {

    private String a_Palabra = null;
    private Boolean isTurnProductor = true;

    public synchronized Boolean getTurnProductor() {
        return isTurnProductor;
    }

    public void setTurnProductor(Boolean turnProductor) {
        isTurnProductor = turnProductor;
    }
    public synchronized void setA_Palabra(String a_Palabra) {
        while (!isTurnProductor) {
            try {
                wait();
            } catch (InterruptedException e) {
                System.out.println("ERROR: Fallo al realizar la interrupción");
            }
        }
        this.a_Palabra = a_Palabra;
        isTurnProductor = false;
        notify();
    } // setA_Palabra

    public synchronized String getA_Palabra() {
        while (isTurnProductor) {
            try {
                wait();
            } catch (InterruptedException e) {
                System.out.println("ERROR: Fallo al realizar la interrupción");
            }
        }
        isTurnProductor = true;
        notify();
        return a_Palabra;
    } //




} // Buzon