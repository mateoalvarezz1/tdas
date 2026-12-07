package ar.edu.uns.cs.ed.tdas.tdacolaconprioridad;

import java.util.Comparator;

import ar.edu.uns.cs.ed.tdas.Entry;
import ar.edu.uns.cs.ed.tdas.Position;
import ar.edu.uns.cs.ed.tdas.excepciones.EmptyPriorityQueueException;
import ar.edu.uns.cs.ed.tdas.excepciones.InvalidKeyException;
import ar.edu.uns.cs.ed.tdas.tdalista.ListaDobleEnlazada;
import ar.edu.uns.cs.ed.tdas.tdalista.PositionList;
import ar.edu.uns.cs.ed.tdas.tdamapeo.Entrada;

// Cola con prioridad con lista ordenada de menor a mayor clave:
// min y removeMin son O(1), insert es O(n).
public class CCPconLista<K, V> implements PriorityQueue<K, V> {

    protected PositionList<Entry<K, V>> lista;
    protected Comparator<K> comp;

    public CCPconLista(Comparator<K> comp) {
        this.comp = comp;
        lista = new ListaDobleEnlazada<>();
    }

    @Override
    public int size() {
        return lista.size();
    }

    @Override
    public boolean isEmpty() {
        return lista.isEmpty();
    }

    @Override
    public Entry<K, V> min() {
        if (isEmpty()) throw new EmptyPriorityQueueException("Cola con prioridad vacia");
        return lista.first().element();
    }

    @Override
    public Entry<K, V> insert(K key, V value) {
        if (key == null) throw new InvalidKeyException("Clave nula");
        Entry<K, V> nueva = new Entrada<>(key, value);
        // inserto antes de la primera entrada con clave mayor, asi la lista queda ordenada
        for (Position<Entry<K, V>> p : lista.positions()) {
            if (comp.compare(key, p.element().getKey()) < 0) {
                lista.addBefore(p, nueva);
                return nueva;
            }
        }
        lista.addLast(nueva);
        return nueva;
    }

    @Override
    public Entry<K, V> removeMin() {
        if (isEmpty()) throw new EmptyPriorityQueueException("Cola con prioridad vacia");
        return lista.remove(lista.first());
    }
}
