/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modulo_CarteleraDinamica;

/**
 *
 * @author ODG-ISC
 */
public class Pelicula {
    private String idPelicula;
    private String titulo;
    private double rating;
    private String rutaImagen; // ruta absoluta al archivo de imagen (poster) de la película, puede ser null

    public Pelicula(String idPelicula, String titulo, double rating) {
        this(idPelicula, titulo, rating, null);
    }

    public Pelicula(String idPelicula, String titulo, double rating, String rutaImagen) {
        this.idPelicula = idPelicula;
        this.titulo = titulo;
        this.rating = rating;
        this.rutaImagen = rutaImagen;
    }

    public String getIdPelicula() { return idPelicula; }
    public String getTitulo() { return titulo; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getRutaImagen() { return rutaImagen; }
    public void setRutaImagen(String rutaImagen) { this.rutaImagen = rutaImagen; }
    public boolean tieneImagen() { return rutaImagen != null && !rutaImagen.isEmpty(); }

    public double obtenerRating() {
        return rating;
    }
}

