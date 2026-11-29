package com.taller.compartido;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FiltroLikeTest {

    @Test
    void escapaComodinesYContrabarra() {
        assertEquals("%50\\%\\_\\\\x%", FiltroLike.contiene("50%_\\X"));
    }

    @Test
    void contieneSinNormalizar_conservaLaCaja() {
        assertEquals("%AB\\%CD%", FiltroLike.contieneSinNormalizar("AB%CD"));
    }
}
