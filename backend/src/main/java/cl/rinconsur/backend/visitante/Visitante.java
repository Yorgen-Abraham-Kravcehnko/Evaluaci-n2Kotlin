package cl.rinconsur.backend.visitante;

import jakarta.persistence.*;

/** Registro de una persona a la salida de un acceso. Espejo de RegistroAccesoEntity de la app. */
@Entity
@Table(name = "visitantes")
public class Visitante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String acceso;

    @Column(nullable = false, length = 40)
    private String turno;          // "Turno Mañana (08:30 - 15:30)" | "Turno Tarde (15:30 - 21:30)"

    @Column(nullable = false)
    private boolean compro;

    @Column(nullable = false, length = 20)
    private String sexo;           // Hombre | Mujer | Otro

    @Column(name = "rango_etario", nullable = false, length = 20)
    private String rangoEtario;    // Adolescente | Joven | Adulto | Tercera Edad

    @Column(nullable = false, length = 10)
    private String fecha;          // dd-MM-yyyy, igual que la app

    @Column(nullable = false, length = 5)
    private String hora;           // HH:mm

    protected Visitante() { }

    public Visitante(String acceso, String turno, boolean compro, String sexo,
                     String rangoEtario, String fecha, String hora) {
        this.acceso = acceso;
        this.turno = turno;
        this.compro = compro;
        this.sexo = sexo;
        this.rangoEtario = rangoEtario;
        this.fecha = fecha;
        this.hora = hora;
    }

    public Long getId() { return id; }
    public String getAcceso() { return acceso; }
    public String getTurno() { return turno; }
    public boolean isCompro() { return compro; }
    public String getSexo() { return sexo; }
    public String getRangoEtario() { return rangoEtario; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }

    public void setAcceso(String acceso) { this.acceso = acceso; }
    public void setTurno(String turno) { this.turno = turno; }
    public void setCompro(boolean compro) { this.compro = compro; }
    public void setSexo(String sexo) { this.sexo = sexo; }
    public void setRangoEtario(String rangoEtario) { this.rangoEtario = rangoEtario; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public void setHora(String hora) { this.hora = hora; }
}
