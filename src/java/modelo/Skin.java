package modelo;

/**
 * Una skin tal y como la mostramos en la web.
 *
 * Mezcla datos de dos sitios, unidos por marketHashName:
 *  - CSGO-API (catálogo): nombre, arma, imagen, rareza, estado...
 *  - Skinport (precios): precio más bajo en venta, precio sugerido, cuántas hay.
 *
 * Gson convierte este objeto a JSON usando los nombres de los atributos,
 * así que el JavaScript recibe {"nombre": ..., "precio": ...}.
 *
 * @author alber
 */
public class Skin {

    // ---- Datos del catálogo (CSGO-API) ----
    private String marketHashName;   // "AK-47 | Redline (Field-Tested)": la clave que une las dos APIs
    private String nombre;           // nombre completo para mostrar
    private String arma;             // "AK-47"
    private String patron;           // "Redline"
    private String estado;           // "Field-Tested" (desgaste)
    private String categoria;        // "rifles" o "cuchillos"
    private String rareza;           // "Covert"
    private String colorRareza;      // "#eb4b4b"
    private String imagen;           // URL de la imagen en el CDN de Steam

    // ---- Datos de precio (Skinport). Son Double (y no double) para poder ser null si no hay precio ----
    private Double precio;           // min_price: lo más barato que hay en venta ahora mismo
    private Double precioSugerido;   // suggested_price
    private Integer cantidad;        // cuántas unidades hay en venta
    private String urlSkinport;      // enlace a la página del objeto en Skinport

    public Skin() {
    }

    /** Copia: la usamos para no modificar el objeto que guardamos en memoria al ponerle el precio. */
    public Skin copiar() {
        Skin s = new Skin();
        s.marketHashName = marketHashName;
        s.nombre = nombre;
        s.arma = arma;
        s.patron = patron;
        s.estado = estado;
        s.categoria = categoria;
        s.rareza = rareza;
        s.colorRareza = colorRareza;
        s.imagen = imagen;
        s.precio = precio;
        s.precioSugerido = precioSugerido;
        s.cantidad = cantidad;
        s.urlSkinport = urlSkinport;
        return s;
    }

    public String getMarketHashName() { return marketHashName; }
    public void setMarketHashName(String marketHashName) { this.marketHashName = marketHashName; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getArma() { return arma; }
    public void setArma(String arma) { this.arma = arma; }

    public String getPatron() { return patron; }
    public void setPatron(String patron) { this.patron = patron; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getRareza() { return rareza; }
    public void setRareza(String rareza) { this.rareza = rareza; }

    public String getColorRareza() { return colorRareza; }
    public void setColorRareza(String colorRareza) { this.colorRareza = colorRareza; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }

    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }

    public Double getPrecioSugerido() { return precioSugerido; }
    public void setPrecioSugerido(Double precioSugerido) { this.precioSugerido = precioSugerido; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public String getUrlSkinport() { return urlSkinport; }
    public void setUrlSkinport(String urlSkinport) { this.urlSkinport = urlSkinport; }
}
