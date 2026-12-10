package com.gempukku.swccgo.lrevent;

/** A pairing is never removed. A cancelled one is marked void. */
public enum PairingState {
    PROPOSED, PUBLISHED, PLAYED, FORFEIT, VOID
}
