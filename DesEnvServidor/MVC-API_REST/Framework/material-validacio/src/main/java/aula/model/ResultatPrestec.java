package aula.model;

/** El que pot passar en prestar o tornar un equip. El controlador ho tradueix a un codi d'estat. */
public enum ResultatPrestec {
    FET,            // s'ha prestat, o s'ha tornat
    NO_EXISTEIX,    // no hi ha cap equip amb aquest codi
    JA_ESTAVA       // ja estava prestat (en prestar-lo), o ja estava tornat (en tornar-lo)
}
