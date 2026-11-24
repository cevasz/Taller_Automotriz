package com.usta.taller.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@DynamicUpdate
@Table(name = "repuestos")
public class RepuestoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_repuesto")
    private Long id;

    @Column(nullable = false, length = 100)
    @NotBlank
    @Size(max = 100)
    private String nombre;

    @Column(length = 255)
    @Size(max = 255)
    private String descripcion;

    @Column(nullable = false, precision = 12, scale = 2)
    @NotNull
    @Positive
    @Digits(integer = 10, fraction = 2)
    private BigDecimal precio;

    @Column(nullable = false, length = 13)
    @NotBlank
    @Pattern(regexp = "[0-9]{13}")
    private String ean;

    @Column(nullable = false)
    @NotNull
    @PositiveOrZero
    private Integer stock;

    @Column(length = 200)
    @Size(max = 200)
    private String imagen;

    @Column(name = "estado_repuesto", nullable = false)
    private boolean activo = true;

    @ManyToMany
    @JoinTable(name = "repuestos_modelos",
            joinColumns = @JoinColumn(name = "id_repuesto"),
            inverseJoinColumns = @JoinColumn(name = "id_modelo"))
    @NotEmpty
    private Set<ModeloEntity> modelos = new LinkedHashSet<>();

    public void actualizarDatos(String nombre, String descripcion, BigDecimal precio, String ean,
                                Integer stock, String imagen, Set<ModeloEntity> compatibles) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        actualizarInventario(precio, stock);
        this.ean = ean;
        this.imagen = imagen;
        this.modelos.retainAll(compatibles);
        this.modelos.addAll(compatibles);
    }

    public void actualizarInventario(BigDecimal precio, Integer stock) {
        this.precio = precio;
        this.stock = stock;
    }

    public void darDeBaja() {
        activo = false;
    }

    public void reponer() {
        activo = true;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public String getEan() {
        return ean;
    }

    public Integer getStock() {
        return stock;
    }

    public String getImagen() {
        return imagen;
    }

    public boolean isActivo() {
        return activo;
    }

    public Set<ModeloEntity> getModelos() {
        return Set.copyOf(modelos);
    }
}
