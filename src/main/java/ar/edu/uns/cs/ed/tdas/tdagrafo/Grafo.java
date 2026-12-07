package ar.edu.uns.cs.ed.tdas.tdagrafo;

import ar.edu.uns.cs.ed.tdas.excepciones.InvalidEdgeException;
import ar.edu.uns.cs.ed.tdas.excepciones.InvalidVertexException;
import ar.edu.uns.cs.ed.tdas.tdalista.ListaDobleEnlazada;
import ar.edu.uns.cs.ed.tdas.tdalista.PositionList;

// Grafo no dirigido con lista de adyacencias (clase 17, diapos 33-45).
public class Grafo<V,E> implements Graph<V,E>{
    private PositionList<Vertice<V,E>> vertices;
    private PositionList<Arco<V,E>> arcos;

    public Grafo(){
        vertices= new ListaDobleEnlazada<>();
        arcos= new ListaDobleEnlazada<>();
    }

    @Override
    public Iterable<Vertex<V>> vertices() {
        PositionList<Vertex<V>> listaNueva = new ListaDobleEnlazada<>();
        for (Vertice<V, E> v : vertices) {
            listaNueva.addLast(v);
        }
        return listaNueva;
    }

    @Override
    public Iterable<Edge<E>> edges() {
        PositionList<Edge<E>> listaNueva = new ListaDobleEnlazada<>();
        for (Arco<V, E> a : arcos) {
            listaNueva.addLast(a);
        }
        return listaNueva;
    }

    @Override
    public Iterable<Edge<E>> incidentEdges(Vertex<V> v) {
        Vertice<V,E> ve = checkVertex(v);
        PositionList<Edge<E>> listaNueva = new ListaDobleEnlazada<>();
        for(Arco<V,E> a : ve.getAdyacentes()){
            listaNueva.addLast(a);
        }
        return listaNueva;
    }

    @Override
    public Vertex<V> opposite(Vertex<V> v, Edge<E> e) {
        Vertice<V,E> ve = checkVertex(v);
        Arco<V,E> a = checkEdge(e);
        if(a.getV1()==ve) return a.getV2();
        if(a.getV2()==ve) return a.getV1();
        throw new InvalidEdgeException("El arco no incide en el vertice");
    }

    @Override
    @SuppressWarnings("unchecked")
    public Vertex<V>[] endvertices(Edge<E> e) {
        Arco<V,E> a = checkEdge(e);
        Vertex<V>[] extremos = (Vertex<V>[]) new Vertex[2];
        extremos[0] = a.getV1();
        extremos[1] = a.getV2();
        return extremos;
    }

    @Override
    public boolean areAdjacent(Vertex<V> v, Vertex<V> w) {
        Vertice<V,E> vv = checkVertex(v);
        Vertice<V,E> ww = checkVertex(w);
        for(Arco<V,E> a : vv.getAdyacentes()){
            if((a.getV1()==vv && a.getV2()==ww) || (a.getV1()==ww && a.getV2()==vv))
                return true;
        }
        return false;
    }

    @Override
    public V replace(Vertex<V> v, V x) {
        Vertice<V,E> ve = checkVertex(v);
        V viejo = ve.element();
        ve.setRotulo(x);
        return viejo;
    }

    @Override
    public E replace(Edge<E> e, E x) {
        Arco<V,E> a = checkEdge(e);
        E viejo = a.element();
        a.setRotulo(x);
        return viejo;
    }

    @Override
    public Vertex<V> insertVertex(V rotulo){
        Vertice<V,E> v1 = new Vertice<>(rotulo);
        vertices.addLast(v1);
        v1.setPosition(vertices.last());
        return v1;
    }

    @Override
    public Edge<E> insertEdge(Vertex<V> v, Vertex<V> w, E e) {
        Vertice<V,E> vv = checkVertex(v);
        Vertice<V,E> ww = checkVertex(w);
        Arco<V,E> arco = new Arco<>(e, vv, ww);
        arcos.addLast(arco);
        arco.setPosEnArcos(arcos.last());

        vv.getAdyacentes().addLast(arco);
        arco.setPosEnv1(vv.getAdyacentes().last());

        ww.getAdyacentes().addLast(arco);
        arco.setPosEnv2(ww.getAdyacentes().last());

        return arco;
    }

    @Override
    public V removeVertex(Vertex<V> v) {
        Vertice<V,E> ve = checkVertex(v);
        // primero elimino todos los arcos que inciden en v (diapo 45)
        while(!ve.getAdyacentes().isEmpty()){
            removeEdge(ve.getAdyacentes().first().element());
        }
        V rotulo = vertices.remove(ve.getPosition()).element();
        ve.setPosition(null); // marca que ya no pertenece al grafo
        return rotulo;
    }

    @Override
    public E removeEdge(Edge<E> e) {
        Arco<V,E> a = checkEdge(e);
        a.getV1().getAdyacentes().remove(a.getPosEnv1());
        // en un lazo (v1 == v2) el arco aparece dos veces en la misma lista
        a.getV2().getAdyacentes().remove(a.getPosEnv2());
        arcos.remove(a.getPosEnArcos());
        a.setPosEnArcos(null); // marca que ya no pertenece al grafo
        return a.element();
    }

    @SuppressWarnings("unchecked")
    private Vertice<V,E> checkVertex(Vertex<V> v){
        if(v==null) throw new InvalidVertexException("Vertice nulo");
        if(!(v instanceof Vertice)) throw new InvalidVertexException("Vertice invalido");
        Vertice<V,E> ve = (Vertice<V,E>) v;
        if(ve.getPosition()==null) throw new InvalidVertexException("El vertice no pertenece al grafo");
        return ve;
    }

    @SuppressWarnings("unchecked")
    private Arco<V,E> checkEdge(Edge<E> e){
        if(e==null) throw new InvalidEdgeException("Arco nulo");
        if(!(e instanceof Arco)) throw new InvalidEdgeException("Arco invalido");
        Arco<V,E> a = (Arco<V,E>) e;
        if(a.getPosEnArcos()==null) throw new InvalidEdgeException("El arco no pertenece al grafo");
        return a;
    }
}
