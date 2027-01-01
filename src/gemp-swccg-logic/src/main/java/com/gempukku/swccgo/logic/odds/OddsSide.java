package com.gempukku.swccgo.logic.odds;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** One player of Never Tell Me The Odds: the characters on table, Battle Plan or Battle Order, and the insert on its way. */
public final class OddsSide {
    private final String _seat;
    private final String _name;
    private final Side _side;
    private final boolean _ai;
    private final List<OddsPiece> _pieces = new CopyOnWriteArrayList<>();
    private volatile PhysicalCard _plan;
    private volatile PhysicalCard _ticking;

    public OddsSide(String seat, String name, Side side, boolean ai) {
        _seat = seat;
        _name = name;
        _side = side;
        _ai = ai;
    }

    public String getSeat() {
        return _seat;
    }

    /** "the Rebels" or "the Empire", or the player's name. */
    public String getName() {
        return _name;
    }

    public Side getSide() {
        return _side;
    }

    public boolean isAi() {
        return _ai;
    }

    /** Every character on table, missing ones too. */
    public List<OddsPiece> getPieces() {
        return new ArrayList<>(_pieces);
    }

    /** The characters that are not missing. */
    public List<OddsPiece> getActive() {
        List<OddsPiece> active = new ArrayList<>();
        for (OddsPiece piece : _pieces)
            if (!piece.isMissing())
                active.add(piece);
        return active;
    }

    /** The active characters at a site. */
    public List<OddsPiece> getAt(int site) {
        List<OddsPiece> here = new ArrayList<>();
        for (OddsPiece piece : _pieces)
            if (!piece.isMissing() && piece.getSite() == site)
                here.add(piece);
        return here;
    }

    public OddsPiece getPiece(int cardId) {
        for (OddsPiece piece : _pieces)
            if (piece.getCard().getCardId() == cardId)
                return piece;
        return null;
    }

    public OddsPiece add(PhysicalCard card, int site) {
        OddsPiece piece = new OddsPiece(card, this, site);
        _pieces.add(piece);
        return piece;
    }

    public void remove(OddsPiece piece) {
        _pieces.remove(piece);
    }

    /** Presence: ability of 1 or more among the active characters at a site. Droids give none. */
    public boolean hasPresence(int site) {
        int ability = 0;
        for (OddsPiece piece : getAt(site))
            ability += piece.getAbility();
        return ability >= 1;
    }

    /** The active characters whose destiny numbers count for an insert: up to the three lowest. */
    public List<OddsPiece> getCounted() {
        List<OddsPiece> active = getActive();
        active.sort((a, b) -> a.getDestiny() != b.getDestiny() ? Integer.compare(a.getDestiny(), b.getDestiny()) : Integer.compare(a.getCard().getCardId(), b.getCard().getCardId()));
        return new ArrayList<>(active.subList(0, Math.min(3, active.size())));
    }

    /** The total an insert would use now. */
    public int getTotal() {
        int total = 0;
        for (OddsPiece piece : getCounted())
            total += piece.getDestiny();
        return total;
    }

    /** Battle Plan or Battle Order on this side of the table, or null. */
    public PhysicalCard getPlan() {
        return _plan;
    }

    public void setPlan(PhysicalCard plan) {
        _plan = plan;
    }

    /** This player's insert that is in the other player's Reserve Deck now, or null. */
    public PhysicalCard getTicking() {
        return _ticking;
    }

    public void setTicking(PhysicalCard ticking) {
        _ticking = ticking;
    }

    /** True when a unique card may not be deployed: it, or another card of the same persona (R2-D2, Artoo), is on table. */
    public boolean hasOnTable(PhysicalCard card) {
        for (OddsPiece piece : _pieces)
            if (piece.getTitle().equals(card.getBlueprint().getTitle()) || (OddsPiece.isArtoo(card) && OddsPiece.isArtoo(piece.getCard())))
                return true;
        return false;
    }

    /** True when a character of this title is on table, missing or not. */
    public boolean hasOnTable(String title) {
        for (OddsPiece piece : _pieces)
            if (piece.getTitle().equals(title))
                return true;
        return false;
    }

    @Override
    public String toString() {
        return _name + " (" + _seat + ")";
    }
}
