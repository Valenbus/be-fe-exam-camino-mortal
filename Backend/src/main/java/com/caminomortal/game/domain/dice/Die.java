package com.caminomortal.game.domain.dice;

/**
 * Un "hueso sagrado" de caras personalizadas. A diferencia de un dado clasico (que
 * devuelve 1..n con igual probabilidad), estos dados tienen valores arbitrarios y
 * a veces repetidos grabados en sus caras, segun revelo el sabio en el segundo
 * acto de la leyenda.
 *
 * <p>Modelar el dado como una abstraccion (en vez de un {@code switch} sobre tipos)
 * permite incorporar nuevos dados implementando esta interfaz, sin tocar al
 * lanzador ni a los combates (principio Open/Closed).</p>
 */
public interface Die {

    /** @return cantidad de caras del dado. */
    int faceCount();

    /**
     * @param index indice de cara en {@code [0, faceCount())}
     * @return el valor grabado en esa cara
     */
    int faceAt(int index);

    /** @return etiqueta legible del dado (por ejemplo {@code "d6"}). */
    String label();
}
