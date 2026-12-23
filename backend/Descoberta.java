package backend;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Objects;

/**
 * Representa uma Descoberta registada no âmbito de uma missão,
 * atribuída a um dos participantes da respetiva equipa.
 */
public class Descoberta implements Serializable, Comparable<Descoberta> {
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static int proximoId = 1;

    private int id;
    private TipoDescoberta tipo;
    private String descricao;
    private LocalDate data;
    private Missao missao;
    private Habitante autor;

    /**
     * Construtor por omissão/defeito.
     */
    public Descoberta() {
        this.id = 0;
        this.tipo = TipoDescoberta.OUTRA;
        this.descricao = "";
        this.data = LocalDate.now();
        this.missao = null;
        this.autor = null;
    }

    /**
     * Construtor parametrizado com geração automática de ID.
     */
    public Descoberta(TipoDescoberta tipo, String descricao, LocalDate data, Missao missao, Habitante autor) {
        this.id = proximoId++;
        this.tipo = (tipo != null) ? tipo : TipoDescoberta.OUTRA;
        this.descricao = (descricao != null) ? descricao.trim() : "";
        this.data = data;
        this.missao = missao;
        this.autor = autor;
    }

    /**
     * Construtor de cópia.
     */
    public Descoberta(Descoberta outra) {
        this.id = outra.id;
        this.tipo = outra.tipo;
        this.descricao = outra.descricao;
        this.data = outra.data;
        this.missao = outra.missao;
        this.autor = outra.autor;
    }

    /**
     * Converte um texto no formato dd/mm/aaaa numa data válida.
     *
     * @return a data, ou null se o formato for inválido, a data não existir ou for futura
     */
    public static LocalDate validarData(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            LocalDate data = LocalDate.parse(texto.trim(), FORMATO_DATA);
            return data.isAfter(LocalDate.now()) ? null : data;
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static int getProximoId() {
        return proximoId;
    }

    public static void setProximoId(int novoProximoId) {
        if (novoProximoId >= 1) {
            proximoId = novoProximoId;
        }
    }

    public int getId() {
        return id;
    }

    public TipoDescoberta getTipo() {
        return tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getData() {
        return data;
    }

    public Missao getMissao() {
        return missao;
    }

    public Habitante getAutor() {
        return autor;
    }

    @Override
    public int compareTo(Descoberta outra) {
        return Integer.compare(this.id, outra.id);
    }

    @Override
    public Descoberta clone() {
        return new Descoberta(this);
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Tipo: %s | Data: %s | Missão: %s | Autor: %s | Descrição: %s",
                id, tipo.getDescricao(), data.format(FORMATO_DATA),
                (missao != null) ? missao.getDesignacao() : "N/A",
                (autor != null) ? autor.getNome() : "N/A", descricao);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if ((obj == null) || (this.getClass() != obj.getClass())) {
            return false;
        }
        Descoberta outra = (Descoberta) obj;
        return this.id == outra.id && this.tipo == outra.tipo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tipo);
    }
}
